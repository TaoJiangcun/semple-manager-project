/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.WalletSecondRebateInfoService;
import com.semple.manager.base.service.ocean.WalletSecondRebateInsertApprovalService;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 巨量二代钱包新增返点审批 服务实现类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WalletSecondRebateInsertApprovalServiceImpl extends ServiceImpl<WalletSecondRebateInsertApprovalMapper, WalletSecondRebateInsertApproval> implements WalletSecondRebateInsertApprovalService {

    private final ApprovalTemplateMapper approvalTemplateMapper;

    private final RebateTypeMapper rebateTypeMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final WalletSecondAcctInfoMapper walletSecondAcctInfoMapper;

    private final WalletSecondRebateInfoMapper walletSecondRebateInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final WalletSecondRebateInfoService walletSecondRebateInfoService;

    private final FeishuApprovalFeignService feishuApprovalFeignService;

    private final RedisUtils redisUtils;

    private final SysUserMapper sysUserMapper;

    private final JobFeignService jobFeignService;

    @Override
    public Boolean submit(Long corporateId, AddTxWalletRebateApprovalReqVo addTxWalletRebateApproval) {
        // 判断审批模版是否存在
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(new LambdaQueryWrapper<ApprovalTemplate>()
                .eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addTxWalletRebateApproval.getApprovalType()));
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
        WalletSecondAcctInfo walletSecondAcctInfo = walletSecondAcctInfoMapper.selectById(addTxWalletRebateApproval.getWalletId());
        rebateInfoStr.append("返点类型：").append(rebateType.getRebateTypeName()).append("\n")
                .append("代理商：").append(agentInfo.getAgentName()).append("\n")
                .append("所属钱包：").append(walletSecondAcctInfo.getWalletName()).append("(").append(walletSecondAcctInfo.getWalletId()).append(")").append("\n")
                .append("对公政策：").append(addTxWalletRebateApproval.getPublicPolicy().toString()).append("\n")
                .append("对公后返：").append(addTxWalletRebateApproval.getPublicAfter().toString()).append("\n")
                .append("对私政策：").append(addTxWalletRebateApproval.getPrivatePolicy().toString()).append("\n")
                .append("对私后返：").append(addTxWalletRebateApproval.getPrivateAfter().toString()).append("\n")
                .append("\n\n");
        // 判断是否存在待生效的反点审批，存在即拦截
        LambdaQueryWrapper<WalletSecondRebateInsertApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WalletSecondRebateInsertApproval::getApprovalStatusCode, "PENDING_APPROVAL")
                .eq(WalletSecondRebateInsertApproval::getWalletId, walletSecondAcctInfo.getWalletId());
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的返点规则，请调整后再保存");
        }
        // 判断是否存在审批通过且返点信息表存在待生效或生效中的返点，存在即拦截
        LambdaQueryWrapper<WalletSecondRebateInsertApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WalletSecondRebateInsertApproval::getApprovalStatusCode, "APPROVED_APPROVAL")
                .eq(WalletSecondRebateInsertApproval::getWalletId, walletSecondAcctInfo.getWalletId());

        Long count = walletSecondRebateInfoMapper.selectCount(new LambdaQueryWrapper<WalletSecondRebateInfo>()
                .eq(WalletSecondRebateInfo::getWalletId, walletSecondAcctInfo.getWalletId())
                .in(WalletSecondRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE"));
        if (count > 0 && this.count(wrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的生效中或待生效返点规则");
        }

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
        // 创建审批
        WalletSecondRebateInsertApproval walletSecondRebateInsertApproval = new WalletSecondRebateInsertApproval();
        walletSecondRebateInsertApproval.setCorporateId(corporateId);
        walletSecondRebateInsertApproval.setApprovalStatusCode("PENDING_APPROVAL");
        walletSecondRebateInsertApproval.setCustId(addTxWalletRebateApproval.getCustId());
        walletSecondRebateInsertApproval.setApplicantId(addTxWalletRebateApproval.getApplicantId());
        walletSecondRebateInsertApproval.setEffectiveType(addTxWalletRebateApproval.getEffectiveType());
        walletSecondRebateInsertApproval.setEffectiveTime(addTxWalletRebateApproval.getEffectiveTime());
        walletSecondRebateInsertApproval.setApprovalCode(approvalInstances.getData());
        walletSecondRebateInsertApproval.setWalletId(walletSecondAcctInfo.getWalletId());
        walletSecondRebateInsertApproval.setRebateTypeId(addTxWalletRebateApproval.getRebateTypeId());
        walletSecondRebateInsertApproval.setPublicPolicy(addTxWalletRebateApproval.getPublicPolicy());
        walletSecondRebateInsertApproval.setPublicAfter(addTxWalletRebateApproval.getPublicAfter());
        walletSecondRebateInsertApproval.setPrivatePolicy(addTxWalletRebateApproval.getPrivatePolicy());
        walletSecondRebateInsertApproval.setPrivateAfter(addTxWalletRebateApproval.getPrivateAfter());
        walletSecondRebateInsertApproval.setCreateBy(addTxWalletRebateApproval.getApplicantId());
        walletSecondRebateInsertApproval.setUpdateBy(addTxWalletRebateApproval.getApplicantId());
        if (!this.save(walletSecondRebateInsertApproval)) {
            log.error("创建钱包返点审批失败，walletRebateInsertApproval={}", walletSecondRebateInsertApproval);
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return true;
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
        WalletSecondRebateInsertApproval walletSecondRebateInsertApproval = this.getOne(new LambdaQueryWrapper<WalletSecondRebateInsertApproval>().eq(WalletSecondRebateInsertApproval::getApprovalCode, approvalCode));
        if (walletSecondRebateInsertApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        if (walletSecondRebateInsertApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            log.error("腾讯新增钱包返点审批已通过，请勿重复操作, approvalCode{}", approvalCode);
            return true;
        }
        walletSecondRebateInsertApproval.setApprovalStatusCode(approvalStatus);
        walletSecondRebateInsertApproval.setUpdateTime(null);
        // 非审批通过直接更新
        if (!approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            return this.updateById(walletSecondRebateInsertApproval);
        }
        // 获取钱包信息
        WalletSecondAcctInfo walletSecondAcctInfo = walletSecondAcctInfoMapper.selectOne(new LambdaQueryWrapper<WalletSecondAcctInfo>().eq(WalletSecondAcctInfo::getWalletId, walletSecondRebateInsertApproval.getWalletId()));
        // 判断生效方式
        boolean isEffective = walletSecondRebateInsertApproval.getEffectiveType().equals(1) || walletSecondRebateInsertApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        AddWalletRebateInfoReqVo addWalletRebateInfoReqVo = new AddWalletRebateInfoReqVo();
        addWalletRebateInfoReqVo.setCustId(walletSecondRebateInsertApproval.getCustId());
        addWalletRebateInfoReqVo.setAgentId(walletSecondAcctInfo.getAgentId());
        addWalletRebateInfoReqVo.setWalletId(walletSecondRebateInsertApproval.getWalletId());
        log.info("新增钱包返点信息,walletSecondRebateInsertApproval{}", walletSecondRebateInsertApproval);
        addWalletRebateInfoReqVo.setRebateTypeId(walletSecondRebateInsertApproval.getRebateTypeId());
        if (isEffective) {
            addWalletRebateInfoReqVo.setEffectiveTime(new Date());
            addWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
        } else {
            addWalletRebateInfoReqVo.setEffectiveTime(walletSecondRebateInsertApproval.getEffectiveTime());
            addWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
        }
        addWalletRebateInfoReqVo.setPublicPolicy(walletSecondRebateInsertApproval.getPublicPolicy());
        addWalletRebateInfoReqVo.setPublicAfter(walletSecondRebateInsertApproval.getPublicAfter());
        addWalletRebateInfoReqVo.setPrivatePolicy(walletSecondRebateInsertApproval.getPrivatePolicy());
        addWalletRebateInfoReqVo.setPrivateAfter(walletSecondRebateInsertApproval.getPrivateAfter());
        addWalletRebateInfoReqVo.setCreatedBy(walletSecondRebateInsertApproval.getApplicantId());
        WalletSecondRebateInfo r = walletSecondRebateInfoService.insert(addWalletRebateInfoReqVo);
        // 提交定时任务
        if (addWalletRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
            AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
            addSysJobReqVo.setJobId(r.getId().toString());
            addSysJobReqVo.setJobName("walletSecondRebateUpdateInEffective");
            addSysJobReqVo.setJobGroup("base");
            addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.WalletSecondRebateUpdateInEffective");
            addSysJobReqVo.setStartTime(walletSecondRebateInsertApproval.getEffectiveTime());
            addSysJobReqVo.setIsImmediate(1);
            addSysJobReqVo.setStatus(1);
            jobFeignService.insertJob(addSysJobReqVo);
        }
        return this.updateById(walletSecondRebateInsertApproval);
    }
}
