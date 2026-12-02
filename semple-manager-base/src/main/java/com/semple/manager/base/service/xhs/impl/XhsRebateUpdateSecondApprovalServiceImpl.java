package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.semple.manager.base.mapper.xhs.XhsRebateSecondInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsRebateUpdateSecondApprovalDetailMapper;
import com.semple.manager.base.mapper.xhs.XhsRebateUpdateSecondApprovalMapper;
import com.semple.manager.base.service.xhs.XhsRebateSecondInfoService;
import com.semple.manager.base.service.xhs.XhsRebateUpdateSecondApprovalService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.UpdateXhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.xhs.CheckXhsRebateSecondUpdateApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateSecondUpdateApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondUpdateApprovalRespVo;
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
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName XhsRebateUpdateSecondApprovalServiceImpl
 * @Author feilong
 * @Date 2026/4/28 12:06
 * @Description
 */
@Slf4j
@Service
public class XhsRebateUpdateSecondApprovalServiceImpl extends ServiceImpl<XhsRebateUpdateSecondApprovalMapper, XhsRebateUpdateSecondApproval> implements XhsRebateUpdateSecondApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private XhsRebateSecondInfoMapper xhsRebateSecondInfoMapper;
    @Autowired
    private RebateTypeMapper rebateTypeMapper;
    @Autowired
    private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;
    @Autowired
    private XhsRebateUpdateSecondApprovalDetailMapper xhsRebateUpdateSecondApprovalDetailMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private AgentInfoMapper agentInfoMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private XhsRebateSecondInfoService xhsRebateSecondInfoService;
    @Autowired
    private JobFeignService jobFeignService;
    @Override
    public Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateSecondUpdateApproval submitXhsRebateSecondUpdateApproval) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, 40L);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        if (submitXhsRebateSecondUpdateApproval.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateSecondUpdateApproval.getPublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (submitXhsRebateSecondUpdateApproval.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateSecondUpdateApproval.getPublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (submitXhsRebateSecondUpdateApproval.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateSecondUpdateApproval.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (submitXhsRebateSecondUpdateApproval.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateSecondUpdateApproval.getPrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 获取所有返点信息
        List<QueryXhsRebateSecondInfoRespVo> rebateInfoList = xhsRebateSecondInfoMapper.findInList(submitXhsRebateSecondUpdateApproval.getRebateInfoIds());
        if (CollectionUtils.isEmpty(rebateInfoList)){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点信息不存在");
        }
        // 判断返点类型是否更新
        if (submitXhsRebateSecondUpdateApproval.getRebateType() != null) {
            RebateType rebateType = rebateTypeMapper.selectById(submitXhsRebateSecondUpdateApproval.getRebateType());
            submitXhsRebateSecondUpdateApproval.setRebateTypeName(rebateType.getRebateTypeName());
        }
        // 从返点解析小红书子账户id
        List<String> subAdvertiserIdList = rebateInfoList.stream().map(QueryXhsRebateSecondInfoRespVo::getSubAdvertiserId).distinct().collect(Collectors.toList());
        // 获取所有广告账户信息
        List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoList = xhsAdvertiserAcctInfoMapper.findBySubAdvertiserIds(subAdvertiserIdList);
        Map<String, List<String>> resultMap = this.checkApproval(xhsAdvertiserAcctInfoList, submitXhsRebateSecondUpdateApproval.getAgentId());
        if (!CollectionUtils.isEmpty(resultMap)){
            return resultMap;
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", userId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        AgentInfo agentInfo = agentInfoMapper.selectById(submitXhsRebateSecondUpdateApproval.getAgentId());
        if (agentInfo == null){
            log.error("代理商信息获取失败，agentId={}", submitXhsRebateSecondUpdateApproval.getAgentId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        //调用飞书提交审批
        // 插入返点更新审批记录
        XhsRebateUpdateSecondApproval xhsRebateUpdateSecondApproval = new XhsRebateUpdateSecondApproval();
        xhsRebateUpdateSecondApproval.setAgentId(submitXhsRebateSecondUpdateApproval.getAgentId());
        xhsRebateUpdateSecondApproval.setApplicantId(userId);
        xhsRebateUpdateSecondApproval.setApprovalStatusCode("PENDING_APPROVAL");
        xhsRebateUpdateSecondApproval.setAdvertiserAcctNum(xhsAdvertiserAcctInfoList.size());
        xhsRebateUpdateSecondApproval.setEffectiveTime(submitXhsRebateSecondUpdateApproval.getEffectiveTime());
        xhsRebateUpdateSecondApproval.setRebateType(submitXhsRebateSecondUpdateApproval.getRebateType());
        xhsRebateUpdateSecondApproval.setRebateTypeName(submitXhsRebateSecondUpdateApproval.getRebateTypeName());
        xhsRebateUpdateSecondApproval.setPublicPolicy(submitXhsRebateSecondUpdateApproval.getPublicPolicy());
        xhsRebateUpdateSecondApproval.setPrivatePolicy(submitXhsRebateSecondUpdateApproval.getPrivatePolicy());
        xhsRebateUpdateSecondApproval.setPublicAfter(submitXhsRebateSecondUpdateApproval.getPublicAfter());
        xhsRebateUpdateSecondApproval.setPrivateAfter(submitXhsRebateSecondUpdateApproval.getPrivateAfter());
        xhsRebateUpdateSecondApproval.setCreateBy(userId);
        xhsRebateUpdateSecondApproval.setUpdateBy(userId);
        this.save(xhsRebateUpdateSecondApproval);
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        List<JSONObject> feiShuApprovalParam = this.getFeiShuApprovalParam(approvalTemplate, agentInfo, rebateInfoList, submitXhsRebateSecondUpdateApproval, sysUser);
        CreateApprovalInstancesReqVo createApprovalInstancesReqVo = new CreateApprovalInstancesReqVo();
        createApprovalInstancesReqVo.setTenantAccessToken(tenantAccessToken);
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplate.getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(feiShuApprovalParam.toString());
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},formDataList={}", tenantAccessToken, approvalTemplate.getTemplateCode(), sysUser.getOpenUserId(), feiShuApprovalParam);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }
        xhsRebateUpdateSecondApproval.setApprovalCode(approvalInstances.getData());
        this.updateById(xhsRebateUpdateSecondApproval);
        List<XhsRebateUpdateSecondApprovalDetail> xhsRebateUpdateSecondApprovalDetails = new ArrayList<>();
        for (QueryXhsRebateSecondInfoRespVo queryXhsRebateSecondInfoRespVo : rebateInfoList) {
            XhsRebateUpdateSecondApprovalDetail xhsRebateUpdateSecondApprovalDetail = new XhsRebateUpdateSecondApprovalDetail();
            xhsRebateUpdateSecondApprovalDetail.setXhsRebateUpdateApprovalId(xhsRebateUpdateSecondApproval.getId());
            xhsRebateUpdateSecondApprovalDetail.setRebateInfoId(queryXhsRebateSecondInfoRespVo.getId());
            xhsRebateUpdateSecondApprovalDetail.setCreateBy(userId);
            xhsRebateUpdateSecondApprovalDetail.setUpdateBy(userId);
            xhsRebateUpdateSecondApprovalDetails.add(xhsRebateUpdateSecondApprovalDetail);
        }
        xhsRebateUpdateSecondApprovalDetailMapper.insert(xhsRebateUpdateSecondApprovalDetails);
        return Collections.emptyMap();
    }

    @Override
    public List<String> findLinkedSubAdvertiserIds(Long id) {
        return baseMapper.findLinkedSubAdvertiserIds(id);
    }

    @Override
    public Page<QueryXhsRebateSecondUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, Long agentId) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, subAdvertiserId, agentId);
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<XhsRebateUpdateSecondApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsRebateUpdateSecondApproval::getApprovalCode, approvalCode).eq(XhsRebateUpdateSecondApproval::getDeleted, 1);
        XhsRebateUpdateSecondApproval xhsRebateUpdateSecondApproval = this.getOne(queryWrapper);
        if (xhsRebateUpdateSecondApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        xhsRebateUpdateSecondApproval.setApprovalStatusCode(approvalStatus);
        xhsRebateUpdateSecondApproval.setUpdateTime(null);
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            // 审批不等于审批通过，更新审批状态
            return this.updateById(xhsRebateUpdateSecondApproval);
        }
        LambdaQueryWrapper<XhsRebateUpdateSecondApprovalDetail> updateApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        updateApprovalDetailLambdaQueryWrapper.eq(XhsRebateUpdateSecondApprovalDetail::getXhsRebateUpdateApprovalId, xhsRebateUpdateSecondApproval.getId());
        List<XhsRebateUpdateSecondApprovalDetail> xhsRebateUpdateSecondApprovalDetails = xhsRebateUpdateSecondApprovalDetailMapper.selectList(updateApprovalDetailLambdaQueryWrapper);
        xhsRebateUpdateSecondApprovalDetails.forEach(
                xhsRebateUpdateSecondApprovalDetail -> {
                    // 提交定时任务
                    //判断生效时间是否小于等钱时间2分钟，是则修改生效时间
                    boolean isEffect = false;
                    Calendar next2MINUTE = Calendar.getInstance();
                    next2MINUTE.add(Calendar.MINUTE, 20);
                    if (xhsRebateUpdateSecondApproval.getEffectiveTime().before(next2MINUTE.getTime())) {
                        isEffect = true;
                    }
                    // 获取被修改的返点信息
                    XhsRebateSecondInfo xhsRebateSecondInfo = xhsRebateSecondInfoService.getById(xhsRebateUpdateSecondApprovalDetail.getRebateInfoId());
                    if (xhsRebateSecondInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"返点信息不存在");
                    }
                    UpdateXhsRebateSecondInfoReqVo updateXhsRebateSecondInfoReqVo = new UpdateXhsRebateSecondInfoReqVo();
                    updateXhsRebateSecondInfoReqVo.setAgentId(xhsRebateSecondInfo.getAgentId());
                    updateXhsRebateSecondInfoReqVo.setAdvertiserAcctInfoId(xhsRebateSecondInfo.getAdvertiserAcctInfoId());
                    updateXhsRebateSecondInfoReqVo.setRebateType(xhsRebateUpdateSecondApproval.getRebateType() != null? xhsRebateUpdateSecondApproval.getRebateType():xhsRebateSecondInfo.getRebateType());
                    if (isEffect) {
                        updateXhsRebateSecondInfoReqVo.setEffectiveTime(new Date());
                        updateXhsRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
                    } else {
                        updateXhsRebateSecondInfoReqVo.setEffectiveTime(xhsRebateUpdateSecondApproval.getEffectiveTime());
                        updateXhsRebateSecondInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
                    }
                    updateXhsRebateSecondInfoReqVo.setPublicPolicy(xhsRebateUpdateSecondApproval.getPublicPolicy());
                    updateXhsRebateSecondInfoReqVo.setPublicAfter(xhsRebateUpdateSecondApproval.getPublicAfter());
                    updateXhsRebateSecondInfoReqVo.setPrivatePolicy(xhsRebateUpdateSecondApproval.getPrivatePolicy());
                    updateXhsRebateSecondInfoReqVo.setPrivateAfter(xhsRebateUpdateSecondApproval.getPrivateAfter());
                    updateXhsRebateSecondInfoReqVo.setUpdateBy(xhsRebateUpdateSecondApproval.getApplicantId());
                    Long insertRebateId = xhsRebateSecondInfoService.update(updateXhsRebateSecondInfoReqVo);
                    if (insertRebateId == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "更新返点失败");
                    }
                    if (updateXhsRebateSecondInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                        addSysJobReqVo.setJobId(insertRebateId.toString());
                        addSysJobReqVo.setJobName("xhsRebateSecondInfoUpdateInEffective");
                        addSysJobReqVo.setJobGroup("base");
                        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.XhsRebateSecondInfoUpdateInEffective");
                        addSysJobReqVo.setStartTime(xhsRebateUpdateSecondApproval.getEffectiveTime());
                        addSysJobReqVo.setIsImmediate(1);
                        addSysJobReqVo.setStatus(1);
                        jobFeignService.insertJob(addSysJobReqVo);
                    }
                }
        );
        return this.updateById(xhsRebateUpdateSecondApproval);
    }

    @Override
    public Map<String, List<String>> checkApproval(Long corporateId, String userId, CheckXhsRebateSecondUpdateApproval checkXhsRebateSecondUpdateApproval) {
        // 获取所有返点信息
        // 解析广告账户
        String[] advertiserAcctArr = checkXhsRebateSecondUpdateApproval.getAdvertiserAcct().split("\\r?\\n");
        if (advertiserAcctArr.length == 0){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "广告账户不能为空");
        }
        Map<String, List<String>> resultMap = new HashMap<>();
        // 广告账户去重
        List<String> subAdvertiserIdList = Arrays.stream(advertiserAcctArr).distinct().collect(Collectors.toList());
        List<String> notInAdAcctSubAdvertiserId = xhsAdvertiserAcctInfoMapper.findNotInAdAcctSubAdvertiserId(subAdvertiserIdList, corporateId);
        if (!CollectionUtils.isEmpty(notInAdAcctSubAdvertiserId)) {
            resultMap.put("notInAdAcctSubAdvertiserId", notInAdAcctSubAdvertiserId);
        }
        if (notInAdAcctSubAdvertiserId.size() == subAdvertiserIdList.size()){
            return resultMap;
        }
        subAdvertiserIdList.removeIf(notInAdAcctSubAdvertiserId::contains);
        // 获取所有广告账户信息
        List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoList = xhsAdvertiserAcctInfoMapper.findBySubAdvertiserIds(subAdvertiserIdList);
        Map<String, List<String>> checkApprovalMap = this.checkApproval(xhsAdvertiserAcctInfoList, checkXhsRebateSecondUpdateApproval.getAgentId());
        if (!CollectionUtils.isEmpty(checkApprovalMap)){
            resultMap.putAll(checkApprovalMap);
        }
        if (!CollectionUtils.isEmpty(resultMap)){
            return resultMap;
        }
        return Collections.emptyMap();
    }

    private Map<String, List<String>> checkApproval(List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoList, Long agentId) {
        Map<String, List<String>> resultMap = new HashMap<>();
        // 判断广告账户是否属于当前代理商
        List<String> notInAdAcctSubAdvertiserIdByCustId = xhsAdvertiserAcctInfoList.stream().filter(xhsAdvertiserAcctInfo -> !xhsAdvertiserAcctInfo.getAgentId().equals(agentId)).map(XhsAdvertiserAcctInfo::getSubAdvertiserId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(notInAdAcctSubAdvertiserIdByCustId)){
            resultMap.put("notInAdAcctSubAdvertiserIdByAgentId", notInAdAcctSubAdvertiserIdByCustId);
        }
        List<Long> xhsAdvertiserAcctInfoIdList = xhsAdvertiserAcctInfoList.stream().map(XhsAdvertiserAcctInfo::getId).collect(Collectors.toList());
        // 判断广告账户是否新增过二代返点
        List<String> notInRebateInfoByAdvertiserAcctInfoIds = xhsRebateSecondInfoMapper.findNotInRebateInfoByAdvertiserAcctInfoIds(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(notInRebateInfoByAdvertiserAcctInfoIds)){
            resultMap.put("notInRebateInfoByAdvertiserAcctInfoIds",notInRebateInfoByAdvertiserAcctInfoIds);
        }
        // 判断广告账户是存在审批中的审批记录
        List<String> inPendingApprovalByAdvertiserAcctInfoIds = xhsRebateUpdateSecondApprovalDetailMapper.findInPendingApprovalByAdvertiserAcctInfoIds(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(inPendingApprovalByAdvertiserAcctInfoIds)){
            resultMap.put("inPendingApprovalByAdvertiserAcctInfoIds", inPendingApprovalByAdvertiserAcctInfoIds);
        }
        // 判断广告账户是否存在待生效的返点规则
        List<String> pendingEefectiveBySubAdvertiserIds = xhsRebateSecondInfoMapper.findsubAdvertiserIdByPendingEefective(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(pendingEefectiveBySubAdvertiserIds))
        {
            resultMap.put("pendingEefectiveBySubAdvertiserIds", pendingEefectiveBySubAdvertiserIds);
        }
        return resultMap;
    }

    /**
     *
     * @param approvalTemplate 审批模板
     * @param historyXhsRebateInfoList 历史返点信息
     * @param submitXhsRebateSecondUpdateApproval 提交更新返点审批
     * @return 组装完成的飞书审批参数
     * @Description: 组装飞书审批参数
     */
    private List<JSONObject> getFeiShuApprovalParam(ApprovalTemplate approvalTemplate, AgentInfo agentInfo, List<QueryXhsRebateSecondInfoRespVo> historyXhsRebateInfoList, SubmitXhsRebateSecondUpdateApproval submitXhsRebateSecondUpdateApproval, SysUser sysUser){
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
                param.put("value", DateUtils.dateTimeToStr(submitXhsRebateSecondUpdateApproval.getEffectiveTime()));
            }else if(itemJson.getString("name").equals("返点类型")){
                param.put("value", submitXhsRebateSecondUpdateApproval.getRebateTypeName());
            } else if (itemJson.getString("name").equals("对公政策")){
                param.put("value", submitXhsRebateSecondUpdateApproval.getPublicPolicy().toString());
            } else if (itemJson.getString("name").equals("对私政策")){
                param.put("value", submitXhsRebateSecondUpdateApproval.getPrivatePolicy().toString());
            } else if (itemJson.getString("name").equals("对公后返")){
                param.put("value", submitXhsRebateSecondUpdateApproval.getPublicAfter().toString());
            } else if (itemJson.getString("name").equals("对私后返")){
                param.put("value", submitXhsRebateSecondUpdateApproval.getPrivateAfter().toString());
            } else if (itemJson.getString("name").equals("明细")){
                JSONArray adChildren = itemJson.getJSONArray("children");
                List<List<JSONObject>> detail = new ArrayList<>();
                for (QueryXhsRebateSecondInfoRespVo historyXhsRebateInfo : historyXhsRebateInfoList) {
                    List<JSONObject> rebateInfoDetailJsons = new ArrayList<>();
                    adChildren.forEach(adItem -> {
                        JSONObject aditemJson = (JSONObject) adItem;
                        JSONObject adParam = new JSONObject();
                        adParam.put("id", aditemJson.getString("id"));
                        adParam.put("type", aditemJson.getString("type"));
                        if (aditemJson.getString("name").equals("子账户名称")){
                            adParam.put("value", historyXhsRebateInfo.getSubAdvertiserName());
                        } else if (aditemJson.getString("name").equals("子账户ID")){
                            adParam.put("value", historyXhsRebateInfo.getSubAdvertiserId());
                        }else if (aditemJson.getString("name").equals("所属代理商")){
                            adParam.put("value", historyXhsRebateInfo.getAgentName());
                        } else if (aditemJson.getString("name").equals("代理商")){
                            adParam.put("value", historyXhsRebateInfo.getAgentName());
                        } else if (aditemJson.getString("name").equals("返点类型")){
                            adParam.put("value", historyXhsRebateInfo.getRebateTypeName());
                        } else if (aditemJson.getString("name").equals("对公政策")){
                            adParam.put("value", historyXhsRebateInfo.getPublicPolicy().toString());
                        } else if (aditemJson.getString("name").equals("对私政策")){
                            adParam.put("value", historyXhsRebateInfo.getPrivatePolicy().toString());
                        } else if (aditemJson.getString("name").equals("对公后返")){
                            adParam.put("value", historyXhsRebateInfo.getPublicAfter().toString());
                        } else if (aditemJson.getString("name").equals("对私后返")){
                            adParam.put("value", historyXhsRebateInfo.getPrivateAfter().toString());
                        }
                        rebateInfoDetailJsons.add(adParam);
                    });
                    detail.add(rebateInfoDetailJsons);
                }
                param.put("value", detail);
            }
            formDataList.add(param);
        });
        return formDataList;
    }
}
