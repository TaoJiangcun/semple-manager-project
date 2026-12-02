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
import com.semple.manager.base.service.ocean.WalletSecondRebateUpdateApprovalService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.UpdateWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateUpdateApprovalRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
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
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 巨量二代钱包返点更新申请 服务实现类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WalletSecondRebateUpdateApprovalServiceImpl extends ServiceImpl<WalletSecondRebateUpdateApprovalMapper, WalletSecondRebateUpdateApproval> implements WalletSecondRebateUpdateApprovalService {

    private final ApprovalTemplateMapper approvalTemplateMapper;

    private final WalletSecondRebateInfoService walletSecondRebateInfoService;

    private final WalletSecondRebateUpdateApprovalDetailMapper walletSecondRebateUpdateApprovalDetailMapper;

    private final SysUserMapper sysUserMapper;

    private final FeishuApprovalFeignService feishuApprovalFeignService;

    private final JobFeignService jobFeignService;

    private final RedisUtils redisUtils;

    private final WalletSecondRebateInfoMapper walletSecondRebateInfoMapper;

    private final WalletSecondAcctInfoMapper walletSecondAcctInfoMapper;

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        WalletSecondRebateUpdateApproval walletSecondRebateUpdateApproval = this.getOne(new LambdaQueryWrapper<WalletSecondRebateUpdateApproval>().eq(WalletSecondRebateUpdateApproval::getApprovalCode, approvalCode));
        if (walletSecondRebateUpdateApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        if (walletSecondRebateUpdateApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            log.error("腾讯更新钱包返点审批已通过，请勿重复操作, approvalCode{}", approvalCode);
            return false;
        }
        walletSecondRebateUpdateApproval.setApprovalStatusCode(approvalStatus);
        walletSecondRebateUpdateApproval.setUpdateTime(null);
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            // 审批不等于审批通过，更新审批状态
            return this.updateById(walletSecondRebateUpdateApproval);
        }
        List<WalletSecondRebateUpdateApprovalDetail> walletSecondRebateUpdateApprovalDetails = walletSecondRebateUpdateApprovalDetailMapper.selectList(new LambdaQueryWrapper<WalletSecondRebateUpdateApprovalDetail>()
                .eq(WalletSecondRebateUpdateApprovalDetail::getWalletRebateUpdateApprovalId, walletSecondRebateUpdateApproval.getId()));

        walletSecondRebateUpdateApprovalDetails.forEach(
                walletSecondRebateUpdateApprovalDetail -> {
                    // 提交定时任务
                    //判断生效时间是否小于等钱时间2分钟，是则修改生效时间
                    boolean isEffect = false;
                    Calendar next2MINUTE = Calendar.getInstance();
                    next2MINUTE.add(Calendar.MINUTE, 20);
                    if (walletSecondRebateUpdateApproval.getEffectiveTime().before(next2MINUTE.getTime())) {
                        isEffect = true;
                    }
                    // 获取被修改的返点信息
                    WalletSecondRebateInfo walletSecondRebateInfo = walletSecondRebateInfoService.getById(walletSecondRebateUpdateApprovalDetail.getWalletRebateInfoId());
                    if (walletSecondRebateInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点信息不存在");
                    }
                    UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo = new UpdateWalletRebateInfoReqVo();
                    updateWalletRebateInfoReqVo.setCustId(walletSecondRebateInfo.getCustId());
                    updateWalletRebateInfoReqVo.setAgentId(walletSecondRebateInfo.getAgentId());
                    updateWalletRebateInfoReqVo.setWalletId(walletSecondRebateInfo.getWalletId());
                    updateWalletRebateInfoReqVo.setRebateTypeId(walletSecondRebateInfo.getRebateTypeId());
                    if (isEffect) {
                        updateWalletRebateInfoReqVo.setEffectiveTime(new Date());
                        updateWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
                    } else {
                        updateWalletRebateInfoReqVo.setEffectiveTime(walletSecondRebateUpdateApproval.getEffectiveTime());
                        updateWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
                    }
                    updateWalletRebateInfoReqVo.setPublicPolicy(walletSecondRebateUpdateApproval.getPublicPolicy());
                    updateWalletRebateInfoReqVo.setPublicAfter(walletSecondRebateUpdateApproval.getPublicAfter());
                    updateWalletRebateInfoReqVo.setPrivatePolicy(walletSecondRebateUpdateApproval.getPrivatePolicy());
                    updateWalletRebateInfoReqVo.setPrivateAfter(walletSecondRebateUpdateApproval.getPrivateAfter());
                    updateWalletRebateInfoReqVo.setUpdateBy(walletSecondRebateUpdateApproval.getApplicantId());
                    Long insertRebateId = walletSecondRebateInfoService.update(updateWalletRebateInfoReqVo);
                    if (insertRebateId == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "更新返点失败");
                    }
                    if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                        addSysJobReqVo.setJobId(insertRebateId.toString());
                        addSysJobReqVo.setJobName("walletSecondRebateUpdateInEffective");
                        addSysJobReqVo.setJobGroup("base");
                        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.WalletSecondRebateUpdateInEffective");

                        addSysJobReqVo.setStartTime(walletSecondRebateUpdateApproval.getEffectiveTime());
                        addSysJobReqVo.setIsImmediate(1);
                        addSysJobReqVo.setStatus(1);
                        jobFeignService.insertJob(addSysJobReqVo);
                    }
                }
        );
        return this.updateById(walletSecondRebateUpdateApproval);
    }


    @Override
    public Boolean submit(Long corporateId, UpdateWalletRebateApprovalReqVo updateWalletRebateApproval) {
        // 判断审批模版是否存在
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(new LambdaQueryWrapper<ApprovalTemplate>()
                .eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, updateWalletRebateApproval.getApprovalType()));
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
        if (CollectionUtils.isEmpty(updateWalletRebateApproval.getWalletRebateInfoList())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "钱包更新返点信息列表不能为空");
        }
        // 判断返点是否提交重复
        Set<Long> set = new HashSet<>(updateWalletRebateApproval.getWalletRebateInfoList());
        if (set.size() != updateWalletRebateApproval.getWalletRebateInfoList().size()) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的修改提交");
        }
        // 判断更新的返点是否存在审批中，待生效状态的
        List<WalletSecondRebateInfo> walletSecondRebateInfos = walletSecondRebateInfoService.listByIds(updateWalletRebateApproval.getWalletRebateInfoList());
        walletSecondRebateInfos.forEach(
                walletRebateInfo -> {
                    // 判断返点是否存在审批中的状态,
                    if (walletSecondRebateUpdateApprovalDetailMapper.findCount(walletRebateInfo.getWalletId()) > 0) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在审批中的相同返点，更新失败");
                    }
                    // 判断返点是否存在待生效状态
                    long count = walletSecondRebateInfoService.count(new LambdaQueryWrapper<WalletSecondRebateInfo>()
                            .eq(WalletSecondRebateInfo::getWalletId, walletRebateInfo.getWalletId())
                            .eq(WalletSecondRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                            .ne(WalletSecondRebateInfo::getId, walletRebateInfo.getId()));
                    if (count > 0L) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在待生效的相同返点，更新失败");
                    }
                }
        );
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
        List<TxWalletRebateInfoRespVo> txWalletRebateInfoRespVos = walletSecondRebateInfoMapper.findList(updateWalletRebateApproval.getWalletRebateInfoList());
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
                        txWalletRebateInfoRespVos.forEach(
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
                                                } else if (childJson.getString("name").equals("返点类型")) {
                                                    paramChild.put("value", rebateInfoRespVo.getRebateTypeName());
                                                } else if (childJson.getString("name").equals("代理商")) {
                                                    paramChild.put("value", rebateInfoRespVo.getAgentName());
                                                } else if (childJson.getString("name").equals("钱包账户")) {
                                                    paramChild.put("value", rebateInfoRespVo.getWalletId().toString());
                                                } else if (childJson.getString("name").equals("对公政策")) {
                                                    paramChild.put("value", rebateInfoRespVo.getPublicPolicy().toString());
                                                } else if (childJson.getString("name").equals("对私政策")) {
                                                    paramChild.put("value", rebateInfoRespVo.getPrivatePolicy().toString());
                                                } else if (childJson.getString("name").equals("对公后返")) {
                                                    paramChild.put("value", rebateInfoRespVo.getPublicAfter().toString());
                                                } else if (childJson.getString("name").equals("对私后返")) {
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
        // 创建审批
        WalletSecondRebateUpdateApproval walletSecondRebateUpdateApproval = new WalletSecondRebateUpdateApproval();
        walletSecondRebateUpdateApproval.setCorporateId(corporateId);
        walletSecondRebateUpdateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        walletSecondRebateUpdateApproval.setApplicantId(updateWalletRebateApproval.getApplicantId());
        walletSecondRebateUpdateApproval.setEffectiveTime(updateWalletRebateApproval.getEffectiveTime());
        walletSecondRebateUpdateApproval.setApprovalCode(approvalInstances.getData());
        walletSecondRebateUpdateApproval.setPublicPolicy(updateWalletRebateApproval.getUpdatePublicPolicy());
        walletSecondRebateUpdateApproval.setPublicAfter(updateWalletRebateApproval.getUpdatePublicAfter());
        walletSecondRebateUpdateApproval.setPrivatePolicy(updateWalletRebateApproval.getUpdatePrivatePolicy());
        walletSecondRebateUpdateApproval.setPrivateAfter(updateWalletRebateApproval.getUpdatePrivateAfter());
        //walletSecondRebateUpdateApproval.setWalletNames(txWalletRebateInfoRespVos.stream().map(TxWalletRebateInfoRespVo::getWalletName).distinct().collect(Collectors.joining(",")));
        walletSecondRebateUpdateApproval.setCreateBy(updateWalletRebateApproval.getApplicantId());
        walletSecondRebateUpdateApproval.setUpdateBy(updateWalletRebateApproval.getApplicantId());
        if (!this.save(walletSecondRebateUpdateApproval)) {
            log.error("创建返点审批失败，txWalletRebateUpdateApproval={}", walletSecondRebateUpdateApproval);
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        // 保存审批详细信息
        List<WalletSecondRebateUpdateApprovalDetail> walletSecondRebateUpdateApprovalDetails = new ArrayList<>();
        walletSecondRebateInfos.forEach(
                walletRebateInfo -> {
                    WalletSecondRebateUpdateApprovalDetail txWalletRebateUpdateApprovalDetail = new WalletSecondRebateUpdateApprovalDetail();
                    txWalletRebateUpdateApprovalDetail.setWalletRebateUpdateApprovalId(walletSecondRebateUpdateApproval.getId());
                    txWalletRebateUpdateApprovalDetail.setWalletRebateInfoId(walletRebateInfo.getId());
                    txWalletRebateUpdateApprovalDetail.setCreateBy(updateWalletRebateApproval.getApplicantId());
                    txWalletRebateUpdateApprovalDetail.setUpdateBy(updateWalletRebateApproval.getApplicantId());
                    walletSecondRebateUpdateApprovalDetails.add(txWalletRebateUpdateApprovalDetail);
                }
        );
        walletSecondRebateUpdateApprovalDetailMapper.insert(walletSecondRebateUpdateApprovalDetails);
        return true; // 判断审批模版是否存在
    }


    @Override
    public Page<QueryTxWalletRebateUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId) {
        Page<QueryTxWalletRebateUpdateApprovalRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, applicantId);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }
        List<Long> ids = page.getRecords().stream().map(QueryTxWalletRebateUpdateApprovalRespVo::getId).collect(Collectors.toList());

        //修改记录-返点列表
        Map<Long, List<Long>> detailMap = walletSecondRebateUpdateApprovalDetailMapper.selectList(new LambdaQueryWrapper<WalletSecondRebateUpdateApprovalDetail>().in(WalletSecondRebateUpdateApprovalDetail::getWalletRebateUpdateApprovalId, ids)).stream().collect(Collectors.groupingBy(WalletSecondRebateUpdateApprovalDetail::getWalletRebateUpdateApprovalId, Collectors.mapping(WalletSecondRebateUpdateApprovalDetail::getWalletRebateInfoId, Collectors.toList())));

        //返点-钱包
        List<Long> rebateInfoIds = detailMap.values().stream().flatMap(List::stream).distinct().collect(Collectors.toList());
        Map<Long, Long> rebateInfoMap = walletSecondRebateInfoMapper.selectBatchIds(rebateInfoIds).stream().collect(Collectors.toMap(WalletSecondRebateInfo::getId, WalletSecondRebateInfo::getWalletId));

        //钱包-钱包名称
        List<Long> walletIds = rebateInfoMap.values().stream().distinct().collect(Collectors.toList());
        Map<Long, String> walletNameMap = walletSecondAcctInfoMapper.selectList(new LambdaQueryWrapper<WalletSecondAcctInfo>().in(WalletSecondAcctInfo::getWalletId, walletIds)).stream().collect(Collectors.toMap(WalletSecondAcctInfo::getWalletId, WalletSecondAcctInfo::getWalletName));

        page.getRecords().forEach(x -> {
            x.setWalletNames(detailMap.get(x.getId()).stream().map(xx -> walletNameMap.get(rebateInfoMap.get(xx))).collect(Collectors.joining(",")));
        });
        return page;
    }
}
