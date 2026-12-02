package com.semple.manager.base.service.tx.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.tx.TxRebateInfo;
import com.semple.manager.base.bean.tx.TxRebateUpdateApproval;
import com.semple.manager.base.bean.tx.TxRebateUpdateApprovalDetail;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.ApprovalTemplateMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.tx.TxRebateInfoMapper;
import com.semple.manager.base.mapper.tx.TxRebateUpdateApprovalDetailMapper;
import com.semple.manager.base.mapper.tx.TxRebateUpdateApprovalMapper;
import com.semple.manager.base.service.tx.TxRebateInfoService;
import com.semple.manager.base.service.tx.TxRebateUpdateApprovalService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateApprovalReqVo;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRelatedCount;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxUpdateRebateApprovalRespVo;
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
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年08月12日 10:37
 * @description
 */
@Slf4j
@Service
public class TxRebateUpdateApprovalServiceImpl extends ServiceImpl<TxRebateUpdateApprovalMapper, TxRebateUpdateApproval> implements TxRebateUpdateApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private TxRebateUpdateApprovalDetailMapper txRebateUpdateApprovalDetailMapper;
    @Autowired
    private TxRebateInfoMapper txRebateInfoMapper;
    @Autowired
    private TxRebateInfoService txRebateInfoService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private JobFeignService jobFeignService;

    @Override
    @Transactional
    public Boolean submitApproval(Long corporateId, String userId, UpdateTxRebateApprovalReqVo updateTxRebateApproval) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, updateTxRebateApproval.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 判断更新后的返点小数位是否在2位以内
        if (updateTxRebateApproval.getUpdatePublicPolicy().compareTo(BigDecimal.ZERO) > 0 && updateTxRebateApproval.getUpdatePublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (updateTxRebateApproval.getUpdatePublicAfter().compareTo(BigDecimal.ZERO) > 0 && updateTxRebateApproval.getUpdatePublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (updateTxRebateApproval.getUpdatePrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && updateTxRebateApproval.getUpdatePrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (updateTxRebateApproval.getUpdatePrivateAfter().compareTo(BigDecimal.ZERO) > 0 && updateTxRebateApproval.getUpdatePrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 判断生效时间是否大于今天
        LocalDate effectiveTime = DateUtils.dateToLocalDate(updateTxRebateApproval.getEffectiveTime());
        if (effectiveTime.isBefore(LocalDate.now())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
        }
        // 判断返点是否提交重复
        Set<Long> set = new HashSet<>(updateTxRebateApproval.getRebateInfoList());
        if (set.size() != updateTxRebateApproval.getRebateInfoList().size()) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在相同的修改提交");
        }
        List<QueryTxRebateInfoRespVo> rebateInfoList = txRebateInfoMapper.findListByIds(updateTxRebateApproval.getRebateInfoList());
        if (CollectionUtils.isEmpty(rebateInfoList)) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "未匹配到要修改的返点信息");
        }
        rebateInfoList.forEach(txRebateInfo -> {
            // 判断要更新的返点是否存在更新返点待审批或者待生效状态
            if (txRebateUpdateApprovalDetailMapper.countApprovedStatus(txRebateInfo.getAgentId(), txRebateInfo.getIndustryClassId(), txRebateInfo.getCustId(), Collections.singletonList(ApprovalStatusEnum.PENDING_APPROVAL.getCode())) > 0
                    || txRebateInfoMapper.countEffectiveStatus(txRebateInfo.getAgentId(), txRebateInfo.getIndustryClassId(), txRebateInfo.getCustId(), Collections.singletonList(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) > 0) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "存在相同的生效中或待生效返点规则");
            }
        });
        // 创建审批
        TxRebateUpdateApproval txRebateUpdateApproval = new TxRebateUpdateApproval();
        txRebateUpdateApproval.setCorporateId(corporateId);
        txRebateUpdateApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        txRebateUpdateApproval.setApplicantId(userId);
        txRebateUpdateApproval.setEffectiveTime(updateTxRebateApproval.getEffectiveTime());
        txRebateUpdateApproval.setPublicPolicy(updateTxRebateApproval.getUpdatePublicPolicy());
        txRebateUpdateApproval.setPublicAfter(updateTxRebateApproval.getUpdatePublicAfter());
        txRebateUpdateApproval.setPrivatePolicy(updateTxRebateApproval.getUpdatePrivatePolicy());
        txRebateUpdateApproval.setPrivateAfter(updateTxRebateApproval.getUpdatePrivateAfter());
        txRebateUpdateApproval.setCreateBy(userId);
        txRebateUpdateApproval.setUpdateBy(userId);
        this.save(txRebateUpdateApproval);
        // 调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "租户token获取失败");
        }
        // 获取申请人信息
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", userId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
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
                        param.put("value", DateUtils.dateTimeToStr(updateTxRebateApproval.getEffectiveTime()));
                    } else if (itemJson.getString("name").equals("对公政策")) {
                        param.put("value", updateTxRebateApproval.getUpdatePublicPolicy().toString());
                    } else if (itemJson.getString("name").equals("对私政策")) {
                        param.put("value", updateTxRebateApproval.getUpdatePrivatePolicy().toString());
                    } else if (itemJson.getString("name").equals("对公后返")) {
                        param.put("value", updateTxRebateApproval.getUpdatePublicAfter().toString());
                    } else if (itemJson.getString("name").equals("对私后返")) {
                        param.put("value", updateTxRebateApproval.getUpdatePrivateAfter().toString());
                    } else if (itemJson.getString("name").equals("明细")) {
                        List<List<JSONObject>> detail = new ArrayList<>();
                        rebateInfoList.forEach(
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
                                                    paramChild.put("value", rebateInfoRespVo.getRebateTypeDesc());
                                                } else if (childJson.getString("name").equals("代理商")) {
                                                    paramChild.put("value", rebateInfoRespVo.getAgentName());
                                                } else if (childJson.getString("name").equals("行业分类")) {
                                                    paramChild.put("value", rebateInfoRespVo.getIndustryClassName());
                                                }  else if (childJson.getString("name").equals("对公政策")) {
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
        txRebateUpdateApproval.setApprovalCode(approvalInstances.getData());
        this.updateById(txRebateUpdateApproval);
        // 保存审批详细信息
        List<TxRebateUpdateApprovalDetail> rebateUpdateApprovalDetails = new ArrayList<>();
        rebateInfoList.forEach(
                rebateInfoDetail -> {
                    TxRebateUpdateApprovalDetail txRebateUpdateApprovalDetail = new TxRebateUpdateApprovalDetail();
                    txRebateUpdateApprovalDetail.setRebateUpdateApprovalId(txRebateUpdateApproval.getId());
                    txRebateUpdateApprovalDetail.setRebateInfoId(rebateInfoDetail.getId());
                    txRebateUpdateApprovalDetail.setCreateBy(userId);
                    txRebateUpdateApprovalDetail.setUpdateBy(userId);
                    rebateUpdateApprovalDetails.add(txRebateUpdateApprovalDetail);
                }
        );
        return txRebateUpdateApprovalDetailMapper.insert(rebateUpdateApprovalDetails).size()>1;
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<TxRebateUpdateApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TxRebateUpdateApproval::getApprovalCode, approvalCode);
        TxRebateUpdateApproval txRebateUpdateApproval = this.getOne(queryWrapper);
        if (txRebateUpdateApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        if (approvalStatus.equals(ApprovalStatusEnum.REJECTED_APPROVAL.getCode())&& txRebateUpdateApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
            return true;
        }
        txRebateUpdateApproval.setApprovalStatusCode(approvalStatus);
        txRebateUpdateApproval.setUpdateTime(null);
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            // 审批不等于审批通过，更新审批状态
            return this.updateById(txRebateUpdateApproval);
        }
        LambdaQueryWrapper<TxRebateUpdateApprovalDetail> txRebateUpdateApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        txRebateUpdateApprovalDetailLambdaQueryWrapper.eq(TxRebateUpdateApprovalDetail::getRebateUpdateApprovalId, txRebateUpdateApproval.getId());
        List<TxRebateUpdateApprovalDetail> txRebateUpdateApprovalDetails = txRebateUpdateApprovalDetailMapper.selectList(txRebateUpdateApprovalDetailLambdaQueryWrapper);
        txRebateUpdateApprovalDetails.forEach(
                txRebateUpdateApprovalDetail -> {
                    // 提交定时任务
                    //判断生效时间是否小于等钱时间2分钟，是则修改生效时间
                    boolean isEffect = false;
                    Calendar next2MINUTE = Calendar.getInstance();
                    next2MINUTE.add(Calendar.MINUTE, 20);
                    if (txRebateUpdateApproval.getEffectiveTime().before(next2MINUTE.getTime())) {
                        isEffect = true;
                    }
                    // 获取被修改的返点信息
                    TxRebateInfo txRebateInfo = txRebateInfoMapper.selectById(txRebateUpdateApprovalDetail.getRebateInfoId());
                    if (txRebateInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"返点信息不存在");
                    }
                    UpdateTxRebateInfoReqVo updateTxRebateInfoReqVo = new UpdateTxRebateInfoReqVo();
                    updateTxRebateInfoReqVo.setCustId(txRebateInfo.getCustId());
                    updateTxRebateInfoReqVo.setAgentId(txRebateInfo.getAgentId());
                    updateTxRebateInfoReqVo.setIndustryClassId(txRebateInfo.getIndustryClassId());
                    updateTxRebateInfoReqVo.setRebateTypeId(txRebateInfo.getRebateTypeId());
                    if (isEffect) {
                        updateTxRebateInfoReqVo.setEffectiveTime(new Date());
                        updateTxRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
                    } else {
                        updateTxRebateInfoReqVo.setEffectiveTime(txRebateUpdateApproval.getEffectiveTime());
                        updateTxRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
                    }
                    updateTxRebateInfoReqVo.setPublicPolicy(txRebateUpdateApproval.getPublicPolicy());
                    updateTxRebateInfoReqVo.setPublicAfter(txRebateUpdateApproval.getPublicAfter());
                    updateTxRebateInfoReqVo.setPrivatePolicy(txRebateUpdateApproval.getPrivatePolicy());
                    updateTxRebateInfoReqVo.setPrivateAfter(txRebateUpdateApproval.getPrivateAfter());
                    updateTxRebateInfoReqVo.setUpdateBy(txRebateUpdateApproval.getApplicantId());
                    Long insertRebateId = txRebateInfoService.update(updateTxRebateInfoReqVo);
                    if (insertRebateId == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "更新返点失败");
                    }
                    if (updateTxRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                        addSysJobReqVo.setJobId(insertRebateId.toString());
                        addSysJobReqVo.setJobName("txRebateInfoUpdateInEffective");
                        addSysJobReqVo.setJobGroup("base");
                        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.TxRebateInfoUpdateInEffective");
                        addSysJobReqVo.setStartTime(txRebateUpdateApproval.getEffectiveTime());
                        addSysJobReqVo.setIsImmediate(1);
                        addSysJobReqVo.setStatus(1);
                        jobFeignService.insertJob(addSysJobReqVo);
                    }

                }
        );
        return this.updateById(txRebateUpdateApproval);
    }

    @Override
    public Page<QueryTxUpdateRebateApprovalRespVo> findPage(Long corporateId, String approvalStatusCode, Long userId, Integer pageIndex, Integer pageSize) {
        Page<QueryTxUpdateRebateApprovalRespVo> result = baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, userId);
        if (CollectionUtils.isEmpty(result.getRecords())){
            return result;
        }
        List<Long> ids = result.getRecords().stream().map(QueryTxUpdateRebateApprovalRespVo::getId).collect(Collectors.toList());
        List<QueryRelatedCount> relatedCountByTxRebateUpdateId = txRebateUpdateApprovalDetailMapper.findRelatedCountByTxRebateUpdateId(ids);
        Map<Long, Integer> relatedCountMap = relatedCountByTxRebateUpdateId.stream().collect(Collectors.toMap(QueryRelatedCount::getRelatedId, QueryRelatedCount::getCount));
        result.getRecords().forEach(x -> x.setUpdateCount(relatedCountMap.get(x.getId())));
        return result;
    }

    @Override
    public Page<QueryTxRebateInfoRespVo> findUpdateRebateInfoById(Long id,Integer pageIndex, Integer pageSize) {
        return baseMapper.findUpdateRebateInfoById(new Page<>(pageIndex, pageSize), id);
    }
}
