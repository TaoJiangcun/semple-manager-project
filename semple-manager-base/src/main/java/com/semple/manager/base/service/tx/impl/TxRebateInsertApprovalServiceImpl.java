package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.tx.TxIndustryClassInfo;
import com.semple.manager.base.bean.tx.TxRebateInfo;
import com.semple.manager.base.bean.tx.TxRebateInsertApproval;
import com.semple.manager.base.bean.tx.TxRebateInsertApprovalDetail;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.mapper.tx.TxIndustryClassInfoMapper;
import com.semple.manager.base.mapper.tx.TxRebateInfoMapper;
import com.semple.manager.base.mapper.tx.TxRebateInsertApprovalDetailMapper;
import com.semple.manager.base.mapper.tx.TxRebateInsertApprovalMapper;
import com.semple.manager.base.service.tx.TxRebateInfoService;
import com.semple.manager.base.service.tx.TxRebateInsertApprovalService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.tx.AddTxRebateApprovalReqVo;
import com.semple.manager.base.vo.req.tx.AddTxRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInsertApprovalRespVo;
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
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年08月12日 10:35
 * @description
 */
@Slf4j
@Service
public class TxRebateInsertApprovalServiceImpl extends ServiceImpl<TxRebateInsertApprovalMapper, TxRebateInsertApproval> implements TxRebateInsertApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private TxRebateInsertApprovalDetailMapper txRebateInsertApprovalDetailMapper;
    @Autowired
    private TxRebateInfoMapper txRebateInfoMapper;
    @Autowired
    private TxRebateInfoService txRebateInfoService;
    @Autowired
    private TxIndustryClassInfoMapper txIndustryClassInfoMapper;
    @Autowired
    private RebateTypeMapper rebateTypeMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private JobFeignService jobFeignService;


    @Override
    @Transactional
    public Boolean submitApproval(Long corporateId, String userId, AddTxRebateApprovalReqVo addRebateApprovalReqVo) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addRebateApprovalReqVo.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        if (addRebateApprovalReqVo.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && addRebateApprovalReqVo.getPublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (addRebateApprovalReqVo.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && addRebateApprovalReqVo.getPublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (addRebateApprovalReqVo.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && addRebateApprovalReqVo.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (addRebateApprovalReqVo.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && addRebateApprovalReqVo.getPrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 判断生效方式
        if (addRebateApprovalReqVo.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(addRebateApprovalReqVo.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        // 判断同一个客户，同一个代理商，同一个行业分类是否存在审批中或审批通过的返点，同时判断判断返点表是否存在生效中或待生效的返点
        if (txRebateInfoMapper.countEffectiveStatus(addRebateApprovalReqVo.getAgentId(), addRebateApprovalReqVo.getIndustryClassId(), addRebateApprovalReqVo.getCustId(), Arrays.asList(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode(), EffectiveStatusEnum.IN_EFFECTIVE.getCode())) > 0
                || txRebateInsertApprovalDetailMapper.countApprovedAndPendingApprovals(addRebateApprovalReqVo.getAgentId(), addRebateApprovalReqVo.getIndustryClassId(), addRebateApprovalReqVo.getCustId()) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在相同的生效中或待生效返点规则");
        }
        // 提交返点审批
        // 获取返点类型
        RebateType rebateType = rebateTypeMapper.selectById(addRebateApprovalReqVo.getRebateTypeId());
        if (rebateType == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点类型不存在");
        }
        // 获取代理商名称
        AgentInfo agentInfo = agentInfoMapper.selectById(addRebateApprovalReqVo.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "代理商信息不存在");
        }
        // 获取行业分类名称
        TxIndustryClassInfo industryClassInfo = txIndustryClassInfoMapper.selectById(addRebateApprovalReqVo.getIndustryClassId());
        if (industryClassInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "行业分类信息不存在");
        }
        StringBuilder rebateInfoStr = new StringBuilder();
        rebateInfoStr.append("返点类型：").append(rebateType.getRebateTypeName()).append("\n")
                .append("代理商：").append(agentInfo.getAgentName()).append("\n")
                .append("行业分类：").append(industryClassInfo.getIndustryClassName()).append("\n")
                .append("对公政策：").append(addRebateApprovalReqVo.getPublicPolicy().toString()).append("\n")
                .append("对公后返：").append(addRebateApprovalReqVo.getPublicAfter().toString()).append("\n")
                .append("对私政策：").append(addRebateApprovalReqVo.getPrivatePolicy().toString()).append("\n")
                .append("对私后返：").append(addRebateApprovalReqVo.getPrivateAfter().toString()).append("\n")
                .append("\n\n");

        // 保存新增审批
        TxRebateInsertApproval txRebateInsertApproval = new TxRebateInsertApproval();
        txRebateInsertApproval.setCorporateId(corporateId);
        txRebateInsertApproval.setApplicantId(userId);
        txRebateInsertApproval.setCustId(addRebateApprovalReqVo.getCustId());
        txRebateInsertApproval.setEffectiveType(addRebateApprovalReqVo.getEffectiveType());
        txRebateInsertApproval.setEffectiveTime(addRebateApprovalReqVo.getEffectiveTime());
        txRebateInsertApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        txRebateInsertApproval.setCreateBy(userId);
        txRebateInsertApproval.setUpdateBy(userId);
        this.save(txRebateInsertApproval);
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
        txRebateInsertApproval.setApprovalCode(approvalInstances.getData());
        TxRebateInsertApprovalDetail txRebateInsertApprovalDetail = new TxRebateInsertApprovalDetail();
        txRebateInsertApprovalDetail.setRebateInsertApprovalId(txRebateInsertApproval.getId());
        txRebateInsertApprovalDetail.setRebateTypeId(addRebateApprovalReqVo.getRebateTypeId());
        txRebateInsertApprovalDetail.setAgentId(addRebateApprovalReqVo.getAgentId());
        txRebateInsertApprovalDetail.setIndustryClassId(addRebateApprovalReqVo.getIndustryClassId());
        txRebateInsertApprovalDetail.setPublicPolicy(addRebateApprovalReqVo.getPublicPolicy());
        txRebateInsertApprovalDetail.setPublicAfter(addRebateApprovalReqVo.getPublicAfter());
        txRebateInsertApprovalDetail.setPrivatePolicy(addRebateApprovalReqVo.getPrivatePolicy());
        txRebateInsertApprovalDetail.setPrivateAfter(addRebateApprovalReqVo.getPrivateAfter());
        txRebateInsertApprovalDetail.setCreateBy(userId);
        txRebateInsertApprovalDetail.setUpdateBy(userId);
        txRebateInsertApprovalDetailMapper.insert(txRebateInsertApprovalDetail);
        return this.updateById(txRebateInsertApproval);
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<TxRebateInsertApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxRebateInsertApproval::getApprovalCode, approvalCode);
        TxRebateInsertApproval txRebateInsertApproval = this.getOne(queryWrapper);
        if (txRebateInsertApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        txRebateInsertApproval.setApprovalStatusCode(approvalStatus);
        txRebateInsertApproval.setUpdateTime(null);
        // 当审批通过且撤回时，忽略
        if (txRebateInsertApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode()) && approvalStatus.equals(ApprovalStatusEnum.CANCELED_APPROVAL.getCode())) {
            return true;
        }
        // 非审批通过直接更新
        if (!approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            return this.updateById(txRebateInsertApproval);
        }
        // 获取当前审批的详细信息
        LambdaQueryWrapper<TxRebateInsertApprovalDetail> txRebateInsertApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        txRebateInsertApprovalDetailLambdaQueryWrapper.eq(TxRebateInsertApprovalDetail::getRebateInsertApprovalId, txRebateInsertApproval.getId());
        TxRebateInsertApprovalDetail txRebateInsertApprovalDetail = txRebateInsertApprovalDetailMapper.selectOne(txRebateInsertApprovalDetailLambdaQueryWrapper);
        // 判断生效方式
        boolean isEffective = txRebateInsertApproval.getEffectiveType().equals(1) || txRebateInsertApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        AddTxRebateInfoReqVo addTxRebateInfoReqVo = new AddTxRebateInfoReqVo();
        addTxRebateInfoReqVo.setCustId(txRebateInsertApproval.getCustId());
        addTxRebateInfoReqVo.setAgentId(txRebateInsertApprovalDetail.getAgentId());
        addTxRebateInfoReqVo.setIndustryClassId(txRebateInsertApprovalDetail.getIndustryClassId());
        addTxRebateInfoReqVo.setRebateTypeId(txRebateInsertApprovalDetail.getRebateTypeId());
        if (isEffective) {
            addTxRebateInfoReqVo.setEffectiveTime(new Date());
            addTxRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
        } else {
            addTxRebateInfoReqVo.setEffectiveTime(txRebateInsertApproval.getEffectiveTime());
            addTxRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
        }
        addTxRebateInfoReqVo.setPublicPolicy(txRebateInsertApprovalDetail.getPublicPolicy());
        addTxRebateInfoReqVo.setPublicAfter(txRebateInsertApprovalDetail.getPublicAfter());
        addTxRebateInfoReqVo.setPrivatePolicy(txRebateInsertApprovalDetail.getPrivatePolicy());
        addTxRebateInfoReqVo.setPrivateAfter(txRebateInsertApprovalDetail.getPrivateAfter());
        addTxRebateInfoReqVo.setCreatedBy(txRebateInsertApproval.getApplicantId());
        TxRebateInfo r = txRebateInfoService.insert(addTxRebateInfoReqVo);
        // 提交定时任务
        if (addTxRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(r.getId().toString());
            addSysJobReqVo.setJobName("txRebateInfoUpdateInEffective");
            addSysJobReqVo.setJobGroup("base");
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.TxRebateInfoUpdateInEffective");
            addSysJobReqVo.setStartTime(txRebateInsertApproval.getEffectiveTime());
            addSysJobReqVo.setIsImmediate(1);
            addSysJobReqVo.setStatus(1);
            jobFeignService.insertJob(addSysJobReqVo);
        }
        return this.updateById(txRebateInsertApproval);
    }

    @Override
    public Page<QueryTxRebateInsertApprovalRespVo> findPage(Long corporateId, String approvalStatusCode, String custId, Integer pageIndex, Integer pageSize) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, custId);
    }
}
