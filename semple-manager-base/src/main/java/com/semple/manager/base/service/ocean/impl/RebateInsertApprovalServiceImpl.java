package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.RebateInfoService;
import com.semple.manager.base.service.ocean.RebateInsertApprovalService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddRebateApprovalReqVo;
import com.semple.manager.base.vo.req.AddRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryAddRebateApprovalRespVo;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className RebateApprovalServiceImpl
 * @date 2024/8/16
 * @description 返点审批服务实现类
 */
@Slf4j
@Service
public class RebateInsertApprovalServiceImpl extends ServiceImpl<RebateInsertApprovalMapper, RebateInsertApproval> implements RebateInsertApprovalService {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private RebateInsertApprovalDetailMapper rebateInsertApprovalDetailMapper;
    @Autowired
    private RebateInfoService rebateInfoService;
    @Autowired
    private RebateTypeMapper rebateTypeMapper;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private AcctTypeInfoMapper acctTypeInfoMapper;
    @Autowired
    private AcctTypeRuleInfoMapper acctTypeRuleInfoMapper;
    @Autowired
    private IndustryClassInfoMapper industryClassInfoMapper;
    @Autowired
    private SystemTagInfoMapper systemTagInfoMapper;
    @Autowired
    private JobFeignService jobFeignService;
    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<RebateInsertApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RebateInsertApproval::getApprovalCode, approvalCode);
        RebateInsertApproval rebateInsertApproval = this.getOne(queryWrapper);
        if (rebateInsertApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        rebateInsertApproval.setApprovalStatusCode(approvalStatus);
        rebateInsertApproval.setUpdateTime(null);
        // 非审批通过直接更新
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            return this.updateById(rebateInsertApproval);
        }
        // 获取当前审批的详细信息
        LambdaQueryWrapper<RebateInsertApprovalDetail> rebateInsertApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateInsertApprovalDetailLambdaQueryWrapper.eq(RebateInsertApprovalDetail::getRebateInsertApprovalId, rebateInsertApproval.getId());
        List<RebateInsertApprovalDetail> rebateInsertApprovalDetailList = rebateInsertApprovalDetailMapper.selectList(rebateInsertApprovalDetailLambdaQueryWrapper);
        // 判断生效方式
        boolean isEffective = rebateInsertApproval.getEffectiveType().equals(1) || rebateInsertApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        rebateInsertApprovalDetailList.forEach(rebateInsertApprovalDetail -> {
            AddRebateInfoReqVo addRebateInfoReqVo = new AddRebateInfoReqVo();
            addRebateInfoReqVo.setCustId(rebateInsertApproval.getCustId());
            addRebateInfoReqVo.setAgentId(rebateInsertApprovalDetail.getAgentId());
            addRebateInfoReqVo.setAcctTypeId(rebateInsertApprovalDetail.getAcctTypeId());
            addRebateInfoReqVo.setAcctTypeRuleId(rebateInsertApprovalDetail.getAcctTypeRuleId());
            addRebateInfoReqVo.setIndustryTypeId(rebateInsertApprovalDetail.getIndustryTypeId());
            addRebateInfoReqVo.setSystemTagId(rebateInsertApprovalDetail.getSystemTagId());
            addRebateInfoReqVo.setRebateTypeId(rebateInsertApprovalDetail.getRebateTypeId());
            if (isEffective) {
                addRebateInfoReqVo.setEffectiveTime(new Date());
                addRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
            } else {
                addRebateInfoReqVo.setEffectiveTime(rebateInsertApproval.getEffectiveTime());
                addRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
            }
            // 判断返点关联的账户分类规则是佛失效, 如果失效返点也为失效
            AcctTypeRuleInfo acctTypeRuleInfo = acctTypeRuleInfoMapper.selectById(rebateInsertApprovalDetail.getAcctTypeRuleId());
            if (acctTypeRuleInfo == null || acctTypeRuleInfo.getEffectiveStatusCode().equals(EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode())){
                addRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.EXPIRED_EFFECTIVE.getCode());
            }
            addRebateInfoReqVo.setPublicPolicy(rebateInsertApprovalDetail.getPublicPolicy());
            addRebateInfoReqVo.setPublicAfter(rebateInsertApprovalDetail.getPublicAfter());
            addRebateInfoReqVo.setPrivatePolicy(rebateInsertApprovalDetail.getPrivatePolicy());
            addRebateInfoReqVo.setPrivateAfter(rebateInsertApprovalDetail.getPrivateAfter());
            addRebateInfoReqVo.setCreatedBy(rebateInsertApproval.getApplicantId());
            RebateInfo r = rebateInfoService.insert(addRebateInfoReqVo);
            // 提交定时任务
            if (addRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                addSysJobReqVo.setJobId(r.getId().toString());
                addSysJobReqVo.setJobName("rebateInfoUpdateInEffective");
                addSysJobReqVo.setJobGroup("base");
                addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.RebateInfoUpdateInEffective");
                addSysJobReqVo.setStartTime(rebateInsertApproval.getEffectiveTime());
                addSysJobReqVo.setIsImmediate(1);
                addSysJobReqVo.setStatus(1);
                jobFeignService.insertJob(addSysJobReqVo);
            }
        });
        return this.updateById(rebateInsertApproval);
    }


    @Override
    @Transactional
    public Boolean addRebateApproval(Long corporateId, AddRebateApprovalReqVo addRebateApprovalReqVo) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addRebateApprovalReqVo.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        addRebateApprovalReqVo.getRebateApprovalInfoList().forEach(rebateApprovalInfo -> {
            if (rebateApprovalInfo.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && rebateApprovalInfo.getPublicPolicy().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
            }
            if (rebateApprovalInfo.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && rebateApprovalInfo.getPublicAfter().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
            }
            if (rebateApprovalInfo.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && rebateApprovalInfo.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
            }
            if (rebateApprovalInfo.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && rebateApprovalInfo.getPrivateAfter().stripTrailingZeros().scale() > 2) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
            }
        });
        // 判断生效方式
        if (addRebateApprovalReqVo.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(addRebateApprovalReqVo.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        StringBuilder rebateInfoStr = new StringBuilder();
        // 通过客户id 代理商，账户分类，行业分类，系统标签判断是否存审批中或审批通过的返点，同时判断判断返点表是否存在生效中或待生效的返点
        addRebateApprovalReqVo.getRebateApprovalInfoList().forEach(
                rebateApprovalInfo -> {
                    // 获取返点类型
                    RebateType rebateType = rebateTypeMapper.selectById(rebateApprovalInfo.getRebateTypeId());
                    if (rebateType == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点类型不存在");
                    }
                    // 获取代理商名称
                    AgentInfo agentInfo = agentInfoMapper.selectById(rebateApprovalInfo.getAgentId());
                    if (agentInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "代理商信息不存在");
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
                        if (addRebateApprovalReqVo.getEffectiveTime() == null){
                            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "行业分类规则为待生效,必须选择生效时间");
                        }
                        if (addRebateApprovalReqVo.getEffectiveTime().before(acctTypeRuleInfo.getEffectiveTime())){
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
                    QueryWrapper<RebateInsertApprovalDetail> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("t2.cust_id", addRebateApprovalReqVo.getCustId())
                            .eq("t2.approval_status_code", "PENDING_APPROVAL")
                            .eq("t.agent_id", rebateApprovalInfo.getAgentId())
                            .eq("t.acct_type_id", rebateApprovalInfo.getAcctTypeId())
                            .eq("t.acct_type_rule_id", rebateApprovalInfo.getAcctTypeRuleId())
                            .eq("t.industry_type_id", rebateApprovalInfo.getIndustryTypeId())
                            .eq("t.system_tag_id", rebateApprovalInfo.getSystemTagId());
                    if (rebateInsertApprovalDetailMapper.findCount(queryWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的返点规则，请调整后再保存");
                    }
                    // 判断是否存在审批通过且返点信息表存在待生效或生效中的返点，存在即拦截
                    QueryWrapper<RebateInsertApprovalDetail> rebateInsertApprovalDetailMPJLambdaWrapper = new QueryWrapper<>();
                    rebateInsertApprovalDetailMPJLambdaWrapper.eq("t2.approval_status_code", "APPROVED_APPROVAL")
                            .eq("t.agent_id", rebateApprovalInfo.getAgentId())
                            .eq("t.acct_type_id", rebateApprovalInfo.getAcctTypeId())
                            .eq("t.acct_type_rule_id", rebateApprovalInfo.getAcctTypeRuleId())
                            .eq("t.industry_type_id", rebateApprovalInfo.getIndustryTypeId())
                            .eq("t.system_tag_id", rebateApprovalInfo.getSystemTagId());
                    LambdaQueryWrapper<RebateInfo> rebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    rebateInfoLambdaQueryWrapper.eq(RebateInfo::getCustId, addRebateApprovalReqVo.getCustId())
                            .eq(RebateInfo::getAgentId, rebateApprovalInfo.getAgentId())
                            .eq(RebateInfo::getAcctTypeId, rebateApprovalInfo.getAcctTypeId())
                            .eq(RebateInfo::getIndustryTypeId, rebateApprovalInfo.getIndustryTypeId())
                            .eq(RebateInfo::getSystemTagId, rebateApprovalInfo.getSystemTagId())
                            .in(RebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE");
                    if (rebateInfoService.count(rebateInfoLambdaQueryWrapper) > 0
                            && rebateInsertApprovalDetailMapper.findCount(rebateInsertApprovalDetailMPJLambdaWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的生效中或待生效返点规则");
                    }
                }
        );
        RebateInsertApproval rebateApproval = new RebateInsertApproval();
        rebateApproval.setCorporateId(corporateId);
        rebateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        rebateApproval.setCustId(addRebateApprovalReqVo.getCustId());
        rebateApproval.setApplicantId(addRebateApprovalReqVo.getApplicantId());
        rebateApproval.setEffectiveType(addRebateApprovalReqVo.getEffectiveType());
        rebateApproval.setEffectiveTime(addRebateApprovalReqVo.getEffectiveTime());
        rebateApproval.setCreateBy(addRebateApprovalReqVo.getApplicantId());
        rebateApproval.setUpdateBy(addRebateApprovalReqVo.getApplicantId());
        this.save(rebateApproval);
        //调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(addRebateApprovalReqVo.getApplicantId());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", addRebateApprovalReqVo.getApplicantId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(addRebateApprovalReqVo.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", addRebateApprovalReqVo.getCustId());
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
            } else if (itemJson.getString("name").equals("所属客户")) {
                param.put("value", customerInfo.getCustName());
            } else if (itemJson.getString("name").equals("生效时间")) {
                if (addRebateApprovalReqVo.getEffectiveType() == 2) {
                    param.put("value", DateUtils.dateTimeToStr(addRebateApprovalReqVo.getEffectiveTime()));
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
        List<RebateInsertApprovalDetail> rebateInsertApprovalDetails = new ArrayList<>();
        addRebateApprovalReqVo.getRebateApprovalInfoList().forEach(
                rebateApprovalInfo -> {
                    RebateInsertApprovalDetail rebateInsertApprovalDetail1 = new RebateInsertApprovalDetail();
                    rebateInsertApprovalDetail1.setRebateInsertApprovalId(rebateApproval.getId());
                    rebateInsertApprovalDetail1.setAcctTypeId(rebateApprovalInfo.getAcctTypeId());
                    rebateInsertApprovalDetail1.setAcctTypeRuleId(rebateApprovalInfo.getAcctTypeRuleId());
                    rebateInsertApprovalDetail1.setAgentId(rebateApprovalInfo.getAgentId());
                    rebateInsertApprovalDetail1.setIndustryTypeId(rebateApprovalInfo.getIndustryTypeId());
                    rebateInsertApprovalDetail1.setRebateTypeId(rebateApprovalInfo.getRebateTypeId());
                    rebateInsertApprovalDetail1.setSystemTagId(rebateApprovalInfo.getSystemTagId());
                    rebateInsertApprovalDetail1.setPublicPolicy(rebateApprovalInfo.getPublicPolicy());
                    rebateInsertApprovalDetail1.setPublicAfter(rebateApprovalInfo.getPublicAfter());
                    rebateInsertApprovalDetail1.setPrivatePolicy(rebateApprovalInfo.getPrivatePolicy());
                    rebateInsertApprovalDetail1.setPrivateAfter(rebateApprovalInfo.getPrivateAfter());
                    rebateInsertApprovalDetail1.setCreateBy(addRebateApprovalReqVo.getApplicantId());
                    rebateInsertApprovalDetail1.setUpdateBy(addRebateApprovalReqVo.getApplicantId());
                    rebateInsertApprovalDetails.add(rebateInsertApprovalDetail1);
                }
        );
        rebateInsertApprovalDetailMapper.insert(rebateInsertApprovalDetails);
        return this.updateById(rebateApproval);
    }

    @Override
    public Page<QueryAddRebateApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String
            approvalStatusCode,Long custId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<RebateInsertApproval> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted", 1)
                .eq("t.corporate_id",corporateId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(approvalStatusCode)) {
            wrapper.eq("t.approval_status_code", approvalStatusCode);
        }
        // 添加客户id搜搜
        if (custId != null && custId > 0L) {
            wrapper.eq("t.cust_id",custId);
        }

        return (Page<QueryAddRebateApprovalRespVo>) baseMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), wrapper);
    }
}
