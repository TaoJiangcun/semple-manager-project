package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.tx.*;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.ApprovalTemplateMapper;
import com.semple.manager.base.mapper.ocean.RebateTypeMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.tx.TxIndustryClassInfoMapper;
import com.semple.manager.base.mapper.tx.TxRebateInsertSecondApprovalDetailMapper;
import com.semple.manager.base.mapper.tx.TxRebateInsertSecondApprovalMapper;
import com.semple.manager.base.mapper.tx.TxRebateSecondInfoMapper;
import com.semple.manager.base.service.tx.TxRebateInsertSecondApprovalService;
import com.semple.manager.base.service.tx.TxRebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.tx.AddTxRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.AddTxRebateSecondApprovalReqVo;
import com.semple.manager.base.vo.req.tx.AddTxRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInsertSecondApprovalRespVo;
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
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @ClassName TxRebateInsertSecondApprovalServiceImpl
 * @Author feilong
 * @Date 2026/4/28 13:47
 * @Description
 */
@Slf4j
@Service
public class TxRebateInsertSecondApprovalServiceImpl extends ServiceImpl<TxRebateInsertSecondApprovalMapper, TxRebateInsertSecondApproval> implements TxRebateInsertSecondApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private TxRebateSecondInfoMapper txRebateSecondInfoMapper;
    @Autowired
    private RebateTypeMapper rebateTypeMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private TxIndustryClassInfoMapper txIndustryClassInfoMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private TxRebateInsertSecondApprovalDetailMapper txRebateInsertSecondApprovalDetailMapper;
    @Autowired
    private TxRebateSecondInfoService txRebateSecondInfoService;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private JobFeignService jobFeignService;

    @Override
    public Boolean submitApproval(Long corporateId, String userId, AddTxRebateSecondApprovalReqVo addTxRebateSecondApprovalReqVo) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, 41L);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        if (addTxRebateSecondApprovalReqVo.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && addTxRebateSecondApprovalReqVo.getPublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (addTxRebateSecondApprovalReqVo.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && addTxRebateSecondApprovalReqVo.getPublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (addTxRebateSecondApprovalReqVo.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && addTxRebateSecondApprovalReqVo.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (addTxRebateSecondApprovalReqVo.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && addTxRebateSecondApprovalReqVo.getPrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 判断生效方式
        if (addTxRebateSecondApprovalReqVo.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(addTxRebateSecondApprovalReqVo.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        // 判断同一个客户，同一个代理商，同一个行业分类是否存在审批中或审批通过的返点，同时判断判断返点表是否存在生效中或待生效的返点
        if (txRebateSecondInfoMapper.countEffectiveStatus(addTxRebateSecondApprovalReqVo.getAgentId(), addTxRebateSecondApprovalReqVo.getIndustryClassId(), Arrays.asList(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode(), EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) > 0
                || txRebateInsertSecondApprovalDetailMapper.countApprovedAndPendingApprovals(addTxRebateSecondApprovalReqVo.getAgentId(), addTxRebateSecondApprovalReqVo.getIndustryClassId()) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在相同的生效中或待生效返点规则");
        }
        // 提交返点审批
        // 获取返点类型
        RebateType rebateType = rebateTypeMapper.selectById(addTxRebateSecondApprovalReqVo.getRebateTypeId());
        if (rebateType == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点类型不存在");
        }
        // 获取代理商名称
        AgentInfo agentInfo = agentInfoMapper.selectById(addTxRebateSecondApprovalReqVo.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "代理商信息不存在");
        }
        // 获取行业分类名称
        TxIndustryClassInfo industryClassInfo = txIndustryClassInfoMapper.selectById(addTxRebateSecondApprovalReqVo.getIndustryClassId());
        if (industryClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "行业分类信息不存在");
        }
        StringBuilder rebateInfoStr = new StringBuilder();
        rebateInfoStr.append("返点类型：").append(rebateType.getRebateTypeName()).append("\n")
                .append("代理商：").append(agentInfo.getAgentName()).append("\n")
                .append("行业分类：").append(industryClassInfo.getIndustryClassName()).append("\n")
                .append("对公政策：").append(addTxRebateSecondApprovalReqVo.getPublicPolicy().toString()).append("\n")
                .append("对公后返：").append(addTxRebateSecondApprovalReqVo.getPublicAfter().toString()).append("\n")
                .append("对私政策：").append(addTxRebateSecondApprovalReqVo.getPrivatePolicy().toString()).append("\n")
                .append("对私后返：").append(addTxRebateSecondApprovalReqVo.getPrivateAfter().toString()).append("\n")
                .append("\n\n");

        // 保存新增审批
        TxRebateInsertSecondApproval txRebateInsertSecondApproval = new TxRebateInsertSecondApproval();
        txRebateInsertSecondApproval.setCorporateId(corporateId);
        txRebateInsertSecondApproval.setAgentId(addTxRebateSecondApprovalReqVo.getAgentId());
        txRebateInsertSecondApproval.setApplicantId(userId);
        txRebateInsertSecondApproval.setEffectiveType(addTxRebateSecondApprovalReqVo.getEffectiveType());
        txRebateInsertSecondApproval.setEffectiveTime(addTxRebateSecondApprovalReqVo.getEffectiveTime());
        txRebateInsertSecondApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        txRebateInsertSecondApproval.setCreateBy(userId);
        txRebateInsertSecondApproval.setUpdateBy(userId);
        this.save(txRebateInsertSecondApproval);
        //调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", userId);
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
            } else if (itemJson.getString("name").equals("所属代理商")) {
                param.put("value", agentInfo.getAgentName());
            } else if (itemJson.getString("name").equals("生效时间")) {
                if (addTxRebateSecondApprovalReqVo.getEffectiveType() == 2) {
                    param.put("value", DateUtils.dateTimeToStr(addTxRebateSecondApprovalReqVo.getEffectiveTime()));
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
        txRebateInsertSecondApproval.setApprovalCode(approvalInstances.getData());
        TxRebateInsertSecondApprovalDetail txRebateInsertApprovalDetail = new TxRebateInsertSecondApprovalDetail();
        txRebateInsertApprovalDetail.setRebateInsertApprovalId(txRebateInsertSecondApproval.getId());
        txRebateInsertApprovalDetail.setRebateTypeId(addTxRebateSecondApprovalReqVo.getRebateTypeId());
        txRebateInsertApprovalDetail.setIndustryClassId(addTxRebateSecondApprovalReqVo.getIndustryClassId());
        txRebateInsertApprovalDetail.setPublicPolicy(addTxRebateSecondApprovalReqVo.getPublicPolicy());
        txRebateInsertApprovalDetail.setPublicAfter(addTxRebateSecondApprovalReqVo.getPublicAfter());
        txRebateInsertApprovalDetail.setPrivatePolicy(addTxRebateSecondApprovalReqVo.getPrivatePolicy());
        txRebateInsertApprovalDetail.setPrivateAfter(addTxRebateSecondApprovalReqVo.getPrivateAfter());
        txRebateInsertApprovalDetail.setCreateBy(userId);
        txRebateInsertApprovalDetail.setUpdateBy(userId);
        txRebateInsertSecondApprovalDetailMapper.insert(txRebateInsertApprovalDetail);
        return this.updateById(txRebateInsertSecondApproval);
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<TxRebateInsertSecondApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxRebateInsertSecondApproval::getApprovalCode, approvalCode);
        TxRebateInsertSecondApproval txRebateInsertSecondApproval = this.getOne(queryWrapper);
        if (txRebateInsertSecondApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        txRebateInsertSecondApproval.setApprovalStatusCode(approvalStatus);
        txRebateInsertSecondApproval.setUpdateTime(null);
        // 当审批通过且撤回时，忽略
        if (txRebateInsertSecondApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode()) && approvalStatus.equals(ApprovalStatusEnum.CANCELED_APPROVAL.getCode())) {
            return true;
        }
        // 非审批通过直接更新
        if (!approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            return this.updateById(txRebateInsertSecondApproval);
        }
        // 获取当前审批的详细信息
        LambdaQueryWrapper<TxRebateInsertSecondApprovalDetail> txRebateInsertApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        txRebateInsertApprovalDetailLambdaQueryWrapper.eq(TxRebateInsertSecondApprovalDetail::getRebateInsertApprovalId, txRebateInsertSecondApproval.getId());
        TxRebateInsertSecondApprovalDetail txRebateInsertApprovalDetail = txRebateInsertSecondApprovalDetailMapper.selectOne(txRebateInsertApprovalDetailLambdaQueryWrapper);
        // 判断生效方式
        boolean isEffective = txRebateInsertSecondApproval.getEffectiveType().equals(1) || txRebateInsertSecondApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        AddTxRebateSecondInfoReqVo addTxRebateSecondInfoReqVo = new AddTxRebateSecondInfoReqVo();
        addTxRebateSecondInfoReqVo.setAgentId(txRebateInsertSecondApproval.getAgentId());
        addTxRebateSecondInfoReqVo.setIndustryClassId(txRebateInsertApprovalDetail.getIndustryClassId());
        addTxRebateSecondInfoReqVo.setRebateTypeId(txRebateInsertApprovalDetail.getRebateTypeId());
        if (isEffective) {
            addTxRebateSecondInfoReqVo.setEffectiveTime(new Date());
            addTxRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
        } else {
            addTxRebateSecondInfoReqVo.setEffectiveTime(txRebateInsertSecondApproval.getEffectiveTime());
            addTxRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
        }
        addTxRebateSecondInfoReqVo.setPublicPolicy(txRebateInsertApprovalDetail.getPublicPolicy());
        addTxRebateSecondInfoReqVo.setPublicAfter(txRebateInsertApprovalDetail.getPublicAfter());
        addTxRebateSecondInfoReqVo.setPrivatePolicy(txRebateInsertApprovalDetail.getPrivatePolicy());
        addTxRebateSecondInfoReqVo.setPrivateAfter(txRebateInsertApprovalDetail.getPrivateAfter());
        addTxRebateSecondInfoReqVo.setCreatedBy(txRebateInsertSecondApproval.getApplicantId());
        TxRebateSecondInfo r = txRebateSecondInfoService.insert(addTxRebateSecondInfoReqVo);
        // 提交定时任务
        if (addTxRebateSecondInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(r.getId().toString());
            addSysJobReqVo.setJobName("txRebateSecondInfoUpdateInEffective");
            addSysJobReqVo.setJobGroup("base");
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.TxRebateSecondInfoUpdateInEffective");
            addSysJobReqVo.setStartTime(txRebateInsertSecondApproval.getEffectiveTime());
            addSysJobReqVo.setIsImmediate(1);
            addSysJobReqVo.setStatus(1);
            jobFeignService.insertJob(addSysJobReqVo);
        }
        return this.updateById(txRebateInsertSecondApproval);
    }

    @Override
    public Page<QueryTxRebateInsertSecondApprovalRespVo> findPage(Long corporateId, String approvalStatusCode, Long agentId, Integer pageIndex, Integer pageSize) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, agentId);
    }
}
