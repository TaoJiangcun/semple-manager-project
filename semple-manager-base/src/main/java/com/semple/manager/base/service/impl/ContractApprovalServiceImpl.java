package com.semple.manager.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ContractApproval;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.ContractStatusEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ContractApprovalService;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.utils.FeishuMsgTemplateUtil;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.FileUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.ReuseContractReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.QueryContractApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryTotalRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.ApprovalStatusUtils;
import com.semple.manager.utils.util.CommonUtils;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.net.MalformedURLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年11月18日 11:25
 * @description
 */
@Slf4j
@Service
public class ContractApprovalServiceImpl extends ServiceImpl<ContractApprovalMapper, ContractApproval> implements ContractApprovalService {
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private CorporateConfigService corporateConfigService;
    @Autowired
    private CorporateConfigTypeMapper corporateConfigTypeMapper;
    @Autowired
    private CorporateMapper corporateMapper;
    @Autowired
    private FeishuMsgTemplateUtil feishuMsgTemplateUtil;
    @Autowired
    private BaseConfig baseConfig;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Override
    public void syncContractApprovalInfo(Long corporateId, String instanceCode, String approvalCode) {
        // 判断公司下审批code是否存在
        LambdaQueryWrapper<ApprovalTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getTemplateCode, approvalCode);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(queryWrapper);
        if (approvalTemplate == null){
            log.error("公司下不存在审批模板code:{}",instanceCode);
            return;
        }
        // 获取审批实例详情
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (StringUtils.isEmpty(tenantAccessToken)){
            log.error("租户token不存在,corporateId={}, approvalCode={},instanceCode={}", corporateId, approvalCode, instanceCode);
            return;
        }
        // 获取飞书审批实例详情
        Result<FeishuApprovalInstanceRespVo> approvalInstance = feishuApprovalFeignService.getApprovalInstance(tenantAccessToken, instanceCode);
        // 获取审批详情
        if (!approvalInstance.getCode().equals("000000") || approvalInstance.getData() == null) {
            log.error("获取合同审批实例失败，tenantAccessToken={},approvalCode={}", tenantAccessToken, approvalCode);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }
        FeishuApprovalInstanceRespVo data = approvalInstance.getData();
        JSONArray froms = new JSONArray(approvalInstance.getData().getForm());
        log.info("获取审批详情成功,{}", data);

        // 获取审批实例详情，判断是否添加过
        ContractApproval contractApproval = this.getOne(new LambdaQueryWrapper<ContractApproval>().eq(ContractApproval::getApprovalCode, instanceCode).eq(ContractApproval::getCorporateId, corporateId).eq(ContractApproval::getDeleted, 1));
        if (contractApproval != null){
            if (ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(contractApproval.getApprovalStatusCode())){
                log.info("合同审批已通过,重复审批，corporateId={}, approvalCode={},instanceCode={}", corporateId, approvalCode, instanceCode);
                return;
            }
            // 存在更新
            contractApproval.setApprovalStatusCode(ApprovalStatusUtils.convertApprovalStatus(data.getStatus()));
            for (int i = 0; i < froms.length(); i++){
                JSONObject form = froms.getJSONObject(i);
                if (form.getString("name").equals("法务修订版文件（如有，申请人提交）")){
                    JSONArray values = form.getJSONArray("value");
                    String ext = form.getString("ext");
                    if (values== null|| values.isEmpty()){
                        continue;
                    }
                    JSONArray fileUrls = new JSONArray();
                    String[] fileNames = ext.split(",");
                    for (int j = 0; j < values.length(); j++){
                        String fileUrl = values.getString(j);
                        String sanitizedFileName = sanitizeFilename(fileNames[j]);
                        String fileName = buildFileNameWithTimestamp(sanitizedFileName);
                        // 1. Download file
                        String allPath = null;
                        try {
                            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/contractApproval/";
                            File filePath = new File(savePath);
                            if (!filePath.exists()) {
                                filePath.mkdirs();
                            }
                            allPath = savePath.concat(fileName);
                            FileUtil.downloadFileToLocal(fileUrl,allPath);
                            // 2. Upload to OSS
                            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
                            String objectKey = "contractApproval".concat("/").concat(fileName);
                            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
                            fileUrls.put(tosVideoBucketDomain.concat(objectKey));
                        } catch (MalformedURLException e) {
                            log.error("文件保存到本地中转异常: {}", fileUrl, e);
                        } finally {
                            // 3. Delete local temporary file after use
                            FileUtil.deleteLocalFile(allPath);
                        }
                    }
                    contractApproval.setUpdatedFiles(fileUrls.toString());
                }
                if (form.getString("name").equals("归档文件")){
                    JSONArray values = form.getJSONArray("value");
                    String ext = form.getString("ext");
                    if (values== null|| values.isEmpty()){
                        continue;
                    }
                    JSONArray fileUrls = new JSONArray();
                    String[] fileNames = ext.split(",");
                    for (int j = 0; j < values.length(); j++){
                        String fileUrl = values.getString(j);
                        String sanitizedFileName = sanitizeFilename(fileNames[j]);
                        String fileName = buildFileNameWithTimestamp(sanitizedFileName);
                        // 1. Download file
                        String allPath = null;
                        try {
                            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/contractApproval/";
                            File filePath = new File(savePath);
                            if (!filePath.exists()) {
                                filePath.mkdirs();
                            }
                            allPath = savePath.concat(fileName);
                            FileUtil.downloadFileToLocal(fileUrl,allPath);
                            // 2. Upload to OSS
                            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
                            String objectKey = "contractApproval".concat("/").concat(fileName);
                            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
                            fileUrls.put(tosVideoBucketDomain.concat(objectKey));
                        } catch (MalformedURLException e) {
                            log.error("文件保存到本地中转异常: {}", fileUrl, e);
                        }
                        // 3. Delete local temporary file after use
                        FileUtil.deleteLocalFile(allPath);
                    }
                    contractApproval.setArchivedFiles(fileUrls.toString());
                }
            }
            // 判断审批状态，当未待审批时，设置合同为审批中，审批通过后，当前时间小于开始时间，合同状态为待生效，当前时间大于开始时间小于结束时间，合同状态为生效中，当前时间大于结束时间，合同状态为已失效
            if (contractApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
                LocalDate now = LocalDate.now();
                LocalDate startTime = DateUtils.dateToLocalDate(contractApproval.getStartTime());
                LocalDate endTime = DateUtils.dateToLocalDate(contractApproval.getEndTime());
                if (startTime.isAfter(now)){
                    contractApproval.setContractStatus(ContractStatusEnum.PENDING_EFFECTIVE.getCode());
                } else if (!now.isBefore(startTime) && !now.isAfter(endTime)){
                    contractApproval.setContractStatus(ContractStatusEnum.INEFFECTIVE.getCode());
                } else if (now.isAfter(endTime)){
                    contractApproval.setContractStatus(ContractStatusEnum.EXPIRTED.getCode());
                }
            }
            this.updateById(contractApproval);
        } else {
            // 不存在添加
            contractApproval = new ContractApproval();

            contractApproval.setApprovalCode(instanceCode);
            contractApproval.setCorporateId(corporateId);
            contractApproval.setApprovalStatusCode(ApprovalStatusUtils.convertApprovalStatus(data.getStatus()));
            contractApproval.setApplicantTime(new Date(Long.parseLong(data.getStartTime())));
            for (int i = 0; i < froms.length(); i++){
                JSONObject form = froms.getJSONObject(i);
                if (form.getString("name").equals("合同类型") && !form.getString("value").equals("客户合同")){
                    return;
                }
                if (form.getString("name").equals("合同业务")){
                    contractApproval.setContractBusiness(form.getString("value"));
                }
                if (form.getString("name").equals("合同形式")){
                    contractApproval.setContractForm(form.getString("value"));
                }
                if (form.getString("name").equals("申请人")){
                    JSONArray openIds = form.getJSONArray("open_ids");
                    SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getOpenUserId, openIds.get(0))
                            .eq(SysUser::getDeleted, 1).eq(SysUser::getCorporateId, corporateId));
                    if (sysUser == null){
                        log.error("提交审批用户不存在,corporateId={}, approvalCode={},instanceCode={}，openId={}", corporateId, approvalCode, instanceCode, data.getOpenId());
                        return;
                    }
                    contractApproval.setApplicantId(sysUser.getId());
                    contractApproval.setCreateBy(sysUser.getId());
                    contractApproval.setUpdateBy(sysUser.getId());
                }
                if (form.getString("name").equals("所属平台")){
                    contractApproval.setPlatformName(form.getString("value"));
                }
                if (form.getString("name").equals("所属客户")){
                    if (form.getString("value").isEmpty()){
                        continue;
                    }
                    JSONObject option = form.getJSONObject("option");
                    // 获取客户信息
                    CustomerInfo customerInfo = customerInfoMapper.selectOne(new LambdaQueryWrapper<CustomerInfo>().eq(CustomerInfo::getId, option.getString("key")).eq(CustomerInfo::getCorporateId, corporateId).eq(CustomerInfo::getDeleted, 1));
                    if (customerInfo == null){
                        log.error("客户不存在,{}", form.getString("value"));
                        return;
                    }
                    contractApproval.setCustId(customerInfo.getId());
                }
                if (form.getString("name").equals("文件名称")){
                    contractApproval.setFileName(form.getString("value"));
                }
                if (form.getString("name").equals("文件份数")){
                    contractApproval.setFileNum(form.getInt("value"));
                }
                if (form.getString("name").equals("垫款情况")){
                    contractApproval.setAdvanceStatus(form.getString("value"));
                }
                if (form.getString("name").equals("DateInterval")){
                    JSONObject valueJson = form.getJSONObject("value");
                    Instant instant = Instant.from(DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(valueJson.getString("start")));
                    Date startTime = Date.from(instant);
                    contractApproval.setStartTime(startTime);
                    Instant endInstant = Instant.from(DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(valueJson.getString("end")));
                    Date endTime = Date.from(endInstant);
                    contractApproval.setEndTime(endTime);
                    contractApproval.setLengthOfTime(valueJson.getInt("interval"));
                }
                if (form.getString("name").equals("我方单位名称")){
                    contractApproval.setCompanyPrincipal(form.getJSONArray("value").getString(0));
                }
                if (form.getString("name").equals("明细")){
                    JSONArray detailJsonArray = form.getJSONArray("value");
                    if (detailJsonArray == null || detailJsonArray.isEmpty()){
                        continue;
                    }
                    StringBuilder detailString = new StringBuilder();
                    for (int j = 0; j < detailJsonArray.length(); j++) {
                        if (j > 0) {
                            detailString.append(",");
                        }
                        detailString.append(detailJsonArray.getJSONArray(j).getJSONObject(0).getString("value"));
                    }
                    contractApproval.setCustPrincipal(detailString.toString());
                }
                if (form.getString("name").equals("申请人文件（合同初版）")){
                    JSONArray values = form.getJSONArray("value");
                    String ext = form.getString("ext");
                    if (values== null|| values.isEmpty()){
                        continue;
                    }
                    JSONArray fileUrls = new JSONArray();
                    String[] fileNames = ext.split(",");
                    for (int j = 0; j < values.length(); j++){
                        String fileUrl = values.getString(j);
                        String sanitizedFileName = sanitizeFilename(fileNames[j]);
                        String fileName = buildFileNameWithTimestamp(sanitizedFileName);
                        // 1. Download file
                        String allPath = null;
                        try {
                            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/contractApproval/";
                            File filePath = new File(savePath);
                            if (!filePath.exists()) {
                                filePath.mkdirs();
                            }
                            allPath = savePath.concat(fileName);
                            FileUtil.downloadFileToLocal(fileUrl,allPath);
                            // 2. Upload to OSS
                            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
                            String objectKey = "contractApproval".concat("/").concat(fileName);
                            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
                            fileUrls.put(tosVideoBucketDomain.concat(objectKey));
                        } catch (MalformedURLException e) {
                            log.error("文件保存到本地中转异常: {}", fileUrl, e);
                        }
                        // 3. Delete local temporary file after use
                        FileUtil.deleteLocalFile(allPath);
                    }
                    contractApproval.setOriginalFiles(fileUrls.toString());
                }
                if (form.getString("name").equals("法务修订版文件（如有，申请人提交）")){
                    JSONArray values = form.getJSONArray("value");
                    String ext = form.getString("ext");
                    if (values== null|| values.isEmpty()){
                        continue;
                    }
                    JSONArray fileUrls = new JSONArray();
                    String[] fileNames = ext.split(",");
                    for (int j = 0; j < values.length(); j++){
                        String fileUrl = values.getString(j);
                        String sanitizedFileName = sanitizeFilename(fileNames[j]);
                        String fileName = buildFileNameWithTimestamp(sanitizedFileName);
                        // 1. Download file
                        String allPath = null;
                        try {
                            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/contractApproval/";
                            File filePath = new File(savePath);
                            if (!filePath.exists()) {
                                filePath.mkdirs();
                            }
                            allPath = savePath.concat(fileName);
                            FileUtil.downloadFileToLocal(fileUrl,allPath);
                            // 2. Upload to OSS
                            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
                            String objectKey = "contractApproval".concat("/").concat(fileName);
                            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
                            fileUrls.put(tosVideoBucketDomain.concat(objectKey));
                        } catch (MalformedURLException e) {
                            log.error("文件保存到本地中转异常: {}", fileUrl, e);
                        }
                        // 3. Delete local temporary file after use
                        FileUtil.deleteLocalFile(allPath);
                    }
                    contractApproval.setUpdatedFiles(fileUrls.toString());
                }
                if (form.getString("name").equals("归档文件")){
                    JSONArray values = form.getJSONArray("value");
                    String ext = form.getString("ext");
                    if (values== null|| values.isEmpty()){
                        continue;
                    }
                    JSONArray fileUrls = new JSONArray();
                    String[] fileNames = ext.split(",");
                    for (int j = 0; j < values.length(); j++){
                        String fileUrl = values.getString(j);
                        String sanitizedFileName = sanitizeFilename(fileNames[j]);
                        String fileName = buildFileNameWithTimestamp(sanitizedFileName);
                        // 1. Download file
                        String allPath = null;
                        try {
                            String savePath = baseConfig.customerDownloadPath + "file/downloadfile/contractApproval/";
                            File filePath = new File(savePath);
                            if (!filePath.exists()) {
                                filePath.mkdirs();
                            }
                            allPath = savePath.concat(fileName);
                            FileUtil.downloadFileToLocal(fileUrl,allPath);
                            // 2. Upload to OSS
                            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
                            String objectKey = "contractApproval".concat("/").concat(fileName);
                            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
                            fileUrls.put(tosVideoBucketDomain.concat(objectKey));
                        } catch (MalformedURLException e) {
                            log.error("文件保存到本地中转异常: {}", fileUrl, e);
                        }
                        // 3. Delete local temporary file after use
                        FileUtil.deleteLocalFile(allPath);

                    }
                    contractApproval.setArchivedFiles(fileUrls.toString());
                }
            }
            // 判断审批状态，当未待审批时，设置合同为审批中，审批通过后，当前时间小于开始时间，合同状态为待生效，当前时间大于开始时间小于结束时间，合同状态为生效中，当前时间大于结束时间，合同状态为已失效
            if (contractApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())){
                contractApproval.setContractStatus(ContractStatusEnum.PENDING_APPROVAL.getCode());
            } else if (contractApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
                LocalDate now = LocalDate.now();
                LocalDate startTime = DateUtils.dateToLocalDate(contractApproval.getStartTime());
                LocalDate endTime = DateUtils.dateToLocalDate(contractApproval.getEndTime());
                if (startTime.isAfter(now)){
                    contractApproval.setContractStatus(ContractStatusEnum.PENDING_EFFECTIVE.getCode());
                } else if (!now.isBefore(startTime) && !now.isAfter(endTime)){
                    contractApproval.setContractStatus(ContractStatusEnum.INEFFECTIVE.getCode());
                } else if (now.isAfter(endTime)){
                    contractApproval.setContractStatus(ContractStatusEnum.EXPIRTED.getCode());
                }
            }
            this.save(contractApproval);
        }
    }

    @Override
    public List<String> getCustPrincipalList(Long corporateId,Integer type) {
        return baseMapper.findCustPrincipalList(corporateId, type);
    }

    @Override
    public List<String> getCompanyPrincipal(Long corporateId,Integer type) {
        return baseMapper.findCompanyPrincipal(corporateId, type);
    }

    @Override
    public List<String> getPlatformName(Long corporateId,Integer type) {
        return baseMapper.getPlatformName(corporateId, type);
    }

    @Override
    public Integer getArchiveWarningTime(Long corporateId) {
        CorporateConfigRespVo archiveWarningTime = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, "ARCHIVE_WARNING_TIME");
        if (archiveWarningTime == null){
            return null;
        }
        return Integer.valueOf(archiveWarningTime.getConfig());
    }

    @Override
    public boolean setArchiveWarningTime(Long corporateId, Integer archiveWarningTime, String userId) {
        // 获取公司配置信息
        CorporateConfigRespVo configRespVo = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, "ARCHIVE_WARNING_TIME");
        if (configRespVo == null){
            // 获取公司配置类型ID
            CorporateConfigType corporateConfigType = corporateConfigTypeMapper.selectOne(new LambdaQueryWrapper<>(CorporateConfigType.class).eq(CorporateConfigType::getCorporateConfigName, "ARCHIVE_WARNING_TIME").eq(CorporateConfigType::getDeleted, 1));
            CorporateConfig corporateConfig = new CorporateConfig();
            corporateConfig.setCorporateId(corporateId);
            corporateConfig.setCorporateConfigTypeId(corporateConfigType.getId());
            corporateConfig.setConfig(String.valueOf(archiveWarningTime));
            corporateConfig.setCreateTime(new Date());
            corporateConfig.setUpdateTime(new Date());
            corporateConfig.setCreateBy(userId);
            corporateConfig.setUpdateBy(userId);
            return corporateConfigService.save(corporateConfig);
        } else {
            CorporateConfig corporateConfig = new CorporateConfig();
            corporateConfig.setId(configRespVo.getId());
            corporateConfig.setConfig(String.valueOf(archiveWarningTime));
            corporateConfig.setUpdateTime(new Date());
            corporateConfig.setUpdateBy(userId);
            return corporateConfigService.updateById(corporateConfig);
        }
    }

    @Override
    public Page<QueryContractApprovalRespVo> findApprovalPage(Long corporateId, String approvalStatusCode, String platformName, String custId, String companyPrincipa, String custPrincipal, String applicantId, Integer pageIndex, Integer pageSize) {
        return baseMapper.findPage(new Page<>(pageIndex, pageSize), 1,corporateId,null, approvalStatusCode,null, platformName, custId, companyPrincipa, custPrincipal, applicantId);
    }

    @Override
    public Page<QueryContractApprovalRespVo> findListPage(Long id,Long corporateId, Integer contractStatus, String platformName, String custId, String companyPrincipa, String custPrincipal, String applicantId, Integer pageIndex, Integer pageSize) {
        Page<QueryContractApprovalRespVo> listPage = baseMapper.findPage(new Page<>(pageIndex, pageSize),2, corporateId, id,null,contractStatus, platformName, custId, companyPrincipa, custPrincipal, applicantId);
        if (CollectionUtils.isEmpty(listPage.getRecords())){
            return listPage;
        }
        listPage.getRecords().forEach(item -> {
            if (item.getContractStatus() != null){
                item.setContractStatusDesc(ContractStatusEnum.getByCode(item.getContractStatus()).getValue());
            }
        });
        return listPage;
    }

    @Override
    public Page<QueryContractApprovalRespVo> findPageByAdvSubConsume(Long corporateId, String custPrincipal,String startDate, String endDate, Integer pageIndex, Integer pageSize) {
        Page<QueryContractApprovalRespVo> listPage = baseMapper.findPageByAdvSubConsume(new Page<>(pageIndex, pageSize),corporateId, CommonUtils.convertChineseBracketsToEnglish(custPrincipal),startDate, endDate);
        if (CollectionUtils.isEmpty(listPage.getRecords())){
            return listPage;
        }
        listPage.getRecords().forEach(item -> {
            if (item.getContractStatus() != null){
                item.setContractStatusDesc(ContractStatusEnum.getByCode(item.getContractStatus()).getValue());
            }
        });
        return listPage;
    }

    @Override
    public QueryTotalRespVo findByCustId(String custId) {
        List<QueryTotalRespVo> queryTotalRespVos = baseMapper.findByCustIds(Collections.singletonList(custId));
        if (CollectionUtils.isEmpty(queryTotalRespVos)){
            QueryTotalRespVo queryTotalRespVo = new QueryTotalRespVo();
            queryTotalRespVo.setName(custId);
            queryTotalRespVo.setTotal(0);
            return queryTotalRespVo;
        }
        return queryTotalRespVos.get(0);
    }

    @Override
    public Page<QueryContractApprovalRespVo> findByCustIdPage(Long corporateId, String custId, String custPrincipal, List<Integer> contractStatus,Integer pageIndex, Integer pageSize) {
//        List<String> contractStatusList = Collections.emptyList();
//        if (StringUtils.isNotEmpty(contractStatus)){
//            contractStatusList = new ArrayList<>(Arrays.asList(contractStatus.split(",")));
//        }
        Page<QueryContractApprovalRespVo> listPage = baseMapper.findByCustIdPage(new Page<>(pageIndex, pageSize),corporateId,custId, custPrincipal, contractStatus);
        if (CollectionUtils.isEmpty(listPage.getRecords())){
            return listPage;
        }
        listPage.getRecords().forEach(item -> {
            if (item.getContractStatus() != null){
                item.setContractStatusDesc(ContractStatusEnum.getByCode(item.getContractStatus()).getValue());
            }
        });
        return listPage;
    }

    @Override
    public List<QueryContractApprovalRespVo> findBycompanyPrincipalAndCustPrincipal(Long corporateId, String companyPrincipal, String custPrincipal) {
        List<QueryContractApprovalRespVo> principalAndCustPrincipal = baseMapper.findBycompanyPrincipalAndCustPrincipal(corporateId, companyPrincipal, custPrincipal);
        if (!CollectionUtils.isEmpty(principalAndCustPrincipal)){
            principalAndCustPrincipal.forEach(item -> {
                if (item.getContractStatus() != null){
                    item.setContractStatusDesc(ContractStatusEnum.getByCode(item.getContractStatus()).getValue());
                }
            });}
        return principalAndCustPrincipal;
    }

    @Override
    public boolean endContract(Long id, String userId) {
        ContractApproval contractApproval = this.getById(id);
        if (contractApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "合同不存在");
        }
        if (contractApproval.getContractStatus().equals( ContractStatusEnum.ENDPARTNERSHIP.getCode())){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "合同已终止,不可重复操作");
        }
        contractApproval.setContractStatus(ContractStatusEnum.ENDPARTNERSHIP.getCode());
        contractApproval.setUpdateBy(userId);
        return this.updateById(contractApproval);
    }

    @Override
    public boolean reuseContract(ReuseContractReqVo reqVo, String userId) {
        ContractApproval contractApproval = this.getById(reqVo.getId());
        if (contractApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "被复用的合同未找到");
        }
        // 合同生效中或者即将到期才可以复用，其他状态不可复用
        LocalDate now = LocalDate.now();
        LocalDate endTime = DateUtils.dateToLocalDate(contractApproval.getEndTime());
        if (endTime.isBefore(now)){
            if (!contractApproval.getContractStatus().equals(ContractStatusEnum.EXPIRTED.getCode()) && !contractApproval.getContractStatus().equals(ContractStatusEnum.ENDPARTNERSHIP.getCode())){
                contractApproval.setContractStatus(ContractStatusEnum.EXPIRTED.getCode());
                this.updateById(contractApproval);
            }
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "合同已到期，不可复用");
        }
        if (now.isAfter(endTime.minusMonths(1))){
            if (!contractApproval.getContractStatus().equals(ContractStatusEnum.ABOUTTO_EXPIRE.getCode()) && !contractApproval.getContractStatus().equals(ContractStatusEnum.ENDPARTNERSHIP.getCode())){
                contractApproval.setContractStatus(ContractStatusEnum.ABOUTTO_EXPIRE.getCode());
                this.updateById(contractApproval);
                // 发送合同即将到期提醒
                 // 获取客户负责人openID
                CustomerInfo customerInfo = customerInfoMapper.selectById(contractApproval.getCustId());
                if (customerInfo != null){
                    SysUser sysUser = sysUserMapper.selectById(customerInfo.getResponsId());
                    if (sysUser != null){
                        feishuMsgTemplateUtil.contractExpirationAlert(contractApproval.getCorporateId(),sysUser.getOpenUserId(), contractApproval.getPlatformName(),
                                 customerInfo.getCustName(),contractApproval.getContractBusiness(), contractApproval.getCompanyPrincipal(),
                                contractApproval.getCustPrincipal(),DateUtils.dateTimeToStr(contractApproval.getStartTime(), DateUtils.DATE_FORMAT),
                                DateUtils.dateTimeToStr(contractApproval.getEndTime(), DateUtils.DATE_FORMAT),contractApproval.getLengthOfTime());
                    } else {
                        log.error("发送合同即将到期提醒失败，客户负责人openId未获取到，custId={}", customerInfo.getResponsId());
                    }
                } else {
                    log.error("发送合同即将到期提醒失败，客户未获取到，custId={}", contractApproval.getCustId());
                }
            }
        }
        // 拷贝对象，
        ContractApproval reuseContract = new ContractApproval();
        BeanUtils.copyProperties(contractApproval, reuseContract);
        reuseContract.setId(null);
        reuseContract.setReuseId(contractApproval.getId());
        reuseContract.setCustId(reqVo.getCustId());
        reuseContract.setApplicantTime(new Date());
        reuseContract.setApprovalCode(null);
        reuseContract.setApprovalStatusCode(null);
        reuseContract.setApplicantId(userId);
        reuseContract.setApplicantTime(new Date());
        reuseContract.setCreateTime(null);
        reuseContract.setUpdateTime(null);
        reuseContract.setCreateBy(userId);
        reuseContract.setUpdateBy(userId);
        return this.save(reuseContract);
    }

    @Override
    public void checkTask() {
        this.contractEffectiveCheck();
        this.checkArchiveContract();
        this.contractExpirationCheck();
        this.contractExpirtedCheck();
    }

    /**
       * @author feilong
       * @date 2025/11/20 15:43
       * @description 检查合同归档任务
       */
    private void checkArchiveContract(){
        // 获取公司列表
        List<Corporate> corporates = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1));
        if (CollectionUtils.isEmpty(corporates)){
            return;
        }
        for (Corporate corporate : corporates){
            // 获取未归档时间检查配置
            CorporateConfigRespVo configRespVo = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporate.getId(), "ARCHIVE_WARNING_TIME");
            if (configRespVo == null){
                continue;
            }
            // 获取公司appid
            CorporateConfigRespVo appIdConfigRespVo = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporate.getId(), "APP_CONFIG_INFO");
            JSONObject appIdConfig = new JSONObject(appIdConfigRespVo.getConfig());
            // 获取该公司下未删除且在待审批状态的合同申请列表
            List<ContractApproval> contractApprovals = baseMapper.findArchiveContractAlert(corporate.getId(), Integer.parseInt(configRespVo.getConfig()));
            if (CollectionUtils.isEmpty(contractApprovals)){
                continue;
            }
            for (ContractApproval contractApproval : contractApprovals){
                // 发送合同未归档提醒
                // 获取申请人用户信息
                SysUser sysUser = sysUserMapper.selectById(contractApproval.getApplicantId());
                if (sysUser == null){
                    log.debug("用户不存在: {}", contractApproval.getApplicantId());
                    continue;
                }
                CustomerInfo customerInfo = customerInfoMapper.selectById(contractApproval.getCustId());
                if (customerInfo == null){
                    log.debug("客户不存在: {}", contractApproval.getCustId());
                    continue;
                }
                String buttonUrl = "https://applink.feishu.cn/client/mini_program/open?mode=appCenter&appId="+appIdConfig.getString("appId")+"&width=1136&height=750&path=pc/pages/in-process/index?instanceId="+contractApproval.getApprovalCode();
                feishuMsgTemplateUtil.archiveContractAlert(corporate.getId(), sysUser.getOpenUserId(),
                        contractApproval.getPlatformName(), customerInfo.getCustName(), contractApproval.getContractBusiness(),
                        contractApproval.getCompanyPrincipal(), contractApproval.getCustPrincipal(),
                        DateUtils.dateTimeToStr(contractApproval.getStartTime(), DateUtils.DATE_FORMAT),
                        DateUtils.dateTimeToStr(contractApproval.getEndTime(), DateUtils.DATE_FORMAT), contractApproval.getLengthOfTime(),
                        DateUtils.dateTimeToStr(contractApproval.getApplicantTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS), buttonUrl);
            }
        }
    }

    /**
     * @author feilong
     * @date 2025/11/20 15:43
     *
     * @description 检查合同是否即将过期
     */
    private void contractExpirationCheck (){
        // 获取公司列表
        List<Corporate> corporates = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1));
        if (CollectionUtils.isEmpty(corporates)){
            return;
        }
        for (Corporate corporate : corporates){
            List<ContractApproval> contractApprovals = baseMapper.findContractExpiration(corporate.getId());
            if (CollectionUtils.isEmpty(contractApprovals)){
                continue;
            }
            for (ContractApproval contractApproval : contractApprovals){
                // 发送合同未归档提醒
                // 获取申请人用户信息
                SysUser sysUser = sysUserMapper.selectById(contractApproval.getApplicantId());
                if (sysUser == null){
                    log.debug("用户不存在: {}", contractApproval.getApplicantId());
                    continue;
                }
                CustomerInfo customerInfo = customerInfoMapper.selectById(contractApproval.getCustId());
                if (customerInfo == null){
                    log.debug("客户不存在: {}", contractApproval.getCustId());
                    continue;
                }
                feishuMsgTemplateUtil.contractExpirationAlert(corporate.getId(), sysUser.getOpenUserId(),
                        contractApproval.getPlatformName(), customerInfo.getCustName(), contractApproval.getContractBusiness(),
                        contractApproval.getCompanyPrincipal(), contractApproval.getCustPrincipal(),
                        DateUtils.dateTimeToStr(contractApproval.getStartTime(), DateUtils.DATE_FORMAT),
                        DateUtils.dateTimeToStr(contractApproval.getEndTime(), DateUtils.DATE_FORMAT), contractApproval.getLengthOfTime());
            }
        }
    }
    /**
     * @author feilong
     * @date 2025/11/20 15:43
     * @description 检查合同是否生效
     */
    private void contractEffectiveCheck (){
        // 获取公司列表
        List<Corporate> corporates = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1));
        if (CollectionUtils.isEmpty(corporates)){
            return;
        }
        for (Corporate corporate : corporates){
            baseMapper.updateContractPendIngEffectiveToInEffective(corporate.getId());
        }
    }

    /**
     * @author feilong
     * @date 2025/11/20 15:43
     * @description 检查合同是否失效
     */
    private void contractExpirtedCheck (){
        // 获取公司列表
        List<Corporate> corporates = corporateMapper.selectList(new LambdaQueryWrapper<>(Corporate.class).eq(Corporate::getDeleted, 1));
        if (CollectionUtils.isEmpty(corporates)){
            return;
        }
        for (Corporate corporate : corporates){
            baseMapper.updateContractInEffectiveToExpirted(corporate.getId());
        }
    }


    /**
     * 清理文件名，移除或替换特殊字符
     * @param filename 原始文件名
     * @return 清理后的文件名
     */
    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            return filename;
        }
        return filename
                .replaceAll("\\s+", "_")           // 替换空格为下划线
                .replaceAll("[()]", "")            // 移除括号
                .replaceAll("[^a-zA-Z0-9._\u4e00-\u9fa5-]", "_"); // 移除其他特殊字符，保留中文、字母、数字、点、下划线、连字符
    }

    /**
     * 构建带时间戳的文件名，时间戳放在文件名和扩展名之间
     * @param originalFileName 原始文件名
     * @return 带时间戳的文件名
     * 例如: file.png -> file_1764041944087.png
     */
    private String buildFileNameWithTimestamp(String originalFileName) {
        if (originalFileName == null || originalFileName.isEmpty()) {
            return System.currentTimeMillis() + "";
        }
        
        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < originalFileName.length() - 1) {
            // 有扩展名的情况
            String nameWithoutExt = originalFileName.substring(0, lastDotIndex);
            String extension = originalFileName.substring(lastDotIndex);
            return nameWithoutExt + "_" + System.currentTimeMillis() + extension;
        } else {
            // 没有扩展名的情况
            return originalFileName + "_" + System.currentTimeMillis();
        }
    }
}
