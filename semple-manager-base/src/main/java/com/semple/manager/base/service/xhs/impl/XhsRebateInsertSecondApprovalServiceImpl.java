package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.bean.ocean.RebateType;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.xhs.*;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.ApprovalTemplateMapper;
import com.semple.manager.base.mapper.ocean.RebateTypeMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsRebateInsertSecondApprovalDetailMapper;
import com.semple.manager.base.mapper.xhs.XhsRebateInsertSecondApprovalMapper;
import com.semple.manager.base.mapper.xhs.XhsRebateSecondInfoMapper;
import com.semple.manager.base.service.xhs.XhsRebateInsertSecondApprovalService;
import com.semple.manager.base.service.xhs.XhsRebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddXhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateInsertSecondApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertSecondApprovalRespVo;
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
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName XhsRebateInsertSecondApprovalService
 * @Author feilong
 * @Date 2026/4/28 12:01
 * @Description
 */
@Slf4j
@Service
public class XhsRebateInsertSecondApprovalServiceImpl extends ServiceImpl<XhsRebateInsertSecondApprovalMapper, XhsRebateInsertSecondApproval> implements XhsRebateInsertSecondApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;
    @Autowired
    private XhsRebateInsertSecondApprovalDetailMapper xhsRebateInsertSecondApprovalDetailMapper;

    @Autowired
    private XhsRebateSecondInfoMapper xhsRebateSecondInfoMapper;
    @Autowired
    private RebateTypeMapper rebateTypeMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private XhsRebateSecondInfoService xhsRebateSecondInfoService;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private JobFeignService jobFeignService;

    @Override
    public Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateInsertSecondApproval submitXhsRebateInsertSecondApproval) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, 39L);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        if (submitXhsRebateInsertSecondApproval.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateInsertSecondApproval.getPublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (submitXhsRebateInsertSecondApproval.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateInsertSecondApproval.getPublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (submitXhsRebateInsertSecondApproval.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateInsertSecondApproval.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (submitXhsRebateInsertSecondApproval.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateInsertSecondApproval.getPrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 判断生效方式
        if (submitXhsRebateInsertSecondApproval.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(submitXhsRebateInsertSecondApproval.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        // 解析广告账户
        String[] advertiserAcctArr = submitXhsRebateInsertSecondApproval.getAdvertiserAcct().split("\\r?\\n");
        if (advertiserAcctArr.length <= 0){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户不能为空");
        }
        // 广告账户去重
        List<String> advertiserAcctArrList = Arrays.stream(advertiserAcctArr).distinct().collect(Collectors.toList());
        Map<String, List<String>> resultMap = new HashMap<>();
        // 找出未录入的广告账户
        List<String> notInAdAcctSubAdvertiserId = xhsAdvertiserAcctInfoMapper.findNotInAdAcctSubAdvertiserId(advertiserAcctArrList, corporateId);
        if (!CollectionUtils.isEmpty(notInAdAcctSubAdvertiserId)) {
            resultMap.put("notInAdAcctSubAdvertiserId", notInAdAcctSubAdvertiserId);
        }
        if (notInAdAcctSubAdvertiserId.size()== advertiserAcctArrList.size()){
            return resultMap;
        }
        advertiserAcctArrList.removeIf(notInAdAcctSubAdvertiserId::contains);
        // 获取广告账户信息
        List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoList = xhsAdvertiserAcctInfoMapper.findBySubAdvertiserIds(advertiserAcctArrList);
        List<Long> xhsAdvertiserAcctInfoIdList = xhsAdvertiserAcctInfoList.stream().map(XhsAdvertiserAcctInfo::getId).collect(Collectors.toList());
        // 找出审批中的广告账户
        List<String> inPendingApprovalBySubAdvertiserIds = xhsRebateInsertSecondApprovalDetailMapper.findInPendingApprovalByAdvertiserAcctInfoIds(xhsAdvertiserAcctInfoIdList, corporateId, submitXhsRebateInsertSecondApproval.getAgentId());
        if (!CollectionUtils.isEmpty(inPendingApprovalBySubAdvertiserIds)) {
            resultMap.put("inPendingApprovalBySubAdvertiserIds", inPendingApprovalBySubAdvertiserIds);
        }
        // 找出在待生效或者生效中的广告账户
        List<String> inEefectiveAndPendingEefectiveBySubAdvertiserIds = xhsRebateSecondInfoMapper.findsubAdvertiserIdByPendingEefectiveAndInEefective(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(inEefectiveAndPendingEefectiveBySubAdvertiserIds)) {
            resultMap.put("inEefectiveAndPendingEefectiveBySubAdvertiserIds", inEefectiveAndPendingEefectiveBySubAdvertiserIds);
        }
        // 找出不属于当前代理商的广告账户
        List<String> notInAgentBySubAdvertiserIds = xhsAdvertiserAcctInfoList.stream().filter(xhsAdvertiserAcctInfo -> !xhsAdvertiserAcctInfo.getAgentId().equals(submitXhsRebateInsertSecondApproval.getAgentId())).map(XhsAdvertiserAcctInfo::getSubAdvertiserId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(notInAgentBySubAdvertiserIds)) {
            resultMap.put("notInAgentBySubAdvertiserIds", notInAgentBySubAdvertiserIds);
        }
        if (!CollectionUtils.isEmpty(resultMap)) {
            return resultMap;
        }
        XhsRebateInsertSecondApproval rebateApproval = new XhsRebateInsertSecondApproval();
        rebateApproval.setAgentId(submitXhsRebateInsertSecondApproval.getAgentId());
        rebateApproval.setApplicantId(userId);
        rebateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        rebateApproval.setEffectiveType(submitXhsRebateInsertSecondApproval.getEffectiveType());
        rebateApproval.setRebateType(submitXhsRebateInsertSecondApproval.getRebateType());
        rebateApproval.setAdvertiserAcctNum(advertiserAcctArrList.size());
        if (submitXhsRebateInsertSecondApproval.getEffectiveType().equals(2)){
            rebateApproval.setEffectiveTime(submitXhsRebateInsertSecondApproval.getEffectiveTime());
        } else {
            rebateApproval.setEffectiveType(submitXhsRebateInsertSecondApproval.getEffectiveType());
        }
        rebateApproval.setPublicPolicy(submitXhsRebateInsertSecondApproval.getPublicPolicy());
        rebateApproval.setPrivatePolicy(submitXhsRebateInsertSecondApproval.getPrivatePolicy());
        rebateApproval.setPublicAfter(submitXhsRebateInsertSecondApproval.getPublicAfter());
        rebateApproval.setPrivateAfter(submitXhsRebateInsertSecondApproval.getPrivateAfter());
        rebateApproval.setCreateBy(userId);
        rebateApproval.setUpdateBy(userId);
        this.save(rebateApproval);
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
        // 获取代理商信息
        AgentInfo agentInfo = agentInfoMapper.selectById(submitXhsRebateInsertSecondApproval.getAgentId());
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 组装审批实例创建参数
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("所属代理商")){
                param.put("value", agentInfo.getAgentName());
            } else if (itemJson.getString("name").equals("生效时间")){
                if (submitXhsRebateInsertSecondApproval.getEffectiveType().equals(1)){
                    param.put("value", "立即生效");
                } else {
                    param.put("value", DateUtils.dateTimeToStr(submitXhsRebateInsertSecondApproval.getEffectiveTime()));
                }
            } else if (itemJson.getString("name").equals("返点类型")) {
                RebateType rebateType = rebateTypeMapper.selectById(submitXhsRebateInsertSecondApproval.getRebateType());
                param.put("value", rebateType.getRebateTypeName());
            } else if (itemJson.getString("name").equals("对公政策")){
                param.put("value", submitXhsRebateInsertSecondApproval.getPublicPolicy().toString());
            } else if (itemJson.getString("name").equals("对私政策")) {
                param.put("value", submitXhsRebateInsertSecondApproval.getPrivatePolicy().toString());
            } else if (itemJson.getString("name").equals("对公后返")) {
                param.put("value", submitXhsRebateInsertSecondApproval.getPublicAfter().toString());
            } else if (itemJson.getString("name").equals("对私后返")) {
                param.put("value", submitXhsRebateInsertSecondApproval.getPrivateAfter().toString());
            } else if (itemJson.getString("name").equals("明细")){
                JSONArray adChildren = itemJson.getJSONArray("children");
                List<List<JSONObject>> detail = new ArrayList<>();
                for (XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo : xhsAdvertiserAcctInfoList) {
                    List<JSONObject> rebateInfoDetailJsons = new ArrayList<>();
                    adChildren.forEach(adItem -> {
                        JSONObject aditemJson = (JSONObject) adItem;
                        JSONObject adParam = new JSONObject();
                        adParam.put("id", aditemJson.getString("id"));
                        adParam.put("type", aditemJson.getString("type"));
                        if (aditemJson.getString("name").equals("子账户名称")) {
                            adParam.put("value", xhsAdvertiserAcctInfo.getSubAdvertiserName());
                        } else if (aditemJson.getString("name").equals("子账户ID")){
                            adParam.put("value", xhsAdvertiserAcctInfo.getSubAdvertiserId());
                        }
                        rebateInfoDetailJsons.add(adParam);
                    });
                    detail.add(rebateInfoDetailJsons);
                }
                param.put("value", detail);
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
        this.updateById(rebateApproval);
        List<XhsRebateInsertSecondApprovalDetail> xhsRebateInsertSecondApprovalDetails = new ArrayList<>();
        for (XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo: xhsAdvertiserAcctInfoList){
            XhsRebateInsertSecondApprovalDetail xhsRebateInsertSecondApprovalDetail = new XhsRebateInsertSecondApprovalDetail();
            xhsRebateInsertSecondApprovalDetail.setXhsRebateInsertApprovalId(rebateApproval.getId());
            xhsRebateInsertSecondApprovalDetail.setAdvertiserAcctInfoId(xhsAdvertiserAcctInfo.getId());
            xhsRebateInsertSecondApprovalDetail.setCreateBy(userId);
            xhsRebateInsertSecondApprovalDetail.setUpdateBy(userId);
            xhsRebateInsertSecondApprovalDetails.add(xhsRebateInsertSecondApprovalDetail);
        }
        xhsRebateInsertSecondApprovalDetailMapper.insert(xhsRebateInsertSecondApprovalDetails);
        return null;    }

    @Override
    public List<String> findLinkedSubAdvertiserIds(Long id) {
        return xhsRebateInsertSecondApprovalDetailMapper.findLinkedSubAdvertiserIds(id);
    }

    @Override
    public Page<QueryXhsRebateInsertSecondApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, Long agentId) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, subAdvertiserId, agentId);
    }

    @Override
    public Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<XhsRebateInsertSecondApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsRebateInsertSecondApproval::getApprovalCode, approvalCode);
        XhsRebateInsertSecondApproval xhsRebateInsertSecondApproval =  this.getOne(queryWrapper);
        if (xhsRebateInsertSecondApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        xhsRebateInsertSecondApproval.setApprovalStatusCode(approvalStatus);
        xhsRebateInsertSecondApproval.setUpdateTime(null);
        // 非审批通过直接更新
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            return this.updateById(xhsRebateInsertSecondApproval);
        }
        // 获取当前审批的详细信息
        LambdaQueryWrapper<XhsRebateInsertSecondApprovalDetail> xhsRebateInsertSecondApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        xhsRebateInsertSecondApprovalDetailLambdaQueryWrapper.eq(XhsRebateInsertSecondApprovalDetail::getXhsRebateInsertApprovalId, xhsRebateInsertSecondApproval.getId())
                .eq(XhsRebateInsertSecondApprovalDetail::getDeleted, 1);
        List<XhsRebateInsertSecondApprovalDetail> xhsRebateInsertSecondApprovalDetails = xhsRebateInsertSecondApprovalDetailMapper.selectList(xhsRebateInsertSecondApprovalDetailLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(xhsRebateInsertSecondApprovalDetails)) {
            log.error("审批详情不存在，xhsRebateInsertApprovalId={}", xhsRebateInsertSecondApproval.getId());
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批详情不存在");
        }
        // 判断是否立即生效
        boolean isEffective = xhsRebateInsertSecondApproval.getEffectiveType().equals(1) || xhsRebateInsertSecondApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        for (XhsRebateInsertSecondApprovalDetail xhsRebateInsertSecondApprovalDetail : xhsRebateInsertSecondApprovalDetails){
            // 获取广告账户信息
            XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectById(xhsRebateInsertSecondApprovalDetail.getAdvertiserAcctInfoId());
            // 待添加返点信息保存逻辑
            AddXhsRebateSecondInfoReqVo addXhsRebateSecondInfoReqVo = new AddXhsRebateSecondInfoReqVo();
            addXhsRebateSecondInfoReqVo.setAgentId(xhsAdvertiserAcctInfo.getAgentId());
            addXhsRebateSecondInfoReqVo.setRebateType(xhsRebateInsertSecondApproval.getRebateType());
            if (isEffective) {
                addXhsRebateSecondInfoReqVo.setEffectiveTime(new Date());
                addXhsRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
            } else {
                addXhsRebateSecondInfoReqVo.setEffectiveTime(xhsRebateInsertSecondApproval.getEffectiveTime());
                addXhsRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
            }
            addXhsRebateSecondInfoReqVo.setPublicPolicy(xhsRebateInsertSecondApproval.getPublicPolicy());
            addXhsRebateSecondInfoReqVo.setPublicAfter(xhsRebateInsertSecondApproval.getPublicAfter());
            addXhsRebateSecondInfoReqVo.setPrivatePolicy(xhsRebateInsertSecondApproval.getPrivatePolicy());
            addXhsRebateSecondInfoReqVo.setPrivateAfter(xhsRebateInsertSecondApproval.getPrivateAfter());
            addXhsRebateSecondInfoReqVo.setCreatedBy(xhsRebateInsertSecondApproval.getApplicantId());
            addXhsRebateSecondInfoReqVo.setAdvertiserAcctInfoId(xhsAdvertiserAcctInfo.getId());
            XhsRebateSecondInfo r = xhsRebateSecondInfoService.insert(addXhsRebateSecondInfoReqVo);
            // 提交定时任务
            if (addXhsRebateSecondInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                addSysJobReqVo.setJobId(r.getId().toString());
                addSysJobReqVo.setJobName("xhsRebateSecondInfoUpdateInEffective");
                addSysJobReqVo.setJobGroup("base");
                addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.XhsRebateSecondInfoUpdateInEffective");
                addSysJobReqVo.setStartTime(xhsRebateInsertSecondApproval.getEffectiveTime());
                addSysJobReqVo.setIsImmediate(1);
                addSysJobReqVo.setStatus(1);
                jobFeignService.insertJob(addSysJobReqVo);
            }
        }
        return this.updateById(xhsRebateInsertSecondApproval);
    }
}
