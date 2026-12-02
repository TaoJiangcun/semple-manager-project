package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.*;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AdvancesDelayApprovalService;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAdvancesDelayApprovalReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesDelayApprovalRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.feign.quartz.JobFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.quartz.vo.req.DeleteSysJobReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author longfei
 * @classname AdvancesDelayApprovalServiceImpl
 * @date 2024-10-15 11:54
 * @description 垫款延期申请serviceImpl
 */
@Slf4j
@Service
public class AdvancesDelayApprovalServiceImpl extends ServiceImpl<AdvancesDelayApprovalMapper, AdvancesDelayApproval> implements AdvancesDelayApprovalService {
    @Autowired
    private AdvancesApprovalMapper advancesApprovalMapper;
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private JobFeignService jobFeignService;
    @Autowired
    private FeiShuImFeignService feiShuImFeignService;
    @Autowired
    private CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;
    @Autowired
    private AdvancesStatusRecordMapper advancesStatusRecordMapper;
    @Autowired
    private BaseConfig baseConfig;
    @Autowired
    private CorporateConfigService corporateConfigService;

    @Override
    @Transactional
    public Boolean submitApproval(AddAdvancesDelayApprovalReqVo addAdvancesDelayApprovalReqVo, Long corporateId, String createBy) {
        // 获取垫款审批模版
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addAdvancesDelayApprovalReqVo.getApprovalType())
                .eq(ApprovalTemplate::getDeleted, 1);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 获取延期垫款关联垫款单
        LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getReserveAcctId, addAdvancesDelayApprovalReqVo.getReserveAcctId())
                .eq(AdvancesApproval::getId, addAdvancesDelayApprovalReqVo.getAdvancesId())
                .in(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode(),AdvancesStatusEnum.OVERDUE.getCode())
                .eq(AdvancesApproval::getDeleted,1);
        List<AdvancesApproval> advancesApprovals = advancesApprovalMapper.selectList(advancesApprovalLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(advancesApprovals)){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "未获取到关联的垫款记录");
        }
        if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "暂不支持延期临时垫款");
        }
        // 判断当前客户是否存在延期申请记录
        LambdaQueryWrapper<AdvancesDelayApproval> advancesDelayApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesDelayApprovalLambdaQueryWrapper.eq(AdvancesDelayApproval::getDeleted, 1)
                .eq(AdvancesDelayApproval::getAdvancesId, advancesApprovals.get(0).getId())
                .orderByDesc(AdvancesDelayApproval::getCreateTime)
                .last("limit 1");
        AdvancesDelayApproval advancesDelayApproval = this.getOne(advancesDelayApprovalLambdaQueryWrapper);
        if (advancesDelayApproval != null &&
                !advancesDelayApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.REJECTED_APPROVAL.getCode())
                && !advancesDelayApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.CANCELED_APPROVAL.getCode())){
            if (advancesDelayApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())&& (advancesDelayApproval.getStatus() == null || advancesDelayApproval.getStatus()==1)){
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前客户存在审批中的延期申请记录");
            }
            if (advancesDelayApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
                // 审批通过判断是否到达回款时间
                if (advancesDelayApproval.getDelayReturnTime().after(new Date())){
                    throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前客户存在已通过延期申请记录，且未达回款时间，无法再次延期");
                }
                if (advancesDelayApproval.getAddAmount() != null && advancesDelayApproval.getAddAmount().compareTo(BigDecimal.ZERO)>0){
                    LambdaQueryWrapper<CustomerReserveAcct> customerReserveAcctLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    customerReserveAcctLambdaQueryWrapper.eq(CustomerReserveAcct::getId, advancesApprovals.get(0).getReserveAcctId())
                            .eq(CustomerReserveAcct::getDeleted, 1);
                    CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(customerReserveAcctLambdaQueryWrapper);
                    if (customerReserveAcct == null){
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取当前客户的备款账户");
                    }
                    if (customerReserveAcct.getUsedAdvancesAmount().compareTo(advancesApprovals.get(0).getAmount())>0){
                        throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "当前客户存在未还清的延期垫款");
                    }
                }
            }
        }

        if (addAdvancesDelayApprovalReqVo.getDelayReturnTime() != null && addAdvancesDelayApprovalReqVo.getDelayReturnTime().isBefore(LocalDateTime.now())){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "延期回款时间不能小于当前时间");
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(createBy);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", createBy);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(addAdvancesDelayApprovalReqVo.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", addAdvancesDelayApprovalReqVo.getCustId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取备款账户
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(addAdvancesDelayApprovalReqVo.getReserveAcctId());
        if (customerReserveAcct == null) {
            log.error("备款账户信息获取失败,reserveAcctId={}", addAdvancesDelayApprovalReqVo.getReserveAcctId());
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "请检查备款账户是否正确");
        }
        AdvancesDelayApproval saveAdvancesDelayApproval = new AdvancesDelayApproval();
        // 保存延期审批记录
        saveAdvancesDelayApproval.setApplicantId(createBy);
        saveAdvancesDelayApproval.setCustId(addAdvancesDelayApprovalReqVo.getCustId());
        saveAdvancesDelayApproval.setReserveAcctId(addAdvancesDelayApprovalReqVo.getReserveAcctId());
        saveAdvancesDelayApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        saveAdvancesDelayApproval.setAddAmount(addAdvancesDelayApprovalReqVo.getAddAmount());
        saveAdvancesDelayApproval.setDelayReturnTime(DateUtils.localDateTimeToDate(addAdvancesDelayApprovalReqVo.getDelayReturnTime()));
        saveAdvancesDelayApproval.setDes(addAdvancesDelayApprovalReqVo.getDesc());
        saveAdvancesDelayApproval.setAdvancesId(advancesApprovals.get(0).getId());
        saveAdvancesDelayApproval.setUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
        saveAdvancesDelayApproval.setCreateBy(createBy);
        saveAdvancesDelayApproval.setUpdateBy(createBy);
        this.save(saveAdvancesDelayApproval);
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            if (itemJson.getString("name").contains("说明")){
                return;
            }
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("申请人")) {
                param.put("value", sysUser.getUserName());
            } else if (itemJson.getString("name").equals("垫款客户")){
                param.put("value",customerInfo.getCustName());
            } else if(itemJson.getString("name").equals("备款账户")){
                param.put("value",customerReserveAcct.getName());
            } else if (itemJson.getString("name").equals("垫款明细")){
                StringBuilder sb = new StringBuilder();
                if (advancesApprovals.get(0).getAmount() == null || advancesApprovals.get(0).getAmount().compareTo(new BigDecimal(100000000)) == 0){
                    sb.append("垫款金额:无限制");
                } else {
                    sb.append("垫款金额:").append(advancesApprovals.get(0).getAmount().toString());
                }
                if (StringUtils.hasLength(advancesApprovals.get(0).getReturnTime())){
                    if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())){
                        String[] returnTime = advancesApprovals.get(0).getReturnTime().split("_");
                        // 判断按日,按周,按月,指定天数
                        if (advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())) {
                            sb.append("\n").append("回款时间:").append(AdvancesReturnTimeTypeEnum.DAY.getValue() + " " + returnTime[0]);
                        } else if (advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())) {
                            sb.append("\n").append("回款时间:").append(AdvancesReturnTimeTypeEnum.WEEK.getValue() + " " + returnTime[0] + " " + returnTime[1]);
                        } else if (advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())) {
                            sb.append("\n").append("回款时间:").append(AdvancesReturnTimeTypeEnum.MONTH.getValue() + " " + returnTime[0] + " " + returnTime[1]);
                        } else if (advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                            sb.append("\n").append("回款时间:").append( "每" + returnTime[0] + "天的" + returnTime[1]);
                        }
                    } else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
                        sb.append("\n").append("回款时间:").append(advancesApprovals.get(0).getReturnTime());
                    }
                }
                param.put("value", sb.toString());
            } else if (itemJson.getString("name").equals("已垫款金额")){
                param.put("value", customerReserveAcct.getUsedAdvancesAmount().toString());
            } else if (itemJson.getString("name").equals("应回款时间")){
                if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())){
                    param.put("value","无");
                } else {
                    int hour = 0;
                    int minute = 0;
                    if (advancesApprovals.get(0).getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())){
                        // 获取状态变更记录表,判断当前记录是否逾期
                        LambdaQueryWrapper<AdvancesStatusRecord> advancesStatusRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
                        advancesStatusRecordLambdaQueryWrapper.eq(AdvancesStatusRecord::getAdvancesId, advancesApprovals.get(0).getId())
                                .eq(AdvancesStatusRecord::getDeleted, 1)
                                .orderByDesc(AdvancesStatusRecord::getCreateTime)
                                .last("limit 1");
                        AdvancesStatusRecord advancesStatusRecord = advancesStatusRecordMapper.selectOne(advancesStatusRecordLambdaQueryWrapper);
                        // 当垫款为逾期时
                        if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())){
                            hour = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split(":")[0]);
                            minute = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split(":")[1]);
                            LocalDateTime returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                            returnTime.withHour(hour).withMinute(minute);
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_NOTSECONDS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        } else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())){
                            hour = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[0]);
                            minute = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[1]);
                            LocalDateTime returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                            returnTime.withHour(hour).withMinute(minute);
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_NOTSECONDS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        } else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())){
                            hour = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[0]);
                            minute = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[1]);
                            LocalDateTime returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                            returnTime.withHour(hour).withMinute(minute);
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_NOTSECONDS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        } else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                            CustomReturnTime customReturnTime = this.parseCustomReturnTime(advancesApprovals.get(0).getReturnTime());
                            LocalDateTime returnTime = null;
                            // 以最近一次状态变更时间作为周期基准，没有状态记录时使用垫款开始时间。
                            if (advancesStatusRecord == null){
                                returnTime = DateUtils.dateToLocalDateTime(advancesApprovals.get(0).getStartTime());
                            } else {
                                returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                            }
                            // 指定天数按小时周期推进，并把用户填写的时分作为延期回款边界。
                            returnTime = this.getCustomNextTaskTime(returnTime, customReturnTime);
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_NOTSECONDS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        } else {
                            param.put("value", advancesApprovals.get(0).getReturnTime());
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.strToDateTime(advancesApprovals.get(0).getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS));
                        }
                    } else {
                        // 未逾期时,获取下一次的回款时间
                        if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())){
                            hour = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split(":")[0]);
                            minute = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split(":")[1]);
                            LocalDateTime now  = LocalDateTime.now().plusDays(1);
                            LocalDateTime returnTime = now.withHour(hour).withMinute(minute);
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_ZEROS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        } else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())){
                            hour = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[0]);
                            minute = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[1]);
                            DayOfWeek week = this.getDayOfWeekCalendar(advancesApprovals.get(0).getReturnTime().split("_")[0]);
                            LocalDate  today = LocalDate.now();
                            // 获取本周一开始时间
                            LocalDateTime oneWeek = today.minusDays(today.getDayOfWeek().getValue() - 1).atStartOfDay();
                            // 获取本周任务开始执行时间
                            LocalDateTime returnTime = oneWeek.plusDays(week.getValue() - today.getDayOfWeek().getValue()).withHour(hour).withMinute(minute).withSecond(0);
                            if (LocalDateTime.now().isAfter(returnTime)){
                                returnTime = returnTime.plusWeeks(1);
                            }
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_ZEROS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        } else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) &&  advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())){
                            int day = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[0]);
                            hour = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[0]);
                            minute = Integer.parseInt(advancesApprovals.get(0).getReturnTime().split("_")[1].split(":")[1]);
                            LocalDate today = LocalDate.now();
                            LocalDateTime todayTime = LocalDateTime.now();
                            // 获取当前月份
                            YearMonth currentYearMonth = YearMonth.from(today);
                            LocalDateTime returnTime = currentYearMonth.atDay(day).atTime(hour, minute, 0);
                            if (todayTime.isAfter(returnTime)){
                                returnTime = returnTime.plusMonths(1);
                            }
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_ZEROS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        }else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) &&  advancesApprovals.get(0).getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())){
                            CustomReturnTime customReturnTime = this.parseCustomReturnTime(advancesApprovals.get(0).getReturnTime());
                            LocalDateTime returnTime = null;
                            // 以最近一次状态变更时间作为周期基准，没有状态记录时使用垫款开始时间。
                            LambdaQueryWrapper<AdvancesStatusRecord> advancesStatusRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
                            advancesStatusRecordLambdaQueryWrapper.eq(AdvancesStatusRecord::getAdvancesId, advancesApprovals.get(0).getId()).eq(AdvancesStatusRecord::getDeleted, 1).orderByDesc(AdvancesStatusRecord::getCreateTime).last("limit 1");
                            AdvancesStatusRecord advancesStatusRecord = advancesStatusRecordMapper.selectOne(advancesStatusRecordLambdaQueryWrapper);
                            if (advancesStatusRecord == null){
                                returnTime = DateUtils.dateToLocalDateTime(advancesApprovals.get(0).getStartTime());
                            } else {
                                returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                            }
                            // 指定天数按小时周期推进，并把用户填写的时分作为延期回款边界。
                            returnTime = this.getCustomNextTaskTime(returnTime, customReturnTime);
                            param.put("value", DateUtils.localDateTimeToStr(returnTime,DateUtils.DATETIME_FORMAT_ZEROS));
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.localDateTimeToDate(returnTime));
                        } else {
                            param.put("value", advancesApprovals.get(0).getReturnTime());
                            saveAdvancesDelayApproval.setReturnTime(DateUtils.strToDateTime(advancesApprovals.get(0).getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS));
                        }
                    }
                }
            } else if (itemJson.getString("name").equals("增加垫款")){
                if (addAdvancesDelayApprovalReqVo.getAddAmount() == null){
                    return;
                }
                param.put("value", addAdvancesDelayApprovalReqVo.getAddAmount().toString());
            } else if (itemJson.getString("name").equals("回款时间")){
                param.put("value", DateUtils.localDateTimeToStr(addAdvancesDelayApprovalReqVo.getDelayReturnTime()));
            } else if (itemJson.getString("name").equals("延迟原因")){
                param.put("value", addAdvancesDelayApprovalReqVo.getDesc());
            }
            formDataList.add(param);
        });
        // 租户token
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 提交飞书审批
        CreateApprovalInstancesReqVo createApprovalInstancesReqVo = new CreateApprovalInstancesReqVo();
        createApprovalInstancesReqVo.setTenantAccessToken(tenantAccessToken);
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplate.getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(formDataList.toString());
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},param={}", tenantAccessToken, approvalTemplate.getTemplateCode(), sysUser.getOpenUserId(), formDataList);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }
        saveAdvancesDelayApproval.setApprovalCode(approvalInstances.getData());
        return this.updateById(saveAdvancesDelayApproval);
    }

    @Override
    @Transactional
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 获取垫款审批
        LambdaQueryWrapper<AdvancesDelayApproval> approvalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        approvalLambdaQueryWrapper.eq(AdvancesDelayApproval::getApprovalCode, approvalCode)
                .eq(AdvancesDelayApproval::getDeleted, 1);
        AdvancesDelayApproval advancesDelayApproval = this.getOne(approvalLambdaQueryWrapper);
        if (advancesDelayApproval == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        advancesDelayApproval.setUpdateTime(new Date());
        advancesDelayApproval.setApprovalStatusCode(approvalStatus);
        // 判断垫款审批状态
        if (ApprovalStatusEnum.REJECTED_APPROVAL.getCode().equals(approvalStatus)
                || ApprovalStatusEnum.CANCELED_APPROVAL.getCode().equals(approvalStatus)
                || ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(approvalStatus)
        ){
            return this.updateById(advancesDelayApproval);
        }
        // 获取备款变更最后一条记录
        LambdaQueryWrapper<CustomerReserveAcctTranDetail> reserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        reserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                .last("limit 1");
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(reserveAcctTranDetailLambdaQueryWrapper);
        // 获取关联父记录
        LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getId, advancesDelayApproval.getAdvancesId())
                .eq(AdvancesApproval::getDeleted, 1);
        AdvancesApproval advancesApproval = advancesApprovalMapper.selectOne(advancesApprovalLambdaQueryWrapper);
        if (advancesApproval == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "垫款审批不存在");
        }
        // 判断垫款状态是否逾期
        if (advancesApproval.getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())){
            // 获取垫款状态记录,最后一条逾期记录
            LambdaQueryWrapper<AdvancesStatusRecord> advancesStatusRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
            advancesStatusRecordLambdaQueryWrapper.eq(AdvancesStatusRecord::getAdvancesId, advancesApproval.getId())
                    .eq(AdvancesStatusRecord::getNewAdvancesStatus, AdvancesStatusEnum.OVERDUE.getCode())
                    .orderByDesc(AdvancesStatusRecord::getUpdateTime)
                    .last("limit 1");
            AdvancesStatusRecord advancesStatusRecord1 = advancesStatusRecordMapper.selectOne(advancesStatusRecordLambdaQueryWrapper);
            AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
            advancesStatusRecord.setAdvancesId(advancesApproval.getId());
            advancesStatusRecord.setUsedAmount(customerReserveAcctTranDetail.getAdvancesUsedAmount());
            advancesStatusRecord.setHistoryAdvancesStatus(advancesApproval.getAdvancesStatus());
            advancesApproval.setAdvancesStatus(AdvancesStatusEnum.IN_EFFECT.getCode());
            advancesStatusRecord.setNewAdvancesStatus(advancesApproval.getAdvancesStatus());
            advancesStatusRecord.setOperationBecause("延期回款时间");
            if (advancesStatusRecord1 != null){
                advancesStatusRecord.setReturnTime(advancesStatusRecord1.getReturnTime());
            }
            advancesStatusRecord.setAddAdvancesAmount(advancesDelayApproval.getAddAmount());
            advancesStatusRecord.setDelayReturnTime(DateUtils.dateTimeToStr(advancesDelayApproval.getDelayReturnTime()));
            advancesStatusRecord.setRemark(advancesDelayApproval.getDes());
            advancesStatusRecord.setCreateBy(advancesApproval.getCreateBy());
            advancesStatusRecord.setUpdateBy(advancesApproval.getUpdateBy());
            advancesApproval.setUpdateBy(advancesApproval.getUpdateBy());
            advancesApproval.setUpdateTime(new Date());
            advancesApprovalMapper.updateById(advancesApproval);
            advancesStatusRecordMapper.insert(advancesStatusRecord);
        } else {
            // 新增记录变更
            AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
            advancesStatusRecord.setAdvancesId(advancesApproval.getId());
            advancesStatusRecord.setHistoryAdvancesStatus(100);
            advancesStatusRecord.setNewAdvancesStatus(100);
            advancesStatusRecord.setOperationBecause("生效状态延期回款时间");
            advancesStatusRecord.setUsedAmount(customerReserveAcctTranDetail.getAdvancesUsedAmount());
            advancesStatusRecord.setReturnTime(DateUtils.dateTimeToStr(advancesDelayApproval.getReturnTime()));
            advancesStatusRecord.setAddAdvancesAmount(advancesDelayApproval.getAddAmount());
            advancesStatusRecord.setDelayReturnTime(DateUtils.dateTimeToStr(advancesDelayApproval.getDelayReturnTime()));
            advancesStatusRecord.setRemark(advancesDelayApproval.getDes());
            advancesStatusRecord.setCreateBy(advancesApproval.getCreateBy());
            advancesStatusRecord.setUpdateBy(advancesApproval.getUpdateBy());
            advancesStatusRecordMapper.insert(advancesStatusRecord);
        }
        // 判断垫款类型
        if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())){
            // 按金额垫款,新增回款定时检查任务
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(advancesDelayApproval.getId().toString());
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.CheckDelayAdvancesJob");
            addSysJobReqVo.setJobGroup("Base");
            addSysJobReqVo.setJobName("checkDelayAdvances");
            addSysJobReqVo.setStartTime(advancesDelayApproval.getDelayReturnTime());
            addSysJobReqVo.setIsImmediate(1);
            addSysJobReqVo.setStatus(1);
            jobFeignService.insertJob(addSysJobReqVo);
        } else {
            // 按时间垫款,修改父记录的定时检查任
            DeleteSysJobReqVo deleteSysJobReqVo = new DeleteSysJobReqVo();
            deleteSysJobReqVo.setJobId(advancesApproval.getId().toString());
            deleteSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.CheckAdvancesJob");
            deleteSysJobReqVo.setJobGroup("Base");
            jobFeignService.deleteJob(deleteSysJobReqVo);
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(advancesDelayApproval.getId().toString());
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.CheckDelayAdvancesJob");
            addSysJobReqVo.setJobGroup("Base");
            addSysJobReqVo.setJobName("checkDelayAdvances");
            addSysJobReqVo.setStartTime(advancesDelayApproval.getDelayReturnTime());
            addSysJobReqVo.setStatus(1);
            addSysJobReqVo.setIsImmediate(1);
            jobFeignService.insertJob(addSysJobReqVo);
        }
        advancesDelayApproval.setStatus(1);
        return this.updateById(advancesDelayApproval);
    }

    @Override
    @Transactional
    public Boolean ScheduledTaskCheck(Long id) {
        // 获取延时垫款审批记录
        LambdaQueryWrapper<AdvancesDelayApproval> advancesDelayApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesDelayApprovalLambdaQueryWrapper.eq(AdvancesDelayApproval::getId, id).eq(AdvancesDelayApproval::getDeleted, 1);
        AdvancesDelayApproval advancesDelayApproval = this.getOne(advancesDelayApprovalLambdaQueryWrapper);
        if (advancesDelayApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "垫款延时审批不存在");
        }
        // 判断审批状态
        if (!ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(advancesDelayApproval.getApprovalStatusCode())) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "垫款延时审批未通过");
        }
        if (advancesDelayApproval.getStatus() != 1){
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "垫款延时已失效");
        }
        // 获取垫款延时审批关联垫款记录
        LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getId, advancesDelayApproval.getAdvancesId())
                .eq(AdvancesApproval::getDeleted, 1);
        AdvancesApproval advancesApprovals = advancesApprovalMapper.selectOne(advancesApprovalLambdaQueryWrapper);
        if (advancesApprovals == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "垫款审批不存在");
        }
        // 获取客户信息
        LambdaQueryWrapper<CustomerInfo> customerInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        customerInfoLambdaQueryWrapper.eq(CustomerInfo::getId, advancesDelayApproval.getCustId())
                .eq(CustomerInfo::getDeleted, 1);
        CustomerInfo customerInfo = customerInfoMapper.selectOne(customerInfoLambdaQueryWrapper);
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "客户信息不存在");
        }
        // 获取客户负责人信息
        LambdaQueryWrapper<SysUser> userLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userLambdaQueryWrapper.eq(SysUser::getId, customerInfo.getResponsId())
                .eq(SysUser::getDeleted, 1);
        SysUser sysUser = sysUserMapper.selectOne(userLambdaQueryWrapper);
        if (sysUser == null) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "客户负责人不存在");
        }
//        // 获取客户代理商信息
//        LambdaQueryWrapper<AgentInfo> agentLambdaQueryWrapper = new LambdaQueryWrapper<>();
//        agentLambdaQueryWrapper.eq(AgentInfo::getId, customerInfo.getAgentId())
//                .eq(AgentInfo::getDeleted, 1);
//        AgentInfo agentInfo = agentInfoMapper.selectOne(agentLambdaQueryWrapper);
//        if (agentInfo == null) {
//            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "客户代理商不存在");
//        }
        // 获取备款账户信息
        LambdaQueryWrapper<CustomerReserveAcct> reserveAcctLambdaQueryWrapper = new LambdaQueryWrapper<>();
        reserveAcctLambdaQueryWrapper.eq(CustomerReserveAcct::getId, advancesApprovals.getReserveAcctId())
                .eq(CustomerReserveAcct::getDeleted, 1);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(reserveAcctLambdaQueryWrapper);
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "客户备款账户不存在");
        }
        // 获取租户token
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, customerInfo.getCorporateId()));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("获取租户token失败,corporateId={}", customerInfo.getCorporateId());
            return false;
        }
        // 判断垫款审批的类型, 按金额时,判断是否回款
        if (advancesApprovals.getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())){
            // 获取截止当前最后一条资金交易记录, 判断是否已回款
            LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
            customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, customerReserveAcct.getId())
                    .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                    .le(CustomerReserveAcctTranDetail::getCreateTime, advancesDelayApproval.getDelayReturnTime())
                    .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                    .last("limit 1");
            CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
            if (customerReserveAcctTranDetail != null){
                if (customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(advancesApprovals.getAmount()) > 0){
                    // 垫款未回款
                    advancesApprovals.setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                    advancesApprovals.setEndTime(new Date());
                    advancesApprovals.setUpdateTime(new Date());
                    advancesApprovalMapper.updateById(advancesApprovals);
                    StringBuilder message = new StringBuilder();
                    message.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                    message.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                    message.append("应回款时间: ").append(DateUtils.dateToStr(advancesDelayApproval.getDelayReturnTime(),DateUtils.DATETIME_FORMAT)).append("\n");
                    message.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                    //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");
                    CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                    if (corporateConfig != null) {
                        Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", message.toString(), "延迟回款时间", corporateConfig.getConfig() + baseConfig.advancesDelayUrl + customerInfo.getId(), false);
                        log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                    }
                    // 新增垫款状态记录
                    AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                    advancesStatusRecord.setAdvancesId(advancesApprovals.getId());
                    advancesStatusRecord.setHistoryAdvancesStatus(advancesApprovals.getAdvancesStatus());
                    advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                    advancesStatusRecord.setUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
                    advancesStatusRecord.setNotReturnAmount(customerReserveAcct.getUsedAdvancesAmount());
                    advancesStatusRecord.setReturnTime(DateUtils.dateTimeToStr(advancesDelayApproval.getDelayReturnTime()));
                    advancesStatusRecordMapper.insert(advancesStatusRecord);
                }
            }
            advancesDelayApproval.setStatus(2);
        } else {
            if (advancesApprovals.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())){
                advancesDelayApproval.setStatus(2);
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                if (advancesApprovals.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())){
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime startOfDay = now.with(LocalTime.MIN);
                    LocalDateTime endOfDay = now.with(LocalTime.MAX);
                    if (advancesApprovals.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())){
                        LocalDateTime previousStartOfDay = startOfDay.minusDays(1);
                        LocalDateTime previousEndOfDay = endOfDay.minusDays(1);
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(previousStartOfDay), DateUtils.localDateTimeToDate(previousEndOfDay))
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(now.with(LocalTime.MIN)), advancesDelayApproval.getDelayReturnTime())
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO);
                    } else {
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime, advancesDelayApproval.getDelayReturnTime())
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime,  advancesDelayApproval.getDelayReturnTime())
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO)
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                    }
                } else if (advancesApprovals.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())){
                    if (advancesApprovals.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())){
                        LocalDate lastMonday = LocalDate.now().minusWeeks(1).with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
                        LocalDate lastSunday = LocalDate.now().minusWeeks(1).with(TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY));
                        LocalDateTime startOfWeek = lastMonday.atStartOfDay();
                        LocalDateTime endOfWeek = lastSunday.atTime(23, 59, 59);
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startOfWeek), DateUtils.localDateTimeToDate(endOfWeek))
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");

                        LocalDate startMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
                        LocalDateTime startOfWeekMonday = startMonday.atStartOfDay();
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startOfWeekMonday), advancesDelayApproval.getDelayReturnTime())
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO);
                    } else {
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime, advancesDelayApproval.getDelayReturnTime())
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime,  advancesDelayApproval.getDelayReturnTime())
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO)
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                    }
                } else if (advancesApprovals.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())){
                    if (advancesApprovals.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())){

                        LocalDate today = LocalDate.now();
                        // 获取当前月份
                        YearMonth currentYearMonth = YearMonth.from(today);
                        // 计算上个月的 YearMonth 对象
                        YearMonth lastYearMonth = currentYearMonth.minusMonths(1);
                        // 获取上个月的第一天
                        LocalDate firstDayOfLastMonth = lastYearMonth.atDay(1);
                        LocalDateTime startOfLastMonth = firstDayOfLastMonth.atStartOfDay();
                        // 获取上个月的最后一天
                        LocalDate lastDayOfLastMonth = lastYearMonth.atEndOfMonth();
                        LocalDateTime endOfLastMonth = lastDayOfLastMonth.atTime(23, 59, 59);
                        // 获取本月的第一天
                        LocalDate currentDayOfLastMonth = currentYearMonth.atDay(1);
                        LocalDateTime startOfCurrentMonth = currentDayOfLastMonth.atStartOfDay();
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startOfLastMonth), DateUtils.localDateTimeToDate(endOfLastMonth))
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");

                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startOfCurrentMonth), advancesDelayApproval.getDelayReturnTime())
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO);
                    } else {
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime, advancesDelayApproval.getDelayReturnTime())
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime,  advancesDelayApproval.getDelayReturnTime())
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO)
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                    }
                } else if (advancesApprovals.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())){
                    CustomReturnTime customReturnTime = this.parseCustomReturnTime(advancesApprovals.getReturnTime());
                    // 延期回款时间作为当前任务时间，并强制使用用户填写的时分保证边界一致。
                    LocalDateTime delayReturnTime = DateUtils.dateToLocalDateTime(advancesDelayApproval.getDelayReturnTime()).withHour(customReturnTime.getHour()).withMinute(customReturnTime.getMinute()).withSecond(0).withNano(0);
                    // 上一回款周期结束时间：当前任务时间 - 指定天数 * 24小时。
                    LocalDateTime previousCycleEndTime = delayReturnTime.minusHours(customReturnTime.getCycleHours());
                    if (advancesApprovals.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())){
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(previousCycleEndTime))
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(previousCycleEndTime), DateUtils.localDateTimeToDate(delayReturnTime))
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO);
                    } else {
                        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime, advancesDelayApproval.getDelayReturnTime())
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime)
                                .last("limit 1");
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                                .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                                .le(CustomerReserveAcctTranDetail::getCreateTime,  advancesDelayApproval.getDelayReturnTime())
                                .gt(CustomerReserveAcctTranDetail::getAdvancesModifiedAmount, BigDecimal.ZERO)
                                .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                    }
                }
                CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
                if (customerReserveAcctTranDetail != null){
                    BigDecimal totalAmount = customerReserveAcctTranDetailMapper.queryListSum(customerReserveAcctTranDetailLambdaQueryWrapper1);
                    totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
                    if (customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(totalAmount) > 0) {
                        // 垫款未还清, 修改垫款状态为已逾期,并发送飞书消息
                        StringBuilder message = new StringBuilder();
                        message.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                        message.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                        message.append("应回款时间: ").append(DateUtils.dateTimeToStr(advancesDelayApproval.getDelayReturnTime())).append("\n");
                        message.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                        //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");
                        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                        if (corporateConfig != null) {
                            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", message.toString(), "延迟回款时间", corporateConfig.getConfig() + baseConfig.advancesDelayUrl + customerInfo.getId(), false);
                            log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                        }
                        // 新增垫款状态记录
                        AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                        advancesStatusRecord.setAdvancesId(advancesApprovals.getId());
                        advancesStatusRecord.setUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
                        advancesStatusRecord.setHistoryAdvancesStatus(advancesApprovals.getAdvancesStatus());
                        advancesApprovals.setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesStatusRecord.setNewAdvancesStatus(advancesApprovals.getAdvancesStatus());
                        advancesStatusRecord.setAddAdvancesAmount(advancesDelayApproval.getAddAmount());
                        advancesStatusRecord.setReturnTime(DateUtils.dateTimeToStr(advancesDelayApproval.getDelayReturnTime()));
                        advancesStatusRecord.setReturnAmount(totalAmount);
                        advancesStatusRecord.setOperationBecause("达到应回款时间未回款");
                        advancesApprovals.setUpdateTime(new Date());
                        advancesApprovalMapper.updateById(advancesApprovals);
                        advancesStatusRecordMapper.insert(advancesStatusRecord);
                    } else {
                        // 按时间垫款,修改父记录的定时检查任
                        if (advancesApprovals.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                            CustomReturnTime customReturnTime = this.parseCustomReturnTime(advancesApprovals.getReturnTime());
                            LocalDateTime delayReturnTime = DateUtils.dateToLocalDateTime(advancesDelayApproval.getDelayReturnTime()).withHour(customReturnTime.getHour()).withMinute(customReturnTime.getMinute()).withSecond(0).withNano(0);
                            this.addTaskJob(advancesApprovals, delayReturnTime);
                        } else {
                            this.addTaskJob(advancesApprovals);
                        }
                    }
                    // 延期垫款失效
                    advancesDelayApproval.setStatus(2);
                }
            } else if (advancesApprovals.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())){
                // 获取延期任务截止时间的最后一条交易记录,垫款金额是否<=0
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
                customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesDelayApproval.getReserveAcctId())
                        .eq(CustomerReserveAcctTranDetail::getDeleted, 1)
                        .le(CustomerReserveAcctTranDetail::getCreateTime, advancesDelayApproval.getDelayReturnTime())
                        .orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
                if (customerReserveAcctTranDetail != null && customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(BigDecimal.ZERO) > 0){
                    // 垫款未还清, 修改垫款状态为已逾期,并发送飞书消息
                    StringBuilder message = new StringBuilder();
                    message.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                    message.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                    message.append("应回款时间: ").append(DateUtils.dateTimeToStr(advancesDelayApproval.getDelayReturnTime())).append("\n");
                    message.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                    //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");
                    CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                    if (corporateConfig != null) {
                        Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", message.toString(), "延迟回款时间", corporateConfig.getConfig() + baseConfig.advancesDelayUrl + customerInfo.getId(), false);
                        log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                    }
                    // 新增垫款状态记录
                    AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                    advancesStatusRecord.setAdvancesId(advancesApprovals.getId());
                    advancesStatusRecord.setUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
                    advancesStatusRecord.setHistoryAdvancesStatus(advancesApprovals.getAdvancesStatus());
                    advancesApprovals.setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                    advancesStatusRecord.setNewAdvancesStatus(advancesApprovals.getAdvancesStatus());
                    advancesStatusRecord.setAddAdvancesAmount(advancesDelayApproval.getAddAmount());
                    advancesStatusRecord.setReturnTime(DateUtils.dateTimeToStr(advancesDelayApproval.getDelayReturnTime()));
                    advancesStatusRecord.setReturnAmount(BigDecimal.ZERO);
                    advancesStatusRecord.setOperationBecause("达到应回款时间未回款");
                    advancesApprovals.setUpdateTime(new Date());
                    advancesApprovalMapper.updateById(advancesApprovals);
                    advancesStatusRecordMapper.insert(advancesStatusRecord);
                }
                advancesDelayApproval.setStatus(2);
            }
        }
        advancesDelayApproval.setUpdateTime(new Date());
        return this.updateById(advancesDelayApproval);
    }

    @Override
    public Page<QueryAdvancesDelayApprovalRespVo> queryAdvancesDelayApprovalPage(Long corporateId,String approvalStatusCode, Long advanceCustId,Integer pageIndex, Integer pageSize) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<AdvancesDelayApproval> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", corporateId).orderByDesc("t.create_time");
        if (StringUtils.hasLength(approvalStatusCode)){
            queryWrapper.eq("t.approval_status_code", approvalStatusCode);
        }
        // 增加垫款客户搜索条件
        if (advanceCustId != null && advanceCustId > 0L) {
            queryWrapper.eq("t.cust_id",advanceCustId);
        }

        return  baseMapper.findAdvancesDelayApprovalPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    private DayOfWeek getDayOfWeekCalendar(String week) {
        switch (week) {
            case "一":
                return DayOfWeek.MONDAY;
            case "二":
                return DayOfWeek.TUESDAY;
            case "三":
                return DayOfWeek.WEDNESDAY;
            case "四":
                return DayOfWeek.THURSDAY;
            case "五":
                return DayOfWeek.FRIDAY;
            case "六":
                return DayOfWeek.SATURDAY;
            case "日":
                return DayOfWeek.SUNDAY;
            default:
                return DayOfWeek.MONDAY;
        }
    }

    private Boolean addTaskJob(AdvancesApproval advancesApproval) {
        return this.addTaskJob(advancesApproval, null);
    }

    /**
     * 添加父垫款定时任务。CUSTOM 分支在延期任务执行后会传入本次延期回款边界，确保下一次任务严格等于本次边界 + 指定天数*24小时。
     */
    private Boolean addTaskJob(AdvancesApproval advancesApproval, LocalDateTime customCurrentTaskTime) {
        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
        addSysJobReqVo.setJobId(advancesApproval.getId().toString());
        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.CheckAdvancesJob");
        addSysJobReqVo.setJobGroup("Base");
        addSysJobReqVo.setJobName("checkAdvances");
        if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
            if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())) {
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split(":")[1]);
                LocalDateTime nextTaskTime = LocalDateTime.now().plusDays(1).withHour(hour).withMinute(minute).withSecond(0);
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(nextTaskTime));
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())) {
                String week = advancesApproval.getReturnTime().split("_")[0];
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[1]);
                LocalDate currentDate = LocalDate.now();
                LocalDate nextWeekTargetDay = currentDate.with(TemporalAdjusters.next(getDayOfWeekCalendar(week)));
                // 如果下周已经过了目标周几，则找到下下周的目标周几
                while (nextWeekTargetDay.isBefore(currentDate)) {
                    nextWeekTargetDay = nextWeekTargetDay.with(TemporalAdjusters.next(getDayOfWeekCalendar(week)));
                }
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(nextWeekTargetDay.atTime(hour, minute, 0)));
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())) {
                int month = Integer.parseInt(advancesApproval.getReturnTime().split("_")[0]);
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[1]);
                LocalDate today = LocalDate.now();
                // 获取当前月份
                YearMonth currentYearMonth = YearMonth.from(today);
                // 计算上个月的 YearMonth 对象
                YearMonth nextYearMonth = currentYearMonth.plusMonths(1);
                LocalDate dayOfNextMonth = nextYearMonth.atDay(month);
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(dayOfNextMonth.atTime(hour, minute, 0)));
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                CustomReturnTime customReturnTime = this.parseCustomReturnTime(advancesApproval.getReturnTime());
                // 延期完成后恢复父垫款任务，指定天数按固定小时周期调度。
                LocalDateTime baseTime = customCurrentTaskTime == null ? LocalDateTime.now() : customCurrentTaskTime;
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(this.getCustomNextTaskTime(baseTime, customReturnTime)));
            }
        } else if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            addSysJobReqVo.setStartTime(DateUtils.strToDateTime(advancesApproval.getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS));
        }
        addSysJobReqVo.setStatus(1);
        addSysJobReqVo.setIsImmediate(1);
        jobFeignService.insertJob(addSysJobReqVo);
        advancesApproval.setNextTaskTime(addSysJobReqVo.getStartTime());
        advancesApproval.setUpdateTime(new Date());
        advancesApprovalMapper.updateById(advancesApproval);
        return true;
    }

    /**
     * 解析指定天数回款时间，格式：天数_时:分，例如 2_10:30。
     */
    private CustomReturnTime parseCustomReturnTime(String returnTime) {
        if (!StringUtils.hasLength(returnTime)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "指定回款时间不能为空");
        }
        String[] returnTimeArray = returnTime.split("_");
        if (returnTimeArray.length < 2 || !StringUtils.hasLength(returnTimeArray[0]) || !StringUtils.hasLength(returnTimeArray[1])) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "指定回款时间格式错误");
        }
        String[] timeArray = returnTimeArray[1].split(":");
        if (timeArray.length < 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "指定回款时间格式错误");
        }
        int day = Integer.parseInt(returnTimeArray[0]);
        int hour = Integer.parseInt(timeArray[0]);
        int minute = Integer.parseInt(timeArray[1]);
        if (day <= 0 || hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "指定回款时间格式错误");
        }
        return new CustomReturnTime(day, hour, minute);
    }

    /**
     * 基于指定基准时间计算下一次任务时间，周期长度为指定天数*24小时。
     */
    private LocalDateTime getCustomNextTaskTime(LocalDateTime baseTime, CustomReturnTime customReturnTime) {
        return baseTime.withHour(customReturnTime.getHour()).withMinute(customReturnTime.getMinute()).withSecond(0).withNano(0).plusHours(customReturnTime.getCycleHours());
    }

    /**
     * 指定天数回款配置。day 决定周期小时数，hour/minute 决定每个周期的精确任务边界。
     */
    private static class CustomReturnTime {
        private final int day;
        private final int hour;
        private final int minute;

        private CustomReturnTime(int day, int hour, int minute) {
            this.day = day;
            this.hour = hour;
            this.minute = minute;
        }

        private long getCycleHours() {
            return day * 24L;
        }

        private int getHour() {
            return hour;
        }

        private int getMinute() {
            return minute;
        }
    }
}
