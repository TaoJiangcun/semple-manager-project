package com.semple.manager.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ContractApproval;
import com.semple.manager.base.bean.ContractAssociationApproval;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.ContractAssociationTypeEnum;
import com.semple.manager.base.enums.ContractStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.mapper.ContractAssociationApprovalMapper;
import com.semple.manager.base.mapper.ocean.ApprovalTemplateMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ContractAssociationApprovalService;
import com.semple.manager.base.utils.FileUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryContractAssociationApprovalReqVo;
import com.semple.manager.base.vo.req.SubmitContractAssociationApproval;
import com.semple.manager.base.vo.resp.QueryContractAssociationApprovalRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.net.MalformedURLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2026年02月05日 10:39
 * @description
 */
@Slf4j
@Service
public class ContractAssociationApprovalServiceImpl extends ServiceImpl<ContractAssociationApprovalMapper, ContractAssociationApproval> implements ContractAssociationApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ContractApprovalMapper contractApprovalMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private BaseConfig baseConfig;


    @Transactional
    @Override
    public Boolean submitApproval(SubmitContractAssociationApproval submitContractAssociationApproval, String createBy) {
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, submitContractAssociationApproval.getCorporateId())
                .eq(ApprovalTemplate::getApprovalTypeId, 35);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(createBy);
        if (sysUser == null) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到申请人信息");
        }
        if(submitContractAssociationApproval.getContractType().equals(ContractAssociationTypeEnum.CONTRACT_ASSOCIATION.getCode()) && (submitContractAssociationApproval.getRelatedScreenshotUrl()==null || submitContractAssociationApproval.getRelatedScreenshotUrl().getFileUrls()==null)){
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "关联合同，请上传相关截图");
        }
        if (submitContractAssociationApproval.getContractType().equals(ContractAssociationTypeEnum.CONTRACT_REPORT.getCode())&& submitContractAssociationApproval.getContractId()==null){
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "报备合同，请选择合同");
        }
        ContractApproval contractApproval;
        if (ContractAssociationTypeEnum.CONTRACT_REPORT.getCode().equals(submitContractAssociationApproval.getContractType())){
            contractApproval = contractApprovalMapper.selectById(submitContractAssociationApproval.getContractId());
            if (contractApproval == null){
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "未获取到合同信息！");
            }
        } else {
            contractApproval = null;
        }
        ContractAssociationApproval contractAssociationApproval = new ContractAssociationApproval();
        contractAssociationApproval.setCorporateId(submitContractAssociationApproval.getCorporateId());
        contractAssociationApproval.setAdvertiserEntityName(submitContractAssociationApproval.getAdvertiserEntityName());
        contractAssociationApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        contractAssociationApproval.setContractType(submitContractAssociationApproval.getContractType());
        contractAssociationApproval.setCompanyPrincipal(submitContractAssociationApproval.getCompanyPrincipal());
        contractAssociationApproval.setAssociatedEntity(submitContractAssociationApproval.getAssociatedEntitys().stream().filter(Objects::nonNull).collect(Collectors.joining( ",")));
        if (submitContractAssociationApproval.getContractId() != null){
            contractAssociationApproval.setContractId(submitContractAssociationApproval.getContractId());
        }
        if (submitContractAssociationApproval.getRelatedScreenshotUrl()!=null && submitContractAssociationApproval.getRelatedScreenshotUrl().getFileUrls()!=null){
            contractAssociationApproval.setRelatedScreenshot(String.join(",",submitContractAssociationApproval.getRelatedScreenshotUrl().getFileUrls()));
        }
        contractAssociationApproval.setRemark(submitContractAssociationApproval.getRemark());
        contractAssociationApproval.setCreateBy(createBy);
        contractAssociationApproval.setUpdateBy(createBy);
        this.save(contractAssociationApproval);
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("合同类型")) {
                param.put("value", ContractAssociationTypeEnum.getByCode(submitContractAssociationApproval.getContractType()).getValue());
            }  else if (itemJson.getString("name").equals("广告主主体名称")) {
                param.put("value", submitContractAssociationApproval.getAdvertiserEntityName());
            } else if (itemJson.getString("name").equals("关联/报备主体")){
                StringBuilder stringBuilder = new StringBuilder();
                submitContractAssociationApproval.getAssociatedEntitys().forEach(associatedEntity -> {
                    stringBuilder.append(associatedEntity).append("\n");
                });
                param.put("value", stringBuilder.substring(0,stringBuilder.length()-1));
            } else if (itemJson.getString("name").equals("我司主体")){
                param.put("value", submitContractAssociationApproval.getCompanyPrincipal());
            } else if (itemJson.getString("name").equals("相关截图")){
                if (submitContractAssociationApproval.getRelatedScreenshotUrl()== null || submitContractAssociationApproval.getRelatedScreenshotUrl().getFileCodes()==null){
                    return;
                }
                else {
                    param.put("value", submitContractAssociationApproval.getRelatedScreenshotUrl().getFileCodes());
                }
            } else if (itemJson.getString("name").equals("合同附件")){
                if (contractApproval ==  null){
                    return;
                }
                List<String> contractAttachmentList = new ArrayList<>();
                // 上传文件到飞书
                if (StringUtils.isEmpty(contractApproval.getArchivedFiles())) {
                    return;
                }
                // 上传归档合同附件到飞书
                JSONArray contractAttachments = new JSONArray(contractApproval.getArchivedFiles());
                contractAttachments.forEach(url -> {
                    // 下载到本地
                            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/invoiceApproval/archivedFiles/";
                            File filePath = new File(savePath);
                            if (!filePath.exists()) {
                                filePath.mkdirs();
                            }
                            String allPath = savePath.concat(FileUtil.getFileNameFromUrl(url.toString()));
                            try {
                                FileUtil.downloadFileToLocal(url.toString(), allPath);
                                    // 上传到飞书
                                String code = this.uploadFileToFeishu(submitContractAssociationApproval.getCorporateId(), allPath);
                                contractAttachmentList.add(code);
                            } catch (MalformedURLException e) {
                                log.error("下载文件失败，url={}", url);
                            }
                });
                param.put("value", contractAttachmentList);
            } else if (itemJson.getString("name").equals("备注")){
                if (StringUtils.isEmpty(submitContractAssociationApproval.getRemark())){
                    return;
                }
                param.put("value", submitContractAssociationApproval.getRemark());
            }
            formDataList.add(param);
        });
        // 租户token
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, submitContractAssociationApproval.getCorporateId()));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", submitContractAssociationApproval.getCorporateId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 提交飞书审批
        CreateApprovalInstancesReqVo createApprovalInstancesReqVo = new CreateApprovalInstancesReqVo();
        createApprovalInstancesReqVo.setTenantAccessToken(tenantAccessToken);
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplate.getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(formDataList.toString());
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},param={}", tenantAccessToken, approvalTemplate.getTemplateCode(), sysUser.getOpenUserId(), approvalInstances);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }
        contractAssociationApproval.setApprovalCode(approvalInstances.getData());
        this.updateById(contractAssociationApproval);
        return true;
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 获取审批记录
        LambdaQueryWrapper<ContractAssociationApproval> contractAssociationApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        contractAssociationApprovalLambdaQueryWrapper.eq(ContractAssociationApproval::getApprovalCode, approvalCode)
                .eq(ContractAssociationApproval::getDeleted, 1);
        ContractAssociationApproval contractAssociationApproval = this.getOne(contractAssociationApprovalLambdaQueryWrapper);
        if (contractAssociationApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "其他合同审批不存在");
        }
        // 为待审批时或者已经审批通过则直接返回
        if (ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(approvalStatus) || ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(contractAssociationApproval.getApprovalStatusCode())) {
            return true;
        }
        // 当不等于审批通过是时，修改状态直接返回
        contractAssociationApproval.setApprovalStatusCode(approvalStatus);
        contractAssociationApproval.setApprovalTime(new Date());
        return this.updateById(contractAssociationApproval);
    }

    @Override
    public Page<QueryContractAssociationApprovalRespVo> findPage(QueryContractAssociationApprovalReqVo queryContractAssociationApprovalReqVo) {
        Page<QueryContractAssociationApprovalRespVo> queryContractAssociationApprovalRespVoPage = baseMapper.findPage(new Page<>(queryContractAssociationApprovalReqVo.getPageIndex(), queryContractAssociationApprovalReqVo.getPageSize()), queryContractAssociationApprovalReqVo.getCorporateId(),
                queryContractAssociationApprovalReqVo.getApprovalStatusCode(), queryContractAssociationApprovalReqVo.getContractStatus(),
                queryContractAssociationApprovalReqVo.getContractType(), queryContractAssociationApprovalReqVo.getCompanyPrincipal(),
                queryContractAssociationApprovalReqVo.getAdvertiserEntityName(), queryContractAssociationApprovalReqVo.getAssociatedEntity());
        if (CollectionUtils.isEmpty(queryContractAssociationApprovalRespVoPage.getRecords())){
            return queryContractAssociationApprovalRespVoPage;
        }
        queryContractAssociationApprovalRespVoPage.getRecords().forEach(queryContractAssociationApprovalRespVo -> {
            queryContractAssociationApprovalRespVo.setContractTypeDesc(ContractAssociationTypeEnum.getByCode(queryContractAssociationApprovalRespVo.getContractType()).getValue());
            queryContractAssociationApprovalRespVo.setApprovalStatusDesc(ApprovalStatusEnum.getByCode(queryContractAssociationApprovalRespVo.getApprovalStatusCode()).getValue());
            if (queryContractAssociationApprovalRespVo.getContractId()!=null && StringUtils.hasLength(queryContractAssociationApprovalRespVo.getArchivedFiles())){
                JSONArray jsonArray = new JSONArray(queryContractAssociationApprovalRespVo.getArchivedFiles());
                queryContractAssociationApprovalRespVo.setArchivedFiles(jsonArray.join(","));
            }
            if (queryContractAssociationApprovalRespVo.getContractStatus() != null){
                queryContractAssociationApprovalRespVo.setContractStatusDesc(ContractStatusEnum.getByCode(queryContractAssociationApprovalRespVo.getContractStatus()).getValue());
            }
        });
        return queryContractAssociationApprovalRespVoPage;
    }

    @Override
    public Page<QueryContractAssociationApprovalRespVo> findPageByAdvSubConsume(Long corporateId, String advertiserEntityName,String startDate, String endDate, Integer pageIndex,Integer pageSize) {
        Page<QueryContractAssociationApprovalRespVo> queryContractAssociationApprovalRespVoPage = baseMapper.findPageByAdvSubConsume(new Page<>(pageIndex, pageSize),corporateId, advertiserEntityName,startDate, endDate);
        if (CollectionUtils.isEmpty(queryContractAssociationApprovalRespVoPage.getRecords())){
            return queryContractAssociationApprovalRespVoPage;
        }
        queryContractAssociationApprovalRespVoPage.getRecords().forEach(queryContractAssociationApprovalRespVo -> {
            queryContractAssociationApprovalRespVo.setContractTypeDesc(ContractAssociationTypeEnum.getByCode(queryContractAssociationApprovalRespVo.getContractType()).getValue());
            queryContractAssociationApprovalRespVo.setApprovalStatusDesc(ApprovalStatusEnum.getByCode(queryContractAssociationApprovalRespVo.getApprovalStatusCode()).getValue());
            if (queryContractAssociationApprovalRespVo.getContractId()!=null && StringUtils.hasLength(queryContractAssociationApprovalRespVo.getArchivedFiles())){
                JSONArray jsonArray = new JSONArray(queryContractAssociationApprovalRespVo.getArchivedFiles());
                queryContractAssociationApprovalRespVo.setArchivedFiles(jsonArray.join(","));
            }
            if (queryContractAssociationApprovalRespVo.getContractStatus() != null){
                queryContractAssociationApprovalRespVo.setContractStatusDesc(ContractStatusEnum.getByCode(queryContractAssociationApprovalRespVo.getContractStatus()).getValue());
            }
        });
        return queryContractAssociationApprovalRespVoPage;
    }

    @Override
    public List<String> getCompanyPrincipal(Long corporateId) {
        return baseMapper.getCompanyPrincipal(corporateId);
    }

    public String uploadFileToFeishu(Long corporateId, String localFilePath) {
        log.info("开始上传本地文件到飞书: {}", localFilePath);
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("获取飞书tenantAccessToken失败,corporateId={}", corporateId);
            throw new RuntimeException("上传本地文件到飞书审批失败: " + localFilePath);
        }

        File localFile = new File(localFilePath);
        if (!localFile.exists()) {
            log.error("本地文件不存在: {}", localFilePath);
            throw new RuntimeException("上传本地文件到飞书审批失败: " + localFilePath);
        }

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + tenantAccessToken);
        Map<String, Object> data = new HashMap<>();

        try {
            data.put("name", localFile.getName());
            data.put("type", "attachment");
            data.put("content", localFile);

            String resultStr = HttpClientUtils.doPostForm(baseConfig.getApprovalFileUploadUrl, data, headers);
            JSONObject resultJson = new JSONObject(resultStr);

            if (!resultJson.has("code") || resultJson.getInt("code") != 0) {
                log.error("上传文件失败,{}", resultStr);
                throw new RuntimeException("上传本地文件到飞书审批失败: " + localFilePath);
            }
            return resultJson.getJSONObject("data").getString("code");
        } catch (Exception e) {
            log.error("上传文件失败,{}", e);
            throw new RuntimeException("上传本地文件到飞书审批失败: " + localFilePath);
        }
    }
}
