package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.bean.ocean.ApprovalType;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.ApprovalTemplateMapper;
import com.semple.manager.base.mapper.ocean.ApprovalTypeMapper;
import com.semple.manager.base.service.ocean.ApprovalTemplateService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.resp.FeishuApprovalsRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalTemplateServiceImpl
 * @date 2024/8/5
 * @description 审批模版service实现类
 */
@Service
public class ApprovalTemplateServiceImpl extends ServiceImpl<ApprovalTemplateMapper, ApprovalTemplate> implements ApprovalTemplateService {
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;

    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;

    @Autowired
    private ApprovalTypeMapper approvalTypeMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Boolean insert(Long corporateId, String userId, ApprovalTemplate approvalTemplate) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getPlatformId, approvalTemplate.getPlatformId())
                .eq(ApprovalTemplate::getApprovalTypeId, approvalTemplate.getApprovalTypeId())
                .eq(ApprovalTemplate::getTemplateCode, approvalTemplate.getTemplateCode());
        if (approvalTemplateMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "此审批类型模版已存在");
        }
        // 获取租户tenantAccessToken
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            throw new BaseServiceException(ExceptionEnum.FEISHU_TENANT_ACCESS_TOKEN_ERROR);
        }
        Result<FeishuApprovalsRespVo> feishuApprovalsRespVoResult = feishuApprovalFeignService.getApprovals(tenantAccessToken, approvalTemplate.getTemplateCode());
        if (!"000000".equals(feishuApprovalsRespVoResult.getCode())) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_UNKNOWN_FAIL);
        }
        // 校验审批模版和本平台是否一致
        // 1 获取审批类型控件信息
        ApprovalType approvalType = approvalTypeMapper.selectById(approvalTemplate.getApprovalTypeId());
        if (approvalType == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型不存在");
        }
        JSONObject approvalTypeForm = new JSONObject(approvalType.getForm());
        if (!StringUtils.hasLength(approvalTypeForm.toString())) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "审批类型控件信息为空");
        }
        if (feishuApprovalsRespVoResult.getData() == null) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "飞书审批模版不存在");
        }
        approvalTemplate.setForm(feishuApprovalsRespVoResult.getData().getForm());
        // 2 比较飞书审批控件类型和本平台类型是佛相同
        JSONArray formsJson = new JSONArray(feishuApprovalsRespVoResult.getData().getForm());
        if (approvalTypeForm.keySet().size() != formsJson.length()) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "飞书审批控件数量不一致");
        }
        formsJson.forEach(
                (form) -> {
                    JSONObject formJson = (JSONObject) form;
                    if (!approvalTypeForm.has(formJson.getString("name"))){
                        throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "审批控件不一致"+formJson.getString("name"));
                    }
                    if(formJson.has("children") && !approvalTypeForm.getJSONArray(formJson.getString("name")).get(0).equals(formJson.getString("type"))){
                        throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "审批控件不一致"+formJson.getString("name"));
                    }
                    if (!formJson.has("children") && !approvalTypeForm.getString(formJson.getString("name")).equals(formJson.getString("type"))){
                        throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "审批控件不一致"+formJson.getString("name"));
                    }
                    if (formJson.has("children")) {
                        JSONArray approvalTypeFormChildrens = approvalTypeForm.getJSONArray(formJson.getString("name"));
                        if (approvalTypeFormChildrens.length() < 2) {
                            throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "飞书审批控件数量不一致"+formJson.getString("name"));
                        }
                        JSONObject approvalTypeFormChildren = new JSONObject(approvalTypeFormChildrens.getString(1));
                        JSONArray children = formJson.getJSONArray("children");
                        if (approvalTypeFormChildren.length() != children.length()) {
                            throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "飞书审批控件数量不一致"+formJson.getString("name"));
                        }
                        children.forEach(
                                (child) -> {
                                    JSONObject childJson = (JSONObject) child;
                                    if (!approvalTypeFormChildren.has(childJson.getString("name")) || !approvalTypeFormChildren.getString(childJson.getString("name")).equals(childJson.getString("type"))) {
                                        throw new BaseServiceException(ExceptionEnum.APPROVAL_CHECK_FAIL.getCode(), "审批控件不一致"+childJson.getString("name"));
                                    }
                                }
                        );
                    }

                }
        );
        // 调用审批事假订阅接口，订阅审批事件
        Result<Integer> subscribeApprovalResult = feishuApprovalFeignService.subscribeApproval(tenantAccessToken, approvalTemplate.getTemplateCode());
        if (!subscribeApprovalResult.getCode().equals("000000") || !subscribeApprovalResult.getData().equals(0)) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_SUBSCRIBE_FAIL.getCode(), "订阅审批失败");
        }
        approvalTemplate.setCorporateId(corporateId);
        approvalTemplate.setCreateBy(userId);
        approvalTemplate.setUpdateBy(userId);
        return this.save(approvalTemplate);
    }

    @Override
    public Boolean deleteById(Long corporateId, String userId, Long id) {
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectById(id);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批模版不存在");
        }
        // 获取租户tenantAccessToken
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            throw new BaseServiceException(ExceptionEnum.FEISHU_TENANT_ACCESS_TOKEN_ERROR);
        }
        Result<Integer> unsubscribeApproval = feishuApprovalFeignService.unsubscribeApproval(tenantAccessToken, approvalTemplate.getTemplateCode());
        if (!unsubscribeApproval.getCode().equals("000000") || !unsubscribeApproval.getData().equals(0)) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_UNSUBSCRIBE_FAIL);
        }
        LambdaUpdateWrapper<ApprovalTemplate> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ApprovalTemplate::getId, id)
                .set(ApprovalTemplate::getDeleted, 0)
                .set(ApprovalTemplate::getUpdateBy, userId)
                .set(ApprovalTemplate::getUpdateTime, new Date());
        return this.update(wrapper);
    }

    @Override
    public Page<QueryApprovalTemplateRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String templateName, String platformId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<ApprovalTemplate> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted", 1)
                .eq("t.corporate_id", corporateId);
        if (StringUtils.hasLength(templateName)) {
            wrapper.like("t.template_name", templateName);
        }
        if (StringUtils.hasLength(platformId)) {
            wrapper.eq("t.platform_id", platformId);
        }
        wrapper.orderByDesc("t.create_time");
        return (Page<QueryApprovalTemplateRespVo>) approvalTemplateMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), wrapper);
    }

    @Override
    public List<QueryApprovalTemplateRespVo> findList(Long corporateId, String templateCode, String orderBy) {
        QueryWrapper<ApprovalTemplate> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted", 1)
                .eq("t.corporate_id", corporateId);
        if (StringUtils.hasLength(orderBy) && orderBy.equals("asc")) {
            wrapper.orderByAsc("t.create_time");
        }
        if (StringUtils.hasLength(orderBy) && orderBy.equals("desc")) {
            wrapper.orderByDesc("t.create_time");
        }
        if (StringUtils.hasLength(templateCode)) {
            wrapper.like("t.template_code", templateCode);
        }
        return approvalTemplateMapper.findList(wrapper);
    }

    @Override
    public List<QueryApprovalTemplateRespVo> findInList(Long corporateId, String templateCode) {
        QueryWrapper<ApprovalTemplate> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted", 1)
                .eq("t.corporate_id", corporateId)
                .eq("t.template_code", templateCode) ;
        return approvalTemplateMapper.findInList(wrapper);
    }
}
