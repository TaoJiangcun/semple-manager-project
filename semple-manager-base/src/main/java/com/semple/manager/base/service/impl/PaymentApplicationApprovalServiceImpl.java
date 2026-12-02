package com.semple.manager.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ContractApproval;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.PaymentApplicationApproval;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.CustomerTagEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ContractApprovalMapper;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.PaymentApplicationApprovalMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.PaymentApplicationApprovalService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.utils.FileUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.SubmitPaymentApplicationApproval;
import com.semple.manager.base.vo.req.ocean.PaymentApplicationPageReqVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalTitleSumRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.feign.out.HuaWeiOcrFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.req.HuaWeiOrcReq;
import com.semple.manager.out.vo.resp.HuaWeiOcrInvoiceDateRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.GlobalConstant;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.MalformedURLException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2026年01月16日 13:57
 * @description
 */
@Slf4j
@Service
public class PaymentApplicationApprovalServiceImpl extends ServiceImpl<PaymentApplicationApprovalMapper, PaymentApplicationApproval> implements PaymentApplicationApprovalService {

    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private RecipientInfoMapper  recipientInfoMapper;
    @Autowired
    private CustomerPayAcctMapper customerPayAcctMapper;
    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;
    @Autowired
    private ContractApprovalMapper contractApprovalMapper;
    @Autowired
    private ReserveAcctCalculateService reserveAcctCalculateService;
    @Autowired
    private HuaWeiOcrFeignService huaWeiOcrFeignService;
    @Autowired
    private BaseConfig baseConfig;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private CustomerBillMapper customerBillMapper;

    @Override
    @Transactional
    public Boolean submitApproval(SubmitPaymentApplicationApproval submitPaymentApplicationApproval, Long corporateId, String createBy) {
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, 34);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(createBy);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", createBy);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到申请人信息");
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(submitPaymentApplicationApproval.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", submitPaymentApplicationApproval.getCustId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到客户信息");
        }
        // 获取我司打款账户
        RecipientInfo recipientInfo = recipientInfoMapper.selectById(submitPaymentApplicationApproval.getRecipientAcctId());
        if (recipientInfo == null) {
            log.error("我司打款账户获取失败，recipientAcctId={}", submitPaymentApplicationApproval.getRecipientAcctId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到我司打款账户信息");
        }
        // 获取付款账户
        CustomerPayAcct customerPayAcct = customerPayAcctMapper.selectById(submitPaymentApplicationApproval.getPayAcctId());
        if (customerPayAcct == null){
            log.error("客户收款账户获取失败，payAcctId={}", submitPaymentApplicationApproval.getPayAcctId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到客户收款账户信息");
        }
        if (customerPayAcct.getBusinessType().equals(BaseConstant.BUSINESS_TYPE_CONSUMER) && StringUtils.isEmpty(customerPayAcct.getBankNo())){
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "客户对私收款账户账户不能为空");
        }
        // 获取客户资金账户
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(submitPaymentApplicationApproval.getCustomerReserveAcctId());
        if (customerReserveAcct == null){
            log.error("客户资金账户获取失败，customerReserveAcctId={}", submitPaymentApplicationApproval.getCustomerReserveAcctId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到客户资金账户信息");
        }
        // 获取合同信息
        List<ContractApproval> contractApprovals = contractApprovalMapper.selectBatchIds(submitPaymentApplicationApproval.getContractIds());
        if (CollectionUtils.isEmpty(contractApprovals)) {
            log.error("合同信息获取失败，contractId={}", submitPaymentApplicationApproval.getContractIds());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到合同信息");
        }
        if (contractApprovals.size() != submitPaymentApplicationApproval.getContractIds().size()){
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取部分合同信息");
        }
        // 计算实付金额， 当税点等于0时，实付金额等于付款金额，当税点大于0时，实付金额等于付款金额-(付款金额*(税点/100))
        BigDecimal actualAmount = submitPaymentApplicationApproval.getTaxPoint().compareTo(BigDecimal.ZERO) == 0 ? submitPaymentApplicationApproval.getAmount() : submitPaymentApplicationApproval.getAmount().subtract(submitPaymentApplicationApproval.getAmount().multiply(submitPaymentApplicationApproval.getTaxPoint().divide(new BigDecimal(100)))).setScale(2, RoundingMode.HALF_EVEN);
        // 判断实付金额与传参实付金额是否相等
        if (actualAmount.compareTo(submitPaymentApplicationApproval.getActualAmount()) != 0) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "实付金额错误");
        }
        // 判断实付金额是否大于资金账户余额
        if (actualAmount.compareTo(customerReserveAcct.getAvailableReserveAmount()) > 0) {
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "实付金额大于资金账户余额");
        }
        PaymentApplicationApproval paymentApplicationApproval = new PaymentApplicationApproval();
        // Ocr识别发票信息
        // 当我司付款账户不为对私或者客户收款账户不为对私时，发票信息必填
        if (!customerPayAcct.getBusinessType().equals(BaseConstant.BUSINESS_TYPE_CONSUMER) && !customerReserveAcct.getBusinessType().equals(BaseConstant.BUSINESS_TYPE_CONSUMER)) {
            if (submitPaymentApplicationApproval.getFile() == null || submitPaymentApplicationApproval.getFile().getFileUrls().length == 0){
                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "发票信息必填");
            }
            HuaWeiOrcReq huaWeiOrcReq = new HuaWeiOrcReq();
            huaWeiOrcReq.setUrl(submitPaymentApplicationApproval.getFile().getFileUrls()[0]);
            Result<HuaWeiOcrInvoiceDateRespVo> huaWeiOcrInvoiceDateRespVoResult = huaWeiOcrFeignService.invoiceDataExtraction(huaWeiOrcReq);
            if (!huaWeiOcrInvoiceDateRespVoResult.successful()) {
                log.error("发票信息获取失败，{}", huaWeiOcrInvoiceDateRespVoResult.getMsg());
                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "发票信息获取失败");
            }
            // 检查OCR识别结果是否为空
            if (huaWeiOcrInvoiceDateRespVoResult.getData() == null) {
                log.error("发票OCR识别结果为空，url={}", submitPaymentApplicationApproval.getFile().getFileUrls()[0]);
                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "发票OCR识别失败，无法获取发票信息");
            }
            // 判断发票是否为第一次使用
            PaymentApplicationApproval applicationApproval = this.getOne(new LambdaQueryWrapper<PaymentApplicationApproval>()
                    .eq(PaymentApplicationApproval::getInvoiceNum, huaWeiOcrInvoiceDateRespVoResult.getData().getNumber())
                    .eq(PaymentApplicationApproval::getDeleted, 1)
                    .in(PaymentApplicationApproval::getApprovalStatusCode,ApprovalStatusEnum.APPROVED_APPROVAL.getCode(),ApprovalStatusEnum.PENDING_APPROVAL.getCode()));
            if (applicationApproval != null) {
                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "无法提交，该发票已被使用，使用的审批单ID（"+applicationApproval.getId()+"）");
            }
//            // 判断金额是否又￥符号
//            if (huaWeiOcrInvoiceDateRespVoResult.getData().getTotal().contains("￥")) {
//                huaWeiOcrInvoiceDateRespVoResult.getData().setTotal(huaWeiOcrInvoiceDateRespVoResult.getData().getTotal().replace("￥", ""));
//            }
//            // 判断金额是否等于发票金额
//            if (actualAmount.compareTo(new BigDecimal(huaWeiOcrInvoiceDateRespVoResult.getData().getTotal()))!=0) {
//                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "无法提交，发票金额和实付金额不相等");
//            }
            paymentApplicationApproval.setInvoiceNum(huaWeiOcrInvoiceDateRespVoResult.getData().getNumber());
        }
        paymentApplicationApproval.setCorporateId(corporateId);
        paymentApplicationApproval.setCustId(submitPaymentApplicationApproval.getCustId());
        paymentApplicationApproval.setRecipientAccountId(customerPayAcct.getId());
        paymentApplicationApproval.setRecipientName(customerPayAcct.getName());
        paymentApplicationApproval.setRecipientBankName(customerPayAcct.getBankName());
        paymentApplicationApproval.setRecipientBankNo(customerPayAcct.getBankNo());
        paymentApplicationApproval.setRecipientBusinessType(customerPayAcct.getBusinessType());
        paymentApplicationApproval.setPayAccountId(recipientInfo.getId());
        paymentApplicationApproval.setPayBankName(recipientInfo.getReceiptName());
        paymentApplicationApproval.setPayBankNo(recipientInfo.getBankCardNum());
        paymentApplicationApproval.setPayOpeningBank(recipientInfo.getOpeningBank());
        paymentApplicationApproval.setPayOpeningBankNum(recipientInfo.getOpeningBankNum());
        paymentApplicationApproval.setPayBusinessType(recipientInfo.getAccountTypeCode());
        paymentApplicationApproval.setReserveAcctId(customerReserveAcct.getId());
        paymentApplicationApproval.setAmount(submitPaymentApplicationApproval.getAmount());
        paymentApplicationApproval.setTaxPoint(submitPaymentApplicationApproval.getTaxPoint());
        paymentApplicationApproval.setActualAmount(actualAmount);
        if (submitPaymentApplicationApproval.getFile() != null && submitPaymentApplicationApproval.getFile().getFileUrls().length > 0){
            paymentApplicationApproval.setInvoiceFile(submitPaymentApplicationApproval.getFile().getFileUrls()[0]);
        }
        paymentApplicationApproval.setPaymentCause(submitPaymentApplicationApproval.getReason());
        if (!CollectionUtils.isEmpty(contractApprovals)){
            paymentApplicationApproval.setContractIds(contractApprovals.stream().map(ContractApproval::getId).map(String::valueOf).collect(Collectors.joining( ",")));
        }
        paymentApplicationApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        paymentApplicationApproval.setApprovalTime(new Date());
        paymentApplicationApproval.setCreateBy(createBy);
        paymentApplicationApproval.setUpdateBy(createBy);
        this.save(paymentApplicationApproval);
        // 提交飞书审批
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("申请人")) {
                param.put("value", sysUser.getUserName());
            } else if (itemJson.getString("name").equals("所属客户")) {
                param.put("value", customerInfo.getCustName());
            } else if (itemJson.getString("name").equals("资金账户")) {
                param.put("value", customerReserveAcct.getName());
            } else if (itemJson.getString("name").equals("我司付款账户")) {
                param.put("value", recipientInfo.getComToken());
            } else if (itemJson.getString("name").equals("付款账户类型")) {
                if (BaseConstant.BUSINESS_TYPE_BUSINESS.equals(recipientInfo.getAccountTypeCode())){
                    param.put("value","对公账户");
                } else {
                    param.put("value","对私账户");
                }
            } else if (itemJson.getString("name").equals("付款卡开户行")) {
                param.put("value", recipientInfo.getOpeningBank());
            } else if (itemJson.getString("name").equals("客户收款账户")){
                param.put("value", customerPayAcct.getName());
            } else if (itemJson.getString("name").equals("收款账户类型")){
                if (BaseConstant.BUSINESS_TYPE_BUSINESS.equals(customerPayAcct.getBusinessType())){
                    param.put("value","对公账户");
                } else {
                    param.put("value","对私账户");
                }
            } else if (itemJson.getString("name").equals("收款账号")) {
                if (StringUtils.isEmpty(customerPayAcct.getBankNo())){
                    return;
                }
                param.put("value", customerPayAcct.getBankNo());
            } else if (itemJson.getString("name").equals("收款卡开户行")) {
                if (StringUtils.isEmpty(customerPayAcct.getBankName())){
                    return;
                }
                param.put("value", customerPayAcct.getBankName());
            } else if (itemJson.getString("name").equals("付款金额")) {
                param.put("value", submitPaymentApplicationApproval.getAmount().toString());
            } else if (itemJson.getString("name").equals("税点")) {
                param.put("value", submitPaymentApplicationApproval.getTaxPoint().toString());
            }else if (itemJson.getString("name").equals("实付金额")) {
                param.put("value", paymentApplicationApproval.getActualAmount().toString());
            }else if (itemJson.getString("name").equals("付款事由")) {
                param.put("value", submitPaymentApplicationApproval.getReason());
            } else if (itemJson.getString("name").equals("发票信息")) {
                if (submitPaymentApplicationApproval.getFile() == null) {
                    param.put("value", new ArrayList<>());
                } else {
                    param.put("value", submitPaymentApplicationApproval.getFile().getFileCodes());
                }
            }else if (itemJson.getString("name").equals("合同附件")) {
                List<String> contractAttachmentList = new ArrayList<>();
                AtomicInteger fileNum= new AtomicInteger(1);
                contractApprovals.forEach(contractApproval -> {
                    if (StringUtils.isEmpty(contractApproval.getArchivedFiles())){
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
                        String allPath = savePath.concat(fileNum.get()+ FileUtil.getFileExtensionFromUrl(url.toString()));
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
                });
                param.put("value", contractAttachmentList);
            }else {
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
        paymentApplicationApproval.setApprovalCode(approvalInstances.getData());
        //冻结金额+记录资金冻结明细
        if(reserveAcctCalculateService.toFrozen(customerReserveAcct.getId(), submitPaymentApplicationApproval.getAmount(), paymentApplicationApproval.getId().toString(), ReserveTranType.FREEZE.getCode(), true)<1){
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "冻结金额失败");
        }
        //保存账单信息
        CustomerBill customerBill = new CustomerBill();
        customerBill.setCustId(paymentApplicationApproval.getCustId());
        customerBill.setTranAmount(paymentApplicationApproval.getAmount());
        customerBill.setTruthAmount(paymentApplicationApproval.getAmount().negate());
        customerBill.setTranId(paymentApplicationApproval.getId().toString());
        customerBill.setReserveFundId(customerReserveAcct.getId());
        customerBill.setTranOutId(paymentApplicationApproval.getPayBankNo());
        customerBill.setTranOutName(paymentApplicationApproval.getPayBankName());
        customerBill.setTranInId(paymentApplicationApproval.getRecipientBankNo());
        customerBill.setTranInName(paymentApplicationApproval.getRecipientName());
        customerBill.setTranContent(BillType.PAYMENT_APPLICATION_FREEZE.getDesc());
        customerBill.setTranCode(BillType.PAYMENT_APPLICATION_FREEZE.getCode());
        customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
        customerBill.setTranTime(new Date());
        customerBillMapper.insert(customerBill);
        return this.updateById(paymentApplicationApproval);

    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        PaymentApplicationApproval paymentApplicationApproval = this.getOne(new LambdaQueryWrapper<>(PaymentApplicationApproval.class).eq(PaymentApplicationApproval::getApprovalCode, approvalCode));
        if (paymentApplicationApproval == null) {
            log.error("付款审批实例不存在,approvalCode={}", approvalCode);
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        // 为待审批时直接返回
        if (ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(approvalStatus)) {
            return true;
        }
        // 判断是否在审批中
        if (!paymentApplicationApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"当前审批不在审批中，无法修改审批状态");
        }
        paymentApplicationApproval.setApprovalTime(new Date());
        // 判断审批状态，不为审批通过时，解除冻结金额
        if (!ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(approvalStatus)) {
            reserveAcctCalculateService.toThaw(paymentApplicationApproval.getReserveAcctId(), paymentApplicationApproval.getAmount(), paymentApplicationApproval.getId().toString(), ReserveTranType.THAW.getCode());
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(paymentApplicationApproval.getCustId());
            customerBill.setTranAmount(paymentApplicationApproval.getAmount());
            customerBill.setTruthAmount(paymentApplicationApproval.getAmount());
            customerBill.setTranId(paymentApplicationApproval.getId().toString());
            customerBill.setReserveFundId(paymentApplicationApproval.getReserveAcctId());
            customerBill.setTranOutId(paymentApplicationApproval.getPayBankNo());
            customerBill.setTranOutName(paymentApplicationApproval.getPayBankName());
            customerBill.setTranInId(paymentApplicationApproval.getRecipientBankNo());
            customerBill.setTranInName(paymentApplicationApproval.getRecipientName());
            customerBill.setTranContent(BillType.PAYMENT_APPLICATION_THAW.getDesc());
            customerBill.setTranCode(BillType.PAYMENT_APPLICATION_THAW.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
            paymentApplicationApproval.setApprovalStatusCode(approvalStatus);
            return this.updateById(paymentApplicationApproval);
        }
        //审批通过（扣除金额+扣除明细）
        reserveAcctCalculateService.reduceTotalAmount(paymentApplicationApproval.getReserveAcctId(), paymentApplicationApproval.getAmount(), paymentApplicationApproval.getId().toString(), ReserveTranType.DEDUCT.getCode(), true);
        //保存账单信息
        CustomerBill customerBill = new CustomerBill();
        customerBill.setCustId(paymentApplicationApproval.getCustId());
        customerBill.setTranAmount(paymentApplicationApproval.getAmount());
        customerBill.setTruthAmount(paymentApplicationApproval.getAmount());
        customerBill.setTranId(paymentApplicationApproval.getId().toString());
        customerBill.setReserveFundId(paymentApplicationApproval.getReserveAcctId());
        customerBill.setTranOutId(paymentApplicationApproval.getPayBankNo());
        customerBill.setTranOutName(paymentApplicationApproval.getPayBankName());
        customerBill.setTranInId(paymentApplicationApproval.getRecipientBankNo());
        customerBill.setTranInName(paymentApplicationApproval.getRecipientName());
        customerBill.setTranContent(BillType.PAYMENT_APPLICATION_DEDUCT.getDesc());
        customerBill.setTranCode(BillType.PAYMENT_APPLICATION_DEDUCT.getCode());
        customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
        customerBill.setTranTime(new Date());
        customerBillMapper.insert(customerBill);
        paymentApplicationApproval.setApprovalStatusCode(ApprovalStatusEnum.APPROVED_APPROVAL.getCode());
        return this.updateById(paymentApplicationApproval);
    }

    @Override
    public Page<QueryPaymentApplicationApprovalRespVo> findPaymentApplicationApprovalList(PaymentApplicationPageReqVo param) {
        Page<QueryPaymentApplicationApprovalRespVo> page = baseMapper.findPage(new Page<>(param.getPageIndex(), param.getPageSize()),param);
        if (!CollectionUtils.isEmpty(page.getRecords())){
            // 获取所有的合同id,将id以,号分开，形成列表
            List<String> contractIds = page.getRecords().stream().map(QueryPaymentApplicationApprovalRespVo::getContractIds).filter(StringUtils::hasLength).flatMap(ids -> Arrays.stream(ids.split(","))).distinct().collect(Collectors.toList());
            List<ContractApproval> contractApprovals = contractApprovalMapper.selectList(new LambdaQueryWrapper<ContractApproval>().in(ContractApproval::getId, contractIds).eq(ContractApproval::getDeleted,1));
            Map<Long, ContractApproval> contractApprovalMap = contractApprovals.stream().collect(Collectors.toMap(ContractApproval::getId, contractApproval -> contractApproval));
            page.getRecords().forEach(queryPaymentApplicationApprovalRespVo -> {
               if (StringUtils.isEmpty(queryPaymentApplicationApprovalRespVo.getContractIds())){
                   return;
               }
               List<String> contractIdsSub = Arrays.asList(queryPaymentApplicationApprovalRespVo.getContractIds().split(","));
               JSONArray archivedFilesJSONArray = new JSONArray();
               contractIdsSub.forEach(contractId -> {
                   ContractApproval contractApproval = contractApprovalMap.get(Long.parseLong(contractId));
                   if (contractApproval == null){
                       return;
                   }
                   archivedFilesJSONArray.putAll(new JSONArray(contractApproval.getArchivedFiles()));
               });
                queryPaymentApplicationApprovalRespVo.setArchivedFiles(archivedFilesJSONArray.toString());
                queryPaymentApplicationApprovalRespVo.setTagStr(new JSONArray(queryPaymentApplicationApprovalRespVo.getTagStr()).toList().stream().map(x-> CustomerTagEnum.getByCode(Integer.parseInt(x.toString())).getValue()).collect(Collectors.joining(",")));
            });
        }
        return page;
    }

    @Override
    public QueryPaymentApplicationApprovalTitleSumRespVo queryPaymentApplicationApprovalTitleSum(PaymentApplicationPageReqVo param) {
        QueryPaymentApplicationApprovalTitleSumRespVo queryPaymentApplicationApprovalTitleSumRespVo = new QueryPaymentApplicationApprovalTitleSumRespVo();
        queryPaymentApplicationApprovalTitleSumRespVo.setPendingPaymentAmount(BigDecimal.ZERO);
        queryPaymentApplicationApprovalTitleSumRespVo.setPaidAmount(BigDecimal.ZERO);
        String approvalStatus = param.getApprovalStatusCode();
        if (StringUtils.isEmpty(approvalStatus)|| approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
            param.setApprovalStatusCode(ApprovalStatusEnum.APPROVED_APPROVAL.getCode());
            queryPaymentApplicationApprovalTitleSumRespVo.setPaidAmount(baseMapper.sumAmount(param));
        }
        if (StringUtils.isEmpty(approvalStatus)|| approvalStatus.equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())){
            param.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
            queryPaymentApplicationApprovalTitleSumRespVo.setPendingPaymentAmount(baseMapper.sumAmount(param));
        }
        return queryPaymentApplicationApprovalTitleSumRespVo;
    }

    public String uploadFileToFeishu(Long corporateId, String localFilePath) {
        log.info("开始上传本地文件到飞书: {}", localFilePath);
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (!StringUtils.hasLength(tenantAccessToken)) {
            log.error("获取飞书tenantAccessToken失败,corporateId={}",corporateId);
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
