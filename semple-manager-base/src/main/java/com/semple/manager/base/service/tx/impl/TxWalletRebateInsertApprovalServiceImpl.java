package com.semple.manager.base.service.tx.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.tx.TxWalletInfo;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.bean.tx.TxWalletRebateInsertApproval;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.mapper.tx.TxWalletInfoMapper;
import com.semple.manager.base.mapper.tx.TxWalletRebateInfoMapper;
import com.semple.manager.base.mapper.tx.TxWalletRebateInsertApprovalMapper;
import com.semple.manager.base.service.tx.TxWalletRebateInfoService;
import com.semple.manager.base.service.tx.TxWalletRebateInsertApprovalService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.AddTxWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateInsertApprovalRespVo;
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
 * @author feilong
 * @date 2025年11月03日 14:51
 * @description
 */
@Slf4j
@Service
public class TxWalletRebateInsertApprovalServiceImpl extends ServiceImpl<TxWalletRebateInsertApprovalMapper, TxWalletRebateInsertApproval> implements TxWalletRebateInsertApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;

    @Autowired
    private RebateTypeMapper rebateTypeMapper;

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    @Autowired
    private TxWalletInfoMapper txWalletInfoMapper;

    @Autowired
    private TxWalletRebateInfoMapper txWalletRebateInfoMapper;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;

    @Autowired
    private TxWalletRebateInfoService txWalletRebateInfoService;

    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JobFeignService jobFeignService;

    @Override
    @Transactional
    public Boolean submit(Long corporateId, AddTxWalletRebateApprovalReqVo addTxWalletRebateApproval) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addTxWalletRebateApproval.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        if (addTxWalletRebateApproval.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && addTxWalletRebateApproval.getPublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (addTxWalletRebateApproval.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && addTxWalletRebateApproval.getPublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (addTxWalletRebateApproval.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && addTxWalletRebateApproval.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (addTxWalletRebateApproval.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && addTxWalletRebateApproval.getPrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }

        // 判断生效方式
        if (addTxWalletRebateApproval.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(addTxWalletRebateApproval.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        StringBuilder rebateInfoStr = new StringBuilder();
        // 通过客户id 代理商，账户分类，行业分类，系统标签判断是否存审批中或审批通过的返点，同时判断判断返点表是否存在生效中或待生效的返点

        // 获取返点类型
        RebateType rebateType = rebateTypeMapper.selectById(addTxWalletRebateApproval.getRebateTypeId());
        if (rebateType == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点类型不存在");
        }
        // 获取代理商名称
        AgentInfo agentInfo = agentInfoMapper.selectById(addTxWalletRebateApproval.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "代理商信息不存在");
        }
        // 获取用户钱包信息
        TxWalletInfo txWalletInfo = txWalletInfoMapper.selectById(addTxWalletRebateApproval.getWalletId());
        rebateInfoStr.append("返点类型：").append(rebateType.getRebateTypeName()).append("\n")
                .append("代理商：").append(agentInfo.getAgentName()).append("\n")
                .append("所属钱包：").append(txWalletInfo.getWalletName()).append("(").append(txWalletInfo.getWalletId()).append(")").append("\n")
                .append("对公政策：").append(addTxWalletRebateApproval.getPublicPolicy().toString()).append("\n")
                .append("对公后返：").append(addTxWalletRebateApproval.getPublicAfter().toString()).append("\n")
                .append("对私政策：").append(addTxWalletRebateApproval.getPrivatePolicy().toString()).append("\n")
                .append("对私后返：").append(addTxWalletRebateApproval.getPrivateAfter().toString()).append("\n")
                .append("\n\n");
        // 判断是否存在待生效的反点审批，存在即拦截
        LambdaQueryWrapper<TxWalletRebateInsertApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxWalletRebateInsertApproval::getApprovalStatusCode, "PENDING_APPROVAL")
                .eq(TxWalletRebateInsertApproval::getWalletId, txWalletInfo.getWalletId()).eq(TxWalletRebateInsertApproval::getDeleted, 1);
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的返点规则，请调整后再保存");
        }
        // 判断是否存在审批通过且返点信息表存在待生效或生效中的返点，存在即拦截
        LambdaQueryWrapper<TxWalletRebateInsertApproval> rebateInsertApprovalDetailMPJLambdaWrapper = new LambdaQueryWrapper<>();
        rebateInsertApprovalDetailMPJLambdaWrapper.eq(TxWalletRebateInsertApproval::getApprovalStatusCode, "APPROVED_APPROVAL")
                .eq(TxWalletRebateInsertApproval::getWalletId, txWalletInfo.getWalletId());
        LambdaQueryWrapper<TxWalletRebateInfo> rebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateInfoLambdaQueryWrapper.eq(TxWalletRebateInfo::getWalletId, txWalletInfo.getWalletId())
                .in(TxWalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (txWalletRebateInfoMapper.selectCount(rebateInfoLambdaQueryWrapper) > 0
                && this.count(rebateInsertApprovalDetailMPJLambdaWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的生效中或待生效返点规则");
        }
        // 创建审批
        TxWalletRebateInsertApproval txWalletRebateInsertApproval = new TxWalletRebateInsertApproval();
        txWalletRebateInsertApproval.setCorporateId(corporateId);
        txWalletRebateInsertApproval.setApprovalStatusCode("PENDING_APPROVAL");
        txWalletRebateInsertApproval.setCustId(addTxWalletRebateApproval.getCustId());
        txWalletRebateInsertApproval.setApplicantId(addTxWalletRebateApproval.getApplicantId());
        txWalletRebateInsertApproval.setEffectiveType(addTxWalletRebateApproval.getEffectiveType());
        txWalletRebateInsertApproval.setEffectiveTime(addTxWalletRebateApproval.getEffectiveTime());
        txWalletRebateInsertApproval.setWalletId(txWalletInfo.getWalletId());
        txWalletRebateInsertApproval.setRebateTypeId(addTxWalletRebateApproval.getRebateTypeId());
        txWalletRebateInsertApproval.setPublicPolicy(addTxWalletRebateApproval.getPublicPolicy());
        txWalletRebateInsertApproval.setPublicAfter(addTxWalletRebateApproval.getPublicAfter());
        txWalletRebateInsertApproval.setPrivatePolicy(addTxWalletRebateApproval.getPrivatePolicy());
        txWalletRebateInsertApproval.setPrivateAfter(addTxWalletRebateApproval.getPrivateAfter());
        txWalletRebateInsertApproval.setCreateBy(addTxWalletRebateApproval.getApplicantId());
        txWalletRebateInsertApproval.setUpdateBy(addTxWalletRebateApproval.getApplicantId());
        this.save(txWalletRebateInsertApproval);
        //调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(addTxWalletRebateApproval.getApplicantId());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", addTxWalletRebateApproval.getApplicantId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(addTxWalletRebateApproval.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", addTxWalletRebateApproval.getCustId());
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
                if (addTxWalletRebateApproval.getEffectiveType() == 2) {
                    param.put("value", DateUtils.dateTimeToStr(addTxWalletRebateApproval.getEffectiveTime()));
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
        txWalletRebateInsertApproval.setApprovalCode(approvalInstances.getData());
        return this.updateById(txWalletRebateInsertApproval);
    }

    @Override
    public Page<QueryTxWalletRebateInsertApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String custId) {
        Page<QueryTxWalletRebateInsertApprovalRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, custId);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }
        page.getRecords().forEach(x -> {
            x.setApprovalStatusDesc(ApprovalStatusEnum.getByCode(x.getApprovalStatusCode()).getValue());
        });
        return page;
    }

    @Override
    public Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<TxWalletRebateInsertApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxWalletRebateInsertApproval::getApprovalCode, approvalCode);
        TxWalletRebateInsertApproval txWalletRebateInsertApproval = this.getOne(queryWrapper);
        if (txWalletRebateInsertApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        if (txWalletRebateInsertApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            log.error("腾讯新增钱包返点审批已通过，请勿重复操作, approvalCode{}", approvalCode);
            return true;
        }
        txWalletRebateInsertApproval.setApprovalStatusCode(approvalStatus);
        txWalletRebateInsertApproval.setUpdateTime(null);
        // 非审批通过直接更新
        if (!approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            return this.updateById(txWalletRebateInsertApproval);
        }
        // 获取钱包信息
        TxWalletInfo txWalletInfo = txWalletInfoMapper.selectOne(new LambdaQueryWrapper<TxWalletInfo>().eq(TxWalletInfo::getWalletId, txWalletRebateInsertApproval.getWalletId()).eq(TxWalletInfo::getDeleted, 1));
        // 判断生效方式
        boolean isEffective = txWalletRebateInsertApproval.getEffectiveType().equals(1) || txWalletRebateInsertApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        AddWalletRebateInfoReqVo addWalletRebateInfoReqVo = new AddWalletRebateInfoReqVo();
        addWalletRebateInfoReqVo.setCustId(txWalletRebateInsertApproval.getCustId());
        addWalletRebateInfoReqVo.setAgentId(txWalletInfo.getAgentId());
        addWalletRebateInfoReqVo.setWalletId(txWalletRebateInsertApproval.getWalletId());
        log.info("新增钱包返点信息,txWalletRebateInsertApproval{}", txWalletRebateInsertApproval);
        addWalletRebateInfoReqVo.setRebateTypeId(txWalletRebateInsertApproval.getRebateTypeId());
        if (isEffective) {
            addWalletRebateInfoReqVo.setEffectiveTime(new Date());
            addWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
        } else {
            addWalletRebateInfoReqVo.setEffectiveTime(txWalletRebateInsertApproval.getEffectiveTime());
            addWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
        }
        addWalletRebateInfoReqVo.setPublicPolicy(txWalletRebateInsertApproval.getPublicPolicy());
        addWalletRebateInfoReqVo.setPublicAfter(txWalletRebateInsertApproval.getPublicAfter());
        addWalletRebateInfoReqVo.setPrivatePolicy(txWalletRebateInsertApproval.getPrivatePolicy());
        addWalletRebateInfoReqVo.setPrivateAfter(txWalletRebateInsertApproval.getPrivateAfter());
        addWalletRebateInfoReqVo.setCreatedBy(txWalletRebateInsertApproval.getApplicantId());
        TxWalletRebateInfo r = txWalletRebateInfoService.insert(addWalletRebateInfoReqVo);
        // 提交定时任务
        if (addWalletRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(r.getId().toString());
            addSysJobReqVo.setJobName("txWalletRebateInfoUpdateInEffective");
            addSysJobReqVo.setJobGroup("base");
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.tx.TxWalletRebateInfoUpdateInEffective");
            addSysJobReqVo.setStartTime(txWalletRebateInsertApproval.getEffectiveTime());
            addSysJobReqVo.setIsImmediate(1);
            addSysJobReqVo.setStatus(1);
            jobFeignService.insertJob(addSysJobReqVo);
        }
        return this.updateById(txWalletRebateInsertApproval);
    }
}
