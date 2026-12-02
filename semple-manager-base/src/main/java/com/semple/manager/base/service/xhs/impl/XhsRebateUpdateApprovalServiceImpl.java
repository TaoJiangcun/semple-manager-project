package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.RebateType;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.xhs.*;
import com.semple.manager.base.enums.EffectiveStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.ApprovalTemplateMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.RebateTypeMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.xhs.*;
import com.semple.manager.base.service.xhs.XhsRebateInfoService;
import com.semple.manager.base.service.xhs.XhsRebateUpdateApprovalService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.UpdateXhsRebateInfoReqVo;
import com.semple.manager.base.vo.req.xhs.CheckXhsRebateUpdateApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateUpdateApproval;
import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateUpdateApprovalRespVo;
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
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年03月24日 17:45
 * @description
 */
@Slf4j
@Service
public class XhsRebateUpdateApprovalServiceImpl extends ServiceImpl<XhsRebateUpdateApprovalMapper, XhsRebateUpdateApproval> implements XhsRebateUpdateApprovalService {

    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;

    @Autowired
    private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;
    @Autowired
    private XhsRebateUpdateApprovalDetailMapper xhsRebateUpdateApprovalDetailMapper;

    @Autowired
    private XhsRebateInfoMapper xhsRebateInfoMapper;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private XhsRebateInfoService xhsRebateInfoService;

    @Autowired
    private RebateTypeMapper rebateTypeMapper;

    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;

    @Autowired
    private JobFeignService jobFeignService;

    @Autowired
    private RedisUtils redisUtils;



    @Transactional
    @Override
    public Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateUpdateApproval submitXhsRebateUpdateApproval) {
        // 判断审批模版是否存在
        QueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new QueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq("t.corporate_id", corporateId)
                .eq("s3.platform_name", "小红书").eq("t.deleted", 1)
                .eq("t.approval_type_id", submitXhsRebateUpdateApproval.getApprovalTypeId());
        List<QueryApprovalTemplateRespVo> approvalTemplateList = approvalTemplateMapper.findInList(rebateTypeLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(approvalTemplateList)) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        if (submitXhsRebateUpdateApproval.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateUpdateApproval.getPublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (submitXhsRebateUpdateApproval.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateUpdateApproval.getPublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (submitXhsRebateUpdateApproval.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateUpdateApproval.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (submitXhsRebateUpdateApproval.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateUpdateApproval.getPrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
         // 获取所有返点信息
        QueryWrapper<XhsRebateInfo> rebateInfoQueryWrapper = new QueryWrapper<>();
        rebateInfoQueryWrapper.eq("t.deleted", 1).in("t.id", submitXhsRebateUpdateApproval.getRebateInfoIds());
        List<QueryXhsRebateInfoRespVo> rebateInfoList = xhsRebateInfoMapper.findInList(rebateInfoQueryWrapper);
        if (CollectionUtils.isEmpty(rebateInfoList)){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "返点信息不存在");
        }
        // 判断返点类型是否更新
        if (submitXhsRebateUpdateApproval.getRebateType() != null) {
            RebateType rebateType = rebateTypeMapper.selectById(submitXhsRebateUpdateApproval.getRebateType());
            submitXhsRebateUpdateApproval.setRebateTypeName(rebateType.getRebateTypeName());
        }
        // 从返点解析小红书子账户id
        List<String> subAdvertiserIdList = rebateInfoList.stream().map(QueryXhsRebateInfoRespVo::getSubAdvertiserId).distinct().collect(Collectors.toList());
        // 获取所有广告账户信息
        List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoList = xhsAdvertiserAcctInfoMapper.findBySubAdvertiserIds(subAdvertiserIdList);
        Map<String, List<String>> resultMap = this.checkApproval(xhsAdvertiserAcctInfoList, submitXhsRebateUpdateApproval.getCustId());
        if (!CollectionUtils.isEmpty(resultMap)){
            return resultMap;
        }
        CustomerInfo customerInfo = customerInfoMapper.selectById(submitXhsRebateUpdateApproval.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", submitXhsRebateUpdateApproval.getCustId());
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "客户信息获取失败");
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", userId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        //调用飞书提交审批
        // 插入返点更新审批记录
        XhsRebateUpdateApproval xhsRebateUpdateApproval = new XhsRebateUpdateApproval();
        xhsRebateUpdateApproval.setApplicantId(userId);
        xhsRebateUpdateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        xhsRebateUpdateApproval.setCustId(submitXhsRebateUpdateApproval.getCustId());
        xhsRebateUpdateApproval.setAdvertiserAcctNum(xhsAdvertiserAcctInfoList.size());
        xhsRebateUpdateApproval.setEffectiveTime(submitXhsRebateUpdateApproval.getEffectiveTime());
        xhsRebateUpdateApproval.setRebateType(submitXhsRebateUpdateApproval.getRebateType());
        xhsRebateUpdateApproval.setRebateTypeName(submitXhsRebateUpdateApproval.getRebateTypeName());
        xhsRebateUpdateApproval.setPublicPolicy(submitXhsRebateUpdateApproval.getPublicPolicy());
        xhsRebateUpdateApproval.setPrivatePolicy(submitXhsRebateUpdateApproval.getPrivatePolicy());
        xhsRebateUpdateApproval.setPublicAfter(submitXhsRebateUpdateApproval.getPublicAfter());
        xhsRebateUpdateApproval.setPrivateAfter(submitXhsRebateUpdateApproval.getPrivateAfter());
        xhsRebateUpdateApproval.setCreateBy(userId);
        xhsRebateUpdateApproval.setUpdateBy(userId);
        this.save(xhsRebateUpdateApproval);
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        List<JSONObject> feiShuApprovalParam = this.getFeiShuApprovalParam(approvalTemplateList.get(0), customerInfo, rebateInfoList, submitXhsRebateUpdateApproval, sysUser);
        CreateApprovalInstancesReqVo createApprovalInstancesReqVo = new CreateApprovalInstancesReqVo();
        createApprovalInstancesReqVo.setTenantAccessToken(tenantAccessToken);
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplateList.get(0).getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(feiShuApprovalParam.toString());
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},formDataList={}", tenantAccessToken, approvalTemplateList.get(0).getTemplateCode(), sysUser.getOpenUserId(), feiShuApprovalParam);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }
        xhsRebateUpdateApproval.setApprovalCode(approvalInstances.getData());
        this.updateById(xhsRebateUpdateApproval);
        List<XhsRebateUpdateApprovalDetail> xhsRebateUpdateApprovalDetailList = new ArrayList<>();
        for (QueryXhsRebateInfoRespVo queryXhsRebateInfoRespVo : rebateInfoList) {
            XhsRebateUpdateApprovalDetail xhsRebateUpdateApprovalDetail = new XhsRebateUpdateApprovalDetail();
            xhsRebateUpdateApprovalDetail.setXhsRebateUpdateApprovalId(xhsRebateUpdateApproval.getId());
            xhsRebateUpdateApprovalDetail.setRebateInfoId(queryXhsRebateInfoRespVo.getId());
            xhsRebateUpdateApprovalDetail.setCreateBy(userId);
            xhsRebateUpdateApprovalDetail.setUpdateBy(userId);
            xhsRebateUpdateApprovalDetailList.add(xhsRebateUpdateApprovalDetail);
        }
        xhsRebateUpdateApprovalDetailMapper.insert(xhsRebateUpdateApprovalDetailList);
        return Collections.emptyMap();
    }

    @Override
    public List<String> findLinkedSubAdvertiserIds(Long id) {
        return baseMapper.findLinkedSubAdvertiserIds(id);
    }

    @Override
    public Page<QueryXhsRebateUpdateApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, String custId) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, subAdvertiserId, custId);
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<XhsRebateUpdateApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsRebateUpdateApproval::getApprovalCode, approvalCode).eq(XhsRebateUpdateApproval::getDeleted, 1);
        XhsRebateUpdateApproval xhsRebateUpdateApproval = this.getOne(queryWrapper);
        if (xhsRebateUpdateApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        xhsRebateUpdateApproval.setApprovalStatusCode(approvalStatus);
        xhsRebateUpdateApproval.setUpdateTime(null);
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            // 审批不等于审批通过，更新审批状态
            return this.updateById(xhsRebateUpdateApproval);
        }
        LambdaQueryWrapper<XhsRebateUpdateApprovalDetail> updateApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        updateApprovalDetailLambdaQueryWrapper.eq(XhsRebateUpdateApprovalDetail::getXhsRebateUpdateApprovalId, xhsRebateUpdateApproval.getId());
        List<XhsRebateUpdateApprovalDetail> rebateUpdateApprovalDetailList = xhsRebateUpdateApprovalDetailMapper.selectList(updateApprovalDetailLambdaQueryWrapper);
        rebateUpdateApprovalDetailList.forEach(
                rebateUpdateApprovalDetail -> {
                    // 提交定时任务
                    //判断生效时间是否小于等钱时间2分钟，是则修改生效时间
                    boolean isEffect = false;
                    Calendar next2MINUTE = Calendar.getInstance();
                    next2MINUTE.add(Calendar.MINUTE, 20);
                    if (xhsRebateUpdateApproval.getEffectiveTime().before(next2MINUTE.getTime())) {
                        isEffect = true;
                    }
                    // 获取被修改的返点信息
                    XhsRebateInfo xhsRebateInfo = xhsRebateInfoService.getById(rebateUpdateApprovalDetail.getRebateInfoId());
                    if (xhsRebateInfo == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"返点信息不存在");
                    }
                    UpdateXhsRebateInfoReqVo updateXhsRebateInfoReqVo = new UpdateXhsRebateInfoReqVo();
                    updateXhsRebateInfoReqVo.setCustId(xhsRebateInfo.getCustId());
                    updateXhsRebateInfoReqVo.setAgentId(xhsRebateInfo.getAgentId());
                    updateXhsRebateInfoReqVo.setAdvertiserAcctInfoId(xhsRebateInfo.getAdvertiserAcctInfoId());
                    updateXhsRebateInfoReqVo.setRebateType(xhsRebateUpdateApproval.getRebateType() != null? xhsRebateUpdateApproval.getRebateType():xhsRebateInfo.getRebateType());
                    if (isEffect) {
                        updateXhsRebateInfoReqVo.setEffectiveTime(new Date());
                        updateXhsRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
                    } else {
                        updateXhsRebateInfoReqVo.setEffectiveTime(xhsRebateUpdateApproval.getEffectiveTime());
                        updateXhsRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
                    }
                    updateXhsRebateInfoReqVo.setPublicPolicy(xhsRebateUpdateApproval.getPublicPolicy());
                    updateXhsRebateInfoReqVo.setPublicAfter(xhsRebateUpdateApproval.getPublicAfter());
                    updateXhsRebateInfoReqVo.setPrivatePolicy(xhsRebateUpdateApproval.getPrivatePolicy());
                    updateXhsRebateInfoReqVo.setPrivateAfter(xhsRebateUpdateApproval.getPrivateAfter());
                    updateXhsRebateInfoReqVo.setUpdateBy(xhsRebateUpdateApproval.getApplicantId());
                    Long insertRebateId = xhsRebateInfoService.update(updateXhsRebateInfoReqVo);
                    if (insertRebateId == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "更新返点失败");
                    }
                    if (updateXhsRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                        AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                        addSysJobReqVo.setJobId(insertRebateId.toString());
                        addSysJobReqVo.setJobName("xhsRebateInfoUpdateInEffective");
                        addSysJobReqVo.setJobGroup("base");
                        addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.XhsRebateInfoUpdateInEffective");
                        addSysJobReqVo.setStartTime(xhsRebateUpdateApproval.getEffectiveTime());
                        addSysJobReqVo.setIsImmediate(1);
                        addSysJobReqVo.setStatus(1);
                        jobFeignService.insertJob(addSysJobReqVo);
                    }
                }
        );
        return this.updateById(xhsRebateUpdateApproval);
    }

    @Override
    public Map<String, List<String>> checkApproval(Long corporateId, String userId, CheckXhsRebateUpdateApproval checkoutUpdateApproval) {
        // 获取所有返点信息
        // 解析广告账户
        String[] advertiserAcctArr = checkoutUpdateApproval.getAdvertiserAcct().split("\\r?\\n");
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
        Map<String, List<String>> checkApprovalMap = this.checkApproval(xhsAdvertiserAcctInfoList, checkoutUpdateApproval.getCustId());
        if (!CollectionUtils.isEmpty(checkApprovalMap)){
            resultMap.putAll(checkApprovalMap);
        }
        if (!CollectionUtils.isEmpty(resultMap)){
            return resultMap;
        }
        return Collections.emptyMap();
    }

    private Map<String, List<String>> checkApproval(List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoList, String custId) {
        Map<String, List<String>> resultMap = new HashMap<>();
        // 判断广告账户是否属于当前客户
        List<String> notInAdAcctSubAdvertiserIdByCustId = xhsAdvertiserAcctInfoList.stream().filter(xhsAdvertiserAcctInfo -> !xhsAdvertiserAcctInfo.getCustId().equals(custId)).map(XhsAdvertiserAcctInfo::getSubAdvertiserId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(notInAdAcctSubAdvertiserIdByCustId)){
            resultMap.put("notInAdAcctSubAdvertiserIdByCustId", notInAdAcctSubAdvertiserIdByCustId);
        }
        List<Long> xhsAdvertiserAcctInfoIdList = xhsAdvertiserAcctInfoList.stream().map(XhsAdvertiserAcctInfo::getId).collect(Collectors.toList());
        // 判断广告账户是否新增过返点
        List<String> notInRebateInfoByAdvertiserAcctInfoIds = xhsRebateInfoMapper.findNotInRebateInfoByAdvertiserAcctInfoIds(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(notInRebateInfoByAdvertiserAcctInfoIds)){
            resultMap.put("notInRebateInfoByAdvertiserAcctInfoIds",notInRebateInfoByAdvertiserAcctInfoIds);
        }
        // 判断广告账户是存在审批中的审批记录
        List<String> inPendingApprovalByAdvertiserAcctInfoIds = xhsRebateUpdateApprovalDetailMapper.findInPendingApprovalByAdvertiserAcctInfoIds(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(inPendingApprovalByAdvertiserAcctInfoIds)){
            resultMap.put("inPendingApprovalByAdvertiserAcctInfoIds", inPendingApprovalByAdvertiserAcctInfoIds);
        }
        // 判断广告账户是否存在待生效的返点规则
        List<String> pendingEefectiveBySubAdvertiserIds = xhsRebateInfoMapper.findsubAdvertiserIdByPendingEefective(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(pendingEefectiveBySubAdvertiserIds))
        {
            resultMap.put("pendingEefectiveBySubAdvertiserIds", pendingEefectiveBySubAdvertiserIds);
        }
        return resultMap;
    }

    /**
     *
     * @param customerInfo 新客户信息
     * @param approvalTemplate 审批模板
     * @param historyXhsRebateInfoList 历史返点信息
     * @param submitXhsRebateUpdateApproval 提交更新返点审批
     * @return 组装完成的飞书审批参数
     * @Description: 组装飞书审批参数
     */
    private List<JSONObject> getFeiShuApprovalParam(QueryApprovalTemplateRespVo approvalTemplate,CustomerInfo customerInfo, List<QueryXhsRebateInfoRespVo> historyXhsRebateInfoList, SubmitXhsRebateUpdateApproval submitXhsRebateUpdateApproval, SysUser sysUser){
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 组装审批实例创建参数
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("所属客户")){
                param.put("value", customerInfo.getCustName());
            } else if(itemJson.getString("name").equals("申请人")){
                param.put("value", sysUser.getUserName());
            }else if (itemJson.getString("name").equals("生效时间")){
                param.put("value", DateUtils.dateTimeToStr(submitXhsRebateUpdateApproval.getEffectiveTime()));
            }else if(itemJson.getString("name").equals("返点类型")){
                param.put("value", submitXhsRebateUpdateApproval.getRebateTypeName());
            } else if (itemJson.getString("name").equals("对公政策")){
                param.put("value", submitXhsRebateUpdateApproval.getPublicPolicy().toString());
            } else if (itemJson.getString("name").equals("对私政策")){
                param.put("value", submitXhsRebateUpdateApproval.getPrivatePolicy().toString());
            } else if (itemJson.getString("name").equals("对公后返")){
                param.put("value", submitXhsRebateUpdateApproval.getPublicAfter().toString());
            } else if (itemJson.getString("name").equals("对私后返")){
                param.put("value", submitXhsRebateUpdateApproval.getPrivateAfter().toString());
            } else if (itemJson.getString("name").equals("明细")){
                JSONArray adChildren = itemJson.getJSONArray("children");
                List<List<JSONObject>> detail = new ArrayList<>();
                for (QueryXhsRebateInfoRespVo historyXhsRebateInfo : historyXhsRebateInfoList) {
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
                        }else if (aditemJson.getString("name").equals("所属客户")){
                            adParam.put("value", historyXhsRebateInfo.getCustName());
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
