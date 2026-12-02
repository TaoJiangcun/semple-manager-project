package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.*;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AdvancesApprovalService;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAdvancesApprovalReqVo;
import com.semple.manager.base.vo.req.QueryAdvancesInfoPageReqVo;
import com.semple.manager.base.vo.req.UpdateAdvancesStatusReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.ocean.QueryAdvancesStatusCount;
import com.semple.manager.base.vo.resp.ocean.QueryCustReserveAcctAmountRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.feign.quartz.JobFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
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
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author longfei
 * @classname AdvancesApprovalServiceImpl
 * @date 2024-10-12 14:34
 * @description 垫款审批servicesImpl
 */
@Slf4j
@Service
public class AdvancesApprovalServiceImpl extends ServiceImpl<AdvancesApprovalMapper, AdvancesApproval> implements AdvancesApprovalService {
    /** Quartz 入库前预留一分钟，避免计算和远程调用耗时导致任务时间变成过去时间。 */
    private static final long NEXT_TASK_SAFE_MINUTES = 1L;

    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;
    @Autowired
    private CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;
    @Autowired
    private AdvancesDelayApprovalMapper advancesDelayApprovalMapper;
    @Autowired
    private AdvancesStatusRecordMapper advancesStatusRecordMapper;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private FeiShuImFeignService feiShuImFeignService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private JobFeignService jobFeignService;
    @Autowired
    private BaseConfig baseConfig;
    @Autowired
    private CorporateConfigService corporateConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submitApproval(AddAdvancesApprovalReqVo addAdvancesApprovalReqVo, Long corporateId, String createBy) {
        if (addAdvancesApprovalReqVo.getEffectiveType()==2 && addAdvancesApprovalReqVo.getEffectiveTime() == null){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间不能为空");
        }
        // 判垫款审批类型, 为循环垫款或金额垫款,只能有一条生效中或待审批的记录
        if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) || addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())) {
            LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
            advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getDeleted, 1)
                    .eq(AdvancesApproval::getCustId, addAdvancesApprovalReqVo.getCustId())
                    .and(q -> q.eq(AdvancesApproval::getApprovalStatusCode, ApprovalStatusEnum.PENDING_APPROVAL.getCode()).or().in(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode(), AdvancesStatusEnum.OVERDUE.getCode()))
                    .orderByDesc(AdvancesApproval::getCreateTime);
            List<AdvancesApproval> advancesApprovals = this.list(advancesApprovalLambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(advancesApprovals)) {
                if (advancesApprovals.get(0).getApprovalStatusCode().equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())) {
                    throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前客户已创建一条规则且状态为审批中");
                }
                if (advancesApprovals.get(0).getAdvancesStatus() != null && advancesApprovals.get(0).getAdvancesStatus().equals(AdvancesStatusEnum.IN_EFFECT.getCode())) {
                    throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前客户已创建一条规则且状态为生效中");
                }
                if (advancesApprovals.get(0).getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())) {
                    throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前客户已创建一条规则且状态为已逾期");
                }
            }
        } else if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
            advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getDeleted, 1).eq(AdvancesApproval::getCustId, addAdvancesApprovalReqVo.getCustId()).in(AdvancesApproval::getAdvancesType, AdvancesTypeEnum.LOOP.getCode(), AdvancesTypeEnum.AMOUNT.getCode()).and(q -> q.eq(AdvancesApproval::getApprovalStatusCode, ApprovalStatusEnum.PENDING_APPROVAL.getCode()).or().in(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode(), AdvancesStatusEnum.OVERDUE.getCode()));
            List<AdvancesApproval> advancesApprovals = this.list(advancesApprovalLambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(advancesApprovals)) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "已存在其它垫款方式的垫款");
            }
        } else {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "暂不支持的垫款类型");
        }

        // 获取垫款审批模版
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId).eq(ApprovalTemplate::getApprovalTypeId, addAdvancesApprovalReqVo.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(createBy);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", createBy);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到申请人信息");
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(addAdvancesApprovalReqVo.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", addAdvancesApprovalReqVo.getCustId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到客户信息");
        }
        // 获取备款账户
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(addAdvancesApprovalReqVo.getReserveAcctId());
        if (customerReserveAcct == null) {
            log.error("备款账户信息获取失败,reserveAcctId={}", addAdvancesApprovalReqVo.getReserveAcctId());
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "请检查备款账户是否正确");
        }
        List<JSONObject> formDataList = new ArrayList<>();
        // 拼接垫款审批内容
        StringBuilder content = new StringBuilder();
        content.append("\n").append("申请人：").append(sysUser.getUserName()).append("\n\n");
        content.append("垫款客户：").append(customerInfo.getCustName()).append("\n\n");
        content.append("备款账户：").append(customerReserveAcct.getName()).append("\n\n");
        if (addAdvancesApprovalReqVo.getEffectiveType() == 1){
            content.append("生效时间：").append("立即生效").append("\n\n");
        }else {
            content.append("生效时间：").append(DateUtils.dateTimeToStr(addAdvancesApprovalReqVo.getEffectiveTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS)).append("\n\n");
        }
        if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())) {
            content.append("垫款方式：").append(AdvancesTypeEnum.AMOUNT.getValue()).append("\n\n");
        } else if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
            content.append("垫款方式：").append(AdvancesTypeEnum.LOOP.getValue()).append("\n\n");
        } else if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            content.append("垫款方式：").append(AdvancesTypeEnum.TEMPORARY.getValue()).append("\n\n");
        }
        if(addAdvancesApprovalReqVo.getAmount() != null && addAdvancesApprovalReqVo.getAmount().compareTo(BigDecimal.ZERO) > 0){
            content.append("垫款金额：").append(addAdvancesApprovalReqVo.getAmount()).append("\n\n");
        }
        if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
            String[] returnTime = addAdvancesApprovalReqVo.getReturnTime().split("_");
            // 判断按日,按周,按月,指定天数
            if (addAdvancesApprovalReqVo.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())) {
                content.append("回款时间：").append(AdvancesReturnTimeTypeEnum.DAY.getValue()).append(" ").append(returnTime[0]).append("\n\n");
                //判断回款统计
                if(addAdvancesApprovalReqVo.getExpectedPaymentType() == 2){
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.SPECIFIED.getValue()).append("\n\n");
                } else {
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.DEFAULT.getValue()).append(addAdvancesApprovalReqVo.getExpectedPaymentTime()).append("日").append("\n\n");
                }
            } else if (addAdvancesApprovalReqVo.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())) {
                content.append("回款时间：").append(AdvancesReturnTimeTypeEnum.WEEK.getValue()).append(" ").append(returnTime[0]).append(" ").append(returnTime[1]).append("\n\n");
                //判断回款统计
                if(addAdvancesApprovalReqVo.getExpectedPaymentType() == 2){
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.SPECIFIED.getValue()).append("\n\n");
                } else {
                    String[] expectedPaymentTime = addAdvancesApprovalReqVo.getExpectedPaymentTime().split("_");
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.DEFAULT.getValue()).append(expectedPaymentTime[0]).append("周周").append(expectedPaymentTime[1]).append("\n\n");
                }
            } else if (addAdvancesApprovalReqVo.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())) {
                content.append("回款时间：").append(AdvancesReturnTimeTypeEnum.MONTH.getValue()).append(" ").append(returnTime[0]).append("号").append(returnTime[1]).append("\n\n");
                //判断回款统计
                if(addAdvancesApprovalReqVo.getExpectedPaymentType() == 2){
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.SPECIFIED.getValue()).append("\n\n");
                } else {
                    String[] expectedPaymentTime = addAdvancesApprovalReqVo.getExpectedPaymentTime().split("_");
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.DEFAULT.getValue()).append(expectedPaymentTime[0]).append("月").append(expectedPaymentTime[1]).append("号").append("\n\n");
                }
            } else if (addAdvancesApprovalReqVo.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                content.append("回款时间：").append("每").append(returnTime[0]).append("天的").append(returnTime[1]).append("\n\n");
                //判断回款统计
                if(addAdvancesApprovalReqVo.getExpectedPaymentType() == 2){
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.SPECIFIED.getValue()).append("\n\n");
                } else {
                    content.append("回款统计：").append(AdvancesCollectionTypeEnum.DEFAULT.getValue()).append(addAdvancesApprovalReqVo.getExpectedPaymentTime()).append("日").append("\n\n");
                }
            }
        } else if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            content.append("回款时间：").append(addAdvancesApprovalReqVo.getReturnTime()).append("\n\n");
        }else if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())) {
            content.append("回款时间：").append("-").append("\n\n");
        }
        if (addAdvancesApprovalReqVo.getNoAdvanceTime() !=  null && addAdvancesApprovalReqVo.getNoAdvanceType() != null){
            String[] noAdvanceTime = addAdvancesApprovalReqVo.getNoAdvanceTime().split("_");
            if (addAdvancesApprovalReqVo.getNoAdvanceType() == 1){
                //按月
                content.append("非垫款时间：").append("每月").append(String.join("号，", noAdvanceTime)).append("号").append("\n\n");
            } else if(addAdvancesApprovalReqVo.getNoAdvanceType()==2){
                // 按周
                content.append("非垫款时间：").append("每周").append(String.join(", ", noAdvanceTime)).append("\n\n");
            }
        }
        if (!StringUtils.isEmpty(addAdvancesApprovalReqVo.getCompanyName())){
            content.append("主体名称：").append(addAdvancesApprovalReqVo.getCompanyName()).append("\n\n");
        }
        content.append("联系人：").append(addAdvancesApprovalReqVo.getCustLiaison()).append("\n\n");
        content.append("联系方式：").append(addAdvancesApprovalReqVo.getPhoneNumber()).append("\n\n");
        content.append("备注：").append(addAdvancesApprovalReqVo.getRemark()).append("\n\n");
        // 拼接飞书垫款审批
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("垫款信息")) {
                param.put("value", content.toString());
            }  else if (itemJson.getString("name").equals("附件")) {
                if (addAdvancesApprovalReqVo.getFile() == null) {
                    param.put("value", new ArrayList<>());
                } else {
                    param.put("value", addAdvancesApprovalReqVo.getFile().getFileCodes());
                }
            }
            formDataList.add(param);
        });
        // 租户token
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }

        // 保存审批记录
        AdvancesApproval advancesApproval = new AdvancesApproval();
        advancesApproval.setApplicantId(createBy);
        advancesApproval.setCustId(addAdvancesApprovalReqVo.getCustId());
        advancesApproval.setReserveAcctId(addAdvancesApprovalReqVo.getReserveAcctId());
        advancesApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        advancesApproval.setAdvancesStatus(null);
        advancesApproval.setAdvancesType(addAdvancesApprovalReqVo.getAdvancesType());
        if ((addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) || addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode()))&& addAdvancesApprovalReqVo.getAmount() == null) {
            advancesApproval.setAmount(new BigDecimal(100000000));
        } else {
            advancesApproval.setAmount(addAdvancesApprovalReqVo.getAmount());
        }
        if (!addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())) {
            advancesApproval.setReturnTime(addAdvancesApprovalReqVo.getReturnTime());
            advancesApproval.setReturnTimeType(addAdvancesApprovalReqVo.getReturnTimeType());
        }
        if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())){
            if (addAdvancesApprovalReqVo.getExpectedPaymentType() == 1){
                addAdvancesApprovalReqVo.setCollectionType(AdvancesCollectionTypeEnum.DEFAULT.getCode());
            } else {
                addAdvancesApprovalReqVo.setCollectionType(AdvancesCollectionTypeEnum.SPECIFIED.getCode());
            }
        }else if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())){
            addAdvancesApprovalReqVo.setCollectionType(AdvancesCollectionTypeEnum.SPECIFIED.getCode());
        } else if (addAdvancesApprovalReqVo.getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode())) {
            addAdvancesApprovalReqVo.setCollectionType(null);
        }
        advancesApproval.setCollectionType(addAdvancesApprovalReqVo.getCollectionType());
        advancesApproval.setCompanyName(addAdvancesApprovalReqVo.getCompanyName());
        advancesApproval.setFiles(String.join(",", addAdvancesApprovalReqVo.getFile().getFileUrls()));
        advancesApproval.setCustLiaison(addAdvancesApprovalReqVo.getCustLiaison());
        advancesApproval.setPhoneNumber(addAdvancesApprovalReqVo.getPhoneNumber());
        advancesApproval.setExpectedPaymentTime(addAdvancesApprovalReqVo.getExpectedPaymentTime());
        if (addAdvancesApprovalReqVo.getNoAdvanceType() != null){
            advancesApproval.setNoAdvanceTime(addAdvancesApprovalReqVo.getNoAdvanceTime());
            advancesApproval.setNoAdvanceType(addAdvancesApprovalReqVo.getNoAdvanceType());
        }
        advancesApproval.setEffectiveType(addAdvancesApprovalReqVo.getEffectiveType());
        if (advancesApproval.getEffectiveType() == 2){
            advancesApproval.setEffectiveTime(addAdvancesApprovalReqVo.getEffectiveTime());
        }
        advancesApproval.setRemark(addAdvancesApprovalReqVo.getRemark());
        advancesApproval.setCreateBy(createBy);
        advancesApproval.setUpdateBy(createBy);

        this.save(advancesApproval);

        // 提交飞书审批
        CreateApprovalInstancesReqVo createApprovalInstancesReqVo = new CreateApprovalInstancesReqVo();
        createApprovalInstancesReqVo.setTenantAccessToken(tenantAccessToken);
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplate.getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(formDataList.toString());
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},param={}", tenantAccessToken, approvalTemplate.getTemplateCode(), sysUser.getOpenUserId(), approvalInstances);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }else{
            AdvancesApproval updatesApproval = new AdvancesApproval();
            updatesApproval.setId(advancesApproval.getId());
            updatesApproval.setApprovalCode(approvalInstances.getData());
            return this.updateById(updatesApproval);
        }
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 获取垫款审批
        LambdaQueryWrapper<AdvancesApproval> approvalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        approvalLambdaQueryWrapper.eq(AdvancesApproval::getApprovalCode, approvalCode);
        AdvancesApproval advancesApproval = this.getOne(approvalLambdaQueryWrapper);
        if (advancesApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        advancesApproval.setUpdateTime(null);
        advancesApproval.setApprovalStatusCode(approvalStatus);
        // 判断垫款审批状态
        if (ApprovalStatusEnum.REJECTED_APPROVAL.getCode().equals(approvalStatus)
                || ApprovalStatusEnum.CANCELED_APPROVAL.getCode().equals(approvalStatus)
                || ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(approvalStatus)) {
            advancesApproval.setApprovalStatusCode(approvalStatus);
            this.updateById(advancesApproval);
            return true;
        }
        // 按金额垫款,更新生效状态为生效中,审批状态为已通过
        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.IN_EFFECT.getCode());
        advancesApproval.setStartTime(new Date());
        if(advancesApproval.getEffectiveType() == 2 ){
            LocalDateTime now = LocalDateTime.now().minusMinutes(5);
            if(DateUtils.dateToLocalDateTime(advancesApproval.getEffectiveTime()).isAfter(now)){
                advancesApproval.setAdvancesStatus(AdvancesStatusEnum.PENDING.getCode());
                advancesApproval.setStartTime(null);
            }
        }
        //判断审批生效方式
        if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) || advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode()) && DateUtils.strToDateTime(advancesApproval.getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS).before(DateUtils.localDateTimeToDate(LocalDateTime.now().minusSeconds(20)))) {
                // 垫款临时垫款类型时,判断时间是否已过当前时间, 过了即完成
                advancesApproval.setAdvancesStatus(AdvancesStatusEnum.INVAILID.getCode());
            } else {
                // 按时间垫款, 根据时间类型添加定时检查任务
                if (advancesApproval.getAdvancesStatus().equals(AdvancesStatusEnum.IN_EFFECT.getCode())){
                    advancesApproval.setNextTaskTime(this.addTaskJob(advancesApproval));
                }
                if (advancesApproval.getAdvancesStatus().equals(AdvancesStatusEnum.PENDING.getCode())){
                    AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                    addSysJobReqVo.setJobId(advancesApproval.getId().toString());
                    addSysJobReqVo.setJobName("advancesUpdateInEffective");
                    addSysJobReqVo.setJobGroup("base");
                    addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.AdvancesUpdateEffectiveStatus");
                    addSysJobReqVo.setStartTime(advancesApproval.getEffectiveTime());
                    addSysJobReqVo.setIsImmediate(1);
                    addSysJobReqVo.setStatus(1);
                    jobFeignService.insertJob(addSysJobReqVo);
                }
            }
        }
        return this.updateById(advancesApproval);
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        AdvancesApproval advancesApproval = this.getById(id);
        if (advancesApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        advancesApproval.setUpdateTime(new Date());
        advancesApproval.setStartTime(new Date());
        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.IN_EFFECT.getCode());
        advancesApproval.setNextTaskTime(this.addTaskJob(advancesApproval));
        this.updateById(advancesApproval);
        return true;
    }

    @Override
    public Boolean ScheduledTaskCheck(Long id) {
        // 获取垫款审批记录
        LambdaQueryWrapper<AdvancesApproval> approvalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        approvalLambdaQueryWrapper.eq(AdvancesApproval::getId, id).eq(AdvancesApproval::getDeleted, 1);
        AdvancesApproval advancesApproval = this.getOne(approvalLambdaQueryWrapper);
        if (advancesApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "垫款审批不存在");
        }
        // 判断审批状态
        if (!ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(advancesApproval.getApprovalStatusCode())) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "垫款审批未通过");
        }
        // 判断生效状态,只有生效中的垫款才执行定时任务
        if (!AdvancesStatusEnum.IN_EFFECT.getCode().equals(advancesApproval.getAdvancesStatus())) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "垫款审批不在生效中状态");
        }
        // 只有按时间类型垫款才执行定时任务
        if (!advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && !advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "垫款审批不是按时间类型");
        }
        // 获取客户信息
        LambdaQueryWrapper<CustomerInfo> customerInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        customerInfoLambdaQueryWrapper.eq(CustomerInfo::getId, advancesApproval.getCustId()).eq(CustomerInfo::getDeleted, 1);
        CustomerInfo customerInfo = customerInfoMapper.selectOne(customerInfoLambdaQueryWrapper);
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "客户信息不存在");
        }
        // 获取客户负责人信息
        LambdaQueryWrapper<SysUser> userLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userLambdaQueryWrapper.eq(SysUser::getId, customerInfo.getResponsId()).eq(SysUser::getDeleted, 1);
        SysUser sysUser = sysUserMapper.selectOne(userLambdaQueryWrapper);
        if (sysUser == null) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "客户负责人不存在");
        }
//        // 获取客户代理商信息
//        LambdaQueryWrapper<AgentInfo> agentLambdaQueryWrapper = new LambdaQueryWrapper<>();
//        agentLambdaQueryWrapper.eq(AgentInfo::getId, customerInfo.getAgentId()).eq(AgentInfo::getDeleted, 1);
//        AgentInfo agentInfo = agentInfoMapper.selectOne(agentLambdaQueryWrapper);
//        if (agentInfo == null) {
//            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_TASK_ERROR.getCode(), "客户代理商不存在");
//        }
        // 判断是否时是临时垫款
        if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            Boolean success = redisUtils.lock("advances_temporary_" + advancesApproval.getCustId(), "1", 20);
            if (!success) {
                return true;
            }
        }
        // 检查垫款是否逾期
        return this.checkAdvancesIsOverdue(advancesApproval, customerInfo, sysUser);
    }

    @Override
    public Boolean updateAdvancesStatusInvalid(UpdateAdvancesStatusReqVo updateAdvancesStatusReqVo, String updateBy) {
        // 获取垫款申请记录
        LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getId, updateAdvancesStatusReqVo.getId()).eq(AdvancesApproval::getDeleted, 1).orderByDesc(AdvancesApproval::getCreateTime).last("limit 1");
        AdvancesApproval advancesApproval = this.getOne(advancesApprovalLambdaQueryWrapper);
        if (advancesApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "垫款申请不存在");
        }
        if (!advancesApproval.getAdvancesStatus().equals(AdvancesStatusEnum.IN_EFFECT.getCode())) {
            throw new BaseServiceException(ExceptionEnum.ADVANCES_APPROVAL_STATUS_ERROR.getCode(), "垫款不在生效中状态,修改失败");
        }
        // 获取备款账户
        LambdaQueryWrapper<CustomerReserveAcct> customerReserveAcctLambdaQueryWrapper = new LambdaQueryWrapper<>();
        customerReserveAcctLambdaQueryWrapper.eq(CustomerReserveAcct::getId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcct::getDeleted, 1);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(customerReserveAcctLambdaQueryWrapper);
        // 修改关联的延期垫款失效
        LambdaUpdateWrapper<AdvancesDelayApproval> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AdvancesDelayApproval::getAdvancesId, advancesApproval.getId()).eq(AdvancesDelayApproval::getStatus, 1).set(AdvancesDelayApproval::getStatus, 2).set(AdvancesDelayApproval::getUpdateTime, new Date()).set(AdvancesDelayApproval::getUpdateBy, updateBy);
        advancesDelayApprovalMapper.update(null, updateWrapper);
        // 新增垫款状态变更记录
        AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
        advancesStatusRecord.setAdvancesId(advancesApproval.getId());
        advancesStatusRecord.setHistoryAdvancesStatus(advancesApproval.getAdvancesStatus());
        advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.INVAILID.getCode());
        advancesStatusRecord.setUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
        advancesStatusRecord.setOperationBecause("手动将垫款规则从“生效中”改为“已失效”");
        advancesStatusRecord.setRemark(updateAdvancesStatusReqVo.getRemark());
        advancesStatusRecord.setCreateBy(updateBy);
        advancesStatusRecord.setUpdateBy(updateBy);
        advancesStatusRecordMapper.insert(advancesStatusRecord);
        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.INVAILID.getCode());
        advancesApproval.setEndTime(new Date());
        advancesApproval.setUpdateBy(updateBy);
        advancesApproval.setUpdateTime(new Date());
        return this.updateById(advancesApproval);
    }

    @Override
    public QueryAdvancesApprovalRespVo getAdvancesApprovalByCustId(String custId) {
        QueryAdvancesApprovalRespVo approvalMapperByCustId = baseMapper.findByCustId(custId);
        if (approvalMapperByCustId == null) {
            return approvalMapperByCustId;
        }
        //  获取资金账户已垫金额
        LambdaQueryWrapper<CustomerReserveAcct> customerReserveAcctLambdaQueryWrapper = new LambdaQueryWrapper<>();
        customerReserveAcctLambdaQueryWrapper.eq(CustomerReserveAcct::getId, approvalMapperByCustId.getReserveAcctId()).eq(CustomerReserveAcct::getDeleted, 1);
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(customerReserveAcctLambdaQueryWrapper);
        if (customerReserveAcct != null){
            approvalMapperByCustId.setUsedAmount(customerReserveAcct.getUsedAdvancesAmount());
        }
        int hour = 0;
        int minute = 0;
        if (approvalMapperByCustId.getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())) {
            // 当垫款为逾期时
            LambdaQueryWrapper<AdvancesStatusRecord> advancesStatusRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
            advancesStatusRecordLambdaQueryWrapper.eq(AdvancesStatusRecord::getAdvancesId, approvalMapperByCustId.getId()).eq(AdvancesStatusRecord::getDeleted, 1).orderByDesc(AdvancesStatusRecord::getCreateTime).last("limit 1");
            AdvancesStatusRecord advancesStatusRecord = advancesStatusRecordMapper.selectOne(advancesStatusRecordLambdaQueryWrapper);
            if (approvalMapperByCustId.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
                if (approvalMapperByCustId.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())) {
                    hour = Integer.parseInt(approvalMapperByCustId.getReturnTime().split(":")[0]);
                    minute = Integer.parseInt(approvalMapperByCustId.getReturnTime().split(":")[1]);
                    LocalDateTime returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                    returnTime.withHour(hour).withMinute(minute);
                    approvalMapperByCustId.setDueReturnTime(DateUtils.localDateTimeToDate(returnTime));
                } else if (approvalMapperByCustId.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                    int day = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[0]);
                    hour = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[0]);
                    minute = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[1]);
                    LocalDateTime returnTime = null;
                    // 获取上一次任务执行的时间
                    if (advancesStatusRecord == null) {
                        returnTime = DateUtils.dateToLocalDateTime(approvalMapperByCustId.getStartTime());
                    } else {
                        returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                    }
                    returnTime = returnTime.withHour(hour).withMinute(minute).withSecond(0);
                    approvalMapperByCustId.setDueReturnTime(DateUtils.localDateTimeToDate(returnTime));
                } else {
                    hour = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[0]);
                    minute = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[1]);
                    LocalDateTime returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                    returnTime.withHour(hour).withMinute(minute);
                    approvalMapperByCustId.setDueReturnTime(DateUtils.localDateTimeToDate(returnTime));
                }
            } else if (approvalMapperByCustId.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
                approvalMapperByCustId.setDueReturnTime(DateUtils.strToDateTime(approvalMapperByCustId.getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS));
            } else {
                approvalMapperByCustId.setDueReturnTime(advancesStatusRecord.getCreateTime());
            }
        } else {
            // 未逾期时,获取下一次的回款时间
            if (approvalMapperByCustId.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
                if (approvalMapperByCustId.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())) {
                    hour = Integer.parseInt(approvalMapperByCustId.getReturnTime().split(":")[0]);
                    minute = Integer.parseInt(approvalMapperByCustId.getReturnTime().split(":")[1]);
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime returnTime = now.withHour(hour).withMinute(minute);
                    returnTime = returnTime.plusDays(1);
                    approvalMapperByCustId.setDueReturnTime(DateUtils.localDateTimeToDate(returnTime));
                } else if (approvalMapperByCustId.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())) {
                    hour = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[0]);
                    minute = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[1]);
                    DayOfWeek week = this.getDayOfWeekCalendar(approvalMapperByCustId.getReturnTime().split("_")[0]);
                    LocalDate today = LocalDate.now();
                    // 获取本周一开始时间
                    LocalDateTime oneWeek = today.minusDays(today.getDayOfWeek().getValue() - 1).atStartOfDay();
                    // 获取本周任务开始执行时间
                    LocalDateTime returnTime = oneWeek.plusDays(week.getValue() - today.getDayOfWeek().getValue()).withHour(hour).withMinute(minute).withSecond(0);
                    returnTime = returnTime.plusWeeks(1);
                    approvalMapperByCustId.setDueReturnTime(DateUtils.localDateTimeToDate(returnTime));
                } else if (approvalMapperByCustId.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())) {
                    int day = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[0]);
                    hour = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[0]);
                    minute = Integer.parseInt(approvalMapperByCustId.getReturnTime().split("_")[1].split(":")[1]);
                    LocalDate today = LocalDate.now();
                    // 获取当前月份
                    YearMonth currentYearMonth = YearMonth.from(today);
                    LocalDateTime returnTime = currentYearMonth.atDay(day).atTime(hour, minute, 0);
                    returnTime = returnTime.plusMonths(1);
                    approvalMapperByCustId.setDueReturnTime(DateUtils.localDateTimeToDate(returnTime));
                } else if (approvalMapperByCustId.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                    CustomReturnTime customReturnTime = this.parseCustomReturnTime(approvalMapperByCustId.getReturnTime());
                    LocalDateTime returnTime = null;
                    // 以最近一次状态变更时间作为周期基准，没有状态记录时使用垫款开始时间。
                    LambdaQueryWrapper<AdvancesStatusRecord> advancesStatusRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    advancesStatusRecordLambdaQueryWrapper.eq(AdvancesStatusRecord::getAdvancesId, approvalMapperByCustId.getId()).eq(AdvancesStatusRecord::getDeleted, 1).orderByDesc(AdvancesStatusRecord::getCreateTime).last("limit 1");
                    AdvancesStatusRecord advancesStatusRecord = advancesStatusRecordMapper.selectOne(advancesStatusRecordLambdaQueryWrapper);
                    if (advancesStatusRecord == null) {
                        returnTime = DateUtils.dateToLocalDateTime(approvalMapperByCustId.getStartTime());
                    } else {
                        returnTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                    }
                    // 指定天数按小时周期推进，并把用户填写的时分作为回款边界。
                    returnTime = this.getCustomNextTaskTime(returnTime, customReturnTime);
                    approvalMapperByCustId.setDueReturnTime(DateUtils.localDateTimeToDate(returnTime));
                }
            } else if (approvalMapperByCustId.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())){
                approvalMapperByCustId.setDueReturnTime(DateUtils.strToDateTime(approvalMapperByCustId.getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS));
            }
        }
        return approvalMapperByCustId;
    }


    @Override
    public Page<QueryAdvancesApprovalRespVo> queryAdvancesApprovalPage(Long corporateId, String advanceCustId, String approvalStatusCode, Integer pageIndex, Integer pageSize) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<AdvancesApproval> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", corporateId).orderByDesc("t.create_time");
        if (StringUtils.hasLength(approvalStatusCode)) {
            queryWrapper.eq("t.approval_status_code", approvalStatusCode);
        }
        if (StringUtils.hasLength(advanceCustId)) {
            queryWrapper.eq("t.cust_id", advanceCustId);
        }

        return (Page<QueryAdvancesApprovalRespVo>) baseMapper.findAdvancesApprovalPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    @Override
    public Page<QueryAdvancesInfoRespVo> queryAdvancesInfoPage(QueryAdvancesInfoPageReqVo param) {
        QueryWrapper<AdvancesApproval> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", param.getCorporateId()).orderByDesc("t.create_time");
        if (param.getAdvancesStatus() != null && param.getAdvancesStatus() > 0) {
            queryWrapper.eq("t.advances_status", param.getAdvancesStatus());
        } else {
            queryWrapper.isNotNull("t.advances_status");
        }
        if (!StringUtils.isEmpty(param.getCustId())) {
            queryWrapper.eq("t.cust_id", param.getCustId());
        }
        if (param.getCustTag() != null && param.getCustTag() > 0) {
            queryWrapper.apply("JSON_CONTAINS(cust.tags, CONCAT('\"',{0},'\"'))", param.getCustTag());
        }
        Page<QueryAdvancesInfoRespVo> advancesInfoPage = baseMapper.findAdvancesInfoPage(new Page<>(param.getPageIndex(), param.getPageSize()), queryWrapper);
        if (!CollectionUtils.isEmpty(advancesInfoPage.getRecords())){
            advancesInfoPage.getRecords().forEach(queryAdvancesInfoRespVo -> {
                // 当为已逾期时计算逾期时间
                if (queryAdvancesInfoRespVo.getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())) {
                    LambdaQueryWrapper<AdvancesStatusRecord> advancesStatusRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    advancesStatusRecordLambdaQueryWrapper.eq(AdvancesStatusRecord::getAdvancesId, queryAdvancesInfoRespVo.getId()).eq(AdvancesStatusRecord::getDeleted, 1).orderByDesc(AdvancesStatusRecord::getCreateTime).last("limit 1");
                    AdvancesStatusRecord advancesStatusRecord = advancesStatusRecordMapper.selectOne(advancesStatusRecordLambdaQueryWrapper);
                    if (advancesStatusRecord != null) {
                        // 计算逾期时间
                        LocalDateTime now = LocalDateTime.now();
                        LocalDateTime overdueTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                        Duration duration = Duration.between(now, overdueTime);
                        queryAdvancesInfoRespVo.setOverdueHours(duration.toHours());
                    }
                }
                // 当客户标签不为空时,转换客户标签
                if(StringUtils.hasLength(queryAdvancesInfoRespVo.getTagStr())){
                    queryAdvancesInfoRespVo.setTagStr(new JSONArray(queryAdvancesInfoRespVo.getTagStr()).toList().stream().map(x->CustomerTagEnum.getByCode(Integer.parseInt(x.toString())).getValue()).collect(Collectors.joining(",")));
                }
            });
        }
        return advancesInfoPage;
    }

    @Override
    public QueryAdvancesInfoTitleSumRespVo queryAdvancesInfoTitle(QueryAdvancesInfoPageReqVo param) {
        QueryAdvancesInfoTitleSumRespVo queryAdvancesInfoTitleSumRespVo = new QueryAdvancesInfoTitleSumRespVo();
        queryAdvancesInfoTitleSumRespVo.setTotalAdvancesAmount(baseMapper.queryAdvancesAmount(param));
        queryAdvancesInfoTitleSumRespVo.setUsedAmount(baseMapper.queryAdvancesUsedAmount(param, true));
        queryAdvancesInfoTitleSumRespVo.setUnUsedAmount(queryAdvancesInfoTitleSumRespVo.getTotalAdvancesAmount().subtract(baseMapper.queryAdvancesUsedAmount(param, false)));
        return queryAdvancesInfoTitleSumRespVo;
    }

    @Override
    public Page<QueryAdvancesInfoDataDetailRespVo> queryAdvancesInfoDataDetailPage(QueryAdvancesInfoPageReqVo param) {
        log.info("数据详情参数{},{},{}",  param, param.getPageIndex(), param.getPageSize());
        Page<QueryAdvancesInfoDataDetailRespVo> queryAdvancesInfoDataDetailRespVoPage = baseMapper.queryAdvancesInfoDataDetailPage(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (!CollectionUtils.isEmpty(queryAdvancesInfoDataDetailRespVoPage.getRecords())){
            // 获取负责人和商务
            List<String> sysUserIds = queryAdvancesInfoDataDetailRespVoPage.getRecords().stream()
                    .flatMap(x->{
                        List<String> ids = new ArrayList<>();
                        if (StringUtils.hasLength(x.getResponsId())){
                            ids.add(x.getResponsId());
                        }
                        if (StringUtils.hasLength(x.getBusinessId())){
                            ids.add(x.getBusinessId());
                        }
                        return ids.stream();
                    }).distinct().collect(Collectors.toList());
            Map<String, String> userMap = sysUserMapper.selectBatchIds(sysUserIds).stream().collect(
                    Collectors.toMap(SysUser::getId, SysUser::getUserName,(v1,v2) ->v1, HashMap::new)
            );
            // 获取垫款记录id,统计垫款逾期次数
            List<Long> advancesIds = queryAdvancesInfoDataDetailRespVoPage.getRecords().stream().map(QueryAdvancesInfoDataDetailRespVo::getId).distinct().collect(Collectors.toList());
            List<QueryAdvancesStatusCount> queryAdvancesStatusCounts = advancesStatusRecordMapper.countNewAdvanceStatusByAdvancesIds(advancesIds, AdvancesStatusEnum.OVERDUE.getCode());
            Map<Long, Integer> queryAdvancesStatusCountMap;
            if (!CollectionUtils.isEmpty(queryAdvancesStatusCounts)){
                queryAdvancesStatusCountMap = queryAdvancesStatusCounts.stream().collect(
                        Collectors.toMap(QueryAdvancesStatusCount::getAdvancesId, QueryAdvancesStatusCount::getAdvancesStatusCount)
                );
            } else {
                queryAdvancesStatusCountMap = new HashMap<>();
            }

            List<String> custIds = queryAdvancesInfoDataDetailRespVoPage.getRecords().stream().map(QueryAdvancesInfoDataDetailRespVo::getCustId).distinct().collect(Collectors.toList());
            // 获取每个客户已使用的垫款信息
            // 1.获取客户备款账户,统计每个客户已使用垫款金额
            List<QueryCustReserveAcctAmountRespVo> queryCustReserveAcctAmountRespVos = customerReserveAcctMapper.queryUsedAdvancesAmountByCustIds(custIds);
            Map<String, BigDecimal> usedAdvancesAmountMap = queryCustReserveAcctAmountRespVos.stream().collect(
                    Collectors.toMap(QueryCustReserveAcctAmountRespVo::getCustId, QueryCustReserveAcctAmountRespVo::getAmount)
            );
            // 便利设置信息
            queryAdvancesInfoDataDetailRespVoPage.getRecords().forEach(queryAdvancesInfoDataDetailRespVo -> {
                queryAdvancesInfoDataDetailRespVo.setResponsName(userMap.get(queryAdvancesInfoDataDetailRespVo.getResponsId()));
                if (queryAdvancesInfoDataDetailRespVo.getBusinessId()!= null){
                    queryAdvancesInfoDataDetailRespVo.setBusinessName(userMap.get(queryAdvancesInfoDataDetailRespVo.getBusinessId()));
                }
                // 当客户标签不为空时,转换客户标签
                if(StringUtils.hasLength(queryAdvancesInfoDataDetailRespVo.getTagStr())){
                    queryAdvancesInfoDataDetailRespVo.setTagStr(new JSONArray(queryAdvancesInfoDataDetailRespVo.getTagStr()).toList().stream().map(x->CustomerTagEnum.getByCode(Integer.parseInt(x.toString())).getValue()).collect(Collectors.joining(",")));
                }
                // 设置垫款已使用金额和可使用金额
                queryAdvancesInfoDataDetailRespVo.setUsedAdvancesAmount(usedAdvancesAmountMap.getOrDefault(queryAdvancesInfoDataDetailRespVo.getCustId(), BigDecimal.ZERO));
                queryAdvancesInfoDataDetailRespVo.setUnUsedAdvancesAmount(queryAdvancesInfoDataDetailRespVo.getAmount());
                if (queryAdvancesInfoDataDetailRespVo.getAmount().compareTo(new BigDecimal(100000000)) < 0){
                    queryAdvancesInfoDataDetailRespVo.setUnUsedAdvancesAmount(queryAdvancesInfoDataDetailRespVo.getAmount().subtract(queryAdvancesInfoDataDetailRespVo.getUsedAdvancesAmount()));
                }
                queryAdvancesInfoDataDetailRespVo.setOverdueNum(queryAdvancesStatusCountMap.getOrDefault(queryAdvancesInfoDataDetailRespVo.getId(), 0));
                // 当为已逾期时计算逾期时间
                if (queryAdvancesInfoDataDetailRespVo.getAdvancesStatus() == AdvancesStatusEnum.OVERDUE.getCode()){
                    LambdaQueryWrapper<AdvancesStatusRecord> advancesStatusRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    advancesStatusRecordLambdaQueryWrapper.eq(AdvancesStatusRecord::getAdvancesId, queryAdvancesInfoDataDetailRespVo.getId()).eq(AdvancesStatusRecord::getDeleted, 1).orderByDesc(AdvancesStatusRecord::getCreateTime).last("limit 1");
                    AdvancesStatusRecord advancesStatusRecord = advancesStatusRecordMapper.selectOne(advancesStatusRecordLambdaQueryWrapper);
                    if (advancesStatusRecord != null) {
                        // 计算逾期时间
                        LocalDateTime now = LocalDateTime.now();
                        LocalDateTime overdueTime = DateUtils.dateToLocalDateTime(advancesStatusRecord.getCreateTime());
                        Duration duration = Duration.between(now, overdueTime);
                        queryAdvancesInfoDataDetailRespVo.setOverdueHours(duration.toHours());
                    }
                }
            });
        }
        return queryAdvancesInfoDataDetailRespVoPage;
    }

//    @Override
//    public boolean updateAdvancesUsedAmount(String reserveAcctId, BigDecimal amount, String updateBy) {
//        log.info("更新垫款金额,reserveAcctId={}, amount={}", reserveAcctId, amount);
//        LambdaQueryWrapper<AdvancesApproval> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(AdvancesApproval::getReserveAcctId, reserveAcctId).eq(AdvancesApproval::getDeleted, 1).in(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode(), AdvancesStatusEnum.OVERDUE.getCode()).orderByDesc(AdvancesApproval::getCreateTime).last("limit 1");
//        AdvancesApproval advancesApproval = advancesApprovalMapper.selectOne(queryWrapper);
//        if (advancesApproval == null) {
//            log.error("更新垫款已用金额失败，该垫款不存在, id={}", reserveAcctId);
//            return false;
//        }
//        // 获取备款账户
//        LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
//        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, reserveAcctId).eq(CustomerReserveAcctTranDetail::getDeleted, 1).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
//        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
//        if (amount.compareTo(BigDecimal.ZERO) >= 0) {
//            // 回款
//            if ((customerReserveAcctTranDetail != null && customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(amount) <= 0) || (customerReserveAcctTranDetail == null && advancesApproval.getUsedAmount().compareTo(amount) <= 0)) {
//                if (advancesApproval.getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())) {
//                    // 如果垫款是逾期状态时,修改垫款为生效状态
//                    AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
//                    advancesStatusRecord.setAdvancesId(advancesApproval.getId());
//                    if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
//                        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
//                        advancesStatusRecord.setHistoryAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
//                        advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
//                        advancesStatusRecord.setOperationBecause("客户打款,补齐垫款,该规则结束");
//                        advancesStatusRecord.setReturnTime(advancesApproval.getReturnTime());
//                    } else {
//                        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.IN_EFFECT.getCode());
//                        advancesStatusRecord.setOperationBecause("客户打款补齐垫款金额");
//                        advancesStatusRecord.setHistoryAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
//                        advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.IN_EFFECT.getCode());
//                        advancesStatusRecord.setUsedAmount(advancesApproval.getUsedAmount());
//                        advancesStatusRecord.setReturnAmount(advancesApproval.getUsedAmount());
//                        advancesStatusRecord.setNotReturnAmount(BigDecimal.ZERO);
//                    }
//                    advancesStatusRecordMapper.insert(advancesStatusRecord);
//                }
//                advancesApproval.setUsedAmount(BigDecimal.ZERO);
//            } else {
//                advancesApproval.setUsedAmount(advancesApproval.getUsedAmount().subtract(amount));
//            }
//        } else {
//            // 扣垫款
//            if (!advancesApproval.getAdvancesStatus().equals(AdvancesStatusEnum.IN_EFFECT.getCode())) {
//                return false;
//            }
//            if (advancesApproval.getAmount().subtract(advancesApproval.getUsedAmount()).compareTo(amount.abs()) < 0) {
//                // 垫款金额不够, 获取延期垫款金额
//                LambdaQueryWrapper<AdvancesDelayApproval> advancesDelayApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
//                advancesDelayApprovalLambdaQueryWrapper.eq(AdvancesDelayApproval::getAdvancesId, advancesApproval.getId()).eq(AdvancesDelayApproval::getDeleted, 1).gt(AdvancesDelayApproval::getDelayReturnTime, new Date()).orderByDesc(AdvancesDelayApproval::getCreateTime).last("limit 1");
//                AdvancesDelayApproval advancesDelayApproval = advancesDelayApprovalMapper.selectOne(advancesDelayApprovalLambdaQueryWrapper);
//                if (advancesDelayApproval == null) {
//                    return false;
//                }
//                if (advancesDelayApproval.getAddAmount() == null) {
//                    if (advancesApproval.getAmount().subtract(advancesApproval.getUsedAmount()).subtract(amount.abs()).compareTo(BigDecimal.ZERO) < 0) {
//                        log.error("更新垫款已用金额失败，该垫款剩余金额不足, id={}", reserveAcctId);
//                        return false;
//                    }
//                    advancesApproval.setUsedAmount(advancesApproval.getUsedAmount().add(amount.abs()));
//                    log.info("扣垫款1,reserveAcctId={}, amount={}, UsedAmoun={}", reserveAcctId, amount, advancesApproval.getUsedAmount());
//                } else {
//                    if (advancesApproval.getAmount().add(advancesDelayApproval.getAddAmount()).subtract(advancesApproval.getUsedAmount()).subtract(amount.abs()).compareTo(BigDecimal.ZERO) < 0) {
//                        log.error("更新垫款已用金额失败，该垫款剩余金额不足, id={}", reserveAcctId);
//                        return false;
//                    }
//                    advancesApproval.setUsedAmount(advancesApproval.getUsedAmount().add(amount.abs()));
//                    log.info("扣垫款2,reserveAcctId={}, amount={}, UsedAmoun={}", reserveAcctId, amount, advancesApproval.getUsedAmount());
//
//                }
//            } else {
//                // 垫款金额够
//                advancesApproval.setUsedAmount(advancesApproval.getUsedAmount().add(amount.abs()));
//                log.info("扣垫款3,reserveAcctId={}, amount={}, UsedAmoun={}", reserveAcctId, amount, advancesApproval.getUsedAmount());
//
//            }
//        }
//        advancesApproval.setUpdateTime(new Date());
//        if (!StringUtils.isEmpty(updateBy)) {
//            advancesApproval.setUpdateBy(updateBy);
//        }
//        return advancesApprovalMapper.updateById(advancesApproval) == 1;
//    }

    public boolean updateAdvancesUsedAmount(String reserveAcctId, BigDecimal amount,BigDecimal tranAmount, String updateBy) {
        // 获取已逾期或生效中的垫款记录
        log.debug("更新垫款金额,reserveAcctId={}, amount={}", reserveAcctId, amount);
        LambdaQueryWrapper<AdvancesApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdvancesApproval::getReserveAcctId, reserveAcctId).eq(AdvancesApproval::getDeleted, 1).in(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode(), AdvancesStatusEnum.OVERDUE.getCode()).orderByDesc(AdvancesApproval::getCreateTime);
        List<AdvancesApproval> advancesApprovals = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(advancesApprovals)) {
            log.error("更新垫款已用金额失败，该垫款不存在, id={}", reserveAcctId);
            return false;
        }
        // 获取资金账户最后一笔交易记录
        LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, reserveAcctId).eq(CustomerReserveAcctTranDetail::getDeleted, 1).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
        // 判断交易是回款还是垫款
        if (amount.compareTo(BigDecimal.ZERO) >= 0) {
            // 1.回款,
            // 1.1 循环垫款,判断是否是逾期状态,如果是逾期状态,修改垫款为生效状态
            if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode()) && advancesApprovals.get(0).getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())) {
                // 获取最后一条垫款状态变更记录，获取最后一条变更记录创建时间到现在的交易总增加金额，如果大于已垫款金额，则修改该垫款为生效状态
                AdvancesStatusRecord advancesStatusRecord = advancesStatusRecordMapper.selectOne(new LambdaQueryWrapper<>(AdvancesStatusRecord.class).
                        eq(AdvancesStatusRecord::getAdvancesId, advancesApprovals.get(0).getId()).orderByDesc(AdvancesStatusRecord::getCreateTime).last("limit 1"));
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApprovals.get(0).getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).gt(CustomerReserveAcctTranDetail::getTranAmount,0).ge(CustomerReserveAcctTranDetail::getCreateTime, advancesStatusRecord.getCreateTime()).gt(CustomerReserveAcctTranDetail::getTranAmount, BigDecimal.ZERO);
                BigDecimal totalAmount = customerReserveAcctTranDetailMapper.queryListSum(customerReserveAcctTranDetailLambdaQueryWrapper1);
                totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
                // 判断还款金额是否够
                if (advancesStatusRecord.getNotReturnAmount().compareTo(totalAmount.add(tranAmount)) <= 0) {
                    AdvancesStatusRecord updateAdvancesStatusRecord = new AdvancesStatusRecord();
                    updateAdvancesStatusRecord.setAdvancesId(advancesApprovals.get(0).getId());
                    advancesApprovals.get(0).setAdvancesStatus(AdvancesStatusEnum.IN_EFFECT.getCode());
                    updateAdvancesStatusRecord.setOperationBecause("客户打款补齐垫款金额");
                    updateAdvancesStatusRecord.setHistoryAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                    updateAdvancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.IN_EFFECT.getCode());
                    updateAdvancesStatusRecord.setUsedAmount(customerReserveAcctTranDetail.getAdvancesUsedAmount());
                    updateAdvancesStatusRecord.setReturnAmount(customerReserveAcctTranDetail.getAdvancesUsedAmount());
                    updateAdvancesStatusRecord.setNotReturnAmount(BigDecimal.ZERO);
                    advancesStatusRecordMapper.insert(updateAdvancesStatusRecord);
                    // 回款完成,增加定时任务
                    advancesApprovals.get(0).setNextTaskTime(this.addTaskJob(advancesApprovals.get(0)));
                }
                advancesApprovals.get(0).setUpdateTime(new Date());
                if (!StringUtils.isEmpty(updateBy)) {
                    advancesApprovals.get(0).setUpdateBy(updateBy);
                }
                return this.updateById(advancesApprovals.get(0));
            }
            // 1.2 金额垫款,判断是否逾期,逾期判断是否还清,还清则变更为失效状态
            if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode()) && advancesApprovals.get(0).getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())) {
                if (customerReserveAcctTranDetail != null && customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(amount) <= 0) {
                    AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                    advancesStatusRecord.setAdvancesId(advancesApprovals.get(0).getId());
                    advancesApprovals.get(0).setAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                    advancesStatusRecord.setHistoryAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                    advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                    advancesStatusRecord.setOperationBecause("客户打款,补齐垫款,该规则结束");
                    advancesStatusRecord.setReturnTime(advancesApprovals.get(0).getReturnTime());
                    advancesStatusRecordMapper.insert(advancesStatusRecord);
                }
                advancesApprovals.get(0).setUpdateTime(new Date());
                if (!StringUtils.isEmpty(updateBy)) {
                    advancesApprovals.get(0).setUpdateBy(updateBy);
                }
                return this.updateById(advancesApprovals.get(0));
            }
            // 1.2 临时垫款,判断当前是否有逾期订单,存在优先换创建时间最早的逾期订单
            if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
                List<AdvancesApproval> overdueAdvancesApprovals = advancesApprovals.stream().filter(a -> a.getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(overdueAdvancesApprovals)) {
                    // 获取逾期的订单
                    LambdaQueryWrapper<AdvancesApproval> temOverAvancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    temOverAvancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getReserveAcctId, advancesApprovals.get(0).getReserveAcctId()).eq(AdvancesApproval::getAdvancesType, AdvancesTypeEnum.TEMPORARY.getCode()).eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.OVERDUE.getCode()).orderByAsc(AdvancesApproval::getReturnTime);
                    List<AdvancesApproval> temOverAdvancesApprovals = this.list(temOverAvancesApprovalLambdaQueryWrapper);
                    // 计算未还款金额
                    BigDecimal unpaidAmount = customerReserveAcctTranDetail.getAdvancesUsedAmount().subtract(amount);
                    BigDecimal advancesAmount = BigDecimal.ZERO;
                    for (int i = 0; i < temOverAdvancesApprovals.size(); i++) {
                        advancesAmount = advancesAmount.add(temOverAdvancesApprovals.get(i).getAmount());
                        if (advancesAmount.subtract(unpaidAmount).compareTo(temOverAdvancesApprovals.get(i).getAmount()) < 0) {
                            continue;
                        }
                        // 更新垫款状态,有未还款金额则更新,无则更新为已还款
                        AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                        advancesStatusRecord.setAdvancesId(temOverAdvancesApprovals.get(i).getId());
                        temOverAdvancesApprovals.get(i).setAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                        advancesStatusRecord.setHistoryAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                        advancesStatusRecord.setOperationBecause("客户打款,补齐垫款,该规则结束");
                        advancesStatusRecord.setReturnTime(temOverAdvancesApprovals.get(i).getReturnTime());
                        advancesStatusRecordMapper.insert(advancesStatusRecord);
                        temOverAdvancesApprovals.get(i).setUpdateTime(new Date());
                        if (!StringUtils.isEmpty(updateBy)) {
                            temOverAdvancesApprovals.get(i).setUpdateBy(updateBy);
                        }
                        this.updateById(temOverAdvancesApprovals.get(i));
                    }
                }
                return true;
            }
        } else {
            // 2.垫款
            // 2.1 循环垫款,金额垫款同逻辑
            if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.AMOUNT.getCode()) || advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
                if (!advancesApprovals.get(0).getAdvancesStatus().equals(AdvancesStatusEnum.IN_EFFECT.getCode())) {
                    return false;
                }
                if (advancesApprovals.get(0).getAmount().subtract(customerReserveAcctTranDetail.getAdvancesUsedAmount()).compareTo(amount.abs()) < 0) {
                    // 垫款金额不够, 获取延期垫款金额
                    LambdaQueryWrapper<AdvancesDelayApproval> advancesDelayApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    advancesDelayApprovalLambdaQueryWrapper.eq(AdvancesDelayApproval::getAdvancesId, advancesApprovals.get(0).getId()).eq(AdvancesDelayApproval::getDeleted, 1).gt(AdvancesDelayApproval::getDelayReturnTime, new Date()).orderByDesc(AdvancesDelayApproval::getCreateTime).last("limit 1");
                    AdvancesDelayApproval advancesDelayApproval = advancesDelayApprovalMapper.selectOne(advancesDelayApprovalLambdaQueryWrapper);
                    if (advancesDelayApproval == null) {
                        return false;
                    }
                    if (advancesDelayApproval.getAddAmount() == null) {
                        if (advancesApprovals.get(0).getAmount().subtract(customerReserveAcctTranDetail.getAdvancesUsedAmount()).subtract(amount.abs()).compareTo(BigDecimal.ZERO) < 0) {
                            log.error("更新垫款已用金额失败，该垫款剩余金额不足, id={}", reserveAcctId);
                            return false;
                        }
                        log.info("扣垫款1,reserveAcctId={}, amount={}, UsedAmoun={}", reserveAcctId, amount, customerReserveAcctTranDetail.getAdvancesUsedAmount());
                    } else {
                        if (advancesApprovals.get(0).getAmount().add(advancesDelayApproval.getAddAmount()).subtract(customerReserveAcctTranDetail.getAdvancesUsedAmount()).subtract(amount.abs()).compareTo(BigDecimal.ZERO) < 0) {
                            log.error("更新垫款已用金额失败，该垫款剩余金额不足, id={}", reserveAcctId);
                            return false;
                        }
                        log.info("扣垫款2,reserveAcctId={}, amount={}, UsedAmoun={}", reserveAcctId, amount, customerReserveAcctTranDetail.getAdvancesUsedAmount());

                    }
                }
                return true;
            } else if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
                // 2.2 临时垫款,需要先用完所有的零临时垫
                // 判断是否存在逾期的垫款,有逾期的垫款,则不能使用垫款额度
                List<AdvancesApproval> advancesApprovalList = advancesApprovals.stream().filter(advancesApproval -> advancesApproval.getAdvancesStatus().equals(AdvancesStatusEnum.OVERDUE.getCode())).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(advancesApprovalList)) {
                    return false;
                }
                // 没有逾期,计算垫款金额是否够
                BigDecimal usedAmount = customerReserveAcctTranDetail.getAdvancesUsedAmount().add(amount.abs());
                BigDecimal totalAmount = BigDecimal.ZERO;
                for (int i = 0; i < advancesApprovals.size(); i++) {
                    totalAmount = totalAmount.add(advancesApprovals.get(i).getAmount());
                }
                if (totalAmount.compareTo(usedAmount) < 0) {
                    return false;
                }
            }
        }
        return true;
    }
    @Override
    public BigDecimal getAdvancesUsedAmount() {
        BigDecimal advancesUsedAmount = baseMapper.findSumTotalUsedAmount();
        if (advancesUsedAmount == null) {
            advancesUsedAmount = BigDecimal.ZERO;
        }
        return advancesUsedAmount;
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

    private Boolean checkAdvancesIsOverdue(AdvancesApproval advancesApproval, CustomerInfo customerInfo, SysUser sysUser) {
        // 判断垫款方式
        if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
            if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())) {
                // 解析按天任务执行的事件
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split(":")[1]);
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime endTime = now.withHour(hour).withMinute(minute).withSecond(0);
                LocalDateTime startTime = now.with(LocalTime.MIN);
                // 判断垫款回款方式
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
                if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())) {
                    // 解析按天回款的事件，获取应回款时间范围内的最后一条交易记录
                    int expectedPaymentDay = Integer.parseInt(advancesApproval.getExpectedPaymentTime());
                    LocalDateTime previousStartOfDay = now.minusDays(expectedPaymentDay+expectedPaymentDay).plusDays(1).with(LocalTime.MIN);
                    LocalDateTime previousEndOfDay = now.minusDays(expectedPaymentDay).with(LocalTime.MAX);
                    startTime = previousEndOfDay;
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(previousStartOfDay),DateUtils.localDateTimeToDate(previousEndOfDay)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                } else {
                    // 截至应回款时间，获取最后一条资金变更明细
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).le(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(endTime)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                }
                CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
                if (customerReserveAcctTranDetail != null) {
                    BigDecimal totalAmount = BigDecimal.ZERO;
                    if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode()) && customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(BigDecimal.ZERO) > 0) {
                        LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).gt(CustomerReserveAcctTranDetail::getTranAmount,0).between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startTime), DateUtils.localDateTimeToDate(endTime)).gt(CustomerReserveAcctTranDetail::getTranAmount, BigDecimal.ZERO);
                        totalAmount = customerReserveAcctTranDetailMapper.queryListSum(customerReserveAcctTranDetailLambdaQueryWrapper1);
                        totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
                    }
                    if (customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(totalAmount) > 0) {
                        // 垫款未还清, 修改垫款状态为已逾期,并发送飞书消息
                        // 获取租户token
                        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, customerInfo.getCorporateId()));
                        if (!StringUtils.hasLength(tenantAccessToken)) {
                            log.error("获取租户token失败,corporateId={}", customerInfo.getCorporateId());
                            return false;
                        }
                        // 计算应回款时间
                        StringBuilder content = new StringBuilder();
                        content.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                        content.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                        content.append("应回款时间: ").append(DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS)).append("\n");
                        content.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                        //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");
                        if (corporateConfig != null) {
                            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", content.toString(), "延迟回款时间", corporateConfig.getConfig() + baseConfig.advancesDelayUrl + customerInfo.getId(), false);
                            log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                        }
                        this.saveAdvancesStatusRecord(advancesApproval, customerReserveAcctTranDetail, AdvancesStatusEnum.OVERDUE.getCode(), totalAmount, DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS), "达到应回款时间未回款");
                        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesApproval.setUpdateTime(new Date());
                        return this.updateById(advancesApproval);
                    }
                }
                advancesApproval.setNextTaskTime(this.addTaskJob(advancesApproval));
                this.updateById(advancesApproval);
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())) {
                // 按周垫款,获取上一周最后一条资金变更明细,统计本周指定时间回款金额
                LocalDate now = LocalDate.now();
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[1]);
                LocalDateTime endTime = now.atTime(hour,minute,0);
                LocalDateTime startTime = endTime;
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
                if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())) {
                    // 解析按周回款的事件，获取应回款时间范围内的最后一条交易记录
                    int expectedPaymentWeek = Integer.parseInt(advancesApproval.getExpectedPaymentTime().split("_")[0]);
                    // 获取周几
                    DayOfWeek dayOfWeek = this.getDayOfWeekCalendar(advancesApproval.getExpectedPaymentTime().split("_")[1]);
                    //获取上一轮的结束时间
                    LocalDateTime nextStartTime =now.minusWeeks(expectedPaymentWeek+expectedPaymentWeek).with(dayOfWeek).plusDays(1).atStartOfDay();
                    // 获取本轮的结束时间
                    LocalDateTime nextEndTime = now.minusWeeks(expectedPaymentWeek).with(dayOfWeek).atTime(LocalTime.MAX);
                    startTime = nextEndTime;
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(nextStartTime), DateUtils.localDateTimeToDate(nextEndTime)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                } else {
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).le(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(endTime)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                }
                CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
                if (customerReserveAcctTranDetail != null) {
                    BigDecimal totalAmount = BigDecimal.ZERO;
                    if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())&& customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(BigDecimal.ZERO) > 0) {
                        LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startTime), DateUtils.localDateTimeToDate(endTime)).gt(CustomerReserveAcctTranDetail::getTranAmount, BigDecimal.ZERO);
                        totalAmount = customerReserveAcctTranDetailMapper.queryListSum(customerReserveAcctTranDetailLambdaQueryWrapper1);
                        totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
                    }
                    if (customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(totalAmount) > 0) {
                        // 获取租户token
                        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, customerInfo.getCorporateId()));
                        if (!StringUtils.hasLength(tenantAccessToken)) {
                            log.error("获取租户token失败,corporateId={}", customerInfo.getCorporateId());
                            return false;
                        }
                        StringBuilder content = new StringBuilder();
                        content.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                        content.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                        content.append("应回款时间: ").append(DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS)).append("\n");
                        content.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                        //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");
                        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                        if (corporateConfig != null) {
                            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", content.toString(), "延迟回款时间", corporateConfig.getConfig() + baseConfig.advancesDelayUrl + customerInfo.getId(), false);
                            log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                        }
                        this.saveAdvancesStatusRecord(advancesApproval, customerReserveAcctTranDetail, AdvancesStatusEnum.OVERDUE.getCode(), totalAmount, DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS), "达到应回款时间未回款");
                        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesApproval.setUpdateTime(new Date());
                        return this.updateById(advancesApproval);
                    }
                }
                advancesApproval.setNextTaskTime(this.addTaskJob(advancesApproval));
                this.updateById(advancesApproval);
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())) {
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[1]);
                // 获取上月开始时间
                LocalDate now = LocalDate.now();
                // 任务执行时间
                LocalDateTime endTime = now.atTime(hour,minute,0);
                LocalDateTime startTime = endTime;
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
                if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())) {
                    // 解析按周回款的事件，获取应回款时间范围内的最后一条交易记录
                    int mount = Integer.parseInt(advancesApproval.getExpectedPaymentTime().split("_")[0]);
                    int startDay = Integer.parseInt(advancesApproval.getExpectedPaymentTime().split("_")[1]);
                    int endDay = startDay;
                    LocalDate startMonth = now.minusMonths(mount+mount);
                    if ( startDay > startMonth.lengthOfMonth()){
                        startDay = startMonth.lengthOfMonth();
                    }
                    LocalDate endMonth = now.minusMonths(mount);
                    if (endDay > endMonth.lengthOfMonth()){
                        endDay = endMonth.lengthOfMonth();
                    }
                    // 获取上一次任务结束时间的后一天的开始时间为本轮任务的起死时间
                    LocalDateTime startOfLastMonth = startMonth.withDayOfMonth(startDay).plusDays(1).atStartOfDay();
                    // 获取本轮任务结束时间
                    LocalDateTime endOfLastMonth = endMonth.withDayOfMonth(endDay).atTime(LocalTime.MAX);
                    startTime = endOfLastMonth;
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startOfLastMonth), DateUtils.localDateTimeToDate(endOfLastMonth)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                } else {
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).le(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(endTime)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                }
                CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
                if (customerReserveAcctTranDetail != null) {
                    //  统计本月今日截止
                    BigDecimal totalAmount = BigDecimal.ZERO;
                    if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())&& customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(BigDecimal.ZERO) > 0) {
                        LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).gt(CustomerReserveAcctTranDetail::getTranAmount, 0).between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startTime), DateUtils.localDateTimeToDate(endTime)).gt(CustomerReserveAcctTranDetail::getTranAmount, BigDecimal.ZERO);
                        totalAmount = customerReserveAcctTranDetailMapper.queryListSum(customerReserveAcctTranDetailLambdaQueryWrapper1);
                        totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
                    }
                    if (customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(totalAmount) > 0) {
                        // 垫款未还清, 修改垫款状态为已逾期,并发送飞书
                        // 获取租户token
                        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, customerInfo.getCorporateId()));
                        if (!StringUtils.hasLength(tenantAccessToken)) {
                            log.error("获取租户token失败,corporateId={}", customerInfo.getCorporateId());
                            return false;
                        }

                        StringBuilder content = new StringBuilder();
                        content.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                        content.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                        content.append("应回款时间: ").append(DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS)).append("\n");
                        content.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                        //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");

                        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                        if (corporateConfig != null) {
                            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", content.toString(), "延迟回款时间", corporateConfig + baseConfig.advancesDelayUrl + customerInfo.getId(), false);
                            log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                        }
                        this.saveAdvancesStatusRecord(advancesApproval, customerReserveAcctTranDetail, AdvancesStatusEnum.OVERDUE.getCode(), totalAmount, DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS), "达到应回款时间未回款");
                        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesApproval.setUpdateTime(new Date());
                        return this.updateById(advancesApproval);
                    }
                }
                advancesApproval.setNextTaskTime(this.addTaskJob(advancesApproval));
                this.updateById(advancesApproval);
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                // 判断垫款回款统计方式
                CustomReturnTime customReturnTime = this.parseCustomReturnTime(advancesApproval.getReturnTime());
                // 当前任务时间优先取已保存的计划执行时间，避免任务实际执行延迟导致统计边界漂移。
                LocalDateTime endTime = this.getCustomCurrentTaskTime(advancesApproval, customReturnTime);
                // 上一回款周期结束时间：当前任务时间 - 指定天数 * 24小时。
                LocalDateTime startTime = endTime.minusHours(customReturnTime.getCycleHours());
                // 判断垫款回款方式
                LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
                if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())) {
                    // 指定天数按小时周期统计，上一回款周期结束时间为当前任务时间减去指定天数*24小时。
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).le(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startTime)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                } else {
                    customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).le(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(endTime)).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
                }
                CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
                if (customerReserveAcctTranDetail != null) {
                    BigDecimal totalAmount = BigDecimal.ZERO;
                    if (advancesApproval.getCollectionType().equals(AdvancesCollectionTypeEnum.DEFAULT.getCode())) {
                        LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                        customerReserveAcctTranDetailLambdaQueryWrapper1.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).between(CustomerReserveAcctTranDetail::getCreateTime, DateUtils.localDateTimeToDate(startTime), DateUtils.localDateTimeToDate(endTime)).gt(CustomerReserveAcctTranDetail::getTranAmount, BigDecimal.ZERO);
                        totalAmount = customerReserveAcctTranDetailMapper.queryListSum(customerReserveAcctTranDetailLambdaQueryWrapper1);
                        totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
                    }
                    if (customerReserveAcctTranDetail.getAdvancesUsedAmount().compareTo(totalAmount) > 0) {
                        // 垫款未还清, 修改垫款状态为已逾期,并发送飞书消息
                        // 获取租户token
                        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, customerInfo.getCorporateId()));
                        if (!StringUtils.hasLength(tenantAccessToken)) {
                            log.error("获取租户token失败,corporateId={}", customerInfo.getCorporateId());
                            return false;
                        }
                        // 计算应回款时间
                        StringBuilder content = new StringBuilder();
                        content.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                        content.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                        content.append("应回款时间: ").append(DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS)).append("\n");
                        content.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                        //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");

                        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                        if (corporateConfig != null) {
                            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", content.toString(), "延迟回款时间", corporateConfig + baseConfig.advancesDelayUrl + customerInfo.getId(), false);
                            log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                        }
                        this.saveAdvancesStatusRecord(advancesApproval, customerReserveAcctTranDetail, AdvancesStatusEnum.OVERDUE.getCode(), totalAmount, DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS), "达到应回款时间未回款");
                        advancesApproval.setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesApproval.setUpdateTime(new Date());
                        return this.updateById(advancesApproval);
                    }
                }
                advancesApproval.setNextTaskTime(this.addTaskJob(advancesApproval, endTime));
                this.updateById(advancesApproval);
            }
        } else if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            Date endTime = DateUtils.strToDateTime(advancesApproval.getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS);
            LambdaQueryWrapper<CustomerReserveAcctTranDetail> customerReserveAcctTranDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
            // 获取到当前时间的最后一条交易记录
            customerReserveAcctTranDetailLambdaQueryWrapper.eq(CustomerReserveAcctTranDetail::getReserveFundId, advancesApproval.getReserveAcctId()).eq(CustomerReserveAcctTranDetail::getDeleted, 1).le(CustomerReserveAcctTranDetail::getCreateTime, endTime).orderByDesc(CustomerReserveAcctTranDetail::getCreateTime).last("limit 1");
            CustomerReserveAcctTranDetail customerReserveAcctTranDetail = customerReserveAcctTranDetailMapper.selectOne(customerReserveAcctTranDetailLambdaQueryWrapper);
            if (customerReserveAcctTranDetail != null) {
                // 获取生效中或已逾期的垫款记录
                LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
                advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getReserveAcctId, advancesApproval.getReserveAcctId()).eq(AdvancesApproval::getDeleted, 1).ge(AdvancesApproval::getReturnTime, advancesApproval.getReturnTime()).eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode()).orderByAsc(AdvancesApproval::getReturnTime);
                List<AdvancesApproval> advancesApprovals = this.list(advancesApprovalLambdaQueryWrapper);
                BigDecimal totalAdvancesAmount = advancesApprovals.stream().map(AdvancesApproval::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalAmount = BigDecimal.ZERO;
                BigDecimal notReturnAmount = customerReserveAcctTranDetail.getAdvancesUsedAmount();
                for (int i = 0; i < advancesApprovals.size(); i++) {
                    totalAmount = totalAmount.add(advancesApprovals.get(i).getAmount());
                    if (totalAdvancesAmount.subtract(customerReserveAcctTranDetail.getAdvancesUsedAmount()).compareTo(totalAmount) < 0 && advancesApprovals.get(i).getReturnTime().equals(advancesApproval.getReturnTime())) {
                        log.info("垫款未还清, 修改垫款状态为已逾期,并发送飞书消息,{}", advancesApprovals.get(i).getId());
                        // 垫款未还清, 修改垫款状态为已逾期,并发送飞书消息
                        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, customerInfo.getCorporateId()));
                        if (!StringUtils.hasLength(tenantAccessToken)) {
                            log.error("获取租户token失败,corporateId={}", customerInfo.getCorporateId());
                            continue;
                        }
                        StringBuilder content = new StringBuilder();
                        content.append("垫款客户: ").append(customerInfo.getCustName()).append("\n");
                        content.append("已垫款金额: ").append(customerReserveAcctTranDetail.getAdvancesUsedAmount().toString()).append("\n");
                        content.append("应回款时间: ").append(DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS)).append("\n");
                        content.append("由于客户未及时回款，账户已冻结，无法进行充值，请及时提醒客户回款");
                        //List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(customerInfo.getAgentId(), "MANAGERDOMAIN");

                        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(customerInfo.getCorporateId(), "DOMAIN");
                        if (corporateConfig != null) {
                            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextMessage(customerInfo.getCorporateId(), tenantAccessToken, sysUser.getOpenUserId(), "客户未回款，账户冻结提醒", content.toString(),  false);
                            log.info("垫款逾期发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));
                        }
                        AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                        advancesStatusRecord.setAdvancesId(advancesApprovals.get(i).getId());
                        advancesStatusRecord.setHistoryAdvancesStatus(advancesApprovals.get(i).getAdvancesStatus());
                        advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesStatusRecord.setOperationBecause("达到应回款时间未回款");
                        advancesStatusRecord.setUsedAmount(customerReserveAcctTranDetail.getAdvancesUsedAmount());
                        advancesStatusRecord.setReturnAmount(totalAmount);
                        if (notReturnAmount.compareTo(advancesApprovals.get(i).getAmount())>=0){
                            advancesStatusRecord.setNotReturnAmount(advancesApprovals.get(i).getAmount());
                            notReturnAmount = notReturnAmount.subtract(advancesApprovals.get(i).getAmount());
                        } else {
                            advancesStatusRecord.setNotReturnAmount(notReturnAmount);
                            notReturnAmount = BigDecimal.ZERO;
                        }
                        advancesStatusRecord.setReturnTime(DateUtils.localDateTimeToStr(endTime, DateUtils.DATETIME_FORMAT_ZEROS));
                        advancesStatusRecordMapper.insert(advancesStatusRecord);
                        // 根据垫款金额
                        advancesApprovals.get(i).setAdvancesStatus(AdvancesStatusEnum.OVERDUE.getCode());
                        advancesApprovals.get(i).setUpdateTime(new Date());
                        this.updateById(advancesApprovals.get(i));
                    } else if ( advancesApprovals.get(i).getReturnTime().equals(advancesApproval.getReturnTime())) {
                        log.info("垫款还清1,{}", advancesApprovals.get(i).getId());
                        AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                        advancesStatusRecord.setAdvancesId(advancesApprovals.get(i).getId());
                        advancesStatusRecord.setHistoryAdvancesStatus(advancesApprovals.get(i).getAdvancesStatus());
                        advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                        advancesStatusRecord.setOperationBecause("到达规则结束时间，该规则结束");
                        advancesStatusRecord.setReturnTime(DateUtils.dateTimeToStr(endTime));
                        advancesApprovals.get(i).setAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                        advancesStatusRecordMapper.insert(advancesStatusRecord);
                        this.updateById(advancesApprovals.get(i));
                    }
                }
            } else {
                log.info("垫款还清2 {}", advancesApproval.getId());
                AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
                advancesStatusRecord.setAdvancesId(advancesApproval.getId());
                advancesStatusRecord.setHistoryAdvancesStatus(advancesApproval.getAdvancesStatus());
                advancesStatusRecord.setNewAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                advancesStatusRecord.setOperationBecause("到达规则结束时间，该规则结束");
                advancesStatusRecord.setReturnTime(DateUtils.dateTimeToStr(endTime));
                advancesApproval.setAdvancesStatus(AdvancesStatusEnum.COMPLETED.getCode());
                advancesStatusRecordMapper.insert(advancesStatusRecord);
                return this.updateById(advancesApproval);
            }
            redisUtils.delete("advances_temporary_" + advancesApproval.getCustId());
            return true;
        }
        return true;
    }

    /**
     * @author longfei
     * @date 2024-11-21 15:38:33
     * @description 保存垫款状态记录
     */
    private Boolean saveAdvancesStatusRecord(AdvancesApproval advancesApproval, CustomerReserveAcctTranDetail customerReserveAcctTranDetail, Integer newAdvancesStatus,BigDecimal totalAmount, String endTime, String operationBecause) {
        AdvancesStatusRecord advancesStatusRecord = new AdvancesStatusRecord();
        advancesStatusRecord.setAdvancesId(advancesApproval.getId());
        advancesStatusRecord.setHistoryAdvancesStatus(advancesApproval.getAdvancesStatus());
        advancesStatusRecord.setNewAdvancesStatus(newAdvancesStatus);
        advancesStatusRecord.setOperationBecause(operationBecause);
        advancesStatusRecord.setUsedAmount(customerReserveAcctTranDetail.getAdvancesUsedAmount());
        advancesStatusRecord.setReturnAmount(totalAmount);
        advancesStatusRecord.setNotReturnAmount(customerReserveAcctTranDetail.getAdvancesUsedAmount().subtract(totalAmount));
        advancesStatusRecord.setReturnTime(endTime);
        return advancesStatusRecordMapper.insert(advancesStatusRecord) == 1;
    }

    /**
     * @author longfei
     * @date 2024-11-21 11:39:29
     * @description 添加定时任务
     */
    private Date addTaskJob(AdvancesApproval advancesApproval) {
        return this.addTaskJob(advancesApproval, null);
    }

    /**
     * 添加定时任务。CUSTOM 分支按固定周期边界推进，逾期跨越多个周期时推进到最近的未来时间。
     */
    private Date addTaskJob(AdvancesApproval advancesApproval, LocalDateTime customCurrentTaskTime) {
        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
        addSysJobReqVo.setJobId(advancesApproval.getId().toString());
        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.CheckAdvancesJob");
        addSysJobReqVo.setJobGroup("Base");
        addSysJobReqVo.setJobName("checkAdvances");
        if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.LOOP.getCode())) {
            if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.DAY.getCode())) {
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split(":")[1]);
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime safeTime = now.plusMinutes(NEXT_TASK_SAFE_MINUTES);
                LocalDateTime nextTaskTime = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0);
                while (!nextTaskTime.isAfter(safeTime)) {
                    nextTaskTime = nextTaskTime.plusDays(1);
                }
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(nextTaskTime));
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.WEEK.getCode())) {
                String week = advancesApproval.getReturnTime().split("_")[0];
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[1]);
                LocalDateTime safeTime = LocalDateTime.now().plusMinutes(NEXT_TASK_SAFE_MINUTES);
                LocalDate nextWeekTargetDay = LocalDate.now()
                        .with(TemporalAdjusters.nextOrSame(this.getDayOfWeekCalendar(week)));
                LocalDateTime nextTaskTime = nextWeekTargetDay.atTime(hour, minute, 0);
                while (!nextTaskTime.isAfter(safeTime)) {
                    nextTaskTime = nextTaskTime.plusWeeks(1);
                }
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(nextTaskTime));
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.MONTH.getCode())) {
                int oldDay = Integer.parseInt(advancesApproval.getReturnTime().split("_")[0]);
                int hour = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[0]);
                int minute = Integer.parseInt(advancesApproval.getReturnTime().split("_")[1].split(":")[1]);
                LocalDateTime safeTime = LocalDateTime.now().plusMinutes(NEXT_TASK_SAFE_MINUTES);
                YearMonth taskMonth = YearMonth.now();
                LocalDateTime nextTaskTime = this.getMonthTaskTime(taskMonth, oldDay, hour, minute);
                while (!nextTaskTime.isAfter(safeTime)) {
                    taskMonth = taskMonth.plusMonths(1);
                    nextTaskTime = this.getMonthTaskTime(taskMonth, oldDay, hour, minute);
                }
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(nextTaskTime));
            } else if (advancesApproval.getReturnTimeType().equals(AdvancesReturnTimeTypeEnum.CUSTOM.getCode())) {
                CustomReturnTime customReturnTime = this.parseCustomReturnTime(advancesApproval.getReturnTime());
                // 逾期可能跨越多个周期，需要沿原周期边界推进到未来，避免 Quartz 拒绝过期任务。
                LocalDateTime nextTaskTime = customCurrentTaskTime == null
                        ? this.getCustomNextTaskTime(advancesApproval, customReturnTime)
                        : this.getCustomNextTaskTime(customCurrentTaskTime, customReturnTime);
                LocalDateTime safeTime = LocalDateTime.now().plusMinutes(NEXT_TASK_SAFE_MINUTES);
                while (!nextTaskTime.isAfter(safeTime)) {
                    nextTaskTime = nextTaskTime.plusHours(customReturnTime.getCycleHours());
                }
                addSysJobReqVo.setStartTime(DateUtils.localDateTimeToDate(nextTaskTime));
            } else {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "不支持的循环垫款回款时间类型");
            }
        } else if (advancesApproval.getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
            addSysJobReqVo.setStartTime(DateUtils.strToDateTime(advancesApproval.getReturnTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS));
        }
        if (addSysJobReqVo.getStartTime() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "垫款任务执行时间不能为空");
        }
        addSysJobReqVo.setStatus(1);
        addSysJobReqVo.setIsImmediate(1);
        Result<String> jobResult = jobFeignService.insertJob(addSysJobReqVo);
        // Quartz 返回不影响客户打款及垫款状态，只记录结果用于定位任务缺失问题。
        log.info("新增垫款检测任务，advancesId={}，nextTaskTime={}，result={}",
                advancesApproval.getId(), addSysJobReqVo.getStartTime(), JsonUtils.toJson(jobResult));
        return addSysJobReqVo.getStartTime();
    }

    /**
     * 获取指定月份的任务时间；当配置日期超过当月最大天数时，使用当月最后一天。
     */
    private LocalDateTime getMonthTaskTime(YearMonth taskMonth, int day, int hour, int minute) {
        int targetDay = Math.min(day, taskMonth.lengthOfMonth());
        return taskMonth.atDay(targetDay).atTime(hour, minute, 0);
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
     * 获取当前周期任务时间。优先使用数据库保存的计划任务时间，避免实际执行时间晚于计划时间时影响统计区间。
     */
    private LocalDateTime getCustomCurrentTaskTime(AdvancesApproval advancesApproval, CustomReturnTime customReturnTime) {
        LocalDateTime taskTime = advancesApproval.getNextTaskTime() == null ? LocalDateTime.now() : DateUtils.dateToLocalDateTime(advancesApproval.getNextTaskTime());
        return taskTime.withHour(customReturnTime.getHour()).withMinute(customReturnTime.getMinute()).withSecond(0).withNano(0);
    }

    /**
     * 基于当前周期任务时间计算下一次任务时间，周期长度为指定天数*24小时。
     */
    private LocalDateTime getCustomNextTaskTime(AdvancesApproval advancesApproval, CustomReturnTime customReturnTime) {
        return this.getCustomCurrentTaskTime(advancesApproval, customReturnTime).plusHours(customReturnTime.getCycleHours());
    }

    /**
     * 基于指定基准时间计算下一次任务时间，用于详情展示等没有 AdvancesApproval.nextTaskTime 作为基准的场景。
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
