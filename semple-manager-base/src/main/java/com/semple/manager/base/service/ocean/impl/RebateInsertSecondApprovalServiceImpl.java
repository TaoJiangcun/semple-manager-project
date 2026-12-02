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
import com.semple.manager.base.service.ocean.RebateInsertSecondApprovalService;
import com.semple.manager.base.service.ocean.RebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddRebateSecondApprovalReqVo;
import com.semple.manager.base.vo.req.AddRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryAddRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryAddRebateSecondApprovalRespVo;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @ClassName RebateInsertSecondApprovalServiceImpl
 * @Author feilong
 * @Date 2026/4/28 11:14
 * @Description
 */
@Slf4j
@Service
public class RebateInsertSecondApprovalServiceImpl extends ServiceImpl<RebateInsertSecondApprovalMapper, RebateInsertSecondApproval> implements RebateInsertSecondApprovalService {

    @Autowired
    private RebateInsertSecondApprovalDetailMapper rebateInsertSecondApprovalDetailMapper;
    @Autowired
    private AcctTypeRuleInfoMapper acctTypeRuleInfoMapper;
    @Autowired
    private JobFeignService jobFeignService;
    @Autowired
    private RebateSecondInfoService rebateSecondInfoService;
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private RebateTypeMapper rebateTypeMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;
    @Autowired
    private IndustryClassInfoMapper industryClassInfoMapper;
    @Autowired
    private SystemTagInfoMapper systemTagInfoMapper;
    @Autowired
    private RedisUtils  redisUtils;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<RebateInsertSecondApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RebateInsertSecondApproval::getApprovalCode, approvalCode);
        RebateInsertSecondApproval rebateInsertSecondApproval = this.getOne(queryWrapper);
        if (rebateInsertSecondApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        rebateInsertSecondApproval.setApprovalStatusCode(approvalStatus);
        rebateInsertSecondApproval.setUpdateTime(null);
        // 非审批通过直接更新
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            return this.updateById(rebateInsertSecondApproval);
        }
        // 获取当前审批的详细信息
        LambdaQueryWrapper<RebateInsertSecondApprovalDetail> rebateInsertSecondApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateInsertSecondApprovalDetailLambdaQueryWrapper.eq(RebateInsertSecondApprovalDetail::getRebateInsertApprovalId, rebateInsertSecondApproval.getId());
        List<RebateInsertSecondApprovalDetail> rebateInsertApprovalDetailList = rebateInsertSecondApprovalDetailMapper.selectList(rebateInsertSecondApprovalDetailLambdaQueryWrapper);
        // 判断生效方式
        boolean isEffective = rebateInsertSecondApproval.getEffectiveType().equals(1) || rebateInsertSecondApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        rebateInsertApprovalDetailList.forEach(rebateInsertApprovalDetail -> {
            AddRebateSecondInfoReqVo addRebateSecondInfoReqVo = new AddRebateSecondInfoReqVo();
            addRebateSecondInfoReqVo.setAgentId(rebateInsertSecondApproval.getAgentId());
            addRebateSecondInfoReqVo.setAcctTypeId(rebateInsertApprovalDetail.getAcctTypeId());
            addRebateSecondInfoReqVo.setAcctTypeRuleId(rebateInsertApprovalDetail.getAcctTypeRuleId());
            addRebateSecondInfoReqVo.setIndustryTypeId(rebateInsertApprovalDetail.getIndustryTypeId());
            addRebateSecondInfoReqVo.setSystemTagId(rebateInsertApprovalDetail.getSystemTagId());
            addRebateSecondInfoReqVo.setRebateTypeId(rebateInsertApprovalDetail.getRebateTypeId());
            if (isEffective) {
                addRebateSecondInfoReqVo.setEffectiveTime(new Date());
                addRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
            } else {
                addRebateSecondInfoReqVo.setEffectiveTime(rebateInsertSecondApproval.getEffectiveTime());
                addRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
            }
            // 判断返点关联的账户分类规则是佛失效, 如果失效返点也为失效
            AcctTypeRuleInfo acctTypeRuleInfo = acctTypeRuleInfoMapper.selectById(rebateInsertApprovalDetail.getAcctTypeRuleId());
            if (acctTypeRuleInfo == null || acctTypeRuleInfo.getEffectiveStatusCode().equals(EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode())){
                addRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
            }
            addRebateSecondInfoReqVo.setPublicPolicy(rebateInsertApprovalDetail.getPublicPolicy());
            addRebateSecondInfoReqVo.setPublicAfter(rebateInsertApprovalDetail.getPublicAfter());
            addRebateSecondInfoReqVo.setPrivatePolicy(rebateInsertApprovalDetail.getPrivatePolicy());
            addRebateSecondInfoReqVo.setPrivateAfter(rebateInsertApprovalDetail.getPrivateAfter());
            addRebateSecondInfoReqVo.setCreatedBy(rebateInsertSecondApproval.getApplicantId());
            RebateSecondInfo r = rebateSecondInfoService.insert(addRebateSecondInfoReqVo);
            // 提交定时任务
            if (addRebateSecondInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                addSysJobReqVo.setJobId(r.getId().toString());
                addSysJobReqVo.setJobName("rebateSecondInfoUpdateInEffective");
                addSysJobReqVo.setJobGroup("base");
                addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.RebateSecondInfoUpdateInEffective");
                addSysJobReqVo.setStartTime(rebateInsertSecondApproval.getEffectiveTime());
                addSysJobReqVo.setIsImmediate(1);
                addSysJobReqVo.setStatus(1);
                jobFeignService.insertJob(addSysJobReqVo);
            }
        });
        return this.updateById(rebateInsertSecondApproval);    }

    @Override
    public Boolean submitApproval(Long corporateId, AddRebateSecondApprovalReqVo addRebateSecondApprovalReqVo) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, 36L);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        addRebateSecondApprovalReqVo.getAddRebateSecondApprovalInfoReqVos().forEach(rebateSecondApprovalReqVo -> {
            if (rebateSecondApprovalReqVo.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && rebateSecondApprovalReqVo.getPublicPolicy().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
            }
            if (rebateSecondApprovalReqVo.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && rebateSecondApprovalReqVo.getPublicAfter().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
            }
            if (rebateSecondApprovalReqVo.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && rebateSecondApprovalReqVo.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
            }
            if (rebateSecondApprovalReqVo.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && rebateSecondApprovalReqVo.getPrivateAfter().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
            }
        });
        // 判断生效方式
        if (addRebateSecondApprovalReqVo.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(addRebateSecondApprovalReqVo.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        // 获取代理商名称
        AgentInfo agentInfo = agentInfoMapper.selectById(addRebateSecondApprovalReqVo.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "代理商信息不存在");
        }
        StringBuilder rebateInfoStr = new StringBuilder();
        // 通过客户id 代理商，账户分类，行业分类，系统标签判断是否存审批中或审批通过的返点，同时判断判断返点表是否存在生效中或待生效的返点
        addRebateSecondApprovalReqVo.getAddRebateSecondApprovalInfoReqVos().forEach(
                rebateApprovalInfo -> {
                    // 获取返点类型
                    RebateType rebateType = rebateTypeMapper.selectById(rebateApprovalInfo.getRebateTypeId());
                    if (rebateType == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点类型不存在");
                    }
                    // 获取账户分类名称
                    AcctTypeInfo acctTypeInfo = acctTypeInfoMapper.selectById(rebateApprovalInfo.getAcctTypeId());
                    if (acctTypeInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "账户分类信息不存在");
                    }
                    // 获取账户分类规则
                    AcctTypeRuleInfo acctTypeRuleInfo = acctTypeRuleInfoMapper.selectById(rebateApprovalInfo.getAcctTypeRuleId());
                    if (acctTypeRuleInfo == null){
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "行业分类规则不存在");
                    }
                    // 判断规则生效状态, 如果在待生效状态, 判断返点生效时间是否大于规则生效时间
                    if(acctTypeRuleInfo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())){
                        if (addRebateSecondApprovalReqVo.getEffectiveTime() == null){
                            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "行业分类规则为待生效,必须选择生效时间");
                        }
                        if (addRebateSecondApprovalReqVo.getEffectiveTime().before(acctTypeRuleInfo.getEffectiveTime())){
                            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "返点生效时间必须大于行业分类规则生效时间");
                        }
                    }
                    // 获取行业分类名称
                    IndustryClassInfo industryClassInfo = industryClassInfoMapper.selectById(rebateApprovalInfo.getIndustryTypeId());
                    if (industryClassInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "行业分类信息不存在");
                    }
                    // 获取系统标签名称
                    SystemTagInfo systemTagInfo = systemTagInfoMapper.selectById(rebateApprovalInfo.getSystemTagId());
                    rebateInfoStr.append("返点类型：").append(rebateType.getRebateTypeName()).append("\n")
                            .append("代理商：").append(agentInfo.getAgentName()).append("\n")
                            .append("账户分类：").append(acctTypeInfo.getAcctTypeName()).append("\n")
                            .append("行业分类规则：").append(acctTypeRuleInfo.getRuleName()).append("\n")
                            .append("行业分类：").append(industryClassInfo.getIndustryClassName()).append("\n")
                            .append("系统标签：").append(systemTagInfo.getSystemTagName()).append("\n")
                            .append("对公政策：").append(rebateApprovalInfo.getPublicPolicy().toString()).append("\n")
                            .append("对公后返：").append(rebateApprovalInfo.getPublicAfter().toString()).append("\n")
                            .append("对私政策：").append(rebateApprovalInfo.getPrivatePolicy().toString()).append("\n")
                            .append("对私后返：").append(rebateApprovalInfo.getPrivateAfter().toString()).append("\n")
                            .append("\n\n");
                    // 判断是否存在待生效的反点审批，存在即拦截
                    if (rebateInsertSecondApprovalDetailMapper.findCountExcludingDeletedRebate(addRebateSecondApprovalReqVo.getAgentId(),rebateApprovalInfo.getAcctTypeId(),rebateApprovalInfo.getAcctTypeRuleId(),rebateApprovalInfo.getIndustryTypeId(), rebateApprovalInfo.getSystemTagId()) > 0) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的返点规则，请调整后再保存");
                    }
                    // 判断是否存在审批通过且返点信息表存在待生效或生效中的返点，存在即拦截
                    LambdaQueryWrapper<RebateSecondInfo> rebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    rebateInfoLambdaQueryWrapper.eq(RebateSecondInfo::getAgentId, addRebateSecondApprovalReqVo.getAgentId())
                            .eq(RebateSecondInfo::getAcctTypeId, rebateApprovalInfo.getAcctTypeId())
                            .eq(RebateSecondInfo::getIndustryTypeId, rebateApprovalInfo.getIndustryTypeId())
                            .eq(RebateSecondInfo::getSystemTagId, rebateApprovalInfo.getSystemTagId())
                            .in(RebateSecondInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE");
                    if (rebateSecondInfoService.count(rebateInfoLambdaQueryWrapper) > 0
                            && rebateInsertSecondApprovalDetailMapper.findCount(addRebateSecondApprovalReqVo.getAgentId(),rebateApprovalInfo.getAcctTypeId(),rebateApprovalInfo.getAcctTypeRuleId(),rebateApprovalInfo.getIndustryTypeId(),rebateApprovalInfo.getSystemTagId())> 0) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的生效中或待生效返点规则");
                    }
                }
        );
        RebateInsertSecondApproval rebateApproval = new RebateInsertSecondApproval();
        rebateApproval.setCorporateId(corporateId);
        rebateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        rebateApproval.setAgentId(addRebateSecondApprovalReqVo.getAgentId());
        rebateApproval.setApplicantId(addRebateSecondApprovalReqVo.getApplicantId());
        rebateApproval.setEffectiveType(addRebateSecondApprovalReqVo.getEffectiveType());
        rebateApproval.setEffectiveTime(addRebateSecondApprovalReqVo.getEffectiveTime());
        rebateApproval.setCreateBy(addRebateSecondApprovalReqVo.getApplicantId());
        rebateApproval.setUpdateBy(addRebateSecondApprovalReqVo.getApplicantId());
        this.save(rebateApproval);
        //调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(addRebateSecondApprovalReqVo.getApplicantId());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", addRebateSecondApprovalReqVo.getApplicantId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 组装审批实例创建参数
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("申请人")) {
                param.put("value", sysUser.getUserName());
            }else if (itemJson.getString("name").equals("所属代理商")) {
                param.put("value", agentInfo.getAgentName());
            } else if (itemJson.getString("name").equals("生效时间")) {
                if (addRebateSecondApprovalReqVo.getEffectiveType() == 2) {
                    param.put("value", DateUtils.dateTimeToStr(addRebateSecondApprovalReqVo.getEffectiveTime()));
                } else {
                    param.put("value", DateUtils.dateTimeToStr(new Date()));
                }
            } else if (itemJson.getString("name").equals("返点信息")) {
                param.put("value", rebateInfoStr.toString());
            }
            formDataList.add(param);
        });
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
        rebateApproval.setApprovalCode(approvalInstances.getData());
        // 保存审批详细信息
        List<RebateInsertSecondApprovalDetail> rebateInsertSecondApprovalDetails = new ArrayList<>();
        addRebateSecondApprovalReqVo.getAddRebateSecondApprovalInfoReqVos().forEach(
                rebateApprovalInfo -> {
                    RebateInsertSecondApprovalDetail rebateInsertSecondApprovalDetail = new RebateInsertSecondApprovalDetail();
                    rebateInsertSecondApprovalDetail.setRebateInsertApprovalId(rebateApproval.getId());
                    rebateInsertSecondApprovalDetail.setAcctTypeId(rebateApprovalInfo.getAcctTypeId());
                    rebateInsertSecondApprovalDetail.setAcctTypeRuleId(rebateApprovalInfo.getAcctTypeRuleId());
                    rebateInsertSecondApprovalDetail.setIndustryTypeId(rebateApprovalInfo.getIndustryTypeId());
                    rebateInsertSecondApprovalDetail.setRebateTypeId(rebateApprovalInfo.getRebateTypeId());
                    rebateInsertSecondApprovalDetail.setSystemTagId(rebateApprovalInfo.getSystemTagId());
                    rebateInsertSecondApprovalDetail.setPublicPolicy(rebateApprovalInfo.getPublicPolicy());
                    rebateInsertSecondApprovalDetail.setPublicAfter(rebateApprovalInfo.getPublicAfter());
                    rebateInsertSecondApprovalDetail.setPrivatePolicy(rebateApprovalInfo.getPrivatePolicy());
                    rebateInsertSecondApprovalDetail.setPrivateAfter(rebateApprovalInfo.getPrivateAfter());
                    rebateInsertSecondApprovalDetail.setCreateBy(addRebateSecondApprovalReqVo.getApplicantId());
                    rebateInsertSecondApprovalDetail.setUpdateBy(addRebateSecondApprovalReqVo.getApplicantId());
                    rebateInsertSecondApprovalDetails.add(rebateInsertSecondApprovalDetail);
                }
        );
        rebateInsertSecondApprovalDetailMapper.insert(rebateInsertSecondApprovalDetails);
        return this.updateById(rebateApproval);
    }

    @Override
    public Page<QueryAddRebateSecondApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long agentId) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, agentId);
    }
}
