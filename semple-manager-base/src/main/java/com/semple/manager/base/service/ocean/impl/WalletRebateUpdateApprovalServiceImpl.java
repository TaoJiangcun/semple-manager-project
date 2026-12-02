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
import com.semple.manager.base.service.ocean.WalletRebateUpdateApprovalService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.UpdateWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateWalletRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.WalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.ocean.UpdateWalletRebateDetailPageRespVo;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 钱包返点更新申请 服务实现类
 *
 * @author ZZW
 * @since 2025-03-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WalletRebateUpdateApprovalServiceImpl extends ServiceImpl<WalletRebateUpdateApprovalMapper, WalletRebateUpdateApproval> implements WalletRebateUpdateApprovalService {

    private final WalletRebateUpdateApprovalDetailMapper walletRebateUpdateApprovalDetailMapper;

    private final WalletRebateInfoService walletRebateInfoService;

    private final ApprovalTemplateMapper approvalTemplateMapper;

    private final SysUserMapper sysUserMapper;

    private final RedisUtils redisUtils;

    private final JobFeignService jobFeignService;

    private final FeishuApprovalFeignService feishuApprovalFeignService;

    private final WalletAcctInfoMapper walletAcctInfoMapper;

    private final WalletRebateInfoMapper walletRebateInfoMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final CustomerInfoMapper customerInfoMapper;

    @Override
    public Boolean updateUpdateRebateApproval(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<WalletRebateUpdateApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WalletRebateUpdateApproval::getApprovalCode, approvalCode);
        WalletRebateUpdateApproval walletRebateUpdateApproval = this.getOne(queryWrapper);
        if (walletRebateUpdateApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        walletRebateUpdateApproval.setApprovalStatusCode(approvalStatus);
        walletRebateUpdateApproval.setUpdateTime(null);
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            // 审批不等于审批通过，更新审批状态
            this.updateById(walletRebateUpdateApproval);
            return true;
        }
        LambdaQueryWrapper<WalletRebateUpdateApprovalDetail> walletRebateUpdateApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        walletRebateUpdateApprovalDetailLambdaQueryWrapper.eq(WalletRebateUpdateApprovalDetail::getWalletRebateUpdateApprovalId, walletRebateUpdateApproval.getId());
        List<WalletRebateUpdateApprovalDetail> walletRebateUpdateApprovalDetails = walletRebateUpdateApprovalDetailMapper.selectList(walletRebateUpdateApprovalDetailLambdaQueryWrapper);
        walletRebateUpdateApprovalDetails.forEach(
                rebateUpdateApprovalDetail -> {
                    // 提交定时任务
                    //判断生效时间是否小于等钱时间2分钟，是则修改生效时间
                    boolean isEffect = false;
                    Calendar next2MINUTE = Calendar.getInstance();
                    next2MINUTE.add(Calendar.MINUTE, 20);
                    if (walletRebateUpdateApproval.getEffectiveTime().before(next2MINUTE.getTime())) {
                        isEffect = true;
                    }
                    // 获取被修改的返点信息
                    WalletRebateInfo walletRebateInfo = walletRebateInfoService.getById(rebateUpdateApprovalDetail.getWalletRebateInfoId());
                    if (walletRebateInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"返点信息不存在");
                    }
                    UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo = new UpdateWalletRebateInfoReqVo();
                    updateWalletRebateInfoReqVo.setCustId(walletRebateInfo.getCustId());
                    updateWalletRebateInfoReqVo.setAgentId(walletRebateInfo.getAgentId());
                    updateWalletRebateInfoReqVo.setWalletId(walletRebateInfo.getWalletId());
                    updateWalletRebateInfoReqVo.setRebateTypeId(walletRebateInfo.getRebateTypeId());
                    if (isEffect) {
                        updateWalletRebateInfoReqVo.setEffectiveTime(new Date());
                        updateWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
                    } else {
                        updateWalletRebateInfoReqVo.setEffectiveTime(walletRebateUpdateApproval.getEffectiveTime());
                        updateWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
                    }
                    updateWalletRebateInfoReqVo.setPublicPolicy(walletRebateUpdateApproval.getPublicPolicy());
                    updateWalletRebateInfoReqVo.setPublicAfter(walletRebateUpdateApproval.getPublicAfter());
                    updateWalletRebateInfoReqVo.setPrivatePolicy(walletRebateUpdateApproval.getPrivatePolicy());
                    updateWalletRebateInfoReqVo.setPrivateAfter(walletRebateUpdateApproval.getPrivateAfter());
                    updateWalletRebateInfoReqVo.setUpdateBy(walletRebateUpdateApproval.getApplicantId());
                    Long insertRebateId = walletRebateInfoService.update(updateWalletRebateInfoReqVo);
                    if (insertRebateId == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "更新返点失败");
                    }
                    if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                        addSysJobReqVo.setJobId(insertRebateId.toString());
                        addSysJobReqVo.setJobName("walletRebateInfoUpdateInEffective");
                        addSysJobReqVo.setJobGroup("base");
                        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.WalletRebateInfoUpdateInEffective");
                        addSysJobReqVo.setStartTime(walletRebateUpdateApproval.getEffectiveTime());
                        addSysJobReqVo.setIsImmediate(1);
                        addSysJobReqVo.setStatus(1);
                        jobFeignService.insertJob(addSysJobReqVo);
                    }

                }
        );
        return this.updateById(walletRebateUpdateApproval);
    }

    @Override
    @Transactional
    public Boolean updateRebateApproval(Long corporateId, UpdateWalletRebateApprovalReqVo updateWalletRebateApproval) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, updateWalletRebateApproval.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 判断更新后的返点小数位是否在2位以内
        if (updateWalletRebateApproval.getUpdatePublicPolicy().compareTo(BigDecimal.ZERO) > 0 && updateWalletRebateApproval.getUpdatePublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (updateWalletRebateApproval.getUpdatePublicAfter().compareTo(BigDecimal.ZERO) > 0 && updateWalletRebateApproval.getUpdatePublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (updateWalletRebateApproval.getUpdatePrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && updateWalletRebateApproval.getUpdatePrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (updateWalletRebateApproval.getUpdatePrivateAfter().compareTo(BigDecimal.ZERO) > 0 && updateWalletRebateApproval.getUpdatePrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 判断生效时间是否大于今天
        LocalDate effectiveTime = DateUtils.dateToLocalDate(updateWalletRebateApproval.getEffectiveTime());
        if (effectiveTime.isBefore(LocalDate.now())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
        }
        if (CollectionUtils.isEmpty(updateWalletRebateApproval.getWalletRebateInfoList())){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "钱包更新返点信息列表不能为空");
        }
        // 判断返点是否提交重复
        Set<Long> set = new HashSet<>(updateWalletRebateApproval.getWalletRebateInfoList());
        if (set.size() != updateWalletRebateApproval.getWalletRebateInfoList().size()) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的修改提交");
        }
        // 判断更新的返点是否存在审批中，待生效状态的
        List<WalletRebateInfo> walletRebateInfos = walletRebateInfoService.listByIds(updateWalletRebateApproval.getWalletRebateInfoList());
        walletRebateInfos.forEach(
                walletRebateInfo -> {
                    // 判断返点是否存在审批中的状态,
                    QueryWrapper<WalletRebateUpdateApprovalDetail> walletRebateUpdateApprovalDetailQueryWrapper = new QueryWrapper<>();
                    walletRebateUpdateApprovalDetailQueryWrapper.eq("t2.approval_status_code", "PENDING_APPROVAL")
                            .eq("wallet_rebate_info.wallet_id", walletRebateInfo.getWalletId())
                            .eq("wallet_rebate_info.deleted", 1);
                    if (walletRebateUpdateApprovalDetailMapper.findCount(walletRebateUpdateApprovalDetailQueryWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在审批中的相同返点，更新失败");
                    }
                    // 判断返点是否存在待生效状态
                    LambdaQueryWrapper<WalletRebateInfo> walletRebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    walletRebateInfoLambdaQueryWrapper
                            .eq(WalletRebateInfo::getWalletId, walletRebateInfo.getWalletId())
                            .eq(WalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                            .ne(WalletRebateInfo::getId, walletRebateInfo.getId())
                            .eq(WalletRebateInfo::getDeleted, 1);
                    if (walletRebateInfoService.count(walletRebateInfoLambdaQueryWrapper) > 0L) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在待生效的相同返点，更新失败");
                    }
                }
        );
        // 创建审批
        WalletRebateUpdateApproval walletRebateUpdateApproval = new WalletRebateUpdateApproval();
        walletRebateUpdateApproval.setCorporateId(corporateId);
        walletRebateUpdateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        walletRebateUpdateApproval.setApplicantId(updateWalletRebateApproval.getApplicantId());
        walletRebateUpdateApproval.setEffectiveTime(updateWalletRebateApproval.getEffectiveTime());
        walletRebateUpdateApproval.setPublicPolicy(updateWalletRebateApproval.getUpdatePublicPolicy());
        walletRebateUpdateApproval.setPublicAfter(updateWalletRebateApproval.getUpdatePublicAfter());
        walletRebateUpdateApproval.setPrivatePolicy(updateWalletRebateApproval.getUpdatePrivatePolicy());
        walletRebateUpdateApproval.setPrivateAfter(updateWalletRebateApproval.getUpdatePrivateAfter());
        walletRebateUpdateApproval.setCreateBy(updateWalletRebateApproval.getApplicantId());
        walletRebateUpdateApproval.setUpdateBy(updateWalletRebateApproval.getApplicantId());
        this.save(walletRebateUpdateApproval);
        // 调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "租户token获取失败");
        }
        // 获取申请人信息
        SysUser sysUser = sysUserMapper.selectById(updateWalletRebateApproval.getApplicantId());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", updateWalletRebateApproval.getApplicantId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        QueryWrapper<WalletRebateInfo> rebateInfoQueryWrapper = new QueryWrapper<>();
        rebateInfoQueryWrapper.in("t.id", updateWalletRebateApproval.getWalletRebateInfoList());
        List<WalletRebateInfoRespVo> walletRebateInfoRespVos = walletRebateInfoService.findList(rebateInfoQueryWrapper);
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
                        param.put("value", DateUtils.dateTimeToStr(updateWalletRebateApproval.getEffectiveTime()));
                    } else if (itemJson.getString("name").equals("对公政策")) {
                        param.put("value", updateWalletRebateApproval.getUpdatePublicPolicy().toString());
                    } else if (itemJson.getString("name").equals("对私政策")) {
                        param.put("value", updateWalletRebateApproval.getUpdatePrivatePolicy().toString());
                    } else if (itemJson.getString("name").equals("对公后返")) {
                        param.put("value", updateWalletRebateApproval.getUpdatePublicAfter().toString());
                    } else if (itemJson.getString("name").equals("对私后返")) {
                        param.put("value", updateWalletRebateApproval.getUpdatePrivateAfter().toString());
                    } else if (itemJson.getString("name").equals("明细")) {
                        List<List<JSONObject>> detail = new ArrayList<>();
                        walletRebateInfoRespVos.forEach(
                                rebateInfoRespVo -> {
                                    List<JSONObject> rebateInfoDetailJsons = new ArrayList<>();
                                    JSONArray children = itemJson.getJSONArray("children");
                                    children.forEach(
                                            child -> {
                                                JSONObject childJson = (JSONObject) child;
                                                JSONObject paramChild = new JSONObject();
                                                paramChild.put("id", childJson.getString("id"));
                                                paramChild.put("type", childJson.getString("type"));
                                                if (childJson.getString("name").equals("所属客户")) {
                                                    paramChild.put("value", rebateInfoRespVo.getCustName());
                                                } else if (childJson.getString("name").equals("返点类型")){
                                                    paramChild.put("value", rebateInfoRespVo.getRebateTypeName());
                                                } else if (childJson.getString("name").equals("代理商")){
                                                    paramChild.put("value", rebateInfoRespVo.getAgentName());
                                                }  else if (childJson.getString("name").equals("钱包账户")){
                                                    paramChild.put("value", rebateInfoRespVo.getOriginalWalletId().toString());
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
        walletRebateUpdateApproval.setApprovalCode(approvalInstances.getData());
        // 保存审批详细信息
        List<WalletRebateUpdateApprovalDetail> walletRebateUpdateApprovalDetails = new ArrayList<>();
        walletRebateInfos.forEach(
                walletRebateInfo -> {
                    WalletRebateUpdateApprovalDetail rebateUpdateApprovalDetail1 = new WalletRebateUpdateApprovalDetail();
                    rebateUpdateApprovalDetail1.setWalletRebateUpdateApprovalId(walletRebateUpdateApproval.getId());
                    rebateUpdateApprovalDetail1.setWalletRebateInfoId(walletRebateInfo.getId());
                    rebateUpdateApprovalDetail1.setCreateBy(updateWalletRebateApproval.getApplicantId());
                    rebateUpdateApprovalDetail1.setUpdateBy(updateWalletRebateApproval.getApplicantId());
                    walletRebateUpdateApprovalDetails.add(rebateUpdateApprovalDetail1);
                }
        );
        walletRebateUpdateApprovalDetailMapper.insert(walletRebateUpdateApprovalDetails);
        return this.updateById(walletRebateUpdateApproval);
    }

    @Override
    public Page<QueryUpdateWalletRebateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<WalletRebateUpdateApproval> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .in("t.corporate_id", corporateId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(approvalStatusCode)) {
            queryWrapper.eq("t.approval_status_code", approvalStatusCode);
        }
        // 添加创建人搜索条件
        if (applicantId != null && applicantId > 0L) {
            queryWrapper.eq("t.applicant_id", applicantId);
        }


        Page<QueryUpdateWalletRebateApprovalRespVo> page = baseMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);

        List<Long> ids = page.getRecords().stream().map(QueryUpdateWalletRebateApprovalRespVo::getId).distinct().collect(Collectors.toList());
        Map<Long, Long> walletCountMap = walletRebateUpdateApprovalDetailMapper.selectList(new LambdaQueryWrapper<WalletRebateUpdateApprovalDetail>().in(WalletRebateUpdateApprovalDetail::getWalletRebateUpdateApprovalId, ids)).stream().collect(Collectors.groupingBy(WalletRebateUpdateApprovalDetail::getWalletRebateUpdateApprovalId, Collectors.counting()));

        page.getRecords().forEach(x -> x.setWalletCount(walletCountMap.getOrDefault(x.getId(), 0L).intValue()));
        return page;
    }

    @Override
    public Page<UpdateWalletRebateDetailPageRespVo> findDetailPage(Long corporateId, Integer pageIndex, Integer pageSize, Long id) {

        Page<WalletRebateUpdateApprovalDetail> detailPage = walletRebateUpdateApprovalDetailMapper.selectPage(new Page<>(pageIndex, pageSize), new LambdaQueryWrapper<WalletRebateUpdateApprovalDetail>().select(WalletRebateUpdateApprovalDetail::getWalletRebateInfoId).eq(WalletRebateUpdateApprovalDetail::getWalletRebateUpdateApprovalId, id));
        if (CollectionUtils.isEmpty(detailPage.getRecords())) {
            return new Page<>(pageIndex, pageIndex);
        }

        WalletRebateUpdateApproval walletRebateUpdateApproval = baseMapper.selectById(id);

        //钱包返点id
        List<Long> walletRebateInfoIds = detailPage.getRecords().stream().map(WalletRebateUpdateApprovalDetail::getWalletRebateInfoId).collect(Collectors.toList());

        //钱包id
        List<Long> walletIds = walletRebateInfoService.listByIds(walletRebateInfoIds).stream().map(WalletRebateInfo::getWalletId).distinct().collect(Collectors.toList());

        //钱包列表
        List<WalletAcctInfo> walletAcctInfoList = walletAcctInfoMapper.selectBatchIds(walletIds);

        //客户信息
        List<String> custIds = walletAcctInfoList.stream().map(WalletAcctInfo::getCustId).distinct().collect(Collectors.toList());
        Map<String, String> custNameMap = customerInfoMapper.selectBatchIds(custIds).stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));

        //代理商信息
        List<Long> agentIds = walletAcctInfoList.stream().map(WalletAcctInfo::getAgentId).distinct().collect(Collectors.toList());
        Map<Long, String> agentMap = agentInfoMapper.selectBatchIds(agentIds).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName));

        //钱包对应返点
        Map<Long, WalletRebateInfo> walletRebateMap = walletRebateInfoMapper.findLastHistoryByWalletIds(walletIds, walletRebateUpdateApproval.getCreateTime()).stream().collect(Collectors.toMap(WalletRebateInfo::getWalletId, Function.identity()));

        List<UpdateWalletRebateDetailPageRespVo> list = new ArrayList<>();
        UpdateWalletRebateDetailPageRespVo record = null;
        WalletRebateInfo walletRebateInfo = null;
        for (WalletAcctInfo walletAcctInfo : walletAcctInfoList) {
            record = new UpdateWalletRebateDetailPageRespVo();
            walletRebateInfo = walletRebateMap.get(walletAcctInfo.getId());
            record.setId(walletAcctInfo.getId());
            record.setCustId(walletAcctInfo.getCustId());
            record.setCustName(custNameMap.get(walletAcctInfo.getCustId()));
            record.setWalletName(walletAcctInfo.getWalletName());
            record.setPublicPolicy(walletRebateInfo.getPublicPolicy());
            record.setPublicAfter(walletRebateInfo.getPublicAfter());
            record.setPrivatePolicy(walletRebateInfo.getPrivatePolicy());
            record.setPrivateAfter(walletRebateInfo.getPrivateAfter());
            record.setAgentName(agentMap.get(walletAcctInfo.getAgentId()));
            record.setBusinessLinesStr(walletAcctInfo.getBusinessLines());
            record.setBusinessLines(this.buildBusinessLines(walletAcctInfo.getBusinessLines()));
            list.add(record);
        }

        Page<UpdateWalletRebateDetailPageRespVo> page = new Page<>(pageIndex, pageIndex);
        page.setTotal(detailPage.getTotal());
        page.setRecords(list);
        return page;
    }

    public List<String> buildBusinessLines(String businessLinesStr) {
        JSONArray businessLinesJA = new JSONArray(businessLinesStr);
        List<String> businessLines = new ArrayList<>();
        for (int i = 0; i < businessLinesJA.length(); i++) {
            if (businessLinesJA.getString(i).equals("AD")) {
                businessLines.add("巨量广告");
            } else if (businessLinesJA.getString(i).equals("ECP")) {
                businessLines.add("巨量千川");
            } else if (businessLinesJA.getString(i).equals("LOCAL_ADS")) {
                businessLines.add("巨量本地推");
            }
        }
        return businessLines;
    }

}
