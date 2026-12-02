package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ExportCustomerInfoVo;
import com.semple.manager.base.bean.xhs.XhsCustPaySetting;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.mapper.xhs.XhsCustPaySettingMapper;
import com.semple.manager.base.service.ocean.CustFollowUpRecordService;
import com.semple.manager.base.service.ocean.CustomerInfoService;
import com.semple.manager.base.service.ocean.CustomerReserveAcctService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.utils.TrimFieldsUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.ExportCustomerInfoFailRecordVo;
import com.semple.manager.base.vo.resp.xhs.ImportCustomerInfoRecordVo;
import com.semple.manager.base.vo.resp.xhs.XhsCustPaySettingRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.base.utils.CustomerRecipientImportUtil;
import com.semple.manager.base.utils.CustomerTagImportUtil;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerInfoServiceImpl
 * @date 2024/6/28
 * @description 客户信息
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerInfoServiceImpl extends ServiceImpl<CustomerInfoMapper, CustomerInfo> implements CustomerInfoService {

    private final CustomerInfoMapper customerInfoMapper;

    private final CustomerReserveAcctService customerReserveAcctService;

    private final BaseConfig baseConfig;

    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;

    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;

    private final RecipientInfoMapper recipientInfoMapper;

    private final ContractApprovalMapper contractApprovalMapper;

    private final CustFollowUpRecordService custFollowUpRecordService;

    private final XhsCustPaySettingMapper xhsCustPaySettingMapper;

    private final SysDeptMapper sysDeptMapper;

    @Override
    @Transactional
    public boolean insertCustomerInfo(Long corporateId, String createBy, AddCustomerInfoReqVo addCustomerInfoReqVo) {
        // 当客户标签属于巨量，且巨量这个平台下存在多个一级代理商时
        if (addCustomerInfoReqVo.getTags().size() == 1 && addCustomerInfoReqVo.getTags().get(0).equals("1")) {
            // 判断巨量平台下是否存在多个代理商， 存在则客户标签必填
            Integer agentNum = agentInfoMapper.countByCorporateIdAndAgentType(corporateId, 1);
            if (agentNum> 1 && StringUtils.isEmpty(addCustomerInfoReqVo.getCustMarker())) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "巨量平台下存在多个一级代理商，客户标签必填");
            }
            // 判断代理商简称是否正确
            if ((StringUtils.hasLength(addCustomerInfoReqVo.getCustMarker()) || agentNum>1) && agentInfoMapper.countByCorporateIdAndAgentTypeAndShortName(corporateId, null, addCustomerInfoReqVo.getCustMarker()) < 1) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "客户标识不存在");
            }
        }
        String custName = StringUtils.isEmpty(addCustomerInfoReqVo.getCustMarker()) ? addCustomerInfoReqVo.getCustName() : addCustomerInfoReqVo.getCustName() + "_" + addCustomerInfoReqVo.getCustMarker();
        // 判断同一所属代理商是否存在相同的客户
        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.cust_name", custName)
                .eq("t.corporate_id", corporateId)
                .eq("t.deleted", 1);
        List<CustomerInfo> internalCustomerInfoList = customerInfoMapper.findInternalCustomerInfoList(queryWrapper);
        if (!CollectionUtils.isEmpty(internalCustomerInfoList)) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前公司已存在同名客户");
        }
        if (addCustomerInfoReqVo.getCustomerReserveAcctList().isEmpty()) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "客户备款信息不能为空");
        }

        if (CollectionUtil.isNotEmpty(addCustomerInfoReqVo.getCustomerReserveAcctList())) {
            long count = addCustomerInfoReqVo.getCustomerReserveAcctList().stream().map(AddCustomerReserveAcctReqVo::getBusinessType).distinct().count();
            if (count - addCustomerInfoReqVo.getCustomerReserveAcctList().size() != 0) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "该客户的备款类型重复，请确认后再添加");
            }
        }

        if (!CollectionUtils.isEmpty(addCustomerInfoReqVo.getRecipientIds())) {
            List<String> rIds = addCustomerInfoReqVo.getRecipientIds().stream().filter(recipientId -> recipientId != null).collect(Collectors.toList());
            if (rIds.size() != rIds.stream().distinct().count()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "该客户收款账户重复，请确认后再添加");
            }
        }

        CustomerInfo customerInfo = new CustomerInfo();
        customerInfo.setCustName(custName);
        customerInfo.setFollowUpId(addCustomerInfoReqVo.getFollowUpId());
        customerInfo.setCustMarker(addCustomerInfoReqVo.getCustMarker());
        customerInfo.setTags(new JSONArray(addCustomerInfoReqVo.getTags()).toString());
        customerInfo.setCustTypeCode(addCustomerInfoReqVo.getCustTypeCode());
        customerInfo.setPhone(addCustomerInfoReqVo.getPhone());
        customerInfo.setLiaison(addCustomerInfoReqVo.getLiaison());
        customerInfo.setBusinessId(addCustomerInfoReqVo.getBusinessId());
        customerInfo.setPaymentTypeCode(addCustomerInfoReqVo.getPaymentTypeCode());
        customerInfo.setMediumId(addCustomerInfoReqVo.getMediumId());
        customerInfo.setResponsId(addCustomerInfoReqVo.getResponsId());
        if (!CollectionUtils.isEmpty(addCustomerInfoReqVo.getRecipientIds())) {
            List<String> rIds = addCustomerInfoReqVo.getRecipientIds().stream().filter(recipientId -> recipientId != null).collect(Collectors.toList());
            customerInfo.setRecipientIds(rIds.toString());
        }
        customerInfo.setCreateBy(createBy);
        customerInfo.setUpdateBy(createBy);
        customerInfo.setCorporateId(corporateId);
        if (customerInfoMapper.insert(customerInfo) != 1) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "添加客户信息失败");
        }
        addCustomerInfoReqVo.getCustomerReserveAcctList().forEach(
                customerReserveAcct -> {
                    // 判断备款是否新增
                    LambdaQueryWrapper<CustomerReserveAcct> customerReserveAcctLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    customerReserveAcctLambdaQueryWrapper.eq(CustomerReserveAcct::getCustId, customerInfo.getId())
//                            .eq(CustomerReserveAcct::getName, customerReserveAcct.getName())
                            .eq(CustomerReserveAcct::getBusinessType, customerReserveAcct.getBusinessType())
                            .eq(CustomerReserveAcct::getDeleted, 1);
                    CustomerReserveAcct c = customerReserveAcctService.getOne(customerReserveAcctLambdaQueryWrapper);
                    if (c == null) {
                        customerReserveAcct.setCustId(customerInfo.getId());
                        if (customerReserveAcctService.addCustomerReserveAcct(customerReserveAcct) != 1) {
                            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "添加备款信息失败");
                        }
                    }
                }
        );

        //绑定了商机，同步商机数据
        if (customerInfo.getFollowUpId() != null) {
            CompletableFuture.runAsync(() -> custFollowUpRecordService.syncStateByBuildCust(customerInfo.getId(), customerInfo.getFollowUpId()));
        }

        return true;
    }

    @Override
    @Transactional
    public boolean updateCustomerInfo(Long corporateId, String updateBy, String id, AddCustomerInfoReqVo addCustomerInfoReqVo) {
        CustomerInfo customerInfo1 = customerInfoMapper.selectById(id);
        if (customerInfo1 == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        if (!CollectionUtils.isEmpty(addCustomerInfoReqVo.getRecipientIds())) {
            List<String> rIds = addCustomerInfoReqVo.getRecipientIds().stream().filter(recipientId -> recipientId != null).collect(Collectors.toList());
            if (rIds.size() != rIds.stream().distinct().count()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "该客户收款账户重复，请确认后再添加");
            }
        }
        // 当客户标签属于巨量，且巨量这个平台下存在多个一级代理商时
        if (addCustomerInfoReqVo.getTags().size() == 1 && addCustomerInfoReqVo.getTags().get(0).equals("1")) {
            Integer agentNum = agentInfoMapper.countByCorporateIdAndAgentType(corporateId, 1);
            // 判断巨量平台下是否存在多个代理商， 存在则客户标签必填
            if (agentNum > 1 && StringUtils.isEmpty(addCustomerInfoReqVo.getCustMarker())) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "巨量平台下存在多个一级代理商，客户标签必填");
            }
            // 判断代理商简称是否正确
            if ((StringUtils.hasLength(addCustomerInfoReqVo.getCustMarker()) || agentNum>1) && agentInfoMapper.countByCorporateIdAndAgentTypeAndShortName(corporateId, null, addCustomerInfoReqVo.getCustMarker()) < 1) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "客户标识不存在");
            }
        }
        // 判断客户标识是否发生修改
        String custName = "";
        if (StringUtils.isEmpty(addCustomerInfoReqVo.getCustMarker())) {
            custName = addCustomerInfoReqVo.getCustName();
        } else {
            custName = addCustomerInfoReqVo.getCustName() + "_" + addCustomerInfoReqVo.getCustMarker();
        }

        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.cust_name", custName)
                .eq("t.corporate_id", corporateId)
                .eq("t.deleted", 1)
                .ne("t.id", id);
        List<CustomerInfo> internalCustomerInfoList = customerInfoMapper.findInternalCustomerInfoList(queryWrapper);
        if (!CollectionUtils.isEmpty(internalCustomerInfoList)) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前公司已存在同名客户");
        }
        // 获取客户已添加的备款账户列表
        List<GetCustReserveAcctRespVo> customerReserveAcctList = customerReserveAcctService.getCustReserveAcct(customerInfo1.getId(), null);
        addCustomerInfoReqVo.getCustomerReserveAcctList().forEach(
                customerReserveAcct -> {
                    boolean containsId = customerReserveAcctList.stream().anyMatch(c -> c.getName().equals(customerReserveAcct.getName()));
                    if (!containsId) {
                        customerReserveAcct.setCustId(customerInfo1.getId());
                        if (customerReserveAcctService.addCustomerReserveAcct(customerReserveAcct) != 1) {
                            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "添加备款信息失败");
                        }
                    }
                }
        );
        customerInfo1.setCustName(custName);
        customerInfo1.setCustMarker(addCustomerInfoReqVo.getCustMarker());
        customerInfo1.setCustTypeCode(addCustomerInfoReqVo.getCustTypeCode());
        customerInfo1.setResponsId(addCustomerInfoReqVo.getResponsId());
        customerInfo1.setMediumId(addCustomerInfoReqVo.getMediumId());
        customerInfo1.setLiaison(addCustomerInfoReqVo.getLiaison());
        customerInfo1.setPhone(addCustomerInfoReqVo.getPhone());
        customerInfo1.setPaymentTypeCode(addCustomerInfoReqVo.getPaymentTypeCode());
        customerInfo1.setBusinessId(addCustomerInfoReqVo.getBusinessId());
        customerInfo1.setTags(new JSONArray(addCustomerInfoReqVo.getTags()).toString());
        if (!CollectionUtils.isEmpty(addCustomerInfoReqVo.getRecipientIds())) {
            List<String> rIds = addCustomerInfoReqVo.getRecipientIds().stream().filter(recipientId -> recipientId != null).collect(Collectors.toList());
            customerInfo1.setRecipientIds(rIds.toString());
        } else {
            customerInfo1.setRecipientIds(null);
        }
        //商机为空时才允许编辑
        if (customerInfo1.getFollowUpId() == null && addCustomerInfoReqVo.getFollowUpId() != null) {
            customerInfo1.setFollowUpId(addCustomerInfoReqVo.getFollowUpId());

            //绑定了商机，同步商机数据
            CompletableFuture.runAsync(() -> custFollowUpRecordService.syncStateByBuildCust(customerInfo1.getId(), addCustomerInfoReqVo.getFollowUpId()));
        }
        customerInfo1.setUpdateBy(updateBy);
        customerInfo1.setUpdateTime(new Date());
        // 明确更新字段
        return customerInfoMapper.updateByCustId(customerInfo1) == 1;
    }

    @Override
    public CustomerInfoRespVo findOneById(String id) {
        return customerInfoMapper.findCustomerInfoById(null, id);
    }

    @Override
    public List<QueryCustomerTypeGroupCountRespVo> findCustTypeGroupCount(QueryCustomerInfoPageReqVo reqVo) {
        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("t.corporate_id", reqVo.getCorporateId());
        if (StringUtils.hasLength(reqVo.getMediumId())) {
            queryWrapper.eq("t.medium_id", reqVo.getMediumId());
        }
        if (StringUtils.hasLength(reqVo.getResponsId())) {
            queryWrapper.eq("t.respons_id", reqVo.getResponsId());
        }
        if (StringUtils.hasLength(reqVo.getBusinessId())) {
            queryWrapper.eq("t.business_id", reqVo.getBusinessId());
        }
        if (StringUtils.hasLength(reqVo.getCustName())) {
            queryWrapper.like("t.cust_name", reqVo.getCustName());
        }
        if (CollectionUtil.isNotEmpty(reqVo.getTags())) {
            for (String tag : reqVo.getTags()) {
                queryWrapper.apply("JSON_CONTAINS(tags, CONCAT('\"',{0},'\"'))", tag);
            }
        }
        return customerInfoMapper.findGroupByCustomerTypeCounts(queryWrapper);
    }

    @Override
    public Page<CustomerInfoRespVo> findAll(QueryCustomerInfoPageReqVo reqVo) {
        // 用于查询
        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasLength(reqVo.getPaymentTypeCode())) {
            queryWrapper.eq("t.payment_type_code", reqVo.getPaymentTypeCode());
        }
        if (StringUtils.hasLength(reqVo.getMediumId())) {
            queryWrapper.eq("t.medium_id", reqVo.getMediumId());
        }
        if (StringUtils.hasLength(reqVo.getCustName())) {
            queryWrapper.like("t.cust_name", reqVo.getCustName());
        }
        if (StringUtils.hasLength(reqVo.getCustTypeCode())) {
            queryWrapper.eq("t.cust_type_code", reqVo.getCustTypeCode());
        }
        if (StringUtils.hasLength(reqVo.getStartTime())) {
            queryWrapper.ge("t.create_time", DateUtils.strToDateTime(reqVo.getStartTime(), DateUtils.DATETIME_FORMAT));
        }
        if (StringUtils.hasLength(reqVo.getEndTime())) {
            queryWrapper.lt("t.create_time", DateUtils.strToDateTime(reqVo.getEndTime(), DateUtils.DATETIME_FORMAT));
        }
        if (StringUtils.hasLength(reqVo.getResponsId())) {
            queryWrapper.eq("t.respons_id", reqVo.getResponsId());
        }
        if (StringUtils.hasLength(reqVo.getBusinessId())) {
            queryWrapper.eq("t.business_id", reqVo.getBusinessId());
        }
        if (CollectionUtil.isNotEmpty(reqVo.getTags())) {
            for (String tag : reqVo.getTags()) {
                queryWrapper.apply("JSON_CONTAINS(tags, CONCAT('\"',{0},'\"'))", tag);
            }
        }
        queryWrapper.eq("t.corporate_id", reqVo.getCorporateId());
        PageRequest pageRequest = PageUtil.buildPageRequest(reqVo.getPageIndex(), reqVo.getPageSize());
        Page<CustomerInfoRespVo> customerInfoPage = (Page<CustomerInfoRespVo>) customerInfoMapper.findCustomerInfoPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
        if (CollectionUtils.isEmpty(customerInfoPage.getRecords())) {
            return customerInfoPage;
        }
        List<String> custIds = customerInfoPage.getRecords().stream().map(CustomerInfoRespVo::getId).distinct().collect(Collectors.toList());
        List<QueryTotalRespVo> queryTotalRespVos = contractApprovalMapper.findByCustIds(custIds);
        if (CollectionUtil.isNotEmpty(queryTotalRespVos)) {
            Map<String, Integer> map = queryTotalRespVos.stream().collect(Collectors.toMap(QueryTotalRespVo::getName, QueryTotalRespVo::getTotal));
            customerInfoPage.getRecords().forEach(customerInfoRespVo -> {
                customerInfoRespVo.setContractNum(map.get(customerInfoRespVo.getId()));
            });
        }
        final List<String> recipientIds = new ArrayList<>();
        customerInfoPage.getRecords().forEach(customerInfoRespVo -> {
            customerInfoRespVo.setTags(new JSONArray(customerInfoRespVo.getTagStr()).toList().stream().map(Object::toString).collect(Collectors.toList()));
            if (!StringUtils.isEmpty(customerInfoRespVo.getRecipientIdsStr())) {
                JSONArray jsonArray = new JSONArray(customerInfoRespVo.getRecipientIdsStr());
                if (jsonArray != null && jsonArray.length() > 0) {
                    recipientIds.addAll(jsonArray.toList().stream().map(Object::toString).collect(Collectors.toList()));
                    customerInfoRespVo.setRecipientIds(jsonArray.toList().stream().map(Object::toString).collect(Collectors.toList()));
                }
            }
        });
        if (!CollectionUtils.isEmpty(recipientIds)) {
            List<String> recipientIdList = recipientIds.stream().distinct().collect(Collectors.toList());
            List<RecipientInfo> recipientInfoList = recipientInfoMapper.selectList(new QueryWrapper<RecipientInfo>().in("id", recipientIdList));
            Map<String, RecipientInfo> recipientInfoMap = new HashMap<>();
            for (RecipientInfo recipientInfo : recipientInfoList) {
                recipientInfoMap.put(recipientInfo.getId().toString(), recipientInfo);
            }
            customerInfoPage.getRecords().forEach(customerInfoRespVo -> {
                List<Map<String, Object>> recipientInfo = new ArrayList<>();
                if (!CollectionUtils.isEmpty(customerInfoRespVo.getRecipientIds())) {
                    customerInfoRespVo.getRecipientIds().forEach(recipientId -> {
                        Map<String, Object> recipientMap = new HashMap<>();
                        recipientMap.put("bankCardNum", recipientInfoMap.get(recipientId) == null ? "" : recipientInfoMap.get(recipientId).getBankCardNum());
                        recipientMap.put("receiptName", recipientInfoMap.get(recipientId) == null ? "" : recipientInfoMap.get(recipientId).getReceiptName());
                        recipientMap.put("recipientId", recipientId);
                        recipientInfo.add(recipientMap);
                    });
                    customerInfoRespVo.setRecipientInfo(recipientInfo);
                }
            });
        }
        List<Long> followUpIds = customerInfoPage.getRecords().stream().map(CustomerInfoRespVo::getFollowUpId).filter(x -> x != null).distinct().collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(followUpIds)) {
            Map<Long, String> custFollowUpRecordMap = custFollowUpRecordService.listByIds(followUpIds).stream().collect(Collectors.toMap(CustFollowUpRecord::getId, CustFollowUpRecord::getSubjectName));
            customerInfoPage.getRecords().forEach(x -> x.setFollowUpName(custFollowUpRecordMap.get(x.getFollowUpId())));
        }
        return customerInfoPage;
    }

    @Override
    public int delCustomerInfo(String id) {
        Integer verification = this.removeVerification(id);
        if (ObjectUtil.equals(verification, 1)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法删除，该客户有关联的资金账户，如需删除，请先删除资金账户");

        } else if (ObjectUtil.equals(verification, 2)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法删除，该客户有关联的广告账户，如需删除，请先删除该客户的广告账户");
        }
        return customerInfoMapper.delCustomerInfo(id);
    }

    /*@Override
    public String exportCustomerInfo(Long corporateId, String custTypeCode, String custName) {
        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("agent_info.corporate_id", corporateId).eq("t.deleted", 1).orderByDesc("t.create_time");
        if (StringUtils.hasLength(custName)){
            queryWrapper.like("t.cust_name", custName);
        }
        if (StringUtils.hasLength(custTypeCode)){
            queryWrapper.eq("t.cust_type_code", custTypeCode);
        }
        List<ExportCustomerInfoVo> exportCustomerInfoVos = customerInfoMapper.exportCustomerInfo(queryWrapper);
        String savePath = baseConfig.customerDownloadPath + "file/downloadfile/customerInfoRecord/";
        File file = new File(savePath);
        if (!file.exists()){
            file.mkdirs();
        }
        String saveFileName = "客户信息_"+ System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(savePath+saveFileName);
        FileOutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(exportCustomerInfoVos, ExportCustomerInfoVo.class,outputStream);
            // 上传到oss
            String objectKey = "customerInfoRecord".concat("/").concat(saveFileName);
            String allPath = savePath+saveFileName;
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion,baseConfig.tosEndpoint,BaseConstant.TOS_BUCKET_VIDEO,allPath,objectKey);
            return baseConfig.tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导入文件异常:", e);
            throw new BaseServiceException(ExceptionEnum.FILE_EXPORT_ERROR);
        }
    }*/

    @Override
    public Page<ExportCustomerInfoVo> findExportPage(QueryCustomerInfoPageReqVo param) {
        PageRequest pageRequest = PageUtil.buildPageRequest(param.getPageIndex(), param.getPageSize());
        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.corporate_id", param.getCorporateId()).eq("t.deleted", 1).orderByDesc("t.create_time");
        if (StringUtils.hasLength(param.getCustName())) {
            queryWrapper.like("t.cust_name", param.getCustName());
        }
        if (StringUtils.hasLength(param.getCustTypeCode())) {
            queryWrapper.eq("t.cust_type_code", param.getCustTypeCode());
        }
        if (StringUtils.hasLength(param.getMediumId())) {
            queryWrapper.eq("t.medium_id", param.getMediumId());
        }
        if (StringUtils.hasLength(param.getResponsId())) {
            queryWrapper.eq("t.respons_id", param.getResponsId());
        }
        if (StringUtils.hasLength(param.getBusinessId())) {
            queryWrapper.eq("t.business_id", param.getBusinessId());
        }
        if (StringUtils.hasLength(param.getCustName())) {
            queryWrapper.like("t.cust_name", param.getCustName());
        }
        if (CollectionUtil.isNotEmpty(param.getTags())) {
            for (String tag : param.getTags()) {
                queryWrapper.apply("JSON_CONTAINS(tags, CONCAT('\"',{0},'\"'))", tag);
            }
        }
        Page<ExportCustomerInfoVo> exportCustomerInfoVoPage = (Page<ExportCustomerInfoVo>) customerInfoMapper.exportCustomerInfo(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
        final List<String> recipientIds = new ArrayList<>();
        exportCustomerInfoVoPage.getRecords().forEach(exportCustomerInfoVo -> {
            List<Object> tags = new JSONArray(exportCustomerInfoVo.getTagStr()).toList();
            List<String> tagsBuilder = new ArrayList<>();
            for (int i = 0; i < tags.size(); i++) {
                //1巨量、2小红书、3快手、4腾讯
                if (tags.get(i).toString().equals("1")) {
                    tagsBuilder.add("巨量");
                } else if (tags.get(i).toString().equals("2")) {
                    tagsBuilder.add("小红书");
                } else if (tags.get(i).toString().equals("3")) {
                    tagsBuilder.add("快手");
                } else if (tags.get(i).toString().equals("4")) {
                    tagsBuilder.add("腾讯广告");
                } else {
                    tagsBuilder.add("未知");
                }
            }
            exportCustomerInfoVo.setTags(String.join(",", tagsBuilder));

            if (!StringUtils.isEmpty(exportCustomerInfoVo.getRecipientIds())) {
                JSONArray jsonArray = new JSONArray(exportCustomerInfoVo.getRecipientIds());
                if (jsonArray != null && jsonArray.length() > 0) {
                    recipientIds.addAll(new JSONArray(exportCustomerInfoVo.getRecipientIds()).toList().stream().map(Object::toString).collect(Collectors.toList()));
                }
            }
        });
        if (!CollectionUtils.isEmpty(recipientIds)) {
            List<String> recipientIdList = recipientIds.stream().distinct().collect(Collectors.toList());
            List<RecipientInfo> recipientInfoList = recipientInfoMapper.selectList(new QueryWrapper<RecipientInfo>().in("id", recipientIdList));
            Map<String, RecipientInfo> recipientInfoMap = new HashMap<>();
            for (RecipientInfo recipientInfo : recipientInfoList) {
                recipientInfoMap.put(recipientInfo.getId().toString(), recipientInfo);
            }
            exportCustomerInfoVoPage.getRecords().forEach(customerInfoRespVo -> {
                if (!StringUtils.isEmpty(customerInfoRespVo.getRecipientIds())) {
                    List<String> ids = new JSONArray(customerInfoRespVo.getRecipientIds()).toList().stream().map(Object::toString).collect(Collectors.toList());
                    List<String> tagsBuilder = new ArrayList<>();
                    for (String id : ids) {
                        RecipientInfo recipientInfo = recipientInfoMap.get(id);
                        if (recipientInfo != null) {
                            tagsBuilder.add(recipientInfo.getReceiptName());
                        }
                    }
                    customerInfoRespVo.setReceiptNames(String.join(",", tagsBuilder));
                }
            });
        }
        List<Long> followUpIds = exportCustomerInfoVoPage.getRecords().stream().map(ExportCustomerInfoVo::getFollowUpId).filter(x -> x != null).distinct().collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(followUpIds)) {
            Map<Long, String> custFollowUpRecordMap = custFollowUpRecordService.listByIds(followUpIds).stream().collect(Collectors.toMap(CustFollowUpRecord::getId, CustFollowUpRecord::getSubjectName));
            exportCustomerInfoVoPage.getRecords().forEach(x -> x.setFollowUpName(custFollowUpRecordMap.get(x.getFollowUpId())));
        }
        return exportCustomerInfoVoPage;
    }

    @Override
    public List<QueryCustomerInfoSelectRespVo> findSelect(Long corporateId, String platformId, Integer dataPreType, String tag) {
        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.corporate_id", corporateId);
//        if (dataPreType == 1) {
//            return customerInfoMapper.findCustomerInfoSelect(corporateId, platformId, tag);
//        }
        List<QueryCustomerInfoSelectRespVo> customerInfoSelect1 = customerInfoMapper.findCustomerInfoSelect1(corporateId, platformId, tag);
        if (CollectionUtils.isEmpty(customerInfoSelect1)) {
            return customerInfoSelect1;
        }
        customerInfoSelect1.forEach(customerInfoRespVo -> {
            customerInfoRespVo.setTags(new JSONArray(customerInfoRespVo.getTagStr()).toList().stream().map(Object::toString).collect(Collectors.toList()));
        });
        return customerInfoSelect1;
    }

    @Override
    public GetCustByGroupIdRespVo queryCustByGroupId(String groupId, String messagePlatformCode) {
        GetCustByGroupIdRespVo getCustByGroupIdRespVo = customerInfoMapper.queryCustByGroupId(groupId, messagePlatformCode);
        if (getCustByGroupIdRespVo == null) {
            return null;
        }
        getCustByGroupIdRespVo.setTags(new JSONArray(getCustByGroupIdRespVo.getTagStr()).toList().stream().map(Object::toString).collect(Collectors.toList()));
        return getCustByGroupIdRespVo;
    }

    @Override
    public List<QueryCustomerInfoSelectRespVo> findCustInfoForXP(Long corporateId, String platformId) {
        QueryWrapper<CustomerInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.corporate_id", corporateId);
        List<QueryCustomerInfoSelectRespVo> custInfoForXP = customerInfoMapper.findCustInfoForXP(queryWrapper, platformId);
        if (CollectionUtils.isEmpty(custInfoForXP)) {
            return custInfoForXP;
        }
        custInfoForXP.forEach(customerInfoRespVo -> {
            customerInfoRespVo.setTags(new JSONArray(customerInfoRespVo.getTagStr()).toList().stream().map(Object::toString).collect(Collectors.toList()));
        });
        return custInfoForXP;
    }

    @Override
    public void importExcel(String userId, Long corporateId, String fileUrl) {
        try {
            String path = baseConfig.customerDownloadPath + "file/uploadfile/adImportRecord/" + fileUrl;
            File file = new File(path);
            if (!file.exists()) {
                throw new BaseServiceException(ExceptionEnum.FILE_NOT_EXISTS);
            }
            InputStream inputStream = Files.newInputStream(file.toPath());
            List<ImportCustomerInfoRecordVo> importCustomerInfoRecordVoList = ExcelUtils.readExcel(inputStream, ImportCustomerInfoRecordVo.class, 1);
            if (CollectionUtils.isEmpty(importCustomerInfoRecordVoList)) {
                return;
            }
            if (importCustomerInfoRecordVoList.size() > 10000) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "一个文件最多只能上传10000条记录");
            }

            //去空格
            importCustomerInfoRecordVoList.forEach(x -> TrimFieldsUtil.trimStringFields(x));

            //数据库已存在的客户名称
            List<String> existCustNameList = this.list().stream().map(CustomerInfo::getCustName).distinct().collect(Collectors.toList());
            //数据库已存在的资金账户名称
            List<String> existReserveAcctNameList = customerReserveAcctService.list().stream().map(CustomerReserveAcct::getName).distinct().collect(Collectors.toList());
            //用户
            Map<String, String> userMap = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>().eq(SysUser::getCorporateId, corporateId)).stream().filter(x -> org.apache.commons.lang3.StringUtils.isNotBlank(x.getMobile())).collect(Collectors.toMap(SysUser::getMobile, SysUser::getId, (x1, x2) -> x1));
            //小红书平台代理商
            Map<String, Long> agentMap = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>().eq(AgentInfo::getCorporateId, corporateId).eq(AgentInfo::getPlatformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)).stream().collect(Collectors.toMap(AgentInfo::getAgentName, AgentInfo::getId, (x1, x2) -> x1));

            //失败记录
            List<ExportCustomerInfoFailRecordVo> failRecordVoList = new ArrayList<>();

            // 批量获取当前公司有效收款账户，避免每行单独查库；逻辑删除由MyBatis-Plus过滤。
            Map<String, List<Long>> recipientIdsByBankCardNum = recipientInfoMapper.selectList(new LambdaQueryWrapper<RecipientInfo>()
                    .select(RecipientInfo::getId, RecipientInfo::getBankCardNum).eq(RecipientInfo::getCorporateId, corporateId))
                    .stream().filter(recipient -> StringUtils.hasText(recipient.getBankCardNum()))
                    .collect(Collectors.groupingBy(recipient -> recipient.getBankCardNum().trim(),
                            Collectors.mapping(RecipientInfo::getId, Collectors.toList())));

            List<CustomerInfo> customerInfoList = new ArrayList<>();
            List<CustomerReserveAcct> customerReserveAcctList = new ArrayList<>();
            CustomerInfo customerInfo = null;
            for (ImportCustomerInfoRecordVo infoRecordVo : importCustomerInfoRecordVoList) {
                if (org.apache.commons.lang3.StringUtils.isAnyBlank(infoRecordVo.getCustName(), infoRecordVo.getAcctTypeName(), infoRecordVo.getResponsName(), infoRecordVo.getMediumName(),
                        infoRecordVo.getLiaisonName(), infoRecordVo.getPhone(), infoRecordVo.getPaymentType(), infoRecordVo.getReserveAcctName(), infoRecordVo.getReserveAcctbusinessType())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "存在字段为空"));
                    continue;
                }
                String custName = StringUtils.isEmpty(infoRecordVo.getCustMarker()) ? infoRecordVo.getCustName() : infoRecordVo.getCustName() + "_" + infoRecordVo.getCustMarker();
                if (existCustNameList.contains(custName)) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户名称重复"));
                    continue;
                }
                infoRecordVo.setCustName(custName);
                if (!Arrays.asList("直客", "渠道").contains(infoRecordVo.getAcctTypeName())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户类型不存在"));
                    continue;
                }
                if (!userMap.containsKey(infoRecordVo.getResponsName())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户负责人不存在"));
                    continue;
                }
                if (!userMap.containsKey(infoRecordVo.getMediumName())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户媒介不存在"));
                    continue;
                }
                if (!Validator.isNumber(infoRecordVo.getPhone())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "联系电话不合法"));
                    continue;
                }
                if (StringUtils.isEmpty(infoRecordVo.getTags())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户标签不能为空"));
                    continue;
                }
                List<String> tagList;
                try {
                    tagList = CustomerTagImportUtil.parse(infoRecordVo.getTags());
                } catch (IllegalArgumentException e) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, e.getMessage()));
                    continue;
                }
                // 当客户标签属于巨量，且巨量这个平台下存在多个一级代理商时
                if (tagList.size() == 1 && tagList.get(0).equals("1")) {
                    // 判断巨量平台下是否存在多个代理商， 存在则客户标签必填
                    Integer agentNum = agentInfoMapper.countByCorporateIdAndAgentType(corporateId, 1);
                    if (agentNum > 1 && StringUtils.isEmpty(infoRecordVo.getCustMarker())) {
                        failRecordVoList.add(this.buildFailRecord(infoRecordVo, "巨量平台下存在多个一级代理商，客户标签必填"));
                        continue;
                    }
                    // 判断代理商简称是否正确
                    if (agentNum > 1 && agentInfoMapper.countByCorporateIdAndAgentTypeAndShortName(corporateId, 1, infoRecordVo.getCustMarker()) < 1) {
                        failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户标识输入有误"));
                        continue;
                    }
                }
                if (!Arrays.asList("垫款客户", "即打即充", "备款客户").contains(infoRecordVo.getPaymentType())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "打款类型输入有误"));
                    continue;
                }
                if (!StringUtils.isEmpty(infoRecordVo.getBusinessName()) && !userMap.containsKey(infoRecordVo.getBusinessName())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "客户商务不存在"));
                    continue;
                }
                if (existReserveAcctNameList.contains(infoRecordVo.getReserveAcctName())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "资金账户名称重复"));
                    continue;
                }
                if (!Arrays.asList("对公", "对私").contains(infoRecordVo.getReserveAcctbusinessType())) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, "资金账户类型输入有误"));
                    continue;
                }
                String recipientIds;
                try {
                    recipientIds = CustomerRecipientImportUtil.validateAndSerialize(infoRecordVo.getRecipientBankCardNums(), recipientIdsByBankCardNum);
                } catch (IllegalArgumentException e) {
                    failRecordVoList.add(this.buildFailRecord(infoRecordVo, e.getMessage()));
                    continue;
                }
                existCustNameList.add(custName);
                existReserveAcctNameList.add(infoRecordVo.getReserveAcctName());
                customerInfo = this.buildCustomerInfo(infoRecordVo, userMap, corporateId, userId);
                customerInfo.setRecipientIds(recipientIds);
                customerInfoList.add(customerInfo);
                customerReserveAcctList.add(this.buildReserveAcct(infoRecordVo, userId, customerInfo.getId()));
            }
            if (CollectionUtil.isNotEmpty(customerInfoList)) {
                //创建客户信息
                this.saveBatch(customerInfoList);
                //创建客户资金账户
                customerReserveAcctService.saveBatch(customerReserveAcctList);
                //创建客户资金账户初始化记录
                List<CustomerReserveAcctTranDetail> xhsCustomerReserveAcctTranDetails = customerReserveAcctList.stream().map(x -> this.buildReserveAcctTranDetail(x.getId(), userId)).collect(Collectors.toList());
                customerReserveAcctTranDetailMapper.insert(xhsCustomerReserveAcctTranDetails);
            }

            String uploadUrl = " ";
            String saveFileName = fileUrl.substring(0, fileUrl.lastIndexOf(".")) + System.currentTimeMillis() + fileUrl.substring(fileUrl.lastIndexOf("."));
            if (CollectionUtil.isNotEmpty(failRecordVoList)) {
                String savePath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/";
                File saveFile = new File(savePath + saveFileName);
                Files.createDirectories(saveFile.toPath().getParent());
                try (FileOutputStream outputStream = new FileOutputStream(saveFile)) {
                    ExcelUtils.writeExcel(failRecordVoList, ExportCustomerInfoFailRecordVo.class, outputStream);
                }
                // 上传到oss
                String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
                String endpoint = baseConfig.tosEndpoint;
                String region = baseConfig.tosRegion;
                String bucketName = baseConfig.tosBucketName;
                String objectKey = "custPayRecord".concat("/").concat(saveFileName);
                String allPath = baseConfig.customerDownloadPath + "file/downloadfile/adImportFailRecord/" + saveFileName;
                FileTosUploadUtil.uploadLargeFile(region, endpoint, bucketName, allPath, objectKey);
                uploadUrl = tosVideoBucketDomain.concat(objectKey);
            }
            // 发送飞书消息
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            if (!StringUtils.hasLength(tenantAccessToken)) {
                log.error("获取租户token失败{}", tenantAccessToken);
                return;
            }
            // 获取飞书消息接收人
            SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getId, userId));
            if (sysUser == null) {
                log.error("获取用户信息失败,用户id：{}", userId);
                return;
            }

            StringBuilder content = new StringBuilder();
            content.append("文件名称: ").append(saveFileName).append("\n");
            content.append("文件总数量: ").append(importCustomerInfoRecordVoList.size()).append("\n");
            content.append("上传成功: ").append(importCustomerInfoRecordVoList.size() - failRecordVoList.size()).append("\n");
            content.append("上传失败: ").append(failRecordVoList.size()).append("\n");
            Result<Boolean> booleanResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, sysUser.getOpenUserId(), "客户信息导入结果通知", content.toString(), "下载失败明细", uploadUrl, false);
            log.info("客户信息导入发送飞书消息，结果：{}", JsonUtils.toJson(booleanResult));

        } catch (IOException e) {
            log.error("导入文件异常:", e);
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "导入文件异常:" + e.getMessage());
        }
    }

    /**
     * 构建失败记录
     *
     * @param recordVo
     * @param failReason 失败原因
     */
    public ExportCustomerInfoFailRecordVo buildFailRecord(ImportCustomerInfoRecordVo recordVo, String failReason) {
        ExportCustomerInfoFailRecordVo exportCustomerInfoFailRecordVo = BeanUtil.copyProperties(recordVo, ExportCustomerInfoFailRecordVo.class);
        exportCustomerInfoFailRecordVo.setFailReason(failReason);
        return exportCustomerInfoFailRecordVo;
    }

    /**
     * 构建客户信息
     *
     * @param recordVo
     * @param userMap
     * @param corporateId
     * @param userId
     * @return
     */
    public CustomerInfo buildCustomerInfo(ImportCustomerInfoRecordVo recordVo, Map<String, String> userMap, Long corporateId, String userId) {
        CustomerInfo customerInfo = new CustomerInfo();
        customerInfo.setId(String.valueOf(IdUtil.getSnowflake().nextId()));
        customerInfo.setCustName(recordVo.getCustName());
        customerInfo.setCustMarker(recordVo.getCustMarker());
        customerInfo.setCorporateId(corporateId);
        customerInfo.setCustTypeCode(ObjectUtil.equals(recordVo.getAcctTypeName(), "直客") ? "DIRECT_CUSTOMER" : "CHANNEL");
        customerInfo.setResponsId(userMap.get(recordVo.getResponsName()));
        customerInfo.setMediumId(userMap.get(recordVo.getMediumName()));
        customerInfo.setLiaison(recordVo.getLiaisonName());
        customerInfo.setPhone(recordVo.getPhone());
        customerInfo.setPaymentTypeCode(ObjectUtil.equals(recordVo.getPaymentType(), "垫款客户") ? "PREPAID" : ObjectUtil.equals(recordVo.getPaymentType(), "即打即充") ? "INASTANT_RECHARGE" : "PRE_FUNDED");
        customerInfo.setBusinessId(userMap.get(recordVo.getBusinessName()));
        customerInfo.setTags(new JSONArray(CustomerTagImportUtil.parse(recordVo.getTags())).toString());
        customerInfo.setCreateBy(userId);
        return customerInfo;
    }


    /**
     * 构建资金账户
     *
     * @param recordVo
     * @param userId
     * @param custId
     * @return
     */
    public CustomerReserveAcct buildReserveAcct(ImportCustomerInfoRecordVo recordVo, String userId, String custId) {
        CustomerReserveAcct customerReserveAcct = new CustomerReserveAcct();
        customerReserveAcct.setId(String.valueOf(IdUtil.getSnowflake().nextId()));
        customerReserveAcct.setCustId(custId);
        customerReserveAcct.setName(recordVo.getReserveAcctName());
        customerReserveAcct.setReserveAmount(BigDecimal.ZERO);
        customerReserveAcct.setUsedAdvancesAmount(BigDecimal.ZERO);
        customerReserveAcct.setFrozenAmount(BigDecimal.ZERO);
        customerReserveAcct.setBusinessType(ObjectUtil.equals(recordVo.getReserveAcctbusinessType(), "对公") ? BaseConstant.BUSINESS_TYPE_BUSINESS : BaseConstant.BUSINESS_TYPE_CONSUMER);
        customerReserveAcct.setCreateBy(userId);
        return customerReserveAcct;
    }

    /**
     * 构建资金账户初始化数据
     *
     * @param reserveFundId
     * @param userId
     * @return
     */
    public CustomerReserveAcctTranDetail buildReserveAcctTranDetail(String reserveFundId, String userId) {
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = new CustomerReserveAcctTranDetail();
        customerReserveAcctTranDetail.setReserveFundId(reserveFundId);
        customerReserveAcctTranDetail.setReserveBalance(BigDecimal.ZERO);
        customerReserveAcctTranDetail.setTranAmount(BigDecimal.ZERO);
        customerReserveAcctTranDetail.setTotalAmount(BigDecimal.ZERO);
        customerReserveAcctTranDetail.setAdvancesUsedAmount(BigDecimal.ZERO);
        customerReserveAcctTranDetail.setReserveModifiedAmount(BigDecimal.ZERO);
        customerReserveAcctTranDetail.setAdvancesModifiedAmount(BigDecimal.ZERO);
        customerReserveAcctTranDetail.setTranType(ReserveTranType.INIT.getCode());
        customerReserveAcctTranDetail.setCreateBy(userId);
        return customerReserveAcctTranDetail;
    }

    @Override
    public Integer removeVerification(String custId) {

        //判断是否有关联的资金账户
        long reserveAcctCount = customerReserveAcctService.count(new LambdaQueryWrapper<CustomerReserveAcct>()
                .eq(CustomerReserveAcct::getCustId, custId));
        if (reserveAcctCount > 0) {
            return 1;
        }

        //判断是否有关联的广告账户
        Long AdvertiserAcctCount = advertiserAcctInfoMapper.selectCount(new LambdaQueryWrapper<AdvertiserAcctInfo>()
                .eq(AdvertiserAcctInfo::getCustId, custId));
        if (AdvertiserAcctCount > 0) {
            return 2;
        }

        return null;
    }

    @Override
    public Boolean batchUpdateInfo(BatchUpdateCustomerInfoReqVo reqVo) {
        if (org.apache.commons.lang3.StringUtils.isAllBlank(reqVo.getBusinessId(), reqVo.getResponsId(), reqVo.getMediumId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "负责人、媒介、商务不能都为空");
        }

        org.apache.commons.lang3.StringUtils strUtils = new org.apache.commons.lang3.StringUtils();

        LambdaUpdateWrapper<CustomerInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(CustomerInfo::getId, reqVo.getIds());
        updateWrapper.set(strUtils.isNotBlank(reqVo.getBusinessId()), CustomerInfo::getBusinessId, reqVo.getBusinessId());
        updateWrapper.set(strUtils.isNotBlank(reqVo.getResponsId()), CustomerInfo::getResponsId, reqVo.getResponsId());
        updateWrapper.set(strUtils.isNotBlank(reqVo.getMediumId()), CustomerInfo::getMediumId, reqVo.getMediumId());

        return baseMapper.update(updateWrapper) > 0;
    }

    @Override
    public Map<String, Object> getCustInfoByCorporateId(Long corporateId, FeishuSelectReqVo feishuSelectReqVo) {
        Map<String, Object> respMap = new HashMap<>();
        respMap.put("code", 0);
        respMap.put("msg", "success!");
        int pageIndex = 1, pageSize = 10;
        if (StringUtils.hasLength(feishuSelectReqVo.getPage_token())) {
            pageIndex = Integer.parseInt(feishuSelectReqVo.getPage_token());
        }
        Map<String, Object> dataMap = new HashMap<>();
        Map<String, Object> resultMap = new HashMap<>();
        LambdaQueryWrapper<CustomerInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CustomerInfo::getCorporateId, corporateId).eq(CustomerInfo::getDeleted, 1)
                .orderByDesc(CustomerInfo::getId);
        if (StringUtils.hasLength(feishuSelectReqVo.getQuery())) {
            queryWrapper.like(CustomerInfo::getCustName, feishuSelectReqVo.getQuery());
        }
        Page<CustomerInfo> page = this.page(new Page<>(pageIndex, pageSize), queryWrapper);
        if (page.getCurrent() == page.getPages()) {
            resultMap.put("hasMore", false);
        } else {
            resultMap.put("hasMore", true);
            resultMap.put("nextPageToken", String.valueOf(page.getCurrent() + 1));
        }
        List<Map<String, Object>> optionsList = new ArrayList<>();
        List<Map<String, Object>> i18nResources = new ArrayList<>();
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            Map<String, Object> zh = new HashMap<>();
            Map<String, String> texts = new HashMap<>();
            for (CustomerInfo customerInfo : page.getRecords()) {
                Map<String, Object> optionMap = new HashMap<>();
                optionMap.put("id", customerInfo.getId());
                optionMap.put("value", customerInfo.getId());
                texts.put(customerInfo.getId(), customerInfo.getCustName());
                if (optionsList.isEmpty()) {
                    optionMap.put("isDefault", true);
                }
                optionsList.add(optionMap);
            }
            zh.put("texts", texts);
            zh.put("locale", "zh_cn");
            zh.put("isDefault", true);
            i18nResources.add(zh);
        }
        resultMap.put("options", optionsList);
        resultMap.put("i18nResources", i18nResources);
        dataMap.put("result", resultMap);
        respMap.put("data", dataMap);
        return respMap;
    }

    @Override
    public Boolean buildXhsPayUser(List<String> custIds, String userId) {
        //重复的客户id
        List<String> repeatCustIds = xhsCustPaySettingMapper.selectList(new LambdaQueryWrapper<XhsCustPaySetting>().in(XhsCustPaySetting::getCustId, custIds)).stream().map(XhsCustPaySetting::getCustId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(repeatCustIds)) {
            String custNames = baseMapper.selectBatchIds(repeatCustIds).stream().map(CustomerInfo::getCustName).collect(Collectors.joining(","));
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "客户：" + custNames + "已存在，不可重复配置");
        }

        List<XhsCustPaySetting> xhsCustPaySettingList = new ArrayList<>();
        XhsCustPaySetting xhsCustPaySetting = null;

        for (String custId : custIds) {
            xhsCustPaySetting = new XhsCustPaySetting();
            xhsCustPaySetting.setCustId(custId);
            xhsCustPaySetting.setCreateBy(userId);
            xhsCustPaySettingList.add(xhsCustPaySetting);
        }

        return xhsCustPaySettingMapper.insert(xhsCustPaySettingList).size() > 0;
    }

    @Override
    public Page<XhsCustPaySettingRespVo> findXhsPayUserList(Long corporateId, Integer pageIndex, Integer pageSize) {

        Page<XhsCustPaySettingRespVo> paySettingRespVoPage = baseMapper.findXhsPayUserList(new Page<>(pageIndex, pageSize), corporateId);
        if (CollectionUtil.isEmpty(paySettingRespVoPage.getRecords())) {
            return new Page<>(pageIndex, pageSize);
        }

        //客户信息
        List<String> custIds = paySettingRespVoPage.getRecords().stream().map(XhsCustPaySettingRespVo::getCustId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(custIds)) {
            return new Page<>(pageIndex, pageSize);
        }

        List<String> userIds = paySettingRespVoPage.getRecords().stream().map(XhsCustPaySettingRespVo::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userNameMap = sysUserMapper.selectByIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        //客户信息
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectByIds(custIds);
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectByIds(responsIds) : Collections.EMPTY_LIST;
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

        //负责人部门
        List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
        Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectByIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        paySettingRespVoPage.getRecords().forEach(x -> {
            if (org.apache.commons.lang3.StringUtils.isNotBlank(x.getCustId())) {
                x.setCustName(custMap.get(x.getCustId()));
                String responsId = custResponseMap.get(x.getCustId());
                x.setResponseName(userMap.get(responsId));
                String deptId = userDeptMap.get(responsId);
                x.setResponseDept(deptMap.get(deptId));
                x.setCreateByName(userNameMap.get(x.getCreateBy()));
            }
        });

        return paySettingRespVoPage;
    }
}
