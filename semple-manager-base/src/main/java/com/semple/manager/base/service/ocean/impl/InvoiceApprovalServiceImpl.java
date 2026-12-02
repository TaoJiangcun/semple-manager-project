package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ContractApproval;
import com.semple.manager.base.bean.InvoiceCost;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.InvoiceApproval;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.*;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.mapper.InvoiceCostMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.InvoiceApprovalService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.FileUtil;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.utils.StringConverterUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.MalformedURLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author longfei
 * @classname InvoiceApprovalServiceImpl
 * @date 2024-11-14 19:00
 * @description 开票审批服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceApprovalServiceImpl extends ServiceImpl<InvoiceApprovalMapper, InvoiceApproval> implements InvoiceApprovalService {

    private final InvoiceCostMapper invoiceCostMapper;

    private final ApprovalTemplateMapper approvalTemplateMapper;

    private final CorporateMapper corporateMapper;

    private final SysUserMapper sysUserMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final CustomerInvoiceInformatioMapper customerInvoiceInformatioMapper;
    private final RedisUtils redisUtils;

    private final FeishuApprovalFeignService feishuApprovalFeignService;

    private final RecipientInfoMapper recipientInfoMapper;

    private final CustomerPayRecordMapper customerPayRecordMapper;

    private final CustomerPayAcctMapper customerPayAcctMapper;

    private final CustomerRefundCashApprovalMapper customerRefundCashApprovalMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerPayRedInvoiceRelationMapper customerPayRedInvoiceRelationMapper;

    private final InvoiceApprovalScreenShotMapper invoiceApprovalScreenShotMapper;

    private final CustomerPayInvoiceRelationMapper customerPayInvoiceRelationMapper;

    private final RedInvoiceApprovalMapper redInvoiceApprovalMapper;

    private final ContractApprovalMapper contractApprovalMapper;

    private final RedInvoiceBlueInvoiceRelationMapper redInvoiceBlueInvoiceRelationMapper;

    private final InvoiceApprovalLegalEntityCertificateMapper invoiceApprovalLegalEntityCertificateMapper;

    private final BaseConfig baseConfig;

    /**
     * 退现金、开票 数据时间节点 格式：yyyy-MM-dd HH:mm:ss
     */
    @Value("${refundInvoice.timeNode:}")
    public String refundInvoiceTimeNode;


    @Override
    @Transactional
    public Boolean submitApproval(AddInvoiceApprovalReqVo addInvoiceApprovalReqVo, Long corporateId, String createBy) {
        // 获取公司信息
        Corporate corporate = corporateMapper.selectById(corporateId);
        // 提交审批
        // 获取垫款审批模版
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addInvoiceApprovalReqVo.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 校验合同和法人凭证是否上传
        if (addInvoiceApprovalReqVo.getBlueInvoiceMethod() == BlueInvoiceMethodEnum.CUSTOMER.getCode()) {
            if (addInvoiceApprovalReqVo.getInvoicePaymentType() == BlueInvoicePaymentTypeEnum.OTHERS_ON_BEHALF.getCode() &&
                    CollectionUtils.isEmpty(addInvoiceApprovalReqVo.getContractId())) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "凭证处需上传合同");
            } else if (addInvoiceApprovalReqVo.getInvoicePaymentType() == BlueInvoicePaymentTypeEnum.LEGAL_ENTITY_PAYMENT.getCode() &&
                    addInvoiceApprovalReqVo.getLegalEntityCertificates() == null) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "法人凭证不可为空");
            }
        }
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(createBy);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", createBy);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到申请人信息");
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(addInvoiceApprovalReqVo.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", addInvoiceApprovalReqVo.getCustId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到客户信息");
        }
        // 获取开票主体
        LambdaQueryWrapper<RecipientInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecipientInfo::getAccountTypeCode, "BUSINESS_TO_BUSINESS");
        queryWrapper.eq(RecipientInfo::getDeleted, 1);
        queryWrapper.eq(RecipientInfo::getComToken, addInvoiceApprovalReqVo.getInvoiceSubject())
                .last("limit 1");
        RecipientInfo currentRecipientInfo = recipientInfoMapper.selectOne(queryWrapper);
        if (currentRecipientInfo == null) {
            log.error("收款账户获取失败，invoiceSubject={}", addInvoiceApprovalReqVo.getInvoiceSubject());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到开票主体信息");
        }
        // 获取开票信息
        CustomerInvoiceInformatio customerInvoiceInformatio = customerInvoiceInformatioMapper.selectById(addInvoiceApprovalReqVo.getInvoiceTitleId());
        if (customerInvoiceInformatio == null) {
            log.error("开票信息获取失败，invoiceTitleId={}", addInvoiceApprovalReqVo.getInvoiceTitleId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到开票信息");
        }
        List<String> payAcctNames = new ArrayList<>();
        payAcctNames.add(customerInvoiceInformatio.getInvoiceTitle());
        // 判断开票票抬头中的（号了类型，根据类型生成另一类型的）
        String convertBracketType = StringConverterUtil.convertBracketType(customerInvoiceInformatio.getInvoiceTitle());
        if(!customerInvoiceInformatio.getInvoiceTitle().equals(convertBracketType)){
            payAcctNames.add(convertBracketType);
        }
        if (StringUtils.hasLength(addInvoiceApprovalReqVo.getPayer())){
            payAcctNames.add(addInvoiceApprovalReqVo.getPayer());
        }
        // 当前账户名称可能与发票抬头不同，查询时同时兼容当前名称及历史名称
        List<String> customerPayAcctNames = customerPayAcctMapper.queryPayAcctNamesById(customerInvoiceInformatio.getInvoiceTitleId());
        if (!CollectionUtils.isEmpty(customerPayAcctNames)) {
            payAcctNames.addAll(customerPayAcctNames);
        }
        // 判断是否存在先开后未关联打款单的开票审批
        QueryIsExistInvoiceApprovalReqVo queryIsExistInvoiceApprovalReqVo = new QueryIsExistInvoiceApprovalReqVo();
        queryIsExistInvoiceApprovalReqVo.setCustId(addInvoiceApprovalReqVo.getCustId());
        queryIsExistInvoiceApprovalReqVo.setInvoiceSubject(addInvoiceApprovalReqVo.getInvoiceSubject());
        queryIsExistInvoiceApprovalReqVo.setInvoiceTitleId(addInvoiceApprovalReqVo.getInvoiceTitleId());
        // 先付后付时，判断先开后付是否存在未关联的打款单
        if (this.isExistPostPaymentNotPay(queryIsExistInvoiceApprovalReqVo) && addInvoiceApprovalReqVo.getApplyType().equals(1)) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "系统检测到该主体有一笔先开后付记录未及时关联对应打款单，请关联后再进行开票");
        }
        // 先付后开按月开票判断
        if (addInvoiceApprovalReqVo.getApplyType().equals(1) && addInvoiceApprovalReqVo.getCountType() == 2 &&
                !addInvoiceApprovalReqVo.getPaymentRelationReqList().isEmpty() &&
                addInvoiceApprovalReqVo.getPaymentRelationReqList().size() > 12) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "按月开票最多支持12个月");
        }
        //校验”已选开票金额“不可大于”可开票金额“
        if (addInvoiceApprovalReqVo.getApplyType().equals(1)) {
            checkSelectedInvoiceAmount(addInvoiceApprovalReqVo, payAcctNames, currentRecipientInfo);
        }
        List<ContractApproval> contractApprovals;
        if (!CollectionUtils.isEmpty(addInvoiceApprovalReqVo.getContractId())) {
            contractApprovals = contractApprovalMapper.selectBatchIds(addInvoiceApprovalReqVo.getContractId());
            if (CollectionUtils.isEmpty(contractApprovals)) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "合同信息不存在");
            }
        } else {
            contractApprovals = null;
        }
        List<AddCustomerPayInvoiceRelationReq> paymentRelationReqList = new ArrayList<>();
        if (addInvoiceApprovalReqVo.getApplyType() == 1 && addInvoiceApprovalReqVo.getCountType().equals(2)) {
            // 先付后开，按月统计
            for (int i = 0; i < addInvoiceApprovalReqVo.getPaymentRelationReqList().size(); i++) {
                String refundInvoiceTimeNode1 = org.apache.commons.lang3.StringUtils.isNotBlank(refundInvoiceTimeNode) ? refundInvoiceTimeNode : null;
                if (StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                    refundInvoiceTimeNode1 = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00");
                }
                // 当公司为优嘉泽时，时间为空或者小于2025-10月时，默认为2025-10月1日
                LocalDateTime youjiazDate = LocalDateTime.of(2025, 10, 1, 0, 0, 0);
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && (StringUtils.isEmpty(refundInvoiceTimeNode1) || DateUtils.strToLocalDateTime(refundInvoiceTimeNode1, DateUtils.DATETIME_FORMAT).isBefore(youjiazDate))) {
                    refundInvoiceTimeNode1 = DateUtils.localDateTimeToStr(youjiazDate, DateUtils.DATETIME_FORMAT);
                }
                List<InvoiceableAmountPayRecordCountRespVo> invoiceableAmountPayRecordCountRespVos = baseMapper.queryInvoiceableAmountPayRecordCount(addInvoiceApprovalReqVo.getCustId(), currentRecipientInfo.getReceiptName(),
                        payAcctNames, addInvoiceApprovalReqVo.getPaymentRelationReqList().get(i).getPayRecordId(), refundInvoiceTimeNode1);
                if (invoiceableAmountPayRecordCountRespVos.isEmpty()) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可大于开票金额");
                }
                BigDecimal sumTotalInvoiceAmount = invoiceableAmountPayRecordCountRespVos.stream().map(InvoiceableAmountPayRecordCountRespVo::getInvoiceableAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (sumTotalInvoiceAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可大于开票金额");
                }
                BigDecimal totalInvoiceAmount = BigDecimal.ZERO;
                for (int j = 0; j < invoiceableAmountPayRecordCountRespVos.size(); j++) {
                    totalInvoiceAmount = totalInvoiceAmount.add(invoiceableAmountPayRecordCountRespVos.get(j).getInvoiceableAmount());
                    AddCustomerPayInvoiceRelationReq addCustomerPayInvoiceRelationReq = new AddCustomerPayInvoiceRelationReq();
                    addCustomerPayInvoiceRelationReq.setPayRecordId(invoiceableAmountPayRecordCountRespVos.get(j).getPayRecordId());
                    addCustomerPayInvoiceRelationReq.setAmount(invoiceableAmountPayRecordCountRespVos.get(j).getInvoiceableAmount());
                    paymentRelationReqList.add(addCustomerPayInvoiceRelationReq);
                }
                if (totalInvoiceAmount.compareTo(addInvoiceApprovalReqVo.getPaymentRelationReqList().get(i).getAmount()) < 0) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可大于开票金额");
                }
            }
            addInvoiceApprovalReqVo.setPaymentRelationReqList(paymentRelationReqList);
        }
        // 计算总金额,根据开票审批类型计算开票总金额
        BigDecimal totalAmount = new BigDecimal(0);
        if (addInvoiceApprovalReqVo.getApplyType() == 1 && addInvoiceApprovalReqVo.getPaymentRelationReqList() != null && addInvoiceApprovalReqVo.getPaymentRelationReqList().size() > 0) {
            for (AddCustomerPayInvoiceRelationReq addCustomerPayInvoiceRelationReq : addInvoiceApprovalReqVo.getPaymentRelationReqList()) {
                if (addCustomerPayInvoiceRelationReq.getAmount().compareTo(BigDecimal.ZERO) < 0) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开票金额不能小于0");
                }
                totalAmount = totalAmount.add(addCustomerPayInvoiceRelationReq.getAmount());
            }
        } else if (addInvoiceApprovalReqVo.getApplyType() == 2) {
            totalAmount = addInvoiceApprovalReqVo.getAmount();
        }
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开票金额不能小于0");
        }
        // 保存审批信息
        InvoiceApproval invoiceApproval = new InvoiceApproval();
        invoiceApproval.setCustId(addInvoiceApprovalReqVo.getCustId());
        invoiceApproval.setBlueInvoiceMethod(addInvoiceApprovalReqVo.getBlueInvoiceMethod());
        invoiceApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        invoiceApproval.setInvoiceSubject(currentRecipientInfo.getReceiptName());
        invoiceApproval.setInvoiceType(addInvoiceApprovalReqVo.getInvoiceType());
        invoiceApproval.setInvoiceDetail(addInvoiceApprovalReqVo.getInvoiceDetail());
        invoiceApproval.setInvoiceTitleId(customerInvoiceInformatio.getId());
        invoiceApproval.setInvoiceTitle(customerInvoiceInformatio.getInvoiceTitle());
        invoiceApproval.setInvoiceTitleType(customerInvoiceInformatio.getInvoiceTitleType());
        invoiceApproval.setTin(customerInvoiceInformatio.getTin());
        invoiceApproval.setBankNum(customerInvoiceInformatio.getBankNum());
        invoiceApproval.setOpeningBank(customerInvoiceInformatio.getOpeningBank());
        invoiceApproval.setEmail(customerInvoiceInformatio.getEmail());
        invoiceApproval.setMobile(customerInvoiceInformatio.getMobile());
        invoiceApproval.setAddress(customerInvoiceInformatio.getAddress());
        invoiceApproval.setAmount(totalAmount);
        invoiceApproval.setReamark(addInvoiceApprovalReqVo.getReamark());
        invoiceApproval.setApplyType(addInvoiceApprovalReqVo.getApplyType());
        if (invoiceApproval.getApplyType().equals(2)) {
            invoiceApproval.setIsRelation(1);
        }
        if (!CollectionUtils.isEmpty(contractApprovals)) {
            invoiceApproval.setContractId(String.join(",", contractApprovals.stream().map(contractApproval -> String.valueOf(contractApproval.getId())).collect(Collectors.toList())));
        }
        invoiceApproval.setContractRemarks(addInvoiceApprovalReqVo.getContractRemarks());
        invoiceApproval.setPayer(addInvoiceApprovalReqVo.getPayer());
        invoiceApproval.setInvoicePaymentType(addInvoiceApprovalReqVo.getInvoicePaymentType());
        invoiceApproval.setCreateBy(createBy);
        invoiceApproval.setUpdateBy(createBy);
        this.save(invoiceApproval);
        List<JSONObject> formDataList = new ArrayList<>();
        BigDecimal finalTotalAmount = totalAmount;
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("申请人")) {
                param.put("value", sysUser.getUserName());
            } else if (itemJson.getString("name").equals("开票客户")) {
                param.put("value", customerInfo.getCustName());
            } else if (itemJson.getString("name").equals("开票方式")) {
                if (addInvoiceApprovalReqVo.getBlueInvoiceMethod() != null) {
                    param.put("value", BlueInvoiceMethodEnum.getByCode(addInvoiceApprovalReqVo.getBlueInvoiceMethod()).getValue());
                }
            } else if (itemJson.getString("name").equals("开票主体")) {
                param.put("value", addInvoiceApprovalReqVo.getInvoiceSubject());
            } else if (itemJson.getString("name").equals("开票类型")) {
                InvoiceTypeEnum invoiceTypeEnum = InvoiceTypeEnum.getByCode(addInvoiceApprovalReqVo.getInvoiceType());
                param.put("value", invoiceTypeEnum.getValue());
            } else if (itemJson.getString("name").equals("开票明细")) {
                // 获取开票费用性质
                InvoiceCost invoiceCost = invoiceCostMapper.selectById(addInvoiceApprovalReqVo.getInvoiceDetail());
                if (invoiceCost == null) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "开票明细不存在");
                }
                param.put("value", invoiceCost.getRemark());
            } else if (itemJson.getString("name").equals("开票抬头")) {
                param.put("value", customerInvoiceInformatio.getInvoiceTitle());
            } else if (itemJson.getString("name").equals("抬头类型")) {
                InvoiceTitleType invoiceTitleType = InvoiceTitleType.getByCode(customerInvoiceInformatio.getInvoiceTitleType());
                param.put("value", invoiceTitleType.getValue());
            } else if (itemJson.getString("name").equals("纳税识别号")) {
                param.put("value", customerInvoiceInformatio.getTin());
            } else if (itemJson.getString("name").equals("开户账号")) {
                param.put("value", customerInvoiceInformatio.getBankNum());
            } else if (itemJson.getString("name").equals("开户行")) {
                param.put("value", customerInvoiceInformatio.getOpeningBank());
            } else if (itemJson.getString("name").equals("邮箱")) {
                param.put("value", customerInvoiceInformatio.getEmail());
            } else if (itemJson.getString("name").equals("电话")) {
                param.put("value", customerInvoiceInformatio.getMobile());
            } else if (itemJson.getString("name").equals("地址")) {
                param.put("value", customerInvoiceInformatio.getAddress());
            } else if (itemJson.getString("name").equals("打款人")) {
                if (StringUtils.hasLength(addInvoiceApprovalReqVo.getPayer())) {
                    param.put("value", addInvoiceApprovalReqVo.getPayer());
                }
            } else if (itemJson.getString("name").equals("打款类型")) {
                if (addInvoiceApprovalReqVo.getInvoicePaymentType() != null && addInvoiceApprovalReqVo.getBlueInvoiceMethod()==BlueInvoiceMethodEnum.CUSTOMER.getCode()) {
                    param.put("value", BlueInvoicePaymentTypeEnum.getByCode(addInvoiceApprovalReqVo.getInvoicePaymentType()).getValue());
                }
            } else if (itemJson.getString("name").equals("开票金额")) {
                DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
                param.put("value", decimalFormat.format(finalTotalAmount));
            } else if (itemJson.getString("name").equals("截图凭证")) {
                if (addInvoiceApprovalReqVo.getFile() == null) {
                    param.put("value", new ArrayList<>());
                } else {
                    param.put("value", addInvoiceApprovalReqVo.getFile().getFileCodes());
                }
            } else if (itemJson.getString("name").equals("记录ID")) {
                param.put("value", invoiceApproval.getId().toString());
            } else if (itemJson.getString("name").equals("发票备注")) {
                param.put("value", invoiceApproval.getReamark());
            } else if (itemJson.getString("name").equals("合同附件")) {
                if (CollectionUtils.isEmpty(contractApprovals)) {
                    return;
                }
                List<String> contractAttachmentList = new ArrayList<>();
                AtomicInteger fileNum = new AtomicInteger(1);
                contractApprovals.forEach(
                        contractApproval -> {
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
                                String allPath = savePath.concat(fileNum.get() + FileUtil.getFileExtensionFromUrl(url.toString()));
                                try {
                                    FileUtil.downloadFileToLocal(url.toString(), allPath);
                                    // 上传到飞书
                                    String code = this.uploadFileToFeishu(corporateId, allPath);
                                    contractAttachmentList.add(code);
                                } catch (MalformedURLException e) {
                                    log.error("下载文件失败，url={}", url);
                                }
                                fileNum.getAndIncrement();
                            });
                        }
                );
                param.put("value", contractAttachmentList);
            } else if (itemJson.getString("name").equals("法人凭证")) {
                if (addInvoiceApprovalReqVo.getLegalEntityCertificates() == null) {
                    return;
                }
                param.put("value", addInvoiceApprovalReqVo.getLegalEntityCertificates().getFileCodes());
            } else if (itemJson.getString("name").equals("情况说明") && StringUtils.hasLength(addInvoiceApprovalReqVo.getContractRemarks())) {
                param.put("value", addInvoiceApprovalReqVo.getContractRemarks());
            } else {
                return;
            }
            formDataList.add(param);
        });

        // 租户token
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", corporateId);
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
        invoiceApproval.setApprovalCode(approvalInstances.getData());
        this.updateById(invoiceApproval);
        if (addInvoiceApprovalReqVo.getApplyType() == 1) {
            // 当开票为先付后开时，保存和打款关联关系
            this.saveCustomerPayInvoiceRelation(addInvoiceApprovalReqVo.getPaymentRelationReqList(), invoiceApproval.getId());
        } else if (addInvoiceApprovalReqVo.getApplyType().equals(2)) {
            // 当开票为先开后付时，上传截图
            List<InvoiceApprovalScreenshot> invoiceApprovalScreenshotList = new ArrayList<>();
            if (addInvoiceApprovalReqVo.getFile() != null) {
                for (int i = 0; i < addInvoiceApprovalReqVo.getFile().getFileCodes().length; i++) {
                    InvoiceApprovalScreenshot invoiceApprovalScreenShot = new InvoiceApprovalScreenshot();
                    invoiceApprovalScreenShot.setInvoiceApprovalId(invoiceApproval.getId());
                    invoiceApprovalScreenShot.setScreenshotUrl(addInvoiceApprovalReqVo.getFile().getFileUrls()[i]);
                    invoiceApprovalScreenShot.setFeishuFileCode(addInvoiceApprovalReqVo.getFile().getFileCodes()[i]);
                    invoiceApprovalScreenshotList.add(invoiceApprovalScreenShot);
                }
                if (!invoiceApprovalScreenshotList.isEmpty()) {
                    invoiceApprovalScreenShotMapper.insert(invoiceApprovalScreenshotList);
                }
            }
        }
        // 当开票方式为私对公开票时，且法凭证不为空时，保存法人凭证
        if (BlueInvoiceMethodEnum.CUSTOMER.getCode()==addInvoiceApprovalReqVo.getBlueInvoiceMethod() && addInvoiceApprovalReqVo.getLegalEntityCertificates() != null) {
            // 保存审批关联法人凭证
            for (int i = 0; i < addInvoiceApprovalReqVo.getLegalEntityCertificates().getFileUrls().length; i++) {
                InvoiceApprovalLegalEntityCertificate invoiceApprovalLegalEntityCertificate = new InvoiceApprovalLegalEntityCertificate();
                invoiceApprovalLegalEntityCertificate.setInvoiceApprovalId(invoiceApproval.getId());
                invoiceApprovalLegalEntityCertificate.setCertificateUrl(addInvoiceApprovalReqVo.getLegalEntityCertificates().getFileUrls()[i]);
                invoiceApprovalLegalEntityCertificateMapper.insert(invoiceApprovalLegalEntityCertificate);
            }
        }
        return true;
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 获取审批记录
        LambdaQueryWrapper<InvoiceApproval> invoiceApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        invoiceApprovalLambdaQueryWrapper.eq(InvoiceApproval::getApprovalCode, approvalCode)
                .eq(InvoiceApproval::getDeleted, 1);
        InvoiceApproval invoiceApproval = this.getOne(invoiceApprovalLambdaQueryWrapper);
        if (invoiceApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "开票审批不存在");
        }
        // 为待审批时直接返回
        if (ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(approvalStatus)) {
            return true;
        }
        // 判断审批状态， 当不为审批通过时，删除关联的记录
        if (!ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(approvalStatus)) {
            // 删除开票打款关联记录
            customerPayInvoiceRelationMapper.deleteByInvoiceId(invoiceApproval.getId());
        } else {
            // 获取审批详情，判断是否优新增的发票
            Long corporateId = customerInfoMapper.findCustomerCorporateId(invoiceApproval.getCustId());
            if (corporateId == null) {
                log.error("获取客户公司信息失败，custId={}", invoiceApproval.getCustId());
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
            }
            // 租户token
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            if (!StringUtils.hasLength(tenantAccessToken)) {
                log.error("租户token获取失败，corporateId={}", corporateId);
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
            }
            Result<FeishuApprovalInstanceRespVo> approvalInstance = feishuApprovalFeignService.getApprovalInstance(tenantAccessToken, invoiceApproval.getApprovalCode());
            // 获取审批详情
            if (!approvalInstance.getCode().equals("000000") || approvalInstance.getData() == null) {
                log.error("查询飞书开票审批实例失败，tenantAccessToken={},approvalCode={}", tenantAccessToken, invoiceApproval.getApprovalCode());
                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
            }
            JSONArray froms = new JSONArray(approvalInstance.getData().getForm());
            // 便利控件信息，找到
            for (Object from : froms) {
                JSONObject fromJson = (JSONObject) from;
                if (fromJson.getString("name").equals("蓝票编号")) {
                    invoiceApproval.setBlueInvoiceNumber(fromJson.getString("value"));
                }
            }
        }
        invoiceApproval.setApprovalStatusCode(approvalStatus);
        invoiceApproval.setApprovalTime(new Date());
        invoiceApproval.setUpdateTime(new Date());
        return this.updateById(invoiceApproval);
    }

    @Override
    public Boolean isExistPostPaymentNotPay(QueryIsExistInvoiceApprovalReqVo queryIsExistInvoiceApprovalReqVo) {
        LambdaQueryWrapper<RecipientInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecipientInfo::getAccountTypeCode, BaseConstant.BUSINESS_TYPE_BUSINESS);
        queryWrapper.eq(RecipientInfo::getDeleted, 1);
        queryWrapper.eq(RecipientInfo::getComToken, queryIsExistInvoiceApprovalReqVo.getInvoiceSubject())
                .last("limit 1");
        RecipientInfo currentRecipientInfo = recipientInfoMapper.selectOne(queryWrapper);
        if (currentRecipientInfo == null) {
            log.error("收款账户获取失败，invoiceSubject={}", queryIsExistInvoiceApprovalReqVo.getInvoiceSubject());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到开票主体信息");
        }
        // 获取开票信息
        CustomerInvoiceInformatio customerInvoiceInformatio = customerInvoiceInformatioMapper.selectById(queryIsExistInvoiceApprovalReqVo.getInvoiceTitleId());
        if (customerInvoiceInformatio == null) {
            log.error("开票信息获取失败，invoiceTitleId={}", queryIsExistInvoiceApprovalReqVo.getInvoiceTitleId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到开票信息");
        }
        List<String> payAcctNames = new ArrayList<>();
        payAcctNames.add(customerInvoiceInformatio.getInvoiceTitle());
        // 当前账户名称可能与发票抬头不同，查询时同时兼容当前名称及历史名称
        List<String> customerPayAcctNames = customerPayAcctMapper.queryPayAcctNamesById(customerInvoiceInformatio.getInvoiceTitleId());
        if (!CollectionUtils.isEmpty(customerPayAcctNames)) {
            payAcctNames.addAll(customerPayAcctNames);
        }
        return baseMapper.countExistPostPaymentNotPay(queryIsExistInvoiceApprovalReqVo.getCustId(), currentRecipientInfo.getReceiptName(), payAcctNames) > 0;
    }

    @Override
    public Page<QueryInvoiceApprovalRespVo> findInvoiceApprovalPage(InvoiceApprovalPageReqVo invoiceApprovalPageReqVo) {
        QueryWrapper<InvoiceApproval> invoiceApprovalQueryWrapper = new QueryWrapper<>();
        invoiceApprovalQueryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", invoiceApprovalPageReqVo.getCorporateId())
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(invoiceApprovalPageReqVo.getApprovalStatusCode())) {
            invoiceApprovalQueryWrapper.eq("t.approval_status_code", invoiceApprovalPageReqVo.getApprovalStatusCode());
        }
        if (StringUtils.hasLength(invoiceApprovalPageReqVo.getApprovalCode())) {
            invoiceApprovalQueryWrapper.eq("t.approval_code", invoiceApprovalPageReqVo.getApprovalCode());
        }
        if (StringUtils.hasLength(invoiceApprovalPageReqVo.getCustId())) {
            invoiceApprovalQueryWrapper.eq("t.cust_id", invoiceApprovalPageReqVo.getCustId());
        }
        if (StringUtils.hasLength(invoiceApprovalPageReqVo.getInvoiceSubject())) {
            // 获取收款账户信息
            List<RecipientInfo> recipientInfos = recipientInfoMapper.selectList(new QueryWrapper<RecipientInfo>().eq("deleted", 1).eq("com_token", invoiceApprovalPageReqVo.getInvoiceSubject()));
            if (!CollectionUtils.isEmpty(recipientInfos)) {
                invoiceApprovalQueryWrapper.eq("t.invoice_subject", recipientInfos.get(0).getReceiptName());
            }
        }
        if (invoiceApprovalPageReqVo.getInvoiceType() != null) {
            invoiceApprovalQueryWrapper.eq("t.invoice_type", invoiceApprovalPageReqVo.getInvoiceType());
        }
        if (StringUtils.hasLength(invoiceApprovalPageReqVo.getInvoiceTitle())) {
            invoiceApprovalQueryWrapper.eq("t.invoice_title", invoiceApprovalPageReqVo.getInvoiceTitle());
        }
        if (invoiceApprovalPageReqVo.getAmount() != null) {
            invoiceApprovalQueryWrapper.eq("t.amount", invoiceApprovalPageReqVo.getAmount());
        }
        if (invoiceApprovalPageReqVo.getIsRelation() != null) {
            invoiceApprovalQueryWrapper.eq("t.is_relation", invoiceApprovalPageReqVo.getIsRelation());
        }
        if (invoiceApprovalPageReqVo.getApplyType() != null) {
            invoiceApprovalQueryWrapper.eq("t.apply_type", invoiceApprovalPageReqVo.getApplyType());
        }
        if (StringUtils.hasLength(invoiceApprovalPageReqVo.getId())) {
            invoiceApprovalQueryWrapper.eq("t.id", Long.parseLong(invoiceApprovalPageReqVo.getId()));
        }
        if (StringUtils.hasLength(invoiceApprovalPageReqVo.getStartDay()) && StringUtils.hasLength(invoiceApprovalPageReqVo.getEndDay())){
            Date startDay = DateUtils.strToDateTime(invoiceApprovalPageReqVo.getStartDay()+" 00:00:00", DateUtils.DATETIME_FORMAT);
            Date endDay = DateUtils.strToDateTime(invoiceApprovalPageReqVo.getEndDay()+" 23:59:59", DateUtils.DATETIME_FORMAT);
            invoiceApprovalQueryWrapper.between("t.create_time", startDay, endDay);
        }
        Page<QueryInvoiceApprovalRespVo> queryInvoiceApprovalRespVoPage = baseMapper.findInvoiceApprovalPage(new Page<>(invoiceApprovalPageReqVo.getPageIndex(), invoiceApprovalPageReqVo.getPageSize()), invoiceApprovalQueryWrapper);
        if (CollectionUtils.isEmpty(queryInvoiceApprovalRespVoPage.getRecords())) {
            return queryInvoiceApprovalRespVoPage;
        }
        queryInvoiceApprovalRespVoPage.getRecords().forEach(
                queryInvoiceApprovalRespVo -> {
                    List<String> invoiceApprovalScreenshots = invoiceApprovalScreenShotMapper.findScreenshotUrlByInvoiceApprovalId(Long.parseLong(queryInvoiceApprovalRespVo.getId()));
                    queryInvoiceApprovalRespVo.setInvoiceApprovalScreenshots(invoiceApprovalScreenshots);
                    if (queryInvoiceApprovalRespVo.getBlueInvoiceMethod() != null) {
                        queryInvoiceApprovalRespVo.setBlueInvoiceMethodDesc(BlueInvoiceMethodEnum.getByCode(queryInvoiceApprovalRespVo.getBlueInvoiceMethod()).getValue());
                    }
                    List<InvoiceApprovalLegalEntityCertificate> invoiceApprovalLegalEntityCertificates = invoiceApprovalLegalEntityCertificateMapper.selectList(new LambdaQueryWrapper<>(InvoiceApprovalLegalEntityCertificate.class).eq(InvoiceApprovalLegalEntityCertificate::getDeleted, 1).eq(InvoiceApprovalLegalEntityCertificate::getInvoiceApprovalId, queryInvoiceApprovalRespVo.getId()));
                    if (!CollectionUtils.isEmpty(invoiceApprovalLegalEntityCertificates)) {
                        queryInvoiceApprovalRespVo.setLegalEntityCertificates(invoiceApprovalLegalEntityCertificates.stream()
                                .map(InvoiceApprovalLegalEntityCertificate::getCertificateUrl)
                                .filter(url -> url != null && !url.isEmpty())
                                .collect(Collectors.toList()));
                    }
                    if (queryInvoiceApprovalRespVo.getInvoicePaymentType() != null) {
                        queryInvoiceApprovalRespVo.setInvoicePaymentTypeDesc(BlueInvoicePaymentTypeEnum.getByCode(queryInvoiceApprovalRespVo.getInvoicePaymentType()).getValue());
                    }
                }
        );
        return queryInvoiceApprovalRespVoPage;
    }

    @Override
    public QueryInvoiceAmountRespVO findInvoiceAmount(String custId, String invoiceTitle, String invoiceSubject, String timeNode) {
        List<String> payAcctNames = buildPayAcctNameList(Collections.singletonList(invoiceTitle));
        return findInvoiceAmount(custId, invoiceTitle, invoiceSubject, timeNode, payAcctNames);
    }

    /**
     * 按指定客户打款账户名称范围统计开票相关金额
     */
    private QueryInvoiceAmountRespVO findInvoiceAmount(String custId, String invoiceTitle, String invoiceSubject, String timeNode, List<String> payAcctNames) {
        //数据时间节点，取往后的数据
        timeNode = StringUtils.hasLength(timeNode) ? timeNode : (StringUtils.hasLength(refundInvoiceTimeNode) ? refundInvoiceTimeNode : null);
        String finalTimeNode = timeNode;
        // 获取主体已打款金额
        CompletableFuture<BigDecimal> mainPaymentFuture = CompletableFuture.supplyAsync(() -> mainPayment(custId, payAcctNames, invoiceSubject, finalTimeNode));
        // 获取主体已开蓝票金额
        CompletableFuture<BigDecimal> mainInvoicedFuture = CompletableFuture.supplyAsync(() -> mainInvoiced(custId, invoiceTitle, invoiceSubject, finalTimeNode));
        // 获取主体已退款金额
        CompletableFuture<BigDecimal> mainRefundedFuture = CompletableFuture.supplyAsync(() -> mainRefunded(custId, invoiceTitle, invoiceSubject, finalTimeNode));
        // 获取主体已开红票总金额
        CompletableFuture<BigDecimal> mainRedInvioceFuture = CompletableFuture.supplyAsync(() -> mainRedInvoiced(custId, invoiceTitle, invoiceSubject, finalTimeNode));
        CompletableFuture.allOf(mainPaymentFuture, mainInvoicedFuture, mainRefundedFuture, mainRedInvioceFuture);

        //主体已打款
        BigDecimal mainPaymentAmount = mainPaymentFuture.join();
        //主体已开票
        BigDecimal mainInvoicedAmount = mainInvoicedFuture.join();
        //主体已退款
        BigDecimal mainRefundedAmount = mainRefundedFuture.join();
        //主体已开红票金额
        BigDecimal mainRedInvioceAmount = mainRedInvioceFuture.join();

        //主体可开票金额 = 主体已打款 - 主体已开票 - 主体已退款 + 主体已开红字发票金额
        BigDecimal mainInvoicableAmount = mainPaymentAmount.subtract(mainInvoicedAmount).subtract(mainRefundedAmount).add(mainRedInvioceAmount);

        QueryInvoiceAmountRespVO queryInvoiceAmountRespVO = new QueryInvoiceAmountRespVO();
        queryInvoiceAmountRespVO.setMainInvoicableAmount(mainInvoicableAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        queryInvoiceAmountRespVO.setMainPaymentAmount(mainPaymentAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        queryInvoiceAmountRespVO.setMainInvoicedAmount(mainInvoicedAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        queryInvoiceAmountRespVO.setMainRefundedAmount(mainRefundedAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        queryInvoiceAmountRespVO.setMainRedInvioceAmount(mainRedInvioceAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        return queryInvoiceAmountRespVO;
    }

    @Override
    public QueryRefundableAmountRespVO findRefundableAmount(Long corporateId,Long payAccountId, Long recipientInfoId) {
        // 获取公司信息
        Corporate corporate = corporateMapper.selectById(corporateId);
        //客户打款账户
        CustomerPayAcct customerPayAcct = customerPayAcctMapper.selectById(payAccountId);
        //公司收款账户
        RecipientInfo recipientInfo = recipientInfoMapper.selectById(recipientInfoId);
        if (customerPayAcct == null || recipientInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "打款账户或收款账户为空");
        }
        // 当公司收款账户为对公,且客户收款账户为对私时,取客户对公备款账户余额
        CustomerReserveAcct customerReserveAcct = null;
        //资金账户余额（备款账户） 总资产 = 备款金额 - 垫款金额 - 已冻结金额
        if (BaseConstant.BUSINESS_TYPE_BUSINESS.equals(recipientInfo.getAccountTypeCode()) && BaseConstant.BUSINESS_TYPE_CONSUMER.equals(customerPayAcct.getBusinessType())){
            customerReserveAcct= customerReserveAcctMapper.selectOne(new LambdaQueryWrapper<>(CustomerReserveAcct.class).eq(CustomerReserveAcct::getCustId, customerPayAcct.getCustId()).eq(CustomerReserveAcct::getBusinessType, BaseConstant.BUSINESS_TYPE_BUSINESS));
        } else {
            customerReserveAcct = customerReserveAcctMapper.selectById(customerPayAcct.getReserveFundId());
        }
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到客户资金账户");
        }
        //资金账户余额
        BigDecimal accountAmount = customerReserveAcct.getActualAvailableAmount();
        QueryRefundableAmountRespVO ret = new QueryRefundableAmountRespVO();
        ret.setAccountAmount(accountAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        //对私
        if (BaseConstant.BUSINESS_TYPE_CONSUMER.equals(recipientInfo.getAccountTypeCode()) && BaseConstant.BUSINESS_TYPE_CONSUMER.equals(customerPayAcct.getBusinessType())) {
            ret.setMainPaymentAmount(null);
            ret.setMainInvoicableAmount(null);
            ret.setMainRefundedAmount(null);
            ret.setMainRefundableAmount(null);
            ret.setActualRefundableAmount(ret.getAccountAmount());
        } else {
            // 退款统计需要兼容客户打款账户当前名称及历史名称，避免账户更名后漏算历史打款
            List<String> customerPayAcctNames = customerPayAcctMapper.queryPayAcctNamesById(String.valueOf(payAccountId));
            if (CollectionUtils.isEmpty(customerPayAcctNames)) {
                customerPayAcctNames = new ArrayList<>();
            } else {
                customerPayAcctNames = new ArrayList<>(customerPayAcctNames);
            }
            customerPayAcctNames.add(customerPayAcct.getName());
            List<String> payAcctNames = buildPayAcctNameList(customerPayAcctNames);

            //主体可开票、主体已打款、主体已退款
            QueryInvoiceAmountRespVO invoiceAmountRespVO = this.findInvoiceAmount(customerPayAcct.getCustId(), customerPayAcct.getName(), recipientInfo.getReceiptName(), "", payAcctNames);

            //主体可退款金额 = 主体已打款金额 - 主体已退款金额
            BigDecimal mainRefundableAmount = new BigDecimal(invoiceAmountRespVO.getMainPaymentAmount()).subtract(new BigDecimal(invoiceAmountRespVO.getMainRefundedAmount()));
            // 当公司等于优嘉泽时,已打款,可开票要统计2025-10月1日后的数据,已退款,可退款,账户余额维持不变
            if (corporate.getCorporateAbbreviation().equals("优嘉泽")) {
                QueryInvoiceAmountRespVO invoiceAmount = this.findInvoiceAmount(customerPayAcct.getCustId(), customerPayAcct.getName(), recipientInfo.getReceiptName(), "2025-10-01 00:00:00", payAcctNames);
                ret.setMainPaymentAmount(invoiceAmount.getMainPaymentAmount());
                ret.setMainInvoicableAmount(invoiceAmount.getMainInvoicableAmount());
            } else {
                ret.setMainPaymentAmount(invoiceAmountRespVO.getMainPaymentAmount());
                ret.setMainInvoicableAmount(invoiceAmountRespVO.getMainInvoicableAmount());
            }
            ret.setMainRefundedAmount(invoiceAmountRespVO.getMainRefundedAmount());
            ret.setMainRedInvioceAmount(invoiceAmountRespVO.getMainRedInvioceAmount());
            ret.setMainRefundableAmount(mainRefundableAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
            BigDecimal actualRefundableAmount = mainRefundableAmount.compareTo(accountAmount) < 0 ? mainRefundableAmount : accountAmount;
            ret.setActualRefundableAmount(actualRefundableAmount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        }
        return ret;
    }

    /**
     * 补充账户名称的中英文括号形式并去重
     */
    private List<String> buildPayAcctNameList(List<String> payAcctNames) {
        Set<String> result = new LinkedHashSet<>();
        if (!CollectionUtils.isEmpty(payAcctNames)) {
            payAcctNames.stream()
                    .filter(StringUtils::hasLength)
                    .forEach(payAcctName -> {
                        result.add(payAcctName);
                        result.add(StringConverterUtil.convertBracketType(payAcctName));
                    });
        }
        return new ArrayList<>(result);
    }

    /**
     * 主体已打款
     *
     * @param custId                客户id
     * @param payAcctNames          客户打款账户当前名称及历史名称
     * @param invoiceSubject        开票主体名称
     * @param refundInvoiceTimeNode 数据时间节点
     * @return
     */
    private BigDecimal mainPayment(String custId, List<String> payAcctNames, String invoiceSubject, String refundInvoiceTimeNode) {
        if (CollectionUtils.isEmpty(payAcctNames)) {
            return BigDecimal.ZERO;
        }
        List<CustomerPayRecord> payRecordList = customerPayRecordMapper.queryMainPayment(custId, payAcctNames, invoiceSubject, refundInvoiceTimeNode);
        if (CollectionUtils.isEmpty(payRecordList)) {
            return BigDecimal.ZERO;
        }
        return payRecordList.stream().map(CustomerPayRecord::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 主体已开票
     *
     * @param custId                客户id
     * @param invoiceTitle          客户打款账户名称
     * @param invoiceSubject        开票主体名称
     * @param refundInvoiceTimeNode 数据时间节点
     * @return
     */
    private BigDecimal mainInvoiced(String custId, String invoiceTitle, String invoiceSubject, String refundInvoiceTimeNode) {
        LambdaQueryWrapper<InvoiceApproval> query = new LambdaQueryWrapper<InvoiceApproval>()
                .select(InvoiceApproval::getAmount)
                .eq(InvoiceApproval::getCustId, custId)
                .eq(InvoiceApproval::getInvoiceSubject, invoiceSubject)
                .gt(refundInvoiceTimeNode != null, InvoiceApproval::getCreateTime, refundInvoiceTimeNode)
                //审批中+已同意
                .in(InvoiceApproval::getApprovalStatusCode, Arrays.asList("PENDING_APPROVAL", "APPROVED_APPROVAL"));
        String convertBracketType = StringConverterUtil.convertBracketType(invoiceTitle);
        if (!invoiceTitle.equals(convertBracketType)){
            query.in(InvoiceApproval::getInvoiceTitle, invoiceTitle, convertBracketType);
        } else{
            query.eq(InvoiceApproval::getInvoiceTitle, invoiceTitle);
        }
        List<InvoiceApproval> invoiceApprovalList = baseMapper.selectList(query);


        if (CollectionUtils.isEmpty(invoiceApprovalList)) {
            return BigDecimal.ZERO;
        }
        return invoiceApprovalList.stream().map(InvoiceApproval::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 主体已退款
     *
     * @param custId                客户id
     * @param invoiceTitle          客户打款账户名称
     * @param invoiceSubject        开票主体名称
     * @param refundInvoiceTimeNode 数据时间节点
     * @return
     */
    private BigDecimal mainRefunded(String custId, String invoiceTitle, String invoiceSubject, String refundInvoiceTimeNode) {
        LambdaQueryWrapper<CustomerRefundCashApproval> query = new LambdaQueryWrapper<CustomerRefundCashApproval>()
                .eq(CustomerRefundCashApproval::getCustId, custId)
                //客户备款账户
                .eq(CustomerRefundCashApproval::getPayBankName, invoiceSubject)
                .gt(refundInvoiceTimeNode != null, CustomerRefundCashApproval::getCreateTime, refundInvoiceTimeNode)
                .eq(CustomerRefundCashApproval::getPayBusinessType, "BUSINESS_TO_BUSINESS")
                .in(CustomerRefundCashApproval::getApprovalStatusCode, Arrays.asList("PENDING_APPROVAL", "APPROVED_APPROVAL"));
        String convertBracketType = StringConverterUtil.convertBracketType(invoiceTitle);
        if (!invoiceTitle.equals(convertBracketType)){
            query.in(CustomerRefundCashApproval::getRecipientName, invoiceTitle, convertBracketType);
        } else{
            query.eq(CustomerRefundCashApproval::getRecipientName, invoiceTitle);
        }
        List<CustomerRefundCashApproval> cashApprovalList = customerRefundCashApprovalMapper.selectList(query);
        if (CollectionUtils.isEmpty(cashApprovalList)) {
            return BigDecimal.ZERO;
        }
        return cashApprovalList.stream().map(CustomerRefundCashApproval::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * @param custId                客户id
     * @param invoiceTitle          客户打款账户名称
     * @param invoiceSubject        开票主体名称
     * @param refundInvoiceTimeNode 数据时间节点
     * @return BigDecimal
     * @author feilong
     * @date 2025/5/26 9:19
     * @description 主体已开红票
     */
    private BigDecimal mainRedInvoiced(String custId, String invoiceTitle, String invoiceSubject, String refundInvoiceTimeNode) {
        LambdaQueryWrapper<RedInvoiceApproval> redInvoiceApprovalLambdaQueryWrapper = new LambdaQueryWrapper<RedInvoiceApproval>()
                .eq(RedInvoiceApproval::getCustId, custId)
                //客户备款账户
                .eq(RedInvoiceApproval::getInvoiceSubject, invoiceSubject)
                .gt(refundInvoiceTimeNode != null, RedInvoiceApproval::getCreateTime, refundInvoiceTimeNode)
                .in(RedInvoiceApproval::getApprovalStatusCode, Arrays.asList("APPROVED_APPROVAL"));
        String convertBracketType = StringConverterUtil.convertBracketType(invoiceTitle);
        if (!invoiceTitle.equals(convertBracketType)){
            redInvoiceApprovalLambdaQueryWrapper.in(RedInvoiceApproval::getInvoiceTitle, invoiceTitle, convertBracketType);
        } else{
            redInvoiceApprovalLambdaQueryWrapper.eq(RedInvoiceApproval::getInvoiceTitle, invoiceTitle);
        }
        List<RedInvoiceApproval> redInvoiceApprovals = redInvoiceApprovalMapper.selectList(redInvoiceApprovalLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(redInvoiceApprovals)) {
            return BigDecimal.ZERO;
        }
        return redInvoiceApprovals.stream().map(RedInvoiceApproval::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public InvoicePayListRespVo queryInvoicePayRecord(QueryInvoicePayRecordReqVo reqVo, Long corporateId, String userId, Integer flag) {
        LocalDateTime youjiazDate = LocalDateTime.of(2025, 10, 1, 0, 0, 0);
        // 获取公司信息
        Corporate corporate = corporateMapper.selectById(corporateId);
        InvoicePayListRespVo invoicePayListRespVo = new InvoicePayListRespVo();
        reqVo.setQueryType(reqVo.getQueryType() == null ? 1 : reqVo.getQueryType());

        String refundInvoiceTimeNode1 = org.apache.commons.lang3.StringUtils.isNotBlank(refundInvoiceTimeNode) ? refundInvoiceTimeNode : null;

        if (ObjectUtil.equals(reqVo.getQueryType(), 1)) {
            // 获取开票主体
            LambdaQueryWrapper<RecipientInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(RecipientInfo::getAccountTypeCode, "BUSINESS_TO_BUSINESS");
            queryWrapper.eq(RecipientInfo::getDeleted, 1);
            queryWrapper.eq(RecipientInfo::getComToken, reqVo.getInvoiceSubject())
                    .last("limit 1");
            RecipientInfo currentRecipientInfo = recipientInfoMapper.selectOne(queryWrapper);
            if (currentRecipientInfo == null) {
                log.error("收款账户获取失败，invoiceSubject={}", reqVo.getInvoiceSubject());
                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到开票主体信息");
            }
            reqVo.setInvoiceSubject(currentRecipientInfo.getReceiptName());
            //reqVo.setInvoiceSubjectNo(currentRecipientInfo.getBankCardNum());
            if (reqVo.getInvoiceTitleId() != null) {
                // 获取开票信息
                CustomerInvoiceInformatio customerInvoiceInformatio = customerInvoiceInformatioMapper.selectById(reqVo.getInvoiceTitleId());
                if (customerInvoiceInformatio == null) {
                    log.error("开票信息获取失败，invoiceTitleId={}", reqVo.getInvoiceTitleId());
                    throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到开票信息");
                }
                List<String> payAcctNames = new ArrayList<>();
                payAcctNames.add(customerInvoiceInformatio.getInvoiceTitle());
                // 判断开票票抬头中的（号了类型，根据类型生成另一类型的）
                String convertBracketType = StringConverterUtil.convertBracketType(customerInvoiceInformatio.getInvoiceTitle());
                if(!customerInvoiceInformatio.getInvoiceTitle().equals(convertBracketType)){
                    payAcctNames.add(convertBracketType);
                }
                if (StringUtils.hasLength(reqVo.getPayer())){
                    payAcctNames.add(reqVo.getPayer());
                }
                // 当前账户名称可能与发票抬头不同，查询时同时兼容当前名称及历史名称
                List<String> customerPayAcctNames = customerPayAcctMapper.queryPayAcctNamesById(customerInvoiceInformatio.getInvoiceTitleId());
                if (!CollectionUtils.isEmpty(customerPayAcctNames)) {
                    payAcctNames.addAll(customerPayAcctNames);
                }
                reqVo.setInvoiceTitles(payAcctNames);

                //reqVo.setInvoiceTitleNo(customerInvoiceInformatio.getBankNum());
            }
            log.info("开票抬头{}", reqVo.getInvoiceTitles());
            reqVo.setInvoiceTitles(reqVo.getInvoiceTitles());
            if (StringUtils.isEmpty(reqVo.getDateType()) || reqVo.getDateType().equals("1")) {
                //默认或者时间类型为本月，时间范围取本月截止目前的时间的数据
                if (StringUtils.isEmpty(reqVo.getStartTime())) {
                    if (!StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                        Date refundInvoiceTime = DateUtils.strToDateTime(refundInvoiceTimeNode1, DateUtils.DATETIME_FORMAT);
                        Date firstDayDateOfMonth = DateUtils.strToDateTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"), DateUtils.DATETIME_FORMAT);
                        if (firstDayDateOfMonth.after(refundInvoiceTime)) {
                            reqVo.setStartTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                        } else {
                            reqVo.setStartTime(refundInvoiceTimeNode1);
                        }
                    } else {
                        reqVo.setStartTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                    }
                } else {
                    reqVo.setStartTime(reqVo.getStartTime().concat(" 00:00:00"));
                }
                // 当为优嘉泽时，判断时间是否在2025年10月之前，如果在调整到2025年10月1日开始
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getStartTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setStartTime(DateUtils.localDateTimeToStr(youjiazDate, DateUtils.DATETIME_FORMAT));
                }
                if (StringUtils.isEmpty(reqVo.getEndTime())) {
                    reqVo.setEndTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_FORMAT).concat(" 23:59:59"));
                } else {
                    reqVo.setEndTime(reqVo.getEndTime().concat(" 23:59:59"));
                }
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getEndTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setEndTime(DateUtils.localDateTimeToStr(youjiazDate.withHour(23).withMinute(59).withSecond(59), DateUtils.DATETIME_FORMAT));
                }
            } else if (!StringUtils.isEmpty(reqVo.getDateType()) && reqVo.getDateType().equals("2")) {
                //时间类型为上月
                Date firstDayOfLastMonth = DateUtils.getFirstDayOfLastMonth(new Date());
                Date lastDayOfLastMonth = DateUtils.getLastDayOfLastMonth(new Date());
                if (!StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                    Date refundInvoiceTime = DateUtils.strToDateTime(refundInvoiceTimeNode1, DateUtils.DATETIME_FORMAT);
                    Date firstDayDateOfMonth = DateUtils.strToDateTime(DateUtils.dateTimeToStr(firstDayOfLastMonth, DateUtils.DATE_FORMAT).concat(" 00:00:00"), DateUtils.DATETIME_FORMAT);
                    if (firstDayDateOfMonth.after(refundInvoiceTime)) {
                        reqVo.setStartTime(DateUtils.dateTimeToStr(firstDayOfLastMonth, DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                    } else {
                        reqVo.setStartTime(refundInvoiceTimeNode1);
                    }
                } else {
                    reqVo.setStartTime(DateUtils.dateTimeToStr(firstDayOfLastMonth, DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                }
                // 当为优嘉泽时，判断时间是否在2025年10月之前，如果在调整到2025年10月1日开始
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getStartTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setStartTime(DateUtils.localDateTimeToStr(youjiazDate, DateUtils.DATETIME_FORMAT));
                }
                reqVo.setEndTime(DateUtils.dateTimeToStr(lastDayOfLastMonth, DateUtils.DATE_FORMAT).concat(" 23:59:59"));
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getEndTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setEndTime(DateUtils.localDateTimeToStr(youjiazDate.withHour(23).withMinute(59).withSecond(59), DateUtils.DATETIME_FORMAT));
                }
            } else if (!StringUtils.isEmpty(reqVo.getDateType()) && reqVo.getDateType().equals("3")) {
                // 时间类型为近三个月
                Date firstDayOfThreeMonthsAgo = DateUtils.getFirstDayOfThreeMonthsAgo(new Date());
                Date lastDayOfToday = new Date();
                if (!StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                    Date refundInvoiceTime = DateUtils.strToDateTime(refundInvoiceTimeNode1, DateUtils.DATETIME_FORMAT);
                    Date firstDayDateOfMonth = DateUtils.strToDateTime(DateUtils.dateTimeToStr(firstDayOfThreeMonthsAgo, "yyyy-MM-dd").concat(" 00:00:00"), DateUtils.DATETIME_FORMAT);
                    if (firstDayDateOfMonth.after(refundInvoiceTime)) {
                        reqVo.setStartTime(DateUtils.dateTimeToStr(firstDayOfThreeMonthsAgo, "yyyy-MM-dd").concat(" 00:00:00"));
                    } else {
                        reqVo.setStartTime(refundInvoiceTimeNode1);
                    }
                } else {
                    reqVo.setStartTime(DateUtils.dateTimeToStr(firstDayOfThreeMonthsAgo, "yyyy-MM-dd").concat(" 00:00:00"));
                }
                // 当为优嘉泽时，判断时间是否在2025年10月之前，如果在调整到2025年10月1日开始
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getStartTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setStartTime(DateUtils.localDateTimeToStr(youjiazDate, DateUtils.DATETIME_FORMAT));
                }
                reqVo.setEndTime(DateUtils.dateTimeToStr(lastDayOfToday, "yyyy-MM-dd").concat(" 23:59:59"));
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getEndTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setEndTime(DateUtils.localDateTimeToStr(youjiazDate.withHour(23).withMinute(59).withSecond(59), DateUtils.DATETIME_FORMAT));
                }
            } else if (!StringUtils.isEmpty(reqVo.getDateType()) && reqVo.getDateType().equals("4")) {
                //时间为自定义类型
                if (!StringUtils.isEmpty(reqVo.getStartTime()) && !StringUtils.isEmpty(reqVo.getEndTime())) {
                    if (!StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                        Date refundInvoiceTime = DateUtils.strToDateTime(refundInvoiceTimeNode1, DateUtils.DATETIME_FORMAT);
                        Date firstDayDateOfMonth = DateUtils.strToDateTime(reqVo.getStartTime().concat(" 00:00:00"), DateUtils.DATETIME_FORMAT);
                        if (firstDayDateOfMonth.after(refundInvoiceTime)) {
                            reqVo.setStartTime(reqVo.getStartTime().concat(" 00:00:00"));
                        } else {
                            reqVo.setStartTime(refundInvoiceTimeNode1);
                        }
                    } else {
                        reqVo.setStartTime(reqVo.getStartTime().concat(" 00:00:00"));
                    }
                    // 当为优嘉泽时，判断时间是否在2025年10月之前，如果在调整到2025年10月1日开始
                    if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getStartTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                        reqVo.setStartTime(DateUtils.localDateTimeToStr(youjiazDate, DateUtils.DATETIME_FORMAT));
                    }
                    reqVo.setEndTime(reqVo.getEndTime().concat(" 23:59:59"));
                    if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getEndTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                        reqVo.setEndTime(DateUtils.localDateTimeToStr(youjiazDate.withHour(23).withMinute(59).withSecond(59), DateUtils.DATETIME_FORMAT));
                    }
                } else {
                    if (!StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                        Date refundInvoiceTime = DateUtils.strToDateTime(refundInvoiceTimeNode1, DateUtils.DATETIME_FORMAT);
                        Date firstDayDateOfMonth = DateUtils.strToDateTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                        if (firstDayDateOfMonth.after(refundInvoiceTime)) {
                            reqVo.setStartTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                        } else {
                            reqVo.setStartTime(refundInvoiceTimeNode1);
                        }
                    } else {
                        reqVo.setStartTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                    }
                    // 当为优嘉泽时，判断时间是否在2025年10月之前，如果在调整到2025年10月1日开始
                    if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getStartTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                        reqVo.setStartTime(DateUtils.localDateTimeToStr(youjiazDate, DateUtils.DATETIME_FORMAT));
                    }
                    reqVo.setEndTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_FORMAT).concat(" 23:59:59"));
                    if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getEndTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                        reqVo.setEndTime(DateUtils.localDateTimeToStr(youjiazDate.withHour(23).withMinute(59).withSecond(59), DateUtils.DATETIME_FORMAT));
                    }
                }
            } else {
                if (!StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                    Date refundInvoiceTime = DateUtils.strToDateTime(refundInvoiceTimeNode1, DateUtils.DATETIME_FORMAT);
                    Date firstDayOfLastMonth = DateUtils.strToDateTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"), DateUtils.DATETIME_FORMAT);
                    if (firstDayOfLastMonth.after(refundInvoiceTime)) {
                        reqVo.setStartTime(DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00"));
                    } else {
                        reqVo.setStartTime(refundInvoiceTimeNode1);
                    }
                }
                reqVo.setEndTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_FORMAT).concat(" 23:59:59"));
                // 当为优嘉泽时，判断时间是否在2025年10月之前，如果在调整到2025年10月1日开始
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getStartTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setStartTime(DateUtils.localDateTimeToStr(youjiazDate, DateUtils.DATETIME_FORMAT));
                }
                if (corporate.getCorporateAbbreviation().equals("优嘉泽") && DateUtils.strToLocalDateTime(reqVo.getEndTime(), DateUtils.DATETIME_FORMAT).isBefore(youjiazDate)) {
                    reqVo.setEndTime(DateUtils.localDateTimeToStr(youjiazDate.withHour(23).withMinute(59).withSecond(59), DateUtils.DATETIME_FORMAT));
                }
            }
            reqVo.setUserId(userId);
        }

        Page<QueryInvoicePayRecordReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        log.info("查询可开票的打款单:{}", JsonUtils.toJson(reqVo));
        Page<InvoicePayRecordRespVo> resultPage = customerPayRecordMapper.queryCustPayRecordList(page, reqVo);
        if (CollectionUtil.isEmpty(resultPage.getRecords())) {
            invoicePayListRespVo.setPage(resultPage);
            invoicePayListRespVo.setInvoiceTotalAmount(BigDecimal.ZERO);
            return invoicePayListRespVo;
        }

        List<String> payRecordIds = resultPage.getRecords().stream().map(InvoicePayRecordRespVo::getId).distinct().collect(Collectors.toList());
        //通过打款id查询退现金记录信息
        Map<String, List<InvoicePayRecordRespVo>> reFundByPayMap = customerRefundCashApprovalMapper.queryInvoiceRefundList(payRecordIds, reqVo.getInvoiceTime()).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
        //通过打款id查询开票记录信息
        Map<String, List<InvoicePayRecordRespVo>> invoiceByPayMap = baseMapper.queryInvoiceByPayRecordId(payRecordIds, reqVo.getInvoiceTime()).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
        //通过打款id查询红票记录信息
        Map<String, List<InvoicePayRecordRespVo>> invoiceRedByPayMap;
        List<String> approvalStatusCodes = new ArrayList<>();
        approvalStatusCodes.add("APPROVED_APPROVAL");
        if (flag == 2) {
            approvalStatusCodes.add("PENDING_APPROVAL");
        }
        invoiceRedByPayMap = customerPayRedInvoiceRelationMapper.queryInvoiceRedByPayRecordId(payRecordIds, reqVo.getInvoiceTime(), approvalStatusCodes).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));

        //获取打款单对应的实际开票金额
        Map<String, BigDecimal> payInvoiceAmountMap = Collections.EMPTY_MAP;
        if (reqVo.getInvoiceId() != null) {
            //打款单对应这边发票的开票金额
            payInvoiceAmountMap = customerPayInvoiceRelationMapper.selectByInvoiceId(reqVo.getInvoiceId()).stream().collect(Collectors.toMap(CustomerPayInvoiceRelation::getPayRecordId, CustomerPayInvoiceRelation::getAmount));
        }

        List<InvoicePayRecordRespVo> payRecordRespVoList = null;

        for (InvoicePayRecordRespVo respVO : resultPage.getRecords()) {
            List<InvoicePayRecordRespVo> detailList = new ArrayList<>();
            //打款单金额
            BigDecimal payAmount = respVO.getAmount();

            //退现金记录
            if (reFundByPayMap.containsKey(respVO.getId())) {
                payRecordRespVoList = reFundByPayMap.get(respVO.getId());
                detailList.addAll(payRecordRespVoList);
                for (InvoicePayRecordRespVo invoiceRefundVo : payRecordRespVoList) {
                    payAmount = payAmount.subtract(invoiceRefundVo.getAmount());
                }
            }

            //开票记录
            if (invoiceByPayMap.containsKey(respVO.getId())) {
                payRecordRespVoList = invoiceByPayMap.get(respVO.getId());
                detailList.addAll(payRecordRespVoList);
                for (InvoicePayRecordRespVo invoiceVo : payRecordRespVoList) {
                    payAmount = payAmount.subtract(invoiceVo.getAmount());
                }
            }

            //红字发票
            if (invoiceRedByPayMap.containsKey(respVO.getId())) {
                payRecordRespVoList = invoiceRedByPayMap.get(respVO.getId());
                detailList.addAll(payRecordRespVoList);
                for (InvoicePayRecordRespVo invoiceRedVo : payRecordRespVoList) {
                    payAmount = payAmount.add(invoiceRedVo.getAmount());
                }
            }
            respVO.setInvoiceAmount(payAmount);
            respVO.setChildren(detailList);
            if (payInvoiceAmountMap.containsKey(respVO.getId())) {
                respVO.setSelectedInvoiceAmount(payInvoiceAmountMap.get(respVO.getId()));
            }
        }

        //金额格式化处理
        resultPage.getRecords().forEach(x -> {
            x.setAmountStr("+" + x.getAmount().toPlainString());
            x.setInvoiceAmountStr(x.getInvoiceAmount().toPlainString());
            x.setSelectedInvoiceAmountStr(x.getSelectedInvoiceAmount() != null ? x.getSelectedInvoiceAmount().toPlainString() : null);
            x.getChildren().forEach(xx -> {
                xx.setParentId(x.getId());
                xx.setInvoiceId(xx.getId());
                //重新赋值uuid
                xx.setId(String.valueOf(IdUtil.getSnowflake().nextId()));
                if (!"红字发票".equals(xx.getDataType())) {
                    xx.setAmount(xx.getAmount().negate());
                }
                xx.setAmountStr(xx.getAmount().compareTo(BigDecimal.ZERO) >= 0 ? "+" + xx.getAmount().toPlainString() : xx.getAmount().toPlainString());
            });
        });

        invoicePayListRespVo.setPage(resultPage);
        if (reqVo.getQueryType() == 1) {
            invoicePayListRespVo.setInvoiceTotalAmount(getTotalAmount(1, -1, reqVo));
        }
        return invoicePayListRespVo;
    }


    public BigDecimal getTotalAmount(Integer pageIndex, Integer pageSize, QueryInvoicePayRecordReqVo reqVo) {
        Page<QueryInvoicePayRecordReqVo> page = new Page<>(pageIndex, pageSize);
        Page<InvoicePayRecordRespVo> resultPage = customerPayRecordMapper.queryCustPayRecordList(page, reqVo);
        if (CollectionUtil.isEmpty(resultPage.getRecords())) {
            return BigDecimal.ZERO;
        }
        List<String> payRecordIds = resultPage.getRecords().stream().map(InvoicePayRecordRespVo::getId).distinct().collect(Collectors.toList());
        //通过打款id查询退现金记录信息
        Map<String, List<InvoicePayRecordRespVo>> reFundByPayMap = customerRefundCashApprovalMapper.queryInvoiceRefundList(payRecordIds, reqVo.getInvoiceTime()).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
        //通过打款id查询开票记录信息
        Map<String, List<InvoicePayRecordRespVo>> invoiceByPayMap = baseMapper.queryInvoiceByPayRecordId(payRecordIds, reqVo.getInvoiceTime()).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
        //通过打款id查询红票记录信息
        List<String> approvalStatusCodes = Collections.singletonList("APPROVED_APPROVAL");
        Map<String, List<InvoicePayRecordRespVo>> invoiceRedByPayMap = customerPayRedInvoiceRelationMapper.queryInvoiceRedByPayRecordId(payRecordIds, reqVo.getInvoiceTime(), approvalStatusCodes).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
        List<InvoicePayRecordRespVo> payRecordRespVoList = null;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (InvoicePayRecordRespVo respVO : resultPage.getRecords()) {
            //打款单金额
            BigDecimal payAmount = respVO.getAmount();
            //退现金记录
            if (reFundByPayMap.containsKey(respVO.getId())) {
                payRecordRespVoList = reFundByPayMap.get(respVO.getId());
                for (InvoicePayRecordRespVo invoiceRefundVo : payRecordRespVoList) {
                    payAmount = payAmount.subtract(invoiceRefundVo.getAmount());
                }
            }
            //开票记录
            if (invoiceByPayMap.containsKey(respVO.getId())) {
                payRecordRespVoList = invoiceByPayMap.get(respVO.getId());
                for (InvoicePayRecordRespVo invoiceVo : payRecordRespVoList) {
                    payAmount = payAmount.subtract(invoiceVo.getAmount());
                }
            }
            //红字发票
            if (invoiceRedByPayMap.containsKey(respVO.getId())) {
                payRecordRespVoList = invoiceRedByPayMap.get(respVO.getId());
                for (InvoicePayRecordRespVo invoiceRedVo : payRecordRespVoList) {
                    payAmount = payAmount.add(invoiceRedVo.getAmount());
                }
            }
            totalAmount = totalAmount.add(payAmount);
        }
        return totalAmount;
    }

    public void checkSelectedInvoiceAmount(AddInvoiceApprovalReqVo reqVo, List<String> payAcctNames, RecipientInfo currentRecipientInfo) {
        if (CollectionUtils.isEmpty(reqVo.getPaymentRelationReqList())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "未选择打款");
        }
        BigDecimal invoiceAmoint = new BigDecimal(0);
        BigDecimal selectedInvoiceAmoint = new BigDecimal(0);
        if (reqVo.getCountType() == 1) {
            // 按打款金额
            List<String> payRecordIds = reqVo.getPaymentRelationReqList().stream().map(AddCustomerPayInvoiceRelationReq::getPayRecordId).distinct().collect(Collectors.toList());

            //通过打款id查询退现金记录信息
            Map<String, List<InvoicePayRecordRespVo>> reFundByPayMap = customerRefundCashApprovalMapper.queryInvoiceRefundList(payRecordIds, null).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
            //通过打款id查询开票记录信息
            Map<String, List<InvoicePayRecordRespVo>> invoiceByPayMap = baseMapper.queryInvoiceByPayRecordId(payRecordIds, null).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
            //通过打款id查询红票记录信息
            List<String> approvalStatusCodes = Arrays.asList("APPROVED_APPROVAL");
            Map<String, List<InvoicePayRecordRespVo>> invoiceRedByPayMap = customerPayRedInvoiceRelationMapper.queryInvoiceRedByPayRecordId(payRecordIds, null, approvalStatusCodes).stream().collect(Collectors.groupingBy(InvoicePayRecordRespVo::getPayRecordId));
            List<InvoicePayRecordRespVo> payRecordRespVoList = null;
            for (AddCustomerPayInvoiceRelationReq payInoviceReqVo : reqVo.getPaymentRelationReqList()) {
                if (StringUtils.isEmpty(payInoviceReqVo.getPayRecordId())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账户id不可为空");
                }
                if (payInoviceReqVo.getAmount() == null) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可为空");
                }
                CustomerPayRecord customerPayRecord = customerPayRecordMapper.selectById(payInoviceReqVo.getPayRecordId());
                //打款单金额
                BigDecimal payAmount = customerPayRecord.getPayAmount();

                //退现金记录
                if (reFundByPayMap.containsKey(payInoviceReqVo.getPayRecordId())) {
                    payRecordRespVoList = reFundByPayMap.get(payInoviceReqVo.getPayRecordId());
                    for (InvoicePayRecordRespVo invoiceRefundVo : payRecordRespVoList) {
                        payAmount = payAmount.subtract(invoiceRefundVo.getAmount());
                    }
                }
                //开票记录
                if (invoiceByPayMap.containsKey(payInoviceReqVo.getPayRecordId())) {
                    payRecordRespVoList = invoiceByPayMap.get(payInoviceReqVo.getPayRecordId());
                    for (InvoicePayRecordRespVo invoiceVo : payRecordRespVoList) {
                        payAmount = payAmount.subtract(invoiceVo.getAmount());
                    }
                }
                //红字发票
                if (invoiceRedByPayMap.containsKey(payInoviceReqVo.getPayRecordId())) {
                    payRecordRespVoList = invoiceRedByPayMap.get(payInoviceReqVo.getPayRecordId());
                    for (InvoicePayRecordRespVo invoiceRedVo : payRecordRespVoList) {
                        payAmount = payAmount.add(invoiceRedVo.getAmount());
                    }
                }
                invoiceAmoint = invoiceAmoint.add(payAmount);
                selectedInvoiceAmoint = selectedInvoiceAmoint.add(payInoviceReqVo.getAmount());
                //如果现付后开 需要校验已选开票金额不可大于开票金额
                if (reqVo.getApplyType() == 1) {
                    if (payInoviceReqVo.getAmount().compareTo(payAmount) > 0) {
                        throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可大于开票金额");
                    }
                }
            }
        } else {
            // 按月统计
            for (AddCustomerPayInvoiceRelationReq payInoviceReqVo : reqVo.getPaymentRelationReqList()) {
                if (StringUtils.isEmpty(payInoviceReqVo.getPayRecordId())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "月份不可为空");
                }
                if (payInoviceReqVo.getAmount() == null) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可为空");
                }
                String refundInvoiceTimeNode1 = org.apache.commons.lang3.StringUtils.isNotBlank(refundInvoiceTimeNode) ? refundInvoiceTimeNode : null;
                if (StringUtils.isEmpty(refundInvoiceTimeNode1)) {
                    refundInvoiceTimeNode1 = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00");
                }
                BigDecimal invoiceableAmount = baseMapper.queryInvoiceableAmountByMon(reqVo.getCustId(), currentRecipientInfo.getReceiptName(), payAcctNames, payInoviceReqVo.getPayRecordId(), refundInvoiceTimeNode1);
                if (invoiceableAmount == null) {
                    invoiceableAmount = new BigDecimal(0);
                }
                if (payInoviceReqVo.getAmount().compareTo(invoiceableAmount) > 0) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可大于开票金额");
                }
            }
        }
    }

    @Override
    public List<InvoicePayRecordMonCountRespVo> queryInvoicePayRecordByMon(Long corporateId, QueryInvoicePayRecordMonCountReq reqVo) {
        YearMonth yjzStartYearMonth = YearMonth.of(2025, 10);
        // 获取公司信息
        Corporate corporate = corporateMapper.selectById(corporateId);
        // 获取用客户，客户主体，开票抬头关联得到
        if (CollectionUtils.isEmpty(reqVo.getMonth())) {
            LocalDate today = LocalDate.now();
            List<String> yearMonths = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                YearMonth yearMonth = YearMonth.from(today.minus(i, ChronoUnit.MONTHS));
                String formattedMonth = yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
                yearMonths.add(formattedMonth);
            }
            reqVo.setMonth(yearMonths);
        }
        if (reqVo.getMonth().size() > 12) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "最多能选12个月");
        }
        // 当为优嘉泽时，过滤时间早于2025-10的数据
        if (corporate.getCorporateAbbreviation().contains("优嘉泽")) {
            reqVo.getMonth().removeIf(month -> YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM")).isBefore(yjzStartYearMonth));
            if (CollectionUtils.isEmpty(reqVo.getMonth())) {
                reqVo.setMonth(Collections.singletonList(yjzStartYearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))));
            }
        }
        CustomerInvoiceInformatio customerInvoiceInformatio = customerInvoiceInformatioMapper.selectById(reqVo.getInvoiceTitleId());
        if (customerInvoiceInformatio == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "未找到对应的开票抬头");
        }
        List<String> payAcctNames = new ArrayList<>();
        payAcctNames.add(customerInvoiceInformatio.getInvoiceTitle());
        // 判断开票票抬头中的（号了类型，根据类型生成另一类型的）
        String convertBracketType = StringConverterUtil.convertBracketType(customerInvoiceInformatio.getInvoiceTitle());
        if(!customerInvoiceInformatio.getInvoiceTitle().equals(convertBracketType)){
            payAcctNames.add(convertBracketType);
        }
        if (StringUtils.hasLength(reqVo.getPayer())){
            payAcctNames.add(reqVo.getPayer());
        }
        // 当前账户名称可能与发票抬头不同，查询时同时兼容当前名称及历史名称
        List<String> customerPayAcctNames = customerPayAcctMapper.queryPayAcctNamesById(customerInvoiceInformatio.getInvoiceTitleId());
        if (!CollectionUtils.isEmpty(customerPayAcctNames)) {
            payAcctNames.addAll(customerPayAcctNames);
        }
        log.info("payAcctNames={}", payAcctNames);
        // 获取开票主体
        LambdaQueryWrapper<RecipientInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecipientInfo::getAccountTypeCode, "BUSINESS_TO_BUSINESS");
        queryWrapper.eq(RecipientInfo::getDeleted, 1);
        queryWrapper.eq(RecipientInfo::getComToken, reqVo.getInvoiceSubject())
                .last("limit 1");
        RecipientInfo currentRecipientInfo = recipientInfoMapper.selectOne(queryWrapper);
        if (currentRecipientInfo == null) {
            log.error("收款账户获取失败，invoiceSubject={}", reqVo.getInvoiceSubject());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到开票主体信息");
        }
        String refundInvoiceTimeNode1 = org.apache.commons.lang3.StringUtils.isNotBlank(refundInvoiceTimeNode) ? refundInvoiceTimeNode : null;
        if (StringUtils.isEmpty(refundInvoiceTimeNode1)) {
            refundInvoiceTimeNode1 = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT).concat(" 00:00:00");
        }
        return baseMapper.queryInvoicePayRecordByMon(reqVo.getMonth(), reqVo.getCustId(), currentRecipientInfo.getReceiptName(), payAcctNames, refundInvoiceTimeNode1);
    }

    @Override
    public QueryInvoiceApprovalDetailRespVo findInvoiceApprovalDetail(String id) {
        QueryInvoiceApprovalDetailRespVo detailRespVo = baseMapper.findInvoiceApprovalDetail(id);
        if (detailRespVo != null && detailRespVo.getApplyType().equals(2)) {
            detailRespVo.setInvoiceApprovalScreenshots(invoiceApprovalScreenShotMapper.findScreenshotUrlByInvoiceApprovalId(detailRespVo.getId()));
            List<RedInvoiceBlueInvoiceRelationResp> redInvoiceBlueInvoiceRelationResps = redInvoiceBlueInvoiceRelationMapper.findAllByBlueInvoiceId(detailRespVo.getId());
            if (!CollectionUtils.isEmpty(redInvoiceBlueInvoiceRelationResps)) {
                BigDecimal redInvoiceAmount = redInvoiceBlueInvoiceRelationResps.stream().map(RedInvoiceBlueInvoiceRelationResp::getRedInvoiceAmount).reduce(BigDecimal::add).get();
                detailRespVo.setRedInvoiceAmount(redInvoiceAmount);
                detailRespVo.setAmount(detailRespVo.getAmount().subtract(redInvoiceAmount));
                detailRespVo.setRedInvoiceId(redInvoiceBlueInvoiceRelationResps.stream().map(RedInvoiceBlueInvoiceRelationResp::getRedInvoiceNum).filter(StringUtils::hasLength).collect(Collectors.joining(",")));
            } else {
                detailRespVo.setRedInvoiceAmount(BigDecimal.ZERO);
            }
        }
        if (detailRespVo != null) {
            detailRespVo.setInvoiceSubjectToken(recipientInfoMapper.getReceiptTokenByRecipName(detailRespVo.getInvoiceSubject()));
            if (detailRespVo.getBlueInvoiceMethod() != null) {
                detailRespVo.setBlueInvoiceMethodDesc(BlueInvoiceMethodEnum.getByCode(detailRespVo.getBlueInvoiceMethod()).getValue());
            }
            List<InvoiceApprovalLegalEntityCertificate> invoiceApprovalLegalEntityCertificates = invoiceApprovalLegalEntityCertificateMapper.selectList(new LambdaQueryWrapper<>(InvoiceApprovalLegalEntityCertificate.class).eq(InvoiceApprovalLegalEntityCertificate::getDeleted, 1).eq(InvoiceApprovalLegalEntityCertificate::getInvoiceApprovalId, detailRespVo.getId()));
            if (!CollectionUtils.isEmpty(invoiceApprovalLegalEntityCertificates)) {
                detailRespVo.setLegalEntityCertificates(invoiceApprovalLegalEntityCertificates.stream()
                        .map(InvoiceApprovalLegalEntityCertificate::getCertificateUrl)
                        .filter(url -> url != null && !url.isEmpty())
                        .collect(Collectors.toList()));
            }
            if (detailRespVo.getInvoicePaymentType() != null) {
                detailRespVo.setInvoicePaymentTypeDesc(BlueInvoicePaymentTypeEnum.getByCode(detailRespVo.getInvoicePaymentType()).getValue());
            }
        }

        // 获取合同信息
        if (detailRespVo != null && detailRespVo.getContractId() != null) {
            List<InvoiceContractInfo> invoiceContractInfoList = new ArrayList<>();
            List<ContractApproval> contractApprovals = contractApprovalMapper.selectBatchIds(Arrays.asList(detailRespVo.getContractId().split(",")));
            contractApprovals.forEach(contractApproval -> {
                InvoiceContractInfo invoiceContractInfo = new InvoiceContractInfo();
                invoiceContractInfo.setContractStatus(contractApproval.getContractStatus());
                invoiceContractInfo.setContractStatusDesc(ContractStatusEnum.getByCode(contractApproval.getContractStatus()).getValue());
                invoiceContractInfo.setArchivedFiles(contractApproval.getArchivedFiles());
                invoiceContractInfoList.add(invoiceContractInfo);
            });
            detailRespVo.setInvoiceContractInfoList(invoiceContractInfoList);
        }
        return detailRespVo;
    }

    @Override
    public Page<InvoicePayRecordRespVo> queryInvoiceDetailRecord(QueryInvoicePayRecordReqVo reqVo, Long corporateId, String userId) {
        reqVo.setQueryType(2);
        InvoiceApproval invoiceApproval = baseMapper.selectById(reqVo.getInvoiceId());
        if (invoiceApproval == null) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }
        reqVo.setCustId(invoiceApproval.getCustId());

        List<CustomerPayInvoiceRelation> invoiceRelationList = customerPayInvoiceRelationMapper.selectByInvoiceId(invoiceApproval.getId());
        if (CollectionUtils.isEmpty(invoiceRelationList)) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        List<String> payRecordIds = invoiceRelationList.stream().map(CustomerPayInvoiceRelation::getPayRecordId).distinct().collect(Collectors.toList());
        reqVo.setPayRecordIds(payRecordIds);
        reqVo.setInvoiceTime(invoiceApproval.getCreateTime());

        return this.queryInvoicePayRecord(reqVo, corporateId, userId, 2).getPage();
    }

    @Override
    public String exportInvoiceDetail(Long corporateId, Long id) {
        QueryInvoicePayRecordReqVo queryInvoicePayRecordReqVo = new QueryInvoicePayRecordReqVo();
        queryInvoicePayRecordReqVo.setPageIndex(1);
        queryInvoicePayRecordReqVo.setPageSize(-1);
        queryInvoicePayRecordReqVo.setInvoiceId(id);
        Page<InvoicePayRecordRespVo> page = this.queryInvoiceDetailRecord(queryInvoicePayRecordReqVo, corporateId, null);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return null;
        }


        int index = 0;
        List<Integer> colorIndexList = new ArrayList<>();

        List<InvoiceDetailExportRespVo> exportList = new ArrayList<>();
        InvoicePayRecordRespVo invoicePayRecordRespVo = null;
        for (int i = 0; i < page.getRecords().size(); i++) {
            //标记有颜色的行
            colorIndexList.add(index);

            invoicePayRecordRespVo = page.getRecords().get(i);

            exportList.add(this.buildInvoiceDetailExportRespVo(invoicePayRecordRespVo, String.valueOf(i + 1)));
            index++;

            if (CollectionUtil.isNotEmpty(invoicePayRecordRespVo.getChildren())) {
                for (InvoicePayRecordRespVo payRecordRespVo : invoicePayRecordRespVo.getChildren()) {
                    exportList.add(this.buildInvoiceDetailExportRespVo(payRecordRespVo, null));
                    index++;
                }
            }
        }
        return uploadExcel(exportList, InvoiceDetailExportRespVo.class, colorIndexList, "#E4EFFF");
    }

    /**
     * 构建excel导出对象
     *
     * @param invoicePayRecordRespVo
     * @param no
     * @return
     */
    public InvoiceDetailExportRespVo buildInvoiceDetailExportRespVo(InvoicePayRecordRespVo invoicePayRecordRespVo, String no) {
        InvoiceDetailExportRespVo invoiceDetailExportRespVo = new InvoiceDetailExportRespVo();
        invoiceDetailExportRespVo.setNo(no);
        invoiceDetailExportRespVo.setCreateTime(invoicePayRecordRespVo.getDateTime());
        invoiceDetailExportRespVo.setType(invoicePayRecordRespVo.getDataType());
        invoiceDetailExportRespVo.setAmount(invoicePayRecordRespVo.getAmountStr());
        invoiceDetailExportRespVo.setRecipientName(invoicePayRecordRespVo.getCustEntityName());
        invoiceDetailExportRespVo.setRecipientBankNo(invoicePayRecordRespVo.getCompanyEntityNo());
        invoiceDetailExportRespVo.setPayBankName(invoicePayRecordRespVo.getCompnayEntituyName());
        invoiceDetailExportRespVo.setPayBankNo(invoicePayRecordRespVo.getCompanyEntityNo());
        invoiceDetailExportRespVo.setApprovalCode(invoicePayRecordRespVo.getApprovalCode());
        invoiceDetailExportRespVo.setInvoiceAmount(invoicePayRecordRespVo.getInvoiceAmountStr());
        invoiceDetailExportRespVo.setSelectedInvoiceAmount(invoicePayRecordRespVo.getSelectedInvoiceAmountStr());
        return invoiceDetailExportRespVo;
    }

    /**
     * 生成excel上传到服务器
     *
     * @param list
     * @param clazz
     * @param colorIndexList
     * @param color
     * @param <T>
     * @return
     */
    public <T> String uploadExcel(List<T> list, Class clazz, List<Integer> colorIndexList, String color) {
        String savePath = baseConfig.customerDownloadPath + "file/downloadfile/customerRefundCashApproval/";
        File directory = new File(savePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String saveFileName = savePath + System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(saveFileName);
        try {
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcelWithColor(list, clazz, colorIndexList, color, outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String objectKey = "custPayRecord".concat("/").concat(saveFileName);
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, saveFileName, objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出开票详情项异常:", e);
        }
        return null;
    }


    private Boolean saveCustomerPayInvoiceRelation(List<AddCustomerPayInvoiceRelationReq> addInvoiceApprovalReqVo, Long invoiceId) {
        List<CustomerPayInvoiceRelation> customerPayInvoiceRelations = new ArrayList<>();
        for (AddCustomerPayInvoiceRelationReq addCustomerPayInvoiceRelationReq : addInvoiceApprovalReqVo) {
            CustomerPayInvoiceRelation customerPayInvoiceRelation = new CustomerPayInvoiceRelation();
            customerPayInvoiceRelation.setInvoiceId(invoiceId);
            customerPayInvoiceRelation.setPayRecordId(addCustomerPayInvoiceRelationReq.getPayRecordId());
            customerPayInvoiceRelation.setAmount(addCustomerPayInvoiceRelationReq.getAmount());
            customerPayInvoiceRelations.add(customerPayInvoiceRelation);
        }
        if (!CollectionUtils.isEmpty(customerPayInvoiceRelations)) {
            customerPayInvoiceRelationMapper.insert(customerPayInvoiceRelations);
        }
        return true;
    }


    @Override
    public void saveRelation(InvoiceApprovalRelationReqVo reqVo) {
        InvoiceApproval invoiceApproval = this.getById(reqVo.getInvoiceId());
        if (invoiceApproval == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "发票id不存在");
        }
        if (customerPayInvoiceRelationMapper.selectCount(new LambdaQueryWrapper<>(CustomerPayInvoiceRelation.class).eq(CustomerPayInvoiceRelation::getInvoiceId, reqVo.getInvoiceId())) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "该笔开票已关联打款单");
        }
        // 判断蓝票是否关联红票，且红票是否在审批中，如果是，则不允许关联
        if (baseMapper.countInvoiceApprovalrRelationRedInvoiceAndRedIsPending(invoiceApproval.getId()) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "该笔记录关联了红票记录，且记录在审批中，请审批通过/拒绝后再关联");
        }
        BigDecimal invoiceAmoint = invoiceApproval.getAmount();
        BigDecimal selectedInvoiceAmoint = new BigDecimal(0);
        // 保存开票和打款关联关系
        List<CustomerPayInvoiceRelation> customerPayInvoiceRelations = new ArrayList<>();
        if (!CollectionUtils.isEmpty(reqVo.getList())) {
            for (AddCustomerPayInvoiceRelationReq payInoviceReqVo : reqVo.getList()) {
                if (StringUtils.isEmpty(payInoviceReqVo.getPayRecordId())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账户id不可为空");
                }
                if (payInoviceReqVo.getAmount() == null) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额不可为空");
                }
                CustomerPayInvoiceRelation customerPayInvoiceRelation = new CustomerPayInvoiceRelation();
                customerPayInvoiceRelation.setInvoiceId(reqVo.getInvoiceId());
                customerPayInvoiceRelation.setPayRecordId(payInoviceReqVo.getPayRecordId());
                customerPayInvoiceRelation.setAmount(payInoviceReqVo.getAmount());
                customerPayInvoiceRelations.add(customerPayInvoiceRelation);
                selectedInvoiceAmoint = selectedInvoiceAmoint.add(payInoviceReqVo.getAmount());
            }
        }
        // 获取关联红票的开票金额
        List<RedInvoiceBlueInvoiceRelationResp> redInvoiceBlueInvoiceRelationResps = redInvoiceBlueInvoiceRelationMapper.findAllByBlueInvoiceId(invoiceApproval.getId());
        if (!CollectionUtils.isEmpty(redInvoiceBlueInvoiceRelationResps)) {
            selectedInvoiceAmoint = selectedInvoiceAmoint.add(redInvoiceBlueInvoiceRelationResps.stream().map(RedInvoiceBlueInvoiceRelationResp::getRedInvoiceAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        if (invoiceAmoint.compareTo(selectedInvoiceAmoint) != 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额需等于开票金额");
        }
        if (selectedInvoiceAmoint.compareTo(BigDecimal.ZERO) == 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "已选开票金额为0");
        }
        if (!CollectionUtils.isEmpty(customerPayInvoiceRelations)) {
            customerPayInvoiceRelationMapper.insert(customerPayInvoiceRelations);
            invoiceApproval.setIsRelation(2);
            this.updateById(invoiceApproval);
        }
    }

    @Override
    public boolean saveRelationCheck(Long invoiceId) {
        if (baseMapper.countInvoiceApprovalrRelationRedInvoiceAndRedIsPending(invoiceId) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "该笔记录关联了红票记录，且记录在审批中，请审批通过/拒绝后再关联");
        }
        return true;
    }

    @Override
    public Page<QueryRelationBlueInvoiceRespVo> queryRelationBlueInvoice(Integer invoiceMethod, String custId, Long invoiceTitleId, String invoiceSubject, BigDecimal amount, Integer pageIndex, Integer pageSize) {
        // 获取开票抬头信息
        CustomerInvoiceInformatio customerInvoiceInformatio = customerInvoiceInformatioMapper.selectById(invoiceTitleId);
        if (customerInvoiceInformatio == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到开票抬头信息");
        }
        // 获取开票主体
        LambdaQueryWrapper<RecipientInfo> recipientInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        recipientInfoLambdaQueryWrapper.eq(RecipientInfo::getAccountTypeCode, "BUSINESS_TO_BUSINESS");
        recipientInfoLambdaQueryWrapper.eq(RecipientInfo::getDeleted, 1);
        recipientInfoLambdaQueryWrapper.eq(RecipientInfo::getComToken, invoiceSubject)
                .last("limit 1");
        RecipientInfo currentRecipientInfo = recipientInfoMapper.selectOne(recipientInfoLambdaQueryWrapper);
        if (currentRecipientInfo == null) {
            log.error("收款账户获取失败，invoiceSubject={}", invoiceSubject);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到收款账户信息");
        }
        QueryWrapper<InvoiceApproval> queryWrapper = new QueryWrapper<>();
        if (invoiceMethod == 1) {
            //客户开票查询
            queryWrapper.eq("t.cust_id", custId)
                    .eq("t.invoice_subject", currentRecipientInfo.getReceiptName())
                    .ge("temp.remaining_red_invoice_amount", amount);
        } else {
            // 我司开票查询
            queryWrapper.eq("t.cust_id", custId)
                    .eq("t.invoice_subject", currentRecipientInfo.getReceiptName())
                    .le("temp.remaining_red_invoice_count", 0)
                    .ge("temp.remaining_red_invoice_amount", amount);
        }
        String convertBracketType = StringConverterUtil.convertBracketType(customerInvoiceInformatio.getInvoiceTitle());
        if(!customerInvoiceInformatio.getInvoiceTitle().equals(convertBracketType)){
            queryWrapper.in("t.invoice_title",customerInvoiceInformatio.getInvoiceTitle(), convertBracketType);
        } else {
            queryWrapper.eq("t.invoice_title", customerInvoiceInformatio.getInvoiceTitle());
        }
        return baseMapper.queryRelationBlueInvoice(new Page<>(pageIndex, pageSize), queryWrapper);
    }

    @Override
    public Page<QueryCustInvoiceStatsDetailRespVo> queryPaymentInvoiceStatsDetail(QueryPaymentInvoiceStatsReqVo reqVo) {
        Page<QueryCustInvoiceStatsDetailRespVo> queryCustInvoiceStatsDetailRespVoPage = baseMapper.queryPaymentInvoiceStatsDetail(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        if (!CollectionUtils.isEmpty(queryCustInvoiceStatsDetailRespVoPage.getRecords())){
            queryCustInvoiceStatsDetailRespVoPage.getRecords().forEach(queryCustInvoiceStatsDetailRespVo -> {
                queryCustInvoiceStatsDetailRespVo.setApprovalSatusDesc(ApprovalStatusEnum.getByCode(queryCustInvoiceStatsDetailRespVo.getApprovalSatusCode()).getValue());
                if (queryCustInvoiceStatsDetailRespVo.getInvoiceTitleType() != null){
                    queryCustInvoiceStatsDetailRespVo.setInvoiceTitleTypeDesc(InvoiceTitleType.getByCode(queryCustInvoiceStatsDetailRespVo.getInvoiceTitleType()).getValue());
                }
                if (queryCustInvoiceStatsDetailRespVo.getBlueInvoiceMethod() != null){
                    queryCustInvoiceStatsDetailRespVo.setBlueInvoiceMethodDesc(BlueInvoiceMethodEnum.getByCode(queryCustInvoiceStatsDetailRespVo.getBlueInvoiceMethod()).getValue());
                }
                if (queryCustInvoiceStatsDetailRespVo.getInvoiceType() != null){
                    queryCustInvoiceStatsDetailRespVo.setInvoiceTypeDesc(InvoiceTypeEnum.getByCode(queryCustInvoiceStatsDetailRespVo.getInvoiceType()).getValue());
                }
            });
        }
        return queryCustInvoiceStatsDetailRespVoPage;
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
