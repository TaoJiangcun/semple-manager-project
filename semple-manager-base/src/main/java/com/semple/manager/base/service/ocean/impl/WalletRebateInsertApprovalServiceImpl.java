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
import com.semple.manager.base.service.ocean.WalletRebateInfoService;
import com.semple.manager.base.service.ocean.WalletRebateInsertApprovalService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryAddWalletRebateApprovalRespVo;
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
 * 钱包新增返点审批 服务实现类
 *
 * @author ZZW
 * @since 2025-03-05
 */
@Slf4j
@Service
public class WalletRebateInsertApprovalServiceImpl extends ServiceImpl<WalletRebateInsertApprovalMapper, WalletRebateInsertApproval> implements WalletRebateInsertApprovalService {

    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;

    @Autowired
    private RebateTypeMapper rebateTypeMapper;

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    @Autowired
    private WalletAcctInfoMapper walletAcctInfoMapper;

    @Autowired
    private WalletRebateInsertApprovalDetailMapper walletRebateInsertApprovalDetailMapper;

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
    private WalletRebateInfoMapper walletRebateInfoMapper;

    @Autowired
    private WalletRebateInfoService walletRebateInfoService;

    @Override
    @Transactional
    public Boolean addWalletRebateApproval(Long corporateId, AddWalletRebateApprovalReqVo addWalletRebateApproval) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addWalletRebateApproval.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        addWalletRebateApproval.getWalletRebateApprovalInfoReqVos().forEach(rebateApprovalInfo -> {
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
        if (addWalletRebateApproval.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(addWalletRebateApproval.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        StringBuilder rebateInfoStr = new StringBuilder();
        // 通过客户id 代理商，账户分类，行业分类，系统标签判断是否存审批中或审批通过的返点，同时判断判断返点表是否存在生效中或待生效的返点
        addWalletRebateApproval.getWalletRebateApprovalInfoReqVos().forEach(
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
                    // 获取用户钱包信息
                    WalletAcctInfo walletAcctInfo = walletAcctInfoMapper.selectById(rebateApprovalInfo.getWalletId());
                    rebateInfoStr.append("返点类型：").append(rebateType.getRebateTypeName()).append("\n")
                            .append("代理商：").append(agentInfo.getAgentName()).append("\n")
                            .append("所属钱包：").append(walletAcctInfo.getWalletName()).append("(").append(walletAcctInfo.getWalletId()).append(")").append("\n")
                            .append("对公政策：").append(rebateApprovalInfo.getPublicPolicy().toString()).append("\n")
                            .append("对公后返：").append(rebateApprovalInfo.getPublicAfter().toString()).append("\n")
                            .append("对私政策：").append(rebateApprovalInfo.getPrivatePolicy().toString()).append("\n")
                            .append("对私后返：").append(rebateApprovalInfo.getPrivateAfter().toString()).append("\n")
                            .append("\n\n");
                    // 判断是否存在待生效的反点审批，存在即拦截
                    QueryWrapper<RebateInsertApprovalDetail> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("t2.approval_status_code", "PENDING_APPROVAL")
                            .eq("t.wallet_id", rebateApprovalInfo.getWalletId());
                    if (walletRebateInsertApprovalDetailMapper.findCount(queryWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的返点规则，请调整后再保存");
                    }
                    // 判断是否存在审批通过且返点信息表存在待生效或生效中的返点，存在即拦截
                    QueryWrapper<RebateInsertApprovalDetail> rebateInsertApprovalDetailMPJLambdaWrapper = new QueryWrapper<>();
                    rebateInsertApprovalDetailMPJLambdaWrapper.eq("t2.approval_status_code", "APPROVED_APPROVAL")
                            .eq("t.wallet_id", rebateApprovalInfo.getWalletId());
                    LambdaQueryWrapper<WalletRebateInfo> rebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    rebateInfoLambdaQueryWrapper.eq(WalletRebateInfo::getWalletId, rebateApprovalInfo.getWalletId())
                            .in(WalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE", "IN_EFFECTIVE");
                    if (walletRebateInfoMapper.selectCount(rebateInfoLambdaQueryWrapper) > 0
                            && walletRebateInsertApprovalDetailMapper.findCount(rebateInsertApprovalDetailMPJLambdaWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的生效中或待生效返点规则");
                    }
                }
        );
        // 创建审批
        WalletRebateInsertApproval walletRebateInsertApproval = new WalletRebateInsertApproval();
        walletRebateInsertApproval.setCorporateId(corporateId);
        walletRebateInsertApproval.setApprovalStatusCode("PENDING_APPROVAL");
        walletRebateInsertApproval.setCustId(addWalletRebateApproval.getCustId());
        walletRebateInsertApproval.setApplicantId(addWalletRebateApproval.getApplicantId());
        walletRebateInsertApproval.setEffectiveType(addWalletRebateApproval.getEffectiveType());
        walletRebateInsertApproval.setEffectiveTime(addWalletRebateApproval.getEffectiveTime());
        walletRebateInsertApproval.setCreateBy(addWalletRebateApproval.getApplicantId());
        walletRebateInsertApproval.setUpdateBy(addWalletRebateApproval.getApplicantId());
        this.save(walletRebateInsertApproval);
        //调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(addWalletRebateApproval.getApplicantId());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", addWalletRebateApproval.getApplicantId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(addWalletRebateApproval.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", addWalletRebateApproval.getCustId());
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
                if (addWalletRebateApproval.getEffectiveType() == 2) {
                    param.put("value", DateUtils.dateTimeToStr(addWalletRebateApproval.getEffectiveTime()));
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
        walletRebateInsertApproval.setApprovalCode(approvalInstances.getData());
        // 保存审批详细信息
        List<WalletRebateInsertApprovalDetail> rebateInsertApprovalDetails = new ArrayList<>();
        addWalletRebateApproval.getWalletRebateApprovalInfoReqVos().forEach(
                rebateApprovalInfo -> {
                    WalletRebateInsertApprovalDetail rebateInsertApprovalDetail1 = new WalletRebateInsertApprovalDetail();
                    rebateInsertApprovalDetail1.setWalletRebateInsertApprovalId(walletRebateInsertApproval.getId());
                    rebateInsertApprovalDetail1.setAgentId(rebateApprovalInfo.getAgentId());
                    rebateInsertApprovalDetail1.setWalletId(Long.parseLong(rebateApprovalInfo.getWalletId()));
                    rebateInsertApprovalDetail1.setRebateTypeId(rebateApprovalInfo.getRebateTypeId());
                    rebateInsertApprovalDetail1.setPublicPolicy(rebateApprovalInfo.getPublicPolicy());
                    rebateInsertApprovalDetail1.setPublicAfter(rebateApprovalInfo.getPublicAfter());
                    rebateInsertApprovalDetail1.setPrivatePolicy(rebateApprovalInfo.getPrivatePolicy());
                    rebateInsertApprovalDetail1.setPrivateAfter(rebateApprovalInfo.getPrivateAfter());
                    rebateInsertApprovalDetail1.setCreateBy(addWalletRebateApproval.getApplicantId());
                    rebateInsertApprovalDetail1.setUpdateBy(addWalletRebateApproval.getApplicantId());
                    rebateInsertApprovalDetails.add(rebateInsertApprovalDetail1);
                }
        );
        walletRebateInsertApprovalDetailMapper.insert(rebateInsertApprovalDetails);
        return this.updateById(walletRebateInsertApproval);
    }

    @Override
    public Page<QueryAddWalletRebateApprovalRespVo> findAddPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long custId) {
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
        return baseMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), wrapper);
    }

    @Override
    public Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<WalletRebateInsertApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WalletRebateInsertApproval::getApprovalCode, approvalCode);
        WalletRebateInsertApproval walletRebateInsertApproval = this.getOne(queryWrapper);
        if (walletRebateInsertApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        walletRebateInsertApproval.setApprovalStatusCode(approvalStatus);
        walletRebateInsertApproval.setUpdateTime(null);
        // 非审批通过直接更新
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            return this.updateById(walletRebateInsertApproval);
        }
        // 获取当前审批的详细信息
        LambdaQueryWrapper<WalletRebateInsertApprovalDetail> walletRebateInsertApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        walletRebateInsertApprovalDetailLambdaQueryWrapper.eq(WalletRebateInsertApprovalDetail::getWalletRebateInsertApprovalId, walletRebateInsertApproval.getId());
        List<WalletRebateInsertApprovalDetail> rebateInsertApprovalDetailList = walletRebateInsertApprovalDetailMapper.selectList(walletRebateInsertApprovalDetailLambdaQueryWrapper);
        // 判断生效方式
        boolean isEffective = walletRebateInsertApproval.getEffectiveType().equals(1) || walletRebateInsertApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        rebateInsertApprovalDetailList.forEach(rebateInsertApprovalDetail -> {
            AddWalletRebateInfoReqVo addWalletRebateInfoReqVo = new AddWalletRebateInfoReqVo();
            addWalletRebateInfoReqVo.setCustId(walletRebateInsertApproval.getCustId());
            addWalletRebateInfoReqVo.setAgentId(rebateInsertApprovalDetail.getAgentId());
            addWalletRebateInfoReqVo.setWalletId(rebateInsertApprovalDetail.getWalletId());
            addWalletRebateInfoReqVo.setRebateTypeId(rebateInsertApprovalDetail.getRebateTypeId());
            if (isEffective) {
                addWalletRebateInfoReqVo.setEffectiveTime(new Date());
                addWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
            } else {
                addWalletRebateInfoReqVo.setEffectiveTime(walletRebateInsertApproval.getEffectiveTime());
                addWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
            }
            addWalletRebateInfoReqVo.setPublicPolicy(rebateInsertApprovalDetail.getPublicPolicy());
            addWalletRebateInfoReqVo.setPublicAfter(rebateInsertApprovalDetail.getPublicAfter());
            addWalletRebateInfoReqVo.setPrivatePolicy(rebateInsertApprovalDetail.getPrivatePolicy());
            addWalletRebateInfoReqVo.setPrivateAfter(rebateInsertApprovalDetail.getPrivateAfter());
            addWalletRebateInfoReqVo.setCreatedBy(walletRebateInsertApproval.getApplicantId());
            WalletRebateInfo r = walletRebateInfoService.insert(addWalletRebateInfoReqVo);
            // 提交定时任务
            if (addWalletRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                addSysJobReqVo.setJobId(r.getId().toString());
                addSysJobReqVo.setJobName("walletRebateInfoUpdateInEffective");
                addSysJobReqVo.setJobGroup("base");
                addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.WalletRebateInfoUpdateInEffective");
                addSysJobReqVo.setStartTime(walletRebateInsertApproval.getEffectiveTime());
                addSysJobReqVo.setIsImmediate(1);
                addSysJobReqVo.setStatus(1);
                jobFeignService.insertJob(addSysJobReqVo);
            }
        });
        return this.updateById(walletRebateInsertApproval);
    }
}
