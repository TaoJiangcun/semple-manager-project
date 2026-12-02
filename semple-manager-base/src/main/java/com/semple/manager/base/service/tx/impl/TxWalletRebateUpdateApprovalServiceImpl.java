package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.bean.tx.TxWalletRebateUpdateApproval;
import com.semple.manager.base.bean.tx.TxWalletRebateUpdateApprovalDetail;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.ApprovalTemplateMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.tx.TxWalletRebateUpdateApprovalDetailMapper;
import com.semple.manager.base.mapper.tx.TxWalletRebateUpdateApprovalMapper;
import com.semple.manager.base.service.tx.TxWalletRebateInfoService;
import com.semple.manager.base.service.tx.TxWalletRebateUpdateApprovalService;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年11月03日 14:52
 * @description
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TxWalletRebateUpdateApprovalServiceImpl extends ServiceImpl<TxWalletRebateUpdateApprovalMapper, TxWalletRebateUpdateApproval> implements TxWalletRebateUpdateApprovalService {

    private final ApprovalTemplateMapper approvalTemplateMapper;

    private final TxWalletRebateInfoService txWalletRebateInfoService;

    private final TxWalletRebateUpdateApprovalDetailMapper txWalletRebateUpdateApprovalDetailMapper;

    private final SysUserMapper sysUserMapper;

    private final FeishuApprovalFeignService feishuApprovalFeignService;

    private final JobFeignService jobFeignService;

    private final RedisUtils redisUtils;

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<TxWalletRebateUpdateApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxWalletRebateUpdateApproval::getApprovalCode, approvalCode);
        TxWalletRebateUpdateApproval txWalletRebateUpdateApproval = this.getOne(queryWrapper);
        if (txWalletRebateUpdateApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        if (txWalletRebateUpdateApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
            log.error("腾讯更新钱包返点审批已通过，请勿重复操作, approvalCode{}", approvalCode);
            return false;
        }
        txWalletRebateUpdateApproval.setApprovalStatusCode(approvalStatus);
        txWalletRebateUpdateApproval.setUpdateTime(null);
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            // 审批不等于审批通过，更新审批状态
            return this.updateById(txWalletRebateUpdateApproval);
        }
        LambdaQueryWrapper<TxWalletRebateUpdateApprovalDetail> walletRebateUpdateApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        walletRebateUpdateApprovalDetailLambdaQueryWrapper.eq(TxWalletRebateUpdateApprovalDetail::getTxWalletRebateUpdateApprovalId, txWalletRebateUpdateApproval.getId());
        List<TxWalletRebateUpdateApprovalDetail> txWalletRebateUpdateApprovalDetails = txWalletRebateUpdateApprovalDetailMapper.selectList(walletRebateUpdateApprovalDetailLambdaQueryWrapper);
        txWalletRebateUpdateApprovalDetails.forEach(
                txWalletRebateUpdateApprovalDetail -> {
                    // 提交定时任务
                    //判断生效时间是否小于等钱时间2分钟，是则修改生效时间
                    boolean isEffect = false;
                    Calendar next2MINUTE = Calendar.getInstance();
                    next2MINUTE.add(Calendar.MINUTE, 20);
                    if (txWalletRebateUpdateApproval.getEffectiveTime().before(next2MINUTE.getTime())) {
                        isEffect = true;
                    }
                    // 获取被修改的返点信息
                    TxWalletRebateInfo txWalletRebateInfo = txWalletRebateInfoService.getById(txWalletRebateUpdateApprovalDetail.getTxWalletRebateInfoId());
                    if (txWalletRebateInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"返点信息不存在");
                    }
                    UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo = new UpdateWalletRebateInfoReqVo();
                    updateWalletRebateInfoReqVo.setCustId(txWalletRebateInfo.getCustId());
                    updateWalletRebateInfoReqVo.setAgentId(txWalletRebateInfo.getAgentId());
                    updateWalletRebateInfoReqVo.setWalletId(txWalletRebateInfo.getWalletId());
                    updateWalletRebateInfoReqVo.setRebateTypeId(txWalletRebateInfo.getRebateTypeId());
                    if (isEffect) {
                        updateWalletRebateInfoReqVo.setEffectiveTime(new Date());
                        updateWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
                    } else {
                        updateWalletRebateInfoReqVo.setEffectiveTime(txWalletRebateUpdateApproval.getEffectiveTime());
                        updateWalletRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
                    }
                    updateWalletRebateInfoReqVo.setPublicPolicy(txWalletRebateUpdateApproval.getPublicPolicy());
                    updateWalletRebateInfoReqVo.setPublicAfter(txWalletRebateUpdateApproval.getPublicAfter());
                    updateWalletRebateInfoReqVo.setPrivatePolicy(txWalletRebateUpdateApproval.getPrivatePolicy());
                    updateWalletRebateInfoReqVo.setPrivateAfter(txWalletRebateUpdateApproval.getPrivateAfter());
                    updateWalletRebateInfoReqVo.setUpdateBy(txWalletRebateUpdateApproval.getApplicantId());
                    Long insertRebateId = txWalletRebateInfoService.update(updateWalletRebateInfoReqVo);
                    if (insertRebateId == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "更新返点失败");
                    }
                    if (updateWalletRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                        addSysJobReqVo.setJobId(insertRebateId.toString());
                        addSysJobReqVo.setJobName("txWalletRebateInfoUpdateInEffective");
                        addSysJobReqVo.setJobGroup("base");
                        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.tx.TxWalletRebateInfoUpdateInEffective");
                        addSysJobReqVo.setStartTime(txWalletRebateUpdateApproval.getEffectiveTime());
                        addSysJobReqVo.setIsImmediate(1);
                        addSysJobReqVo.setStatus(1);
                        jobFeignService.insertJob(addSysJobReqVo);
                    }

                }
        );
        return this.updateById(txWalletRebateUpdateApproval);
    }

    @Override
    @Transactional
    public Boolean submit(Long corporateId, UpdateWalletRebateApprovalReqVo updateWalletRebateApproval) {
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
        List<TxWalletRebateInfo> txWalletRebateInfos = txWalletRebateInfoService.listByIds(updateWalletRebateApproval.getWalletRebateInfoList());
        txWalletRebateInfos.forEach(
                walletRebateInfo -> {
                    // 判断返点是否存在审批中的状态,
                    QueryWrapper<TxWalletRebateUpdateApprovalDetail> txWalletRebateUpdateApprovalDetailQueryWrapper = new QueryWrapper<>();
                    txWalletRebateUpdateApprovalDetailQueryWrapper.eq("t2.approval_status_code", "PENDING_APPROVAL")
                            .eq("tx_wallet_rebate_info.wallet_id", walletRebateInfo.getWalletId())
                            .eq("tx_wallet_rebate_info.deleted", 1);
                    if (txWalletRebateUpdateApprovalDetailMapper.findCount(txWalletRebateUpdateApprovalDetailQueryWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在审批中的相同返点，更新失败");
                    }
                    // 判断返点是否存在待生效状态
                    LambdaQueryWrapper<TxWalletRebateInfo> walletRebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    walletRebateInfoLambdaQueryWrapper
                            .eq(TxWalletRebateInfo::getWalletId, walletRebateInfo.getWalletId())
                            .eq(TxWalletRebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                            .ne(TxWalletRebateInfo::getId, walletRebateInfo.getId())
                            .eq(TxWalletRebateInfo::getDeleted, 1);
                    if (txWalletRebateInfoService.count(walletRebateInfoLambdaQueryWrapper) > 0L) {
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
        QueryWrapper<TxWalletRebateInfo> rebateInfoQueryWrapper = new QueryWrapper<>();
        rebateInfoQueryWrapper.in("t.id", updateWalletRebateApproval.getWalletRebateInfoList());
        List<TxWalletRebateInfoRespVo> txWalletRebateInfoRespVos = txWalletRebateInfoService.findList(rebateInfoQueryWrapper);
        // 创建审批
        TxWalletRebateUpdateApproval txWalletRebateUpdateApproval = new TxWalletRebateUpdateApproval();
        txWalletRebateUpdateApproval.setCorporateId(corporateId);
        txWalletRebateUpdateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        txWalletRebateUpdateApproval.setApplicantId(updateWalletRebateApproval.getApplicantId());
        txWalletRebateUpdateApproval.setEffectiveTime(updateWalletRebateApproval.getEffectiveTime());
        txWalletRebateUpdateApproval.setPublicPolicy(updateWalletRebateApproval.getUpdatePublicPolicy());
        txWalletRebateUpdateApproval.setPublicAfter(updateWalletRebateApproval.getUpdatePublicAfter());
        txWalletRebateUpdateApproval.setPrivatePolicy(updateWalletRebateApproval.getUpdatePrivatePolicy());
        txWalletRebateUpdateApproval.setPrivateAfter(updateWalletRebateApproval.getUpdatePrivateAfter());
        txWalletRebateUpdateApproval.setWalletNames(txWalletRebateInfoRespVos.stream().map(TxWalletRebateInfoRespVo::getWalletName).distinct().collect(Collectors.joining(",")));
        txWalletRebateUpdateApproval.setCreateBy(updateWalletRebateApproval.getApplicantId());
        txWalletRebateUpdateApproval.setUpdateBy(updateWalletRebateApproval.getApplicantId());
        this.save(txWalletRebateUpdateApproval);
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
                                                } else if (childJson.getString("name").equals("返点类型")){
                                                    paramChild.put("value", rebateInfoRespVo.getRebateTypeName());
                                                } else if (childJson.getString("name").equals("代理商")){
                                                    paramChild.put("value", rebateInfoRespVo.getAgentName());
                                                }  else if (childJson.getString("name").equals("钱包账户")){
                                                    paramChild.put("value", rebateInfoRespVo.getWalletId().toString());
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
        txWalletRebateUpdateApproval.setApprovalCode(approvalInstances.getData());
        // 保存审批详细信息
        List<TxWalletRebateUpdateApprovalDetail> txWalletRebateUpdateApprovalDetails = new ArrayList<>();
        txWalletRebateInfos.forEach(
                walletRebateInfo -> {
                    TxWalletRebateUpdateApprovalDetail txWalletRebateUpdateApprovalDetail = new TxWalletRebateUpdateApprovalDetail();
                    txWalletRebateUpdateApprovalDetail.setTxWalletRebateUpdateApprovalId(txWalletRebateUpdateApproval.getId());
                    txWalletRebateUpdateApprovalDetail.setTxWalletRebateInfoId(walletRebateInfo.getId());
                    txWalletRebateUpdateApprovalDetail.setCreateBy(updateWalletRebateApproval.getApplicantId());
                    txWalletRebateUpdateApprovalDetail.setUpdateBy(updateWalletRebateApproval.getApplicantId());
                    txWalletRebateUpdateApprovalDetails.add(txWalletRebateUpdateApprovalDetail);
                }
        );
        txWalletRebateUpdateApprovalDetailMapper.insert(txWalletRebateUpdateApprovalDetails);
        return this.updateById(txWalletRebateUpdateApproval); // 判断审批模版是否存在
    }

    @Override
    public Page<QueryTxWalletRebateUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, Long applicantId) {
        Page<QueryTxWalletRebateUpdateApprovalRespVo> page = baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, applicantId);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return page;
        }

        List<Long> ids = page.getRecords().stream().map(QueryTxWalletRebateUpdateApprovalRespVo::getId).distinct().collect(Collectors.toList());
        Map<Long, Long> walletCount = txWalletRebateUpdateApprovalDetailMapper.selectBatchIds(ids).stream().collect(Collectors.groupingBy(TxWalletRebateUpdateApprovalDetail::getTxWalletRebateUpdateApprovalId, Collectors.mapping(TxWalletRebateUpdateApprovalDetail::getTxWalletRebateInfoId, Collectors.counting())));
        page.getRecords().forEach(x -> x.setWalletCount(walletCount.get(x.getId()).intValue()));
        return page;
    }
}
