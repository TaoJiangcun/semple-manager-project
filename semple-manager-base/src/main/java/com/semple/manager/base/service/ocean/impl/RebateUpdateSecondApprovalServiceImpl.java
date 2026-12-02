package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.RebateSecondInfoService;
import com.semple.manager.base.service.ocean.RebateUpdateSecondApprovalService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.UpdateRebateApprovalReqVo;
import com.semple.manager.base.vo.req.UpdateRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.feign.quartz.JobFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * @ClassName RebateUpdateSecondApprovalServiceImpl
 * @Author feilong
 * @Date 2026/5/5 20:53
 * @Description
 */
@Slf4j
@Service
public class RebateUpdateSecondApprovalServiceImpl extends ServiceImpl<RebateUpdateSecondApprovalMapper, RebateUpdateSecondApproval> implements RebateUpdateSecondApprovalService {

    @Autowired
    private RebateUpdateSecondApprovalDetailMapper rebateUpdateSecondApprovalDetailMapper;

    @Autowired
    private RebateSecondInfoService rebateSecondInfoService;

    @Autowired
    private AcctTypeRuleInfoMapper acctTypeRuleInfoMapper;

    @Autowired
    private JobFeignService jobFeignService;

    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;


    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<RebateUpdateSecondApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RebateUpdateSecondApproval::getApprovalCode, approvalCode);
        RebateUpdateSecondApproval rebateUpdateSecondApproval = this.getOne(queryWrapper);
        if (rebateUpdateSecondApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        rebateUpdateSecondApproval.setApprovalStatusCode(approvalStatus);
        rebateUpdateSecondApproval.setUpdateTime(null);
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            // 审批不等于审批通过，更新审批状态
            return this.updateById(rebateUpdateSecondApproval);
        }
        LambdaQueryWrapper<RebateUpdateSecondApprovalDetail> rebateUpdateApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateUpdateApprovalDetailLambdaQueryWrapper.eq(RebateUpdateSecondApprovalDetail::getRebateUpdateApprovalId, rebateUpdateSecondApproval.getId());
        List<RebateUpdateSecondApprovalDetail> rebateUpdateSecondApprovalDetailList = rebateUpdateSecondApprovalDetailMapper.selectList(rebateUpdateApprovalDetailLambdaQueryWrapper);
        rebateUpdateSecondApprovalDetailList.forEach(
                rebateUpdateSecondApprovalDetail -> {
                    // 提交定时任务
                    //判断生效时间是否小于等钱时间2分钟，是则修改生效时间
                    boolean isEffect = false;
                    Calendar next2MINUTE = Calendar.getInstance();
                    next2MINUTE.add(Calendar.MINUTE, 20);
                    if (rebateUpdateSecondApproval.getEffectiveTime().before(next2MINUTE.getTime())) {
                        isEffect = true;
                    }
                    // 获取被修改的返点信息
                    RebateSecondInfo rebateSecondInfo = rebateSecondInfoService.getById(rebateUpdateSecondApprovalDetail.getRebateInfoId());
                    if (rebateSecondInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"返点信息不存在");
                    }
                    UpdateRebateSecondInfoReqVo updateRebateSecondInfoReqVo = new UpdateRebateSecondInfoReqVo();
                    updateRebateSecondInfoReqVo.setAgentId(rebateSecondInfo.getAgentId());
                    updateRebateSecondInfoReqVo.setAcctTypeId(rebateSecondInfo.getAcctTypeId());
                    updateRebateSecondInfoReqVo.setAcctTypeRuleId(rebateSecondInfo.getAcctTypeRuleId());
                    updateRebateSecondInfoReqVo.setIndustryTypeId(rebateSecondInfo.getIndustryTypeId());
                    updateRebateSecondInfoReqVo.setSystemTagId(rebateSecondInfo.getSystemTagId());
                    updateRebateSecondInfoReqVo.setRebateTypeId(rebateSecondInfo.getRebateTypeId());
                    if (isEffect) {
                        updateRebateSecondInfoReqVo.setEffectiveTime(new Date());
                        updateRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
                    } else {
                        updateRebateSecondInfoReqVo.setEffectiveTime(rebateUpdateSecondApproval.getEffectiveTime());
                        updateRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
                    }
                    // 判断返点关联的账户分类规则是佛失效, 如果失效返点也为失效
                    AcctTypeRuleInfo acctTypeRuleInfo = acctTypeRuleInfoMapper.selectById(rebateSecondInfo.getAcctTypeRuleId());
                    if (acctTypeRuleInfo == null || acctTypeRuleInfo.getEffectiveStatusCode().equals(EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode())){
                        updateRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
                    }
                    updateRebateSecondInfoReqVo.setPublicPolicy(rebateUpdateSecondApproval.getPublicPolicy());
                    updateRebateSecondInfoReqVo.setPublicAfter(rebateUpdateSecondApproval.getPublicAfter());
                    updateRebateSecondInfoReqVo.setPrivatePolicy(rebateUpdateSecondApproval.getPrivatePolicy());
                    updateRebateSecondInfoReqVo.setPrivateAfter(rebateUpdateSecondApproval.getPrivateAfter());
                    updateRebateSecondInfoReqVo.setUpdateBy(rebateUpdateSecondApproval.getApplicantId());
                    Long insertRebateId = rebateSecondInfoService.update(updateRebateSecondInfoReqVo);
                    if (insertRebateId == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "更新返点失败");
                    }
                    if (updateRebateSecondInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                        addSysJobReqVo.setJobId(insertRebateId.toString());
                        addSysJobReqVo.setJobName("rebateSecondInfoUpdateInEffective");
                        addSysJobReqVo.setJobGroup("base");
                        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.RebateSecondInfoUpdateInEffective");
                        addSysJobReqVo.setStartTime(rebateUpdateSecondApproval.getEffectiveTime());
                        addSysJobReqVo.setIsImmediate(1);
                        addSysJobReqVo.setStatus(1);
                        jobFeignService.insertJob(addSysJobReqVo);
                    }

                }
        );
        return this.updateById(rebateUpdateSecondApproval);
    }

    @Override
    public Boolean submitApproval(Long corporateId, UpdateRebateApprovalReqVo updateRebateApprovalReqVo) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, 37L);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 判断更新后的返点小数位是否在2位以内
        if (updateRebateApprovalReqVo.getUpdatePublicPolicy().compareTo(BigDecimal.ZERO) > 0 && updateRebateApprovalReqVo.getUpdatePublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (updateRebateApprovalReqVo.getUpdatePublicAfter().compareTo(BigDecimal.ZERO) > 0 && updateRebateApprovalReqVo.getUpdatePublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (updateRebateApprovalReqVo.getUpdatePrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && updateRebateApprovalReqVo.getUpdatePrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (updateRebateApprovalReqVo.getUpdatePrivateAfter().compareTo(BigDecimal.ZERO) > 0 && updateRebateApprovalReqVo.getUpdatePrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 判断生效时间是否大于今天
        LocalDate effectiveTime = DateUtils.dateToLocalDate(updateRebateApprovalReqVo.getEffectiveTime());
        if (effectiveTime.isBefore(LocalDate.now())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
        }
        // 判断返点是否提交重复
        Set<Long> set = new HashSet<>(updateRebateApprovalReqVo.getRebateInfoList());
        if (set.size() != updateRebateApprovalReqVo.getRebateInfoList().size()) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的修改提交");
        }
        // 判断更新的返点是否存在审批中，待生效状态的
        List<RebateSecondInfo> rebateSecondInfos = rebateSecondInfoService.listByIds(updateRebateApprovalReqVo.getRebateInfoList());
        rebateSecondInfos.forEach(
                rebateSecondInfo -> {
                    // 获取账户分类规则
                    LambdaQueryWrapper<AcctTypeRuleInfo> acctTypeRuleLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    acctTypeRuleLambdaQueryWrapper.eq(AcctTypeRuleInfo::getId, rebateSecondInfo.getAcctTypeRuleId())
                            .eq(AcctTypeRuleInfo::getDeleted, 1);
                    AcctTypeRuleInfo acctTypeRuleInfo = acctTypeRuleInfoMapper.selectOne(acctTypeRuleLambdaQueryWrapper);
                    if (acctTypeRuleInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "账户分类规则不存在");
                    }
                    if (acctTypeRuleInfo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())
                            && updateRebateApprovalReqVo.getEffectiveTime().before(acctTypeRuleInfo.getEffectiveTime())){
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "返点生效时间必须大于行业分类规则生效时间");
                    }
                    // 判断返点是否存在审批中的状态,
                    if (rebateUpdateSecondApprovalDetailMapper.findCount(rebateSecondInfo.getAgentId(),rebateSecondInfo.getAcctTypeId(),  rebateSecondInfo.getAcctTypeRuleId(), rebateSecondInfo.getIndustryTypeId(), rebateSecondInfo.getSystemTagId()) > 0) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在审批中的相同返点，更新失败");
                    }
                    // 判断返点是否存在待生效状态
                    LambdaQueryWrapper<RebateSecondInfo> rebateInfoQueryWrapper = new LambdaQueryWrapper<>();
                    rebateInfoQueryWrapper
                            .eq(RebateSecondInfo::getAcctTypeId, rebateSecondInfo.getAcctTypeId())
                            .eq(RebateSecondInfo::getAcctTypeRuleId, rebateSecondInfo.getAcctTypeRuleId())
                            .eq(RebateSecondInfo::getAgentId, rebateSecondInfo.getAgentId())
                            .eq(RebateSecondInfo::getIndustryTypeId, rebateSecondInfo.getIndustryTypeId())
                            .eq(RebateSecondInfo::getSystemTagId, rebateSecondInfo.getSystemTagId())
                            .eq(RebateSecondInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                            .eq(RebateSecondInfo::getDeleted, 1);
                    if (rebateSecondInfoService.count(rebateInfoQueryWrapper) > 0L) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在待生效的相同返点，更新失败");
                    }
                }
        );
        // 创建审批
        RebateUpdateSecondApproval rebateUpdateSecondApproval = new RebateUpdateSecondApproval();
        rebateUpdateSecondApproval.setCorporateId(corporateId);
        rebateUpdateSecondApproval.setApprovalStatusCode("PENDING_APPROVAL");
        rebateUpdateSecondApproval.setApplicantId(updateRebateApprovalReqVo.getApplicantId());
        rebateUpdateSecondApproval.setEffectiveTime(updateRebateApprovalReqVo.getEffectiveTime());
        rebateUpdateSecondApproval.setPublicPolicy(updateRebateApprovalReqVo.getUpdatePublicPolicy());
        rebateUpdateSecondApproval.setPublicAfter(updateRebateApprovalReqVo.getUpdatePublicAfter());
        rebateUpdateSecondApproval.setPrivatePolicy(updateRebateApprovalReqVo.getUpdatePrivatePolicy());
        rebateUpdateSecondApproval.setPrivateAfter(updateRebateApprovalReqVo.getUpdatePrivateAfter());
        rebateUpdateSecondApproval.setUpdateNum(updateRebateApprovalReqVo.getRebateInfoList().size());
        rebateUpdateSecondApproval.setCreateBy(updateRebateApprovalReqVo.getApplicantId());
        rebateUpdateSecondApproval.setUpdateBy(updateRebateApprovalReqVo.getApplicantId());
        this.save(rebateUpdateSecondApproval);
        // 调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "租户token获取失败");
        }
        // 获取申请人信息
        SysUser sysUser = sysUserMapper.selectById(updateRebateApprovalReqVo.getApplicantId());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", updateRebateApprovalReqVo.getApplicantId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        List<RebateSecondInfoRespVo> rebateInfoRespVoList = rebateSecondInfoService.findList(updateRebateApprovalReqVo.getRebateInfoList());
        // 组装审批实例创建参数
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(
                item -> {
                    JSONObject itemJson = (JSONObject) item;
                    JSONObject param = new JSONObject();
                    param.put("id", itemJson.getString("id"));
                    param.put("type", itemJson.getString("type"));
                    if (itemJson.getString("name").equals("申请人")) {
                        param.put("value", sysUser.getUserName());
                    } else if (itemJson.getString("name").equals("生效时间")) {
                        param.put("value", DateUtils.dateTimeToStr(updateRebateApprovalReqVo.getEffectiveTime()));
                    } else if (itemJson.getString("name").equals("对公政策")) {
                        param.put("value", updateRebateApprovalReqVo.getUpdatePublicPolicy().toString());
                    } else if (itemJson.getString("name").equals("对私政策")) {
                        param.put("value", updateRebateApprovalReqVo.getUpdatePrivatePolicy().toString());
                    } else if (itemJson.getString("name").equals("对公后返")) {
                        param.put("value", updateRebateApprovalReqVo.getUpdatePublicAfter().toString());
                    } else if (itemJson.getString("name").equals("对私后返")) {
                        param.put("value", updateRebateApprovalReqVo.getUpdatePrivateAfter().toString());
                    } else if (itemJson.getString("name").equals("明细")) {
                        List<List<JSONObject>> detail = new ArrayList<>();
                        rebateInfoRespVoList.forEach(
                                rebateInfoRespVo -> {
                                    List<JSONObject> rebateInfoDetailJsons = new ArrayList<>();
                                    JSONArray children = itemJson.getJSONArray("children");
                                    children.forEach(
                                            child -> {
                                                JSONObject childJson = (JSONObject) child;
                                                JSONObject paramChild = new JSONObject();
                                                paramChild.put("id", childJson.getString("id"));
                                                paramChild.put("type", childJson.getString("type"));
                                               if (childJson.getString("name").equals("返点类型")){
                                                    paramChild.put("value", rebateInfoRespVo.getRebateTypeName());
                                                } else if (childJson.getString("name").equals("所属代理商")){
                                                    paramChild.put("value", rebateInfoRespVo.getAgentName());
                                                } else if (childJson.getString("name").equals("账户分类")){
                                                    paramChild.put("value", rebateInfoRespVo.getAcctTypeName());
                                                } else if (childJson.getString("name").equals("行业分类")){
                                                    paramChild.put("value", rebateInfoRespVo.getIndustryTypeName());
                                                } else if (childJson.getString("name").equals("系统标签")){
                                                    paramChild.put("value", rebateInfoRespVo.getSystemTagName());
                                                } else if (childJson.getString("name").equals("对公政策")){
                                                    paramChild.put("value", rebateInfoRespVo.getPublicPolicy().toString());
                                                } else if (childJson.getString("name").equals("对私政策")){
                                                    paramChild.put("value", rebateInfoRespVo.getPrivatePolicy().toString());
                                                } else if (childJson.getString("name").equals("对公后返")){
                                                    paramChild.put("value", rebateInfoRespVo.getPublicAfter().toString());
                                                } else if (childJson.getString("name").equals("对私后返")){
                                                    paramChild.put("value", rebateInfoRespVo.getPrivateAfter().toString());
                                                }
                                                rebateInfoDetailJsons.add(paramChild);
                                            }
                                    );
                                    detail.add(rebateInfoDetailJsons);
                                }
                        );
                        param.put("value", detail);
                    }
                    formDataList.add(param);
                }
        );
        CreateApprovalInstancesReqVo createApprovalInstancesReqVo = new CreateApprovalInstancesReqVo();
        createApprovalInstancesReqVo.setTenantAccessToken(tenantAccessToken);
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplate.getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(formDataList.toString());
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},formDataList={}", tenantAccessToken, approvalTemplate.getTemplateCode(), sysUser.getOpenUserId(), formDataList);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }
        rebateUpdateSecondApproval.setApprovalCode(approvalInstances.getData());
        // 保存审批详细信息
        List<RebateUpdateSecondApprovalDetail> rebateUpdateSecondApprovalDetailList = new ArrayList<>();
        rebateSecondInfos.forEach(
                rebateSecondInfo -> {
                    RebateUpdateSecondApprovalDetail rebateUpdateApprovalDetail1 = new RebateUpdateSecondApprovalDetail();
                    rebateUpdateApprovalDetail1.setRebateUpdateApprovalId(rebateUpdateSecondApproval.getId());
                    rebateUpdateApprovalDetail1.setRebateInfoId(rebateSecondInfo.getId());
                    rebateUpdateApprovalDetail1.setCreateBy(updateRebateApprovalReqVo.getApplicantId());
                    rebateUpdateApprovalDetail1.setUpdateBy(updateRebateApprovalReqVo.getApplicantId());
                    rebateUpdateSecondApprovalDetailList.add(rebateUpdateApprovalDetail1);
                }
        );
        rebateUpdateSecondApprovalDetailMapper.insert(rebateUpdateSecondApprovalDetailList);
        return this.updateById(rebateUpdateSecondApproval);
    }

    @Override
    public Page<QueryUpdateRebateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, applicantId);
    }

    @Override
    public Page<RebateSecondInfoRespVo> findUpdateRebateApprovalRelationHistoryRebateInfo(Long corporateId, Long id, Integer pageIndex, Integer pageSize) {
        return baseMapper.findUpdateRebateApprovalRelationHistoryRebateInfo(new Page<>(pageIndex, pageSize), corporateId, id);
    }
}
