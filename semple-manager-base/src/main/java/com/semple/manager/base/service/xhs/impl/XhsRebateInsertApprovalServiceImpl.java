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
import com.semple.manager.base.service.xhs.XhsRebateInsertApprovalService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddXhsRebateInfoReqVo;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateInsertApproval;
import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertApprovalRespVo;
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
 * @date 2025年03月20日 14:53
 * @description
 */
@Slf4j
@Service
public class XhsRebateInsertApprovalServiceImpl extends ServiceImpl<XhsRebateInsertApprovalMapper, XhsRebateInsertApproval> implements XhsRebateInsertApprovalService {

    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;

    @Autowired
    private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

    @Autowired
    private XhsRebateInsertApprovalDetailMapper xhsRebateInsertApprovalDetailMapper;

    @Autowired
    private XhsRebateInfoMapper xhsRebateInfoMapper;

    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private RebateTypeMapper rebateTypeMapper;

    @Autowired
    private CustomerInfoMapper customerInfoMapper;

    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;

    @Autowired
    private XhsRebateInfoService xhsRebateInfoService;

    @Autowired
    private JobFeignService jobFeignService;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    @Transactional
    public Map<String, List<String>> submitApproval(Long corporateId, String userId, SubmitXhsRebateInsertApproval submitXhsRebateApproval) {
        // 判断审批模版是否存在
        QueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new QueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq("t.corporate_id", corporateId)
                .eq("s3.platform_name", "小红书").eq("t.deleted", 1)
                .eq("t.approval_type_id", submitXhsRebateApproval.getApprovalTypeId());
        List<QueryApprovalTemplateRespVo> approvalTemplateList = approvalTemplateMapper.findInList(rebateTypeLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(approvalTemplateList)) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验返点信息是否小数点2位内
        if (submitXhsRebateApproval.getPublicPolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateApproval.getPublicPolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公政策最大支持小数点后两位");
        }
        if (submitXhsRebateApproval.getPublicAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateApproval.getPublicAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对公后返最大支持小数点后两位");
        }
        if (submitXhsRebateApproval.getPrivatePolicy().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateApproval.getPrivatePolicy().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私政策最大支持小数点后两位");
        }
        if (submitXhsRebateApproval.getPrivateAfter().compareTo(BigDecimal.ZERO) > 0 && submitXhsRebateApproval.getPrivateAfter().stripTrailingZeros().scale() > 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "对私后返最大支持小数点后两位");
        }
        // 判断生效方式
        if (submitXhsRebateApproval.getEffectiveType().equals(2)) {
            // 指定时间生效，判断生效时间是否大于今天
            LocalDate effectiveTime = DateUtils.dateToLocalDate(submitXhsRebateApproval.getEffectiveTime());
            if (effectiveTime.isBefore(LocalDate.now())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "生效时间必须大于今天");
            }
        }
        // 解析广告账户
        String[] advertiserAcctArr = submitXhsRebateApproval.getAdvertiserAcct().split("\\r?\\n");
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
        // 找出不属于该客户的广告账户
//        List<String> notInAdAcctSubAdvertiserIdByCustId = xhsAdvertiserAcctInfoMapper.findNotInAdvertiserAcctInfoIdByCustId(xhsAdvertiserAcctInfoIdList, corporateId, submitXhsRebateApproval.getCustId());
        // 判断广告账户是否属于当前客户
        List<String> notInAdAcctSubAdvertiserIdByCustId = xhsAdvertiserAcctInfoList.stream().filter(xhsAdvertiserAcctInfo -> !xhsAdvertiserAcctInfo.getCustId().equals(submitXhsRebateApproval.getCustId())).map(XhsAdvertiserAcctInfo::getSubAdvertiserId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(notInAdAcctSubAdvertiserIdByCustId)){
            resultMap.put("notInAdAcctSubAdvertiserIdByCustId", notInAdAcctSubAdvertiserIdByCustId);
        }
        // 找出审批中的广告账户
        List<String> inPendingApprovalBySubAdvertiserIds = xhsRebateInsertApprovalDetailMapper.findInPendingApprovalByAdvertiserAcctInfoIds(xhsAdvertiserAcctInfoIdList, corporateId);
        if (!CollectionUtils.isEmpty(inPendingApprovalBySubAdvertiserIds)) {
            resultMap.put("inPendingApprovalBySubAdvertiserIds", inPendingApprovalBySubAdvertiserIds);
        }
        // 找出在待生效或者生效中的广告账户
        List<String> inEefectiveAndPendingEefectiveBySubAdvertiserIds = xhsRebateInfoMapper.findsubAdvertiserIdByPendingEefectiveAndInEefective(xhsAdvertiserAcctInfoIdList);
        if (!CollectionUtils.isEmpty(inEefectiveAndPendingEefectiveBySubAdvertiserIds))
        {
            resultMap.put("inEefectiveAndPendingEefectiveBySubAdvertiserIds", inEefectiveAndPendingEefectiveBySubAdvertiserIds);
        }
        if (!CollectionUtils.isEmpty(resultMap)) {
            return resultMap;
        }
        XhsRebateInsertApproval rebateApproval = new XhsRebateInsertApproval();
        rebateApproval.setCustId(submitXhsRebateApproval.getCustId());
        rebateApproval.setApplicantId(userId);
        rebateApproval.setApprovalStatusCode("PENDING_APPROVAL");
        rebateApproval.setEffectiveType(submitXhsRebateApproval.getEffectiveType());
        rebateApproval.setRebateType(submitXhsRebateApproval.getRebateType());
        rebateApproval.setAdvertiserAcctNum(advertiserAcctArrList.size());
        if (submitXhsRebateApproval.getEffectiveType().equals(2)){
            rebateApproval.setEffectiveTime(submitXhsRebateApproval.getEffectiveTime());
        } else {
            rebateApproval.setEffectiveType(submitXhsRebateApproval.getEffectiveType());
        }
        rebateApproval.setPublicPolicy(submitXhsRebateApproval.getPublicPolicy());
        rebateApproval.setPrivatePolicy(submitXhsRebateApproval.getPrivatePolicy());
        rebateApproval.setPublicAfter(submitXhsRebateApproval.getPublicAfter());
        rebateApproval.setPrivateAfter(submitXhsRebateApproval.getPrivateAfter());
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
        // 获取客户名称
        CustomerInfo customerInfo =  customerInfoMapper.selectById(submitXhsRebateApproval.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", submitXhsRebateApproval.getCustId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        JSONArray from = new JSONArray(approvalTemplateList.get(0).getForm());
        // 组装审批实例创建参数
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("所属客户")){
                param.put("value", customerInfo.getCustName());
            } else if (itemJson.getString("name").equals("申请人")){
                param.put("value", sysUser.getUserName());
            }else if (itemJson.getString("name").equals("生效时间")){
                if (submitXhsRebateApproval.getEffectiveType().equals(1)){
                    param.put("value", "立即生效");
                } else {
                    param.put("value", DateUtils.dateTimeToStr(submitXhsRebateApproval.getEffectiveTime()));
                }
            } else if (itemJson.getString("name").equals("返点类型")) {
                RebateType rebateType = rebateTypeMapper.selectById(submitXhsRebateApproval.getRebateType());
                param.put("value", rebateType.getRebateTypeName());
            } else if (itemJson.getString("name").equals("对公政策")){
                param.put("value", submitXhsRebateApproval.getPublicPolicy().toString());
            } else if (itemJson.getString("name").equals("对私政策")) {
                param.put("value", submitXhsRebateApproval.getPrivatePolicy().toString());
            } else if (itemJson.getString("name").equals("对公后返")) {
                param.put("value", submitXhsRebateApproval.getPublicAfter().toString());
            } else if (itemJson.getString("name").equals("对私后返")) {
                param.put("value", submitXhsRebateApproval.getPrivateAfter().toString());
            } else if (itemJson.getString("name").equals("账户明细")){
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
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplateList.get(0).getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(formDataList.toString());
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},formDataList={}", tenantAccessToken, approvalTemplateList.get(0).getTemplateCode(), sysUser.getOpenUserId(), formDataList);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }
        rebateApproval.setApprovalCode(approvalInstances.getData());
        this.updateById(rebateApproval);
        List<XhsRebateInsertApprovalDetail> rebateInsertApprovalDetails = new ArrayList<>();
        for (XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo: xhsAdvertiserAcctInfoList){
            XhsRebateInsertApprovalDetail rebateInsertApprovalDetail = new XhsRebateInsertApprovalDetail();
            rebateInsertApprovalDetail.setXhsRebateInsertApprovalId(rebateApproval.getId());
            rebateInsertApprovalDetail.setAdvertiserAcctInfoId(xhsAdvertiserAcctInfo.getId());
            rebateInsertApprovalDetail.setCreateBy(userId);
            rebateInsertApprovalDetail.setUpdateBy(userId);
            rebateInsertApprovalDetails.add(rebateInsertApprovalDetail);
        }
        xhsRebateInsertApprovalDetailMapper.insert(rebateInsertApprovalDetails);
        return null;
    }

    @Override
    public List<String> findLinkedSubAdvertiserIds(Long id) {
        return xhsRebateInsertApprovalDetailMapper.findLinkedSubAdvertiserIds(id);
    }

    @Override
    public Page<QueryXhsRebateInsertApprovalRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String approvalStatusCode, String subAdvertiserId, String custId) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), corporateId, approvalStatusCode, subAdvertiserId, custId);
    }

    @Override
    public Boolean updateInsertRebateApproval(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        LambdaQueryWrapper<XhsRebateInsertApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhsRebateInsertApproval::getApprovalCode, approvalCode);
        XhsRebateInsertApproval xhsRebateInsertApproval =  this.getOne(queryWrapper);
        if (xhsRebateInsertApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        xhsRebateInsertApproval.setApprovalStatusCode(approvalStatus);
        xhsRebateInsertApproval.setUpdateTime(null);
        // 非审批通过直接更新
        if (!approvalStatus.equals("APPROVED_APPROVAL")) {
            return this.updateById(xhsRebateInsertApproval);
        }
        // 获取当前审批的详细信息
        LambdaQueryWrapper<XhsRebateInsertApprovalDetail> rebateInsertApprovalDetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateInsertApprovalDetailLambdaQueryWrapper.eq(XhsRebateInsertApprovalDetail::getXhsRebateInsertApprovalId, xhsRebateInsertApproval.getId())
                .eq(XhsRebateInsertApprovalDetail::getDeleted, 1);
        List<XhsRebateInsertApprovalDetail> rebateInsertApprovalDetails = xhsRebateInsertApprovalDetailMapper.selectList(rebateInsertApprovalDetailLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(rebateInsertApprovalDetails)) {
            log.error("审批详情不存在，xhsRebateInsertApprovalId={}", xhsRebateInsertApproval.getId());
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批详情不存在");
        }
        // 判断是否立即生效
        boolean isEffective = xhsRebateInsertApproval.getEffectiveType().equals(1) || xhsRebateInsertApproval.getEffectiveTime().getTime() < System.currentTimeMillis() + 60000;
        for (XhsRebateInsertApprovalDetail rebateInsertApprovalDetail : rebateInsertApprovalDetails){
            // 获取广告账户信息
            XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo = xhsAdvertiserAcctInfoMapper.selectById(rebateInsertApprovalDetail.getAdvertiserAcctInfoId());
            // 待添加返点信息保存逻辑
            AddXhsRebateInfoReqVo addXhsRebateInfoReqVo = new AddXhsRebateInfoReqVo();
            addXhsRebateInfoReqVo.setCustId(xhsRebateInsertApproval.getCustId());
            addXhsRebateInfoReqVo.setAgentId(xhsAdvertiserAcctInfo.getAgentId());
            addXhsRebateInfoReqVo.setRebateType(xhsRebateInsertApproval.getRebateType());
            if (isEffective) {
                addXhsRebateInfoReqVo.setEffectiveTime(new Date());
                addXhsRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.IN_EFFECTIVE.getCode());
            } else {
                addXhsRebateInfoReqVo.setEffectiveTime(xhsRebateInsertApproval.getEffectiveTime());
                addXhsRebateInfoReqVo.setEffectiveStatusCode(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode());
            }
            addXhsRebateInfoReqVo.setPublicPolicy(xhsRebateInsertApproval.getPublicPolicy());
            addXhsRebateInfoReqVo.setPublicAfter(xhsRebateInsertApproval.getPublicAfter());
            addXhsRebateInfoReqVo.setPrivatePolicy(xhsRebateInsertApproval.getPrivatePolicy());
            addXhsRebateInfoReqVo.setPrivateAfter(xhsRebateInsertApproval.getPrivateAfter());
            addXhsRebateInfoReqVo.setCreatedBy(xhsRebateInsertApproval.getApplicantId());
            addXhsRebateInfoReqVo.setAdvertiserAcctInfoId(xhsAdvertiserAcctInfo.getId());
            XhsRebateInfo r = xhsRebateInfoService.insert(addXhsRebateInfoReqVo);
            // 提交定时任务
            if (addXhsRebateInfoReqVo.getEffectiveStatusCode().equals(EffectiveStatusEnum.PENDING_EFFECTIVE.getCode())) {
                AddSysJobReqVo addSysJobReqVo = new AddSysJobReqVo();
                addSysJobReqVo.setJobId(r.getId().toString());
                addSysJobReqVo.setJobName("xhsRebateInfoUpdateInEffective");
                addSysJobReqVo.setJobGroup("base");
                addSysJobReqVo.setJobClass("com.semple.manager.quartz.job.base.XhsRebateInfoUpdateInEffective");
                addSysJobReqVo.setStartTime(xhsRebateInsertApproval.getEffectiveTime());
                addSysJobReqVo.setIsImmediate(1);
                addSysJobReqVo.setStatus(1);
                jobFeignService.insertJob(addSysJobReqVo);
            }
        }
        return this.updateById(xhsRebateInsertApproval);
    }
}
