package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huaweicloud.sdk.core.auth.ICredential;
import com.huaweicloud.sdk.ocr.v1.OcrClient;
import com.huaweicloud.sdk.ocr.v1.model.ItemList;
import com.huaweicloud.sdk.ocr.v1.model.VatInvoiceResult;
import com.huaweicloud.sdk.ocr.v1.region.OcrRegion;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.vo.ExportCustomerRefundCashRecordVo;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.CustomerTagEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.CustomerRefundCashApprovalService;
import com.semple.manager.base.service.ocean.CustomerReserveAcctService;
import com.semple.manager.base.service.ocean.InvoiceApprovalService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.utils.FileTosUploadUtil;
import com.semple.manager.base.utils.HuaweiOrcUtil;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddApprovalFilesReqVo;
import com.semple.manager.base.vo.req.AddCustomerRefundCashApprovalReqVo;
import com.semple.manager.base.vo.req.ApprovalPageReqVo;
import com.semple.manager.base.vo.req.QueryCustomerRefundCashReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.ocean.QueryCustomerRefundCashPageTitleSumRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author longfei
 * @classname CustomerRefundCashApprovalServiceImpl
 * @date 2024-11-06 18:11
 * @description 退现金审批
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerRefundCashApprovalServiceImpl extends ServiceImpl<CustomerRefundCashApprovalMapper, CustomerRefundCashApproval> implements CustomerRefundCashApprovalService {

    private final CustomerReserveAcctMapper customerReserveAcctMapper;
    private final CustomerPayAcctMapper customerPayAcctMapper;
    private final FeishuApprovalFeignService feishuApprovalFeignService;
    private final ApprovalTemplateMapper approvalTemplateMapper;
    private final SysUserMapper sysUserMapper;
    private final CustomerInfoMapper customerInfoMapper;
    private final RecipientInfoMapper recipientInfoMapper;
    private final RedisUtils redisUtils;
    private final BaseConfig baseConfig;
    private final CustomerReserveAcctService customerReserveAcctService;
    private final InvoiceApprovalService invoiceApprovalService;
    private final InvoiceRedMapper invoiceRedMapper;
    private final CustomerPayRecordMapper customerPayRecordMapper;
    private final CustomerPayRefundRelationMapper customerPayRefundRelationMapper;
    private final CustomerPayInvoiceRelationMapper customerPayInvoiceRelationMapper;
    private final CustomerPayRedInvoiceRelationMapper customerPayRedInvoiceRelationMapper;
    private final ReserveAcctCalculateService reserveAcctCalculateService;

    private final CustomerBillMapper customerBillMapper;

    /**
     * 退现金、开票 数据时间节点 格式：yyyy-MM-dd HH:mm:ss
     */
    @Value("${refundInvoice.timeNode:}")
    public String refundInvoiceTimeNode;

    @Override
    @Transactional
    public Boolean submitApproval(AddCustomerRefundCashApprovalReqVo addCustomerRefundCashApprovalReqVo, Long corporateId, String createBy) {
        // 获取客户收款账户,判断客户退款类型
        CustomerPayAcct customerPayAcct = customerPayAcctMapper.selectById(addCustomerRefundCashApprovalReqVo.getRecipientAcctId());
        if (customerPayAcct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到客户收款账户信息");
        }
        if(StringUtils.isEmpty(customerPayAcct.getBankNo())){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "客户收款账号不可为空");
        }
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addCustomerRefundCashApprovalReqVo.getApprovalType());
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(createBy);
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", createBy);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到申请人信息");
        }
        // 获取客户名称
        CustomerInfo customerInfo = customerInfoMapper.selectById(addCustomerRefundCashApprovalReqVo.getCustId());
        if (customerInfo == null) {
            log.error("客户信息获取失败，custId={}", addCustomerRefundCashApprovalReqVo.getCustId());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到客户信息");
        }
        // 获取公司打款账户
        RecipientInfo recipientInfo = recipientInfoMapper.selectById(addCustomerRefundCashApprovalReqVo.getPayAcctId());
        if (recipientInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到公司打款账户信息");
        }

        //查询可退款信息
        QueryRefundableAmountRespVO refundableAmount = invoiceApprovalService.findRefundableAmount(corporateId,addCustomerRefundCashApprovalReqVo.getRecipientAcctId(), addCustomerRefundCashApprovalReqVo.getPayAcctId());
        if (addCustomerRefundCashApprovalReqVo.getAmount().compareTo(new BigDecimal(refundableAmount.getActualRefundableAmount())) > 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "无法保存，可退金额为" + refundableAmount.getActualRefundableAmount() + "，小于退款金额");
        }

        //是否对公
        boolean isPublic = BaseConstant.BUSINESS_TYPE_BUSINESS.equals(recipientInfo.getAccountTypeCode()) || BaseConstant.BUSINESS_TYPE_BUSINESS.equals(customerPayAcct.getBusinessType());

        //需要的红票金额
        BigDecimal needAmount = BigDecimal.ZERO;
        //校验发票金额 只在对公时校验
        if (isPublic && addCustomerRefundCashApprovalReqVo.getAmount().compareTo(new BigDecimal(refundableAmount.getMainInvoicableAmount())) > 0) {
            needAmount = addCustomerRefundCashApprovalReqVo.getAmount().subtract(new BigDecimal(refundableAmount.getMainInvoicableAmount()));
            if (needAmount.compareTo(BigDecimal.ZERO) > 0) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "需补充红字发票金额：" + needAmount.toPlainString());
            }
        }
        // 获取客户对应的资金账户
        CustomerReserveAcct customerReserveAcct;
        if (BaseConstant.BUSINESS_TYPE_BUSINESS.equals(recipientInfo.getAccountTypeCode()) && BaseConstant.BUSINESS_TYPE_CONSUMER.equals(customerPayAcct.getBusinessType())){
            customerReserveAcct= customerReserveAcctMapper.selectOne(new LambdaQueryWrapper<>(CustomerReserveAcct.class).eq(CustomerReserveAcct::getCustId, customerPayAcct.getCustId()).eq(CustomerReserveAcct::getBusinessType, BaseConstant.BUSINESS_TYPE_BUSINESS).eq(CustomerReserveAcct::getDeleted, 1));
        } else {
            customerReserveAcct = customerReserveAcctMapper.selectById(customerPayAcct.getReserveFundId());
        }
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到客户对应的资金账户");
        }
        // 判断退款金额是否够
//        if (addCustomerRefundCashApprovalReqVo.getAmount().compareTo(customerReserveAcct.getReserveAmount()) > 0){
//            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(),"无法保存,可退金额为"+customerReserveAcct.getReserveAmount().toString()+",小于退款金额");
//        }
        // 创建飞书审批
        JSONArray from = new JSONArray(approvalTemplate.getForm());
        List<JSONObject> formDataList = new ArrayList<>();
        BigDecimal finalNeedAmount = needAmount;
        from.forEach(
                item -> {
                    JSONObject itemJson = (JSONObject) item;
                    JSONObject param = new JSONObject();
                    param.put("id", itemJson.getString("id"));
                    param.put("type", itemJson.getString("type"));
                    if (itemJson.getString("name").equals("申请人")) {
                        param.put("value", sysUser.getUserName());
                    } else if (itemJson.getString("name").equals("退款客户")) {
                        param.put("value", customerInfo.getCustName());
                    } else if (itemJson.getString("name").equals("我司打款账户")) {
                        param.put("value", recipientInfo.getComToken());
                    } else if (itemJson.getString("name").equals("打款类型")) {
                        if (recipientInfo.getAccountTypeCode().equals("BUSINESS_TO_BUSINESS")) {
                            param.put("value", "对公打款");
                        } else {
                            param.put("value", "对私打款");
                        }
                    } else if (itemJson.getString("name").equals("打款账号")) {
                        param.put("value", recipientInfo.getBankCardNum());
                    } else if (itemJson.getString("name").equals("打款开户行")) {
                        param.put("value", recipientInfo.getOpeningBank());
                    } else if (itemJson.getString("name").equals("客户收款账户")) {
                        param.put("value", customerPayAcct.getName());
                    } else if (itemJson.getString("name").equals("收款类型")) {
                        if (customerPayAcct.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                            param.put("value", "对公收款");
                        } else {
                            param.put("value", "对私收款");
                        }
                    } else if (itemJson.getString("name").equals("收款账号")) {
                        param.put("value", customerPayAcct.getBankNo());
                    } else if (itemJson.getString("name").equals("收款开户行")) {
                        param.put("value", customerPayAcct.getBankName());
                    } else if (itemJson.getString("name").equals("退款金额")) {
                        param.put("value", addCustomerRefundCashApprovalReqVo.getAmount().toString());
                    } else if (itemJson.getString("name").equals("红票金额")) {
                        if (finalNeedAmount.compareTo(BigDecimal.ZERO) < 0){
                            param.put("value", "0");
                        } else {
                            param.put("value", finalNeedAmount.toString());
                        }
                    } else if (itemJson.getString("name").equals("退款原因")) {
                        param.put("value", addCustomerRefundCashApprovalReqVo.getReason());
                    } else if (itemJson.getString("name").equals("相关凭证")) {
                        if (addCustomerRefundCashApprovalReqVo.getFile() == null) {
                            param.put("value", new ArrayList<>());
                        } else {
                            param.put("value", addCustomerRefundCashApprovalReqVo.getFile().getFileCodes());
                        }
                    }
                    formDataList.add(param);
                });

        // 保存记录
        CustomerRefundCashApproval customerRefundCashApproval = new CustomerRefundCashApproval();
        customerRefundCashApproval.setId(IdUtil.getSnowflake().nextId());
        customerRefundCashApproval.setApplicantId(createBy);
        customerRefundCashApproval.setCustId(addCustomerRefundCashApprovalReqVo.getCustId());
        customerRefundCashApproval.setPayAccountId(recipientInfo.getId());
        customerRefundCashApproval.setPayBankName(recipientInfo.getReceiptName());
        customerRefundCashApproval.setPayBankNo(recipientInfo.getBankCardNum());
        customerRefundCashApproval.setPayOpeningBank(recipientInfo.getOpeningBank());
        customerRefundCashApproval.setPayOpeningBankNum(recipientInfo.getOpeningBankNum());
        customerRefundCashApproval.setPayBusinessType(recipientInfo.getAccountTypeCode());
        customerRefundCashApproval.setRecipientAccountId(customerPayAcct.getId());
        customerRefundCashApproval.setRecipientBankName(customerPayAcct.getBankName());
        customerRefundCashApproval.setRecipientBankNo(customerPayAcct.getBankNo());
        customerRefundCashApproval.setRecipientBusinessType(customerPayAcct.getBusinessType());
        customerRefundCashApproval.setReserveAcctId(customerReserveAcct.getId());
        customerRefundCashApproval.setRecipientName(customerPayAcct.getName());
        customerRefundCashApproval.setAmount(addCustomerRefundCashApprovalReqVo.getAmount());
        customerRefundCashApproval.setReason(addCustomerRefundCashApprovalReqVo.getReason());
        if (addCustomerRefundCashApprovalReqVo.getFile() != null && addCustomerRefundCashApprovalReqVo.getFile().getFileUrls() != null) {
            customerRefundCashApproval.setFiles(String.join(",", addCustomerRefundCashApprovalReqVo.getFile().getFileUrls()));
        }
        customerRefundCashApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        customerRefundCashApproval.setCreateBy(createBy);
        customerRefundCashApproval.setUpdateBy(createBy);
        this.save(customerRefundCashApproval);

        //对公才需要关联打款
        if (isPublic) {
            //保存打款-退现金
            this.createBindRelation(addCustomerRefundCashApprovalReqVo.getRecipientAcctId(), addCustomerRefundCashApprovalReqVo.getPayAcctId(), addCustomerRefundCashApprovalReqVo.getAmount(), customerRefundCashApproval.getId(), addCustomerRefundCashApprovalReqVo.getRedInvoiceAmount());
        }

        //冻结金额+记录资金冻结明细
        reserveAcctCalculateService.toFrozen(customerReserveAcct.getId(), addCustomerRefundCashApprovalReqVo.getAmount(), customerRefundCashApproval.getId().toString(), ReserveTranType.FREEZE.getCode(), true);

        //保存账单信息
        CustomerBill customerBill = new CustomerBill();
        customerBill.setCustId(addCustomerRefundCashApprovalReqVo.getCustId());
        customerBill.setTranAmount(addCustomerRefundCashApprovalReqVo.getAmount());
        customerBill.setTruthAmount(addCustomerRefundCashApprovalReqVo.getAmount().negate());
        customerBill.setTranId(customerRefundCashApproval.getId().toString());
        customerBill.setReserveFundId(customerReserveAcct.getId());
        customerBill.setTranContent(BillType.REFUND_CASH_FREEZE.getDesc());
        customerBill.setTranCode(BillType.REFUND_CASH_FREEZE.getCode());
        customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
        customerBill.setTranTime(new Date());
        customerBillMapper.insert(customerBill);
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
        //保存审批编号
        customerRefundCashApproval.setApprovalCode(approvalInstances.getData());

        //保存退现金审批记录
        return this.updateById(customerRefundCashApproval);
    }

    /**
     * 构建红字发票信息
     * @param vatInvoiceResult
     * @param fileUrl
     * @return
     */
    public InvoiceRed buildInvoiceRed(VatInvoiceResult vatInvoiceResult, String fileUrl) {
        InvoiceRed invoiceRed = new InvoiceRed();
        invoiceRed.setType(vatInvoiceResult.getType());
        invoiceRed.setInvoiceNumber(vatInvoiceResult.getNumber());
        invoiceRed.setBuyerName(vatInvoiceResult.getBuyerName());
        invoiceRed.setSellerName(vatInvoiceResult.getSellerName());
        invoiceRed.setItems(vatInvoiceResult.getItemList().stream().map(ItemList::getName).collect(Collectors.joining(",")));
        invoiceRed.setAmount(new BigDecimal(vatInvoiceResult.getTotal().replace("￥", "")));
        invoiceRed.setAmountStr(invoiceRed.getAmount().toPlainString());
        invoiceRed.setIssueDate(vatInvoiceResult.getIssueDate());
        invoiceRed.setFiles(fileUrl);
        invoiceRed.setDataJson(JSONUtil.toJsonStr(vatInvoiceResult));
        return invoiceRed;
    }


    /**
     * 创建绑定关系（打款-退款）
     * @param payAccountId 客户打款账户id
     * @param recipientInfoId 公司收款账户id
     * @param amount 退款金额
     * @param refundRecordId 退款记录id
     * @param redInvoiceAmount 红票金额（正数）
     */
    public boolean createBindRelation(Long payAccountId, Long recipientInfoId, BigDecimal amount, Long refundRecordId, BigDecimal redInvoiceAmount) {

        //数据时间节点，取往后的数据
        refundInvoiceTimeNode = org.apache.commons.lang3.StringUtils.isNotBlank(refundInvoiceTimeNode) ? refundInvoiceTimeNode : null;

        //客户打款账户
        CustomerPayAcct customerPayAcct = customerPayAcctMapper.selectById(payAccountId);
        //公司收款账户
        RecipientInfo recipientInfo = recipientInfoMapper.selectById(recipientInfoId);
        //打款记录对应剩余可退金额
        List<QueryPayRefundAmountRespVo> queryPayRefundAmountRespVoList = customerPayRecordMapper.queryPayRefundAmount(customerPayAcct.getCustId(), customerPayAcct.getName(), recipientInfo.getReceiptName(), refundInvoiceTimeNode);
        if (CollectionUtil.isEmpty(queryPayRefundAmountRespVoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到可用扣减的打款记录");
        }

        //打款记录id
        List<String> payRecordIds = queryPayRefundAmountRespVoList.stream().map(QueryPayRefundAmountRespVo::getId).collect(Collectors.toList());
        //打款记录对应的已开票金额
        Map<String, BigDecimal> payInvoiceMap = customerPayInvoiceRelationMapper.selectList(new LambdaQueryWrapper<CustomerPayInvoiceRelation>().in(CustomerPayInvoiceRelation::getPayRecordId, payRecordIds)).stream().collect(Collectors.groupingBy(CustomerPayInvoiceRelation::getPayRecordId, Collectors.mapping(x -> x.getAmount(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        // 获取对应打款记录已开红票金额
        Map<String, BigDecimal> payRedInvoiceMap = customerPayRedInvoiceRelationMapper.selectList(new LambdaQueryWrapper<CustomerPayRedInvoiceRelation>().in(CustomerPayRedInvoiceRelation::getPayRecordId, payRecordIds)).stream().collect(Collectors.groupingBy(CustomerPayRedInvoiceRelation::getPayRecordId, Collectors.mapping(x-> x.getAmount(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        //计算可用打款金额 = 打款金额-已退款-蓝票+红票金额
        queryPayRefundAmountRespVoList.forEach(x -> x.setEnableAmount(x.getPayAmount().subtract(x.getRefundAmount()).subtract(payInvoiceMap.getOrDefault(x.getId(), BigDecimal.ZERO)).add(payRedInvoiceMap.getOrDefault(x.getId(), BigDecimal.ZERO))));

        if (redInvoiceAmount.compareTo(BigDecimal.ZERO) > 0 && CollectionUtil.isEmpty(payInvoiceMap)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "数据异常，没有开票记录却有红票");
        }

        List<CustomerPayRefundRelation> payRefundRelationList = new ArrayList<>();
        CustomerPayRefundRelation payRefundRelation = null;
        //打款记录已抵扣的退款金额
        BigDecimal refundAmountTotal = BigDecimal.ZERO;
        for (QueryPayRefundAmountRespVo payRefundAmountRespVo : queryPayRefundAmountRespVoList) {
            //处理打款-退款关系
            if (refundAmountTotal.compareTo(amount) < 0) {
                payRefundRelation = new CustomerPayRefundRelation();
                payRefundRelation.setRefundRecordId(refundRecordId);
                payRefundRelation.setPayRecordId(payRefundAmountRespVo.getId());
                if (refundAmountTotal.add(payRefundAmountRespVo.getEnableAmount()).compareTo(amount) >= 0) {
                    payRefundRelation.setAmount(amount.subtract(refundAmountTotal));
                    refundAmountTotal = amount;
                } else {
                    payRefundRelation.setAmount(payRefundAmountRespVo.getEnableAmount());
                    refundAmountTotal = refundAmountTotal.add(payRefundAmountRespVo.getEnableAmount());
                }

                payRefundRelationList.add(payRefundRelation);
            }

        }
        //保存打款-退款关联关系
        customerPayRefundRelationMapper.insert(payRefundRelationList);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        if (approvalCode.equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())){
            return true;
        }
        // 获取审批单
        LambdaQueryWrapper<CustomerRefundCashApproval> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CustomerRefundCashApproval::getApprovalCode, approvalCode).eq(CustomerRefundCashApproval::getDeleted, 1);
        CustomerRefundCashApproval customerRefundCashApproval = this.getOne(queryWrapper);
        if (customerRefundCashApproval == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        if (!customerRefundCashApproval.getApprovalStatusCode().equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())){
            return true;
        }
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(customerRefundCashApproval.getReserveAcctId());
        if (customerReserveAcct == null){
            log.error("退款被拒绝,回款失败,资金账户不存在，id={}", customerRefundCashApproval.getReserveAcctId());
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "资金账户不存在");
        }
        if (approvalStatus.equals(ApprovalStatusEnum.REJECTED_APPROVAL.getCode())|| approvalStatus.equals(ApprovalStatusEnum.CANCELED_APPROVAL.getCode())){
            // 当审批为拒绝时,退回资金账户,修改审批状态为拒绝

            //资金解结+记录资金解冻明细
            reserveAcctCalculateService.toThaw(customerReserveAcct.getId(), customerRefundCashApproval.getAmount(), customerRefundCashApproval.getId().toString(), ReserveTranType.THAW.getCode());
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(customerRefundCashApproval.getAmount());
            customerBill.setTruthAmount(customerRefundCashApproval.getAmount());
            customerBill.setTranId(customerRefundCashApproval.getId().toString());
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.REFUND_CASH_THAW.getDesc());
            customerBill.setTranCode(BillType.REFUND_CASH_THAW.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
            customerRefundCashApproval.setApprovalTime(new Date());
            if (approvalStatus.equals(ApprovalStatusEnum.CANCELED_APPROVAL.getCode())){
                customerRefundCashApproval.setApprovalStatusCode(ApprovalStatusEnum.CANCELED_APPROVAL.getCode());
            } else {
                customerRefundCashApproval.setApprovalStatusCode(ApprovalStatusEnum.REJECTED_APPROVAL.getCode());
            }

            //删除打款-退款关联关系
            customerPayRefundRelationMapper.delete(new LambdaQueryWrapper<CustomerPayRefundRelation>().eq(CustomerPayRefundRelation::getRefundRecordId, customerRefundCashApproval.getId()));
        } else if (approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())) {
            //审批通过（扣除金额+扣除明细）
            reserveAcctCalculateService.reduceTotalAmount(customerReserveAcct.getId(), customerRefundCashApproval.getAmount(), customerRefundCashApproval.getId().toString(), ReserveTranType.DEDUCT.getCode(), true);

            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(customerRefundCashApproval.getAmount());
            customerBill.setTruthAmount(customerRefundCashApproval.getAmount());
            customerBill.setTranId(customerRefundCashApproval.getId().toString());
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.REFUND_CASH_DEDUCT.getDesc());
            customerBill.setTranCode(BillType.REFUND_CASH_DEDUCT.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
//            // 当审批为通过时,修改资金账户冻结资金修改审批状态为通过
//            customerReserveAcctService.updateReduceTotalAmount(customerReserveAcct.getId(), customerRefundCashApproval.getAmount(),
//                    customerRefundCashApproval.getId().toString(), ReserveTranType.REFUND_CASH.getCode(), Boolean.FALSE);
            customerRefundCashApproval.setApprovalStatusCode(ApprovalStatusEnum.APPROVED_APPROVAL.getCode());
            customerRefundCashApproval.setApprovalTime(new Date());
        }
        return this.updateById(customerRefundCashApproval);
    }

    @Override
    public Page<QueryCustomerRefundCashApprovalRespVo> queryAprovalPage(ApprovalPageReqVo approvalPageReqVo) {
        QueryWrapper<CustomerRefundCashApproval> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", approvalPageReqVo.getCorporateId()).orderByDesc("t.create_time");
        if (StringUtils.hasLength(approvalPageReqVo.getApprovalStatusCode())) {
            queryWrapper.eq("t.approval_status_code", approvalPageReqVo.getApprovalStatusCode());
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(approvalPageReqVo.getCustId())) {
            queryWrapper.eq("t.cust_id", approvalPageReqVo.getCustId());
        }
        if (approvalPageReqVo.getPayAcctId() != null) {
            queryWrapper.eq("t.pay_account_id", approvalPageReqVo.getPayAcctId());
        }
        if (approvalPageReqVo.getRecipientAcctId() != null) {
            queryWrapper.eq("t.recipient_account_id", approvalPageReqVo.getRecipientAcctId());
        }
        if (approvalPageReqVo.getAmount() != null) {
            queryWrapper.eq("t.amount", approvalPageReqVo.getAmount());
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(approvalPageReqVo.getApprovalCode())) {
            queryWrapper.like("t.approval_code", approvalPageReqVo.getApprovalCode());
        }
        if (approvalPageReqVo.getId() != null){
            queryWrapper.like("t.id", approvalPageReqVo.getId());
        }
        if (approvalPageReqVo.getCustTag() != null && approvalPageReqVo.getCustTag() > 0){
            queryWrapper.apply("JSON_CONTAINS(cust.tags, CONCAT('\"',{0},'\"'))", approvalPageReqVo.getCustTag());
        }
        Page<QueryCustomerRefundCashApprovalRespVo> customerRefundCashApprovalPage = baseMapper.queryAprovalPage(new Page<>(approvalPageReqVo.getPageIndex(), approvalPageReqVo.getPageSize()), queryWrapper);
        if (!CollectionUtils.isEmpty(customerRefundCashApprovalPage.getRecords())){
            customerRefundCashApprovalPage.getRecords().forEach(queryCustomerRefundCashApprovalRespVo -> {
                if(StringUtils.hasLength(queryCustomerRefundCashApprovalRespVo.getTagStr())){
                    queryCustomerRefundCashApprovalRespVo.setTagStr(new JSONArray(queryCustomerRefundCashApprovalRespVo.getTagStr()).toList().stream().map(x-> CustomerTagEnum.getByCode(Integer.parseInt(x.toString())).getValue()).collect(Collectors.joining(",")));
                }
            });
        }
        return customerRefundCashApprovalPage;
    }

    @Override
    public Page<QueryCustomerRefundCashRespVo> queryPage(QueryCustomerRefundCashReqVo reqVo) {
        PageRequest pageRequest = PageUtil.buildPageRequest(reqVo.getPageIndex(), reqVo.getPageSize());
        QueryWrapper<CustomerRefundCashApproval> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", reqVo.getCorporateId()).eq("t.approval_status_code", ApprovalStatusEnum.APPROVED_APPROVAL.getCode()).orderByDesc("t.approval_time");
        if (StringUtils.hasLength(reqVo.getCustId())){
            queryWrapper.eq("t.cust_id", reqVo.getCustId());
        }
        if (StringUtils.hasLength(reqVo.getPayAcct())){
            queryWrapper.and(j->j.like("t.pay_bank_no", reqVo.getPayAcct()).or(i->i.like("t.pay_bank_name", reqVo.getPayAcct())));
        }
        if (StringUtils.hasLength(reqVo.getRecipientAcct())){
            queryWrapper.and(j->j.like("t.recipient_bank_no", reqVo.getRecipientAcct()).or(i-> i.like("t.recipient_name", reqVo.getRecipientAcct())));
        }
        if (reqVo.getStartTime() != null && reqVo.getEndTime() != null){
            queryWrapper.between("t.create_time", reqVo.getStartTime(), reqVo.getEndTime());
        }
        return baseMapper.queryPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    @Override
    public QueryCustomerRefundCashPageTitleSumRespVo queryPageTitle(ApprovalPageReqVo reqVo) {
        QueryCustomerRefundCashPageTitleSumRespVo queryCustomerRefundCashPageTitleSumRespVo = new QueryCustomerRefundCashPageTitleSumRespVo();
        queryCustomerRefundCashPageTitleSumRespVo.setRefundedAmount(BigDecimal.ZERO);
        queryCustomerRefundCashPageTitleSumRespVo.setPendingRefundedAmount(BigDecimal.ZERO);
        String approvalStatus = reqVo.getApprovalStatusCode();
        if (StringUtils.isEmpty(approvalStatus) || approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
            reqVo.setApprovalStatusCode(ApprovalStatusEnum.APPROVED_APPROVAL.getCode());
            // 统计已退款
            queryCustomerRefundCashPageTitleSumRespVo.setRefundedAmount(baseMapper.sumAmount(reqVo));
        }
        if (StringUtils.isEmpty(approvalStatus) || approvalStatus.equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())){
            // 统计待退款
            reqVo.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
            queryCustomerRefundCashPageTitleSumRespVo.setPendingRefundedAmount(baseMapper.sumAmount(reqVo));
        }
        return queryCustomerRefundCashPageTitleSumRespVo;
    }

    @Override
    public String exportRecord(Long corporateId, String custId, String payAcct, String recipientAcct, Date startTime, Date endTime) {
        String savePath = baseConfig.customerDownloadPath + "file/downloadfile/customerRefundCashApproval/";
        File directory = new File(savePath);
        if (!directory.exists()){
            directory.mkdirs();
        }
        String saveFileName = savePath + System.currentTimeMillis()+".xlsx";
        QueryWrapper<CustomerRefundCashApproval> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", corporateId).eq("t.approval_status_code", ApprovalStatusEnum.APPROVED_APPROVAL.getCode()).orderByDesc("t.approval_time");
        if (StringUtils.hasLength(custId)){
            queryWrapper.eq("t.cust_id", custId);
        }
        if (StringUtils.hasLength(payAcct)){
            queryWrapper.and(j->j.like("t.pay_bank_no", payAcct).or(i->i.like("t.pay_bank_name", payAcct)));
        }
        if (StringUtils.hasLength(recipientAcct)){
            queryWrapper.like("t.recipient_bank_no", recipientAcct).or(i->i.like("t.recipient_name", recipientAcct));
        }
        if (startTime != null && endTime != null){
            queryWrapper.between("t.create_time", startTime, endTime);
        }
        List<ExportCustomerRefundCashRecordVo> queryCustomerRefundCashRespVos = baseMapper.exportRecord(queryWrapper);
        File saveFile = new File(saveFileName);
        try {
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(queryCustomerRefundCashRespVos, ExportCustomerRefundCashRecordVo.class,outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String objectKey = "custPayRecord".concat("/").concat(saveFileName);
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion,baseConfig.tosEndpoint,baseConfig.tosBucketName,saveFileName,objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出客户退款记录文件异常:", e);
        }
        return "";
    }

    public <T> String uploadExcel(List<T> list, Class clazz) {
        String savePath = baseConfig.customerDownloadPath + "file/downloadfile/customerRefundCashApproval/";
        File directory = new File(savePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String saveFileName = savePath + System.currentTimeMillis() + ".xlsx";
        File saveFile = new File(saveFileName);
        try {
            FileOutputStream outputStream = new FileOutputStream(saveFile);
            ExcelUtils.writeExcel(list, clazz, outputStream);
            // 上传到oss
            String tosVideoBucketDomain = baseConfig.tosVideoBucketDomain;
            String objectKey = "custPayRecord".concat("/").concat(saveFileName);
            FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, saveFileName, objectKey);
            return tosVideoBucketDomain.concat(objectKey);
        } catch (Exception e) {
            log.error("导出客户退现金详情项异常:", e);
        }
        return null;
    }

    /**
     * 获取红票金额金额
     * @param fileUrls 发票文件地址
     * @return
     */
    private List<VatInvoiceResult> getRedInvoiceInfo(List<String> fileUrls) {

        ICredential credential = HuaweiOrcUtil.getCredential(HuaweiOrcUtil.HUAWEICLOUD_SDK_AK, HuaweiOrcUtil.HUAWEICLOUD_SDK_SK);
        OcrClient ocrClient = HuaweiOrcUtil.getClient(OcrRegion.CN_NORTH_4, credential);
        List<VatInvoiceResult> vatInvoiceResultList = new ArrayList<>();
        VatInvoiceResult invoiceResult = null;
        for (String url : fileUrls) {
            invoiceResult = HuaweiOrcUtil.vatInvoice(ocrClient, url);
            if (invoiceResult == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "红字发票解析失败");
            }
            BigDecimal amount = new BigDecimal(invoiceResult.getTotal().replace("￥", ""));

            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "发票错误，红票金额不可大于0");
            }
            vatInvoiceResultList.add(invoiceResult);
        }
        return vatInvoiceResultList;
    }

    /**
     * 计算图片识别红字发片金额
     * @param vatInvoiceResultList
     * @return
     */
    private BigDecimal getRedInvoiceAmount(List<VatInvoiceResult> vatInvoiceResultList) {
        return vatInvoiceResultList.stream().map(x -> new BigDecimal(x.getTotal().replace("￥", ""))).reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    @Override
    public InvoiceRed getImportInvoiceAmount(AddApprovalFilesReqVo file) {

        List<VatInvoiceResult> redInvoiceInfo = getRedInvoiceInfo(Arrays.asList(file.getFileUrls()));
        //红字发票金额是负数，需要转成正数
        return this.buildInvoiceRed(redInvoiceInfo.get(0), file.getFileUrls()[0]);
    }

    /**
     * 校验是不是图片
     * @param filePath
     * @return
     */
    public static boolean isImageFile(String filePath) {
        String suffix = filePath.substring(filePath.lastIndexOf('.'));
        suffix = suffix.toLowerCase();
        return suffix.endsWith(".jpg") || suffix.endsWith(".jpeg") || suffix.endsWith(".png");
    }

    /**
     * pdf转图片
     * @return
     */
    public List<String> pfdToImg(List<String> urlList) {
        List<String> urls = new ArrayList<>();
        String path = baseConfig.customerDownloadPath;
        for (String urlPath : urlList) {
            try (InputStream is = new URL(urlPath).openStream();
                 PDDocument document = PDDocument.load(is)) {
                PDFRenderer pdfRenderer = new PDFRenderer(document);
                for (int page = 0; page < document.getNumberOfPages(); ++page) {
                    BufferedImage bim = pdfRenderer.renderImageWithDPI(page, 300); // 300 DPI
                    String savePath = path + "file/downloadfile/adImportFailRecord/";
                    new File(savePath).mkdirs(); // 确保目录存在
                    String saveFileName = System.currentTimeMillis() + ".png";
                    File file = new File(savePath + saveFileName);
                    ImageIO.write(bim, "PNG", file);
                    // 上传到oss
                    String objectKey = "custPayRecord".concat("/").concat(saveFileName);
                    String allPath = path + "file/downloadfile/adImportFailRecord/" + saveFileName;
                    FileTosUploadUtil.uploadLargeFile(baseConfig.tosRegion, baseConfig.tosEndpoint, baseConfig.tosBucketName, allPath, objectKey);
                    String concat = baseConfig.tosVideoBucketDomain.concat(objectKey);
                    urls.add(concat);
                }
            } catch (Exception e) {
                log.error("pdf转png报错", e.getMessage());
                e.printStackTrace();
            }
        }
        return urls;
    }

    @Override
    public InvoiceRed queryInvoiceRedById(Long id) {
        InvoiceRed invoiceRed = invoiceRedMapper.queryById(id);
        invoiceRed.setDataJson(null);
        invoiceRed.setAmountStr(invoiceRed.getAmount().toPlainString());
        return invoiceRed;
    }

    @Override
    public RefundCashApprovalRespVo detail(Long id) {
        CustomerRefundCashApproval customerRefundCashApproval = baseMapper.selectById(id);
        if (customerRefundCashApproval == null) {
            return null;
        }
        RefundCashApprovalRespVo refundCashApprovalRespVo = new RefundCashApprovalRespVo();
        refundCashApprovalRespVo.setCreateTime(customerRefundCashApproval.getCreateTime());
        refundCashApprovalRespVo.setApprovalStatusCode(customerRefundCashApproval.getApprovalStatusCode());
        refundCashApprovalRespVo.setApprovalTime(customerRefundCashApproval.getApprovalTime());
        refundCashApprovalRespVo.setApplicantId(customerRefundCashApproval.getApplicantId());
        refundCashApprovalRespVo.setCustId(customerRefundCashApproval.getCustId());
        refundCashApprovalRespVo.setPayBankName(customerRefundCashApproval.getPayBankName());
        refundCashApprovalRespVo.setPayBusinessType(customerRefundCashApproval.getPayBusinessType());
        refundCashApprovalRespVo.setPayBankNo(customerRefundCashApproval.getPayBankNo());
        refundCashApprovalRespVo.setPayOpeningBank(customerRefundCashApproval.getPayOpeningBank());
        refundCashApprovalRespVo.setRecipientName(customerRefundCashApproval.getRecipientName());
        refundCashApprovalRespVo.setRecipientBusinessType(customerRefundCashApproval.getRecipientBusinessType());
        refundCashApprovalRespVo.setRecipientBankNo(customerRefundCashApproval.getRecipientBankNo());
        refundCashApprovalRespVo.setRecipientBankName(customerRefundCashApproval.getRecipientBankName());
        refundCashApprovalRespVo.setReserveAcctId(customerRefundCashApproval.getReserveAcctId());
        refundCashApprovalRespVo.setReason(customerRefundCashApproval.getReason());
        refundCashApprovalRespVo.setFiles(customerRefundCashApproval.getFiles());
        refundCashApprovalRespVo.setRefundAmount(customerRefundCashApproval.getAmount().toPlainString());
        refundCashApprovalRespVo.setApplicantName(sysUserMapper.selectById(refundCashApprovalRespVo.getApplicantId()).getUserName());
        refundCashApprovalRespVo.setCustName(customerInfoMapper.selectById(refundCashApprovalRespVo.getCustId()).getCustName());
        refundCashApprovalRespVo.setReserveAcctName(customerReserveAcctService.getById(refundCashApprovalRespVo.getReserveAcctId()).getName());

        //导出明细列表
        refundCashApprovalRespVo.setItemList(getRefundItemList(id));
        return refundCashApprovalRespVo;
    }

    /**
     * 退款明细
     * @param id
     * @return
     */
    public List<RefundCashApprovalDetailRespVo> getRefundItemList(Long id) {
        //打款-退款关联关系
        List<CustomerPayRefundRelation> payRefundRelationList = customerPayRefundRelationMapper.queryByRefundRecordId(id);
        if (CollectionUtil.isEmpty(payRefundRelationList)) {
            return Collections.EMPTY_LIST;
        }

        List<RefundCashApprovalDetailRespVo> retList = new ArrayList<>();
        RefundCashApprovalDetailRespVo refundCashApprovalDetailRespVo = null;

        //打款记录列表
        List<String> payRecordIdList = payRefundRelationList.stream().map(CustomerPayRefundRelation::getPayRecordId).distinct().collect(Collectors.toList());
        Map<String, CustomerPayRecord> payRecordMap = customerPayRecordMapper.selectBatchIds(payRecordIdList).stream().collect(Collectors.toMap(CustomerPayRecord::getId, Function.identity()));
        CustomerPayRecord customerPayRecord = null;

        for (CustomerPayRefundRelation refundRelation : payRefundRelationList) {
            customerPayRecord = payRecordMap.get(refundRelation.getPayRecordId());

            refundCashApprovalDetailRespVo = new RefundCashApprovalDetailRespVo();
            refundCashApprovalDetailRespVo.setId(IdUtil.getSnowflake().nextId());
            refundCashApprovalDetailRespVo.setParentId(null);
            refundCashApprovalDetailRespVo.setCreateTime(customerPayRecord.getReceivedTime());
            refundCashApprovalDetailRespVo.setType(1);
            refundCashApprovalDetailRespVo.setAmount(customerPayRecord.getPayAmount().toPlainString());
            refundCashApprovalDetailRespVo.setRecipientName(customerPayRecord.getPayAcctName());
            refundCashApprovalDetailRespVo.setRecipientBankNo(customerPayRecord.getPayAcctNo());
            refundCashApprovalDetailRespVo.setPayBankName(customerPayRecord.getCollectAcctName());
            refundCashApprovalDetailRespVo.setPayBankNo(customerPayRecord.getCollectAcctNo());
            refundCashApprovalDetailRespVo.setActualAmount(refundRelation.getAmount().toPlainString());
            refundCashApprovalDetailRespVo.setRelationId(Long.valueOf(refundRelation.getPayRecordId()));
            retList.add(refundCashApprovalDetailRespVo);
        }
        return retList;
    }

    @Override
    public String exportDetailItem(Long id) {
        CustomerRefundCashApproval customerRefundCashApproval = this.getById(id);
        if (customerRefundCashApproval == null) {
            return null;
        }

        List<RefundCashApprovalDetailExportRespVo> expostList = new ArrayList<>();
        RefundCashApprovalDetailExportRespVo expostData = null;


        List<RefundCashApprovalDetailRespVo> refundItemList = this.getRefundItemList(id);
        if (CollectionUtil.isEmpty(refundItemList)) {
            return null;
        }

        for (RefundCashApprovalDetailRespVo refundCashApprovalDetailRespVo : refundItemList) {
            expostData = buildDetailExport(refundCashApprovalDetailRespVo);
            expostData.setParentId(refundCashApprovalDetailRespVo.getId().toString());
            expostData.setChildId(null);
            expostList.add(expostData);

            if (CollectionUtil.isNotEmpty(refundCashApprovalDetailRespVo.getChildren())) {
                for (RefundCashApprovalDetailRespVo child : refundCashApprovalDetailRespVo.getChildren()) {
                    expostData = buildDetailExport(child);
                    expostData.setParentId(null);
                    expostData.setChildId(child.getId().toString());
                    expostList.add(expostData);
                }
            }
        }

        return this.uploadExcel(expostList, RefundCashApprovalDetailExportRespVo.class);
    }

    /**
     * 对象构建
     * @param source
     * @return
     */
    public RefundCashApprovalDetailExportRespVo buildDetailExport(RefundCashApprovalDetailRespVo source) {
        RefundCashApprovalDetailExportRespVo expostData = new RefundCashApprovalDetailExportRespVo();
        expostData.setCreateTime(DateUtil.format(source.getCreateTime(), "yyyy-MM-dd HH:mm"));
        expostData.setType(source.getType() == 1 ? "打款" : "红字发票");
        expostData.setAmount(source.getAmount());
        expostData.setRecipientName(source.getRecipientName());
        expostData.setRecipientBankNo(source.getRecipientBankNo());
        expostData.setPayBankName(source.getPayBankName());
        expostData.setPayBankNo(source.getPayBankNo());
        expostData.setActualAmount(source.getActualAmount());
        expostData.setRelationId(source.getRelationId().toString());
        return expostData;
    }
}
