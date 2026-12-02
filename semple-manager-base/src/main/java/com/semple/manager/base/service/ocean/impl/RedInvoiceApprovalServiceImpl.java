package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.*;
import com.semple.manager.base.bean.vo.InvoiceApproval;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.InvoiceTitleType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.RedInvoiceApprovalService;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.utils.StringConverterUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddRedInvoiceApproval;
import com.semple.manager.base.vo.resp.QueryPayRefundAmountRespVo;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalDetailRespVo;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryRelationBlueInvoiceRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2025年05月13日 10:40
 * @description
 */
@Slf4j
@Service
public class RedInvoiceApprovalServiceImpl extends ServiceImpl<RedInvoiceApprovalMapper, RedInvoiceApproval> implements RedInvoiceApprovalService {
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private CustomerInvoiceInformatioMapper customerInvoiceInformatioMapper;
    @Autowired
    private ApprovalTemplateMapper approvalTemplateMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RedInvoiceBlueInvoiceRelationMapper redInvoiceBlueInvoiceRelationMapper;
    @Autowired
    private RedInvoiceVoucherMapper redInvoiceVoucherMapper;
    @Autowired
    private FeishuApprovalFeignService feishuApprovalFeignService;
    @Autowired
    private CustomerPayRedInvoiceRelationMapper customerPayRedInvoiceRelationMapper;
    @Autowired
    private CustomerPayAcctMapper customerPayAcctMapper;
    @Autowired
    private RecipientInfoMapper recipientInfoMapper;
    @Autowired
    private CustomerPayRecordMapper customerPayRecordMapper;
    @Autowired
    private InvoiceApprovalMapper invoiceApprovalMapper;
    @Autowired
    private CustomerPayInvoiceRelationMapper customerPayInvoiceRelationMapper;
    /**
     * 退现金、开票 数据时间节点 格式：yyyy-MM-dd HH:mm:ss
     */
    @Value("${refundInvoice.timeNode:}")
    public String refundInvoiceTimeNode;

    @Override
    @Transactional
    public Boolean  submitApproval(AddRedInvoiceApproval addRedInvoiceApproval, Long corporateId, String createBy) {
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, corporateId)
                .eq(ApprovalTemplate::getApprovalTypeId, addRedInvoiceApproval.getApprovalType());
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
        // 获取客户信息
        CustomerInfo customerInfo = customerInfoMapper.selectById(addRedInvoiceApproval.getCustId());
        if (customerInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到客户信息");
        }
        // 获取开票抬头信息
        CustomerInvoiceInformatio customerInvoiceInformatio = customerInvoiceInformatioMapper.selectById(addRedInvoiceApproval.getInvoiceTitleId());
        if (customerInvoiceInformatio == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到开票抬头信息");
        }
        InvoiceApproval invoiceApproval = invoiceApprovalMapper.selectOne(new LambdaQueryWrapper<>(InvoiceApproval.class).eq(InvoiceApproval::getId, addRedInvoiceApproval.getBlueInvoiceId()).eq(InvoiceApproval::getDeleted, 1));
        if (invoiceApproval ==  null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到蓝票信息");
        }
        // 获取开票主体
        LambdaQueryWrapper<RecipientInfo> recipientInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        recipientInfoLambdaQueryWrapper.eq(RecipientInfo::getAccountTypeCode, "BUSINESS_TO_BUSINESS");
        recipientInfoLambdaQueryWrapper.eq(RecipientInfo::getDeleted, 1);
        recipientInfoLambdaQueryWrapper.eq(RecipientInfo::getComToken, addRedInvoiceApproval.getInvoiceSubject())
                .last("limit 1");
        RecipientInfo currentRecipientInfo = recipientInfoMapper.selectOne(recipientInfoLambdaQueryWrapper);
        if (currentRecipientInfo == null) {
            log.error("收款账户获取失败，invoiceSubject={}",addRedInvoiceApproval.getInvoiceSubject());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到收款账户信息");
        }
        String convertBracketType = StringConverterUtil.convertBracketType(customerInvoiceInformatio.getInvoiceTitle());
        if (addRedInvoiceApproval.getInvoiceMethod() == 1) {
            // 客户开票，判断蓝票可开红票的累加额度是否够
            QueryWrapper<RedInvoiceApproval> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("t.cust_id", addRedInvoiceApproval.getCustId())
                    .eq("t.invoice_subject", currentRecipientInfo.getReceiptName())
                    .eq("t.id", addRedInvoiceApproval.getBlueInvoiceId())
                    .ge("temp.remaining_red_invoice_amount", addRedInvoiceApproval.getAmount());
            if (!customerInvoiceInformatio.getInvoiceTitle().equals(convertBracketType)){
                queryWrapper.in("t.invoice_title", convertBracketType, customerInvoiceInformatio.getInvoiceTitle());
            } else {
                queryWrapper.eq("t.invoice_title", customerInvoiceInformatio.getInvoiceTitle());
            }
            Long count = baseMapper.queryRelationBlueInvoiceCount(queryWrapper);
            if (count == null || count < 1L) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "蓝票可开红票额度不足");
            }
        } else {
            // 我司开票， 判断是否存在关联打款单的蓝票且可开红票金额够且蓝票未关联过红票
            QueryWrapper<RedInvoiceApproval> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("t.cust_id", addRedInvoiceApproval.getCustId())
                    .eq("t.invoice_subject", currentRecipientInfo.getReceiptName())
                    .eq("t.invoice_title", customerInvoiceInformatio.getInvoiceTitle())
                    .eq("t.id", addRedInvoiceApproval.getBlueInvoiceId())
                    .le("temp.remaining_red_invoice_count", 0)
                    .ge("temp.remaining_red_invoice_amount", addRedInvoiceApproval.getAmount());
            if (!customerInvoiceInformatio.getInvoiceTitle().equals(convertBracketType)){
                queryWrapper.in("t.invoice_title", convertBracketType, customerInvoiceInformatio.getInvoiceTitle());
            } else {
                queryWrapper.eq("t.invoice_title", customerInvoiceInformatio.getInvoiceTitle());
            }
            Long count = baseMapper.queryRelationBlueInvoiceCount(queryWrapper);
            if (count == null || count < 1L) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "蓝票已关联其他红票");
            }
        }
        RedInvoiceApproval redInvoiceApproval = new RedInvoiceApproval();
        redInvoiceApproval.setInvoiceMethod(addRedInvoiceApproval.getInvoiceMethod());
        redInvoiceApproval.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        redInvoiceApproval.setAmount(addRedInvoiceApproval.getAmount());
        redInvoiceApproval.setReason(addRedInvoiceApproval.getReason());
        redInvoiceApproval.setCustId(addRedInvoiceApproval.getCustId());
        redInvoiceApproval.setInvoiceTitleId(addRedInvoiceApproval.getInvoiceTitleId());
        redInvoiceApproval.setInvoiceTitle(customerInvoiceInformatio.getInvoiceTitle());
        redInvoiceApproval.setInvoiceTitleType(customerInvoiceInformatio.getInvoiceTitleType());
        redInvoiceApproval.setTin(customerInvoiceInformatio.getTin());
        redInvoiceApproval.setBankNum(customerInvoiceInformatio.getBankNum());
        redInvoiceApproval.setOpeningBank(customerInvoiceInformatio.getOpeningBank());
        redInvoiceApproval.setInvoiceSubject(currentRecipientInfo.getReceiptName());
        redInvoiceApproval.setInvoiceMethod(addRedInvoiceApproval.getInvoiceMethod());
        redInvoiceApproval.setCreateBy(createBy);
        redInvoiceApproval.setUpdateBy(createBy);
        this.save(redInvoiceApproval);
        // 获取关联蓝票信息
        Page<QueryRelationBlueInvoiceRespVo> queryRelationBlueInvoiceRespVoPage = baseMapper.queryRelationBlueInvoice(new Page<>(), new QueryWrapper<>(RedInvoiceApproval.class).eq("t.id", addRedInvoiceApproval.getBlueInvoiceId()));
        // 增加红蓝票关联记录
        RedInvoiceBlueInvoiceRelation redInvoiceBlueInvoiceRelation = new RedInvoiceBlueInvoiceRelation();
        redInvoiceBlueInvoiceRelation.setRedInvoiceId(redInvoiceApproval.getId());
        redInvoiceBlueInvoiceRelation.setBlueInvoiceId(addRedInvoiceApproval.getBlueInvoiceId());
        redInvoiceBlueInvoiceRelationMapper.insert(redInvoiceBlueInvoiceRelation);
        // 保存凭证关联记录
        if (addRedInvoiceApproval.getVoucherUrl() != null){
            for (String url : addRedInvoiceApproval.getVoucherUrl().getFileUrls()) {
                RedInvoiceVoucher redInvoiceVoucher = new RedInvoiceVoucher();
                redInvoiceVoucher.setRedInvoiceId(redInvoiceApproval.getId());
                redInvoiceVoucher.setVoucherUrl(url);
                redInvoiceVoucherMapper.insert(redInvoiceVoucher);
            }
        }
        // 如果蓝票是预开票且未关联打款记录，不走红票关联打款逻辑
        if (invoiceApproval.getApplyType().equals(1)||(invoiceApproval.getApplyType().equals(2) && !CollectionUtils.isEmpty(customerPayInvoiceRelationMapper.selectByInvoiceId(invoiceApproval.getId())))){
            this.createBindRelation(addRedInvoiceApproval.getCustId(), customerInvoiceInformatio,currentRecipientInfo.getReceiptName(), addRedInvoiceApproval.getAmount(), redInvoiceApproval.getId());
        }
        // 组装审批参数
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("开票方式")) {
                param.put("value", addRedInvoiceApproval.getInvoiceMethod() == 1 ? "客户开票" : "我司开票");
            } else if (itemJson.getString("name").equals("开票金额")) {
                param.put("value", addRedInvoiceApproval.getAmount().toString());
            } else if (itemJson.getString("name").equals("开票原因")) {
                param.put("value", addRedInvoiceApproval.getReason());
            } else if (itemJson.getString("name").equals("相关凭证")) {
                if (addRedInvoiceApproval.getVoucherUrl() == null) {
                    param.put("value", new ArrayList<>());
                } else {
                    param.put("value", addRedInvoiceApproval.getVoucherUrl().getFileCodes());
                }
            } else if (itemJson.getString("name").equals("开票客户")) {
                param.put("value", customerInfo.getCustName());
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
            } else if (itemJson.getString("name").equals("开票主体")) {
                param.put("value", addRedInvoiceApproval.getInvoiceSubject());
            } else if (itemJson.getString("name").equals("申请人")) {
                param.put("value", sysUser.getUserName());
            } else if (itemJson.getString("name").equals("关联蓝票")) {
                List<List<JSONObject>> blueInvoiceDetail = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(queryRelationBlueInvoiceRespVoPage.getRecords())){
                    queryRelationBlueInvoiceRespVoPage.getRecords().forEach(
                            queryRelationBlueInvoiceRespVo -> {
                                List<JSONObject> blueInvoiceDetailJsons = new ArrayList<>();
                                JSONArray children = itemJson.getJSONArray("children");
                                children.forEach(
                                        child -> {
                                            JSONObject childJson = (JSONObject) child;
                                            JSONObject paramChild = new JSONObject();
                                            paramChild.put("id", childJson.getString("id"));
                                            paramChild.put("type", childJson.getString("type"));
                                            if (childJson.getString("name").equals("申请时间")) {
                                                paramChild.put("value", DateUtils.dateTimeToStr(queryRelationBlueInvoiceRespVo.getApplicationTime()));
                                            } else if (childJson.getString("name").equals("开票金额")){
                                                paramChild.put("value", queryRelationBlueInvoiceRespVo.getAmount().toString());
                                            } else if (childJson.getString("name").equals("蓝票编号")){
                                                if (StringUtils.isEmpty(queryRelationBlueInvoiceRespVo.getBlueInvoiceNumber())){
                                                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"蓝票编号为空");
                                                }
                                                paramChild.put("value", queryRelationBlueInvoiceRespVo.getBlueInvoiceNumber());
                                            } else if (childJson.getString("name").equals("红票额度")){
                                                paramChild.put("value", queryRelationBlueInvoiceRespVo.getRemainingRedInvoiceAmount().toString());
                                            } else if (childJson.getString("name").equals("开票主体")){
                                                paramChild.put("value", queryRelationBlueInvoiceRespVo.getInvoiceSubject());
                                            } else if (childJson.getString("name").equals("开票抬头")){
                                                paramChild.put("value", queryRelationBlueInvoiceRespVo.getInvoiceTitle());
                                            }
                                            blueInvoiceDetailJsons.add(paramChild);
                                        }
                                );
                                blueInvoiceDetail.add(blueInvoiceDetailJsons);
                            }
                    );
                }
                param.put("value", blueInvoiceDetail);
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
        redInvoiceApproval.setApprovalCode(approvalInstances.getData());
        return this.updateById(redInvoiceApproval);
    }
    private boolean createBindRelation(String custId, CustomerInvoiceInformatio customerInvoiceInformatio, String invoiceSubject, BigDecimal redInvoiceAmount, Long redInvoiceId) {

        //数据时间节点，取往后的数据
        refundInvoiceTimeNode = org.apache.commons.lang3.StringUtils.isNotBlank(refundInvoiceTimeNode) ? refundInvoiceTimeNode : null;
        // 获取客户打款账户
        CustomerPayAcct customerPayAcct = customerPayAcctMapper.selectOne(new LambdaQueryWrapper<CustomerPayAcct>().eq(CustomerPayAcct::getCustId, custId).eq(CustomerPayAcct::getDeleted, 1).eq(CustomerPayAcct::getBusinessType,"BUSINESS_TO_BUSINESS").eq(CustomerPayAcct::getName, customerInvoiceInformatio.getInvoiceTitle()).last("limit 1"));
        if (customerPayAcct == null){
            log.error("客户打款账户获取失败，custId={},customerInvoiceInformatio.getInvoiceTitle()={}", custId, customerInvoiceInformatio.getInvoiceTitle());
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL.getCode(), "未获取到客户打款账户信息");
        }
        //打款记录对应剩余可退金额
        List<QueryPayRefundAmountRespVo> queryPayRefundAmountRespVoList = customerPayRecordMapper.queryPayRefundAmount(customerPayAcct.getCustId(), customerPayAcct.getName(), invoiceSubject, refundInvoiceTimeNode);
        if (CollectionUtil.isEmpty(queryPayRefundAmountRespVoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "未找到可用扣减的打款记录");
        }
        //打款记录id
        List<String> payRecordIds = queryPayRefundAmountRespVoList.stream().map(QueryPayRefundAmountRespVo::getId).collect(Collectors.toList());
        //打款记录对应的已开票金额
        Map<String, BigDecimal> payInvoiceMap = customerPayInvoiceRelationMapper.selectList(new LambdaQueryWrapper<CustomerPayInvoiceRelation>().in(CustomerPayInvoiceRelation::getPayRecordId, payRecordIds))
                .stream().collect(Collectors.groupingBy(CustomerPayInvoiceRelation::getPayRecordId, Collectors.mapping(x -> x.getAmount(), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        //计算可用打款金额 = 打款金额-已退款-已打款
        queryPayRefundAmountRespVoList.forEach(x -> x.setEnableAmount(x.getPayAmount().subtract(x.getRefundAmount()).subtract(payInvoiceMap.getOrDefault(x.getId(), BigDecimal.ZERO))));

        if (redInvoiceAmount.compareTo(BigDecimal.ZERO) > 0 && CollectionUtil.isEmpty(payInvoiceMap)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "数据异常，没有开票记录却有红票");
        }

        List<CustomerPayRedInvoiceRelation> customerPayRedInvoiceRelationList = new ArrayList<>();

        //开票金额已抵扣的红票金额
        BigDecimal invoiceAmountTotal = BigDecimal.ZERO;
        for (QueryPayRefundAmountRespVo payRefundAmountRespVo : queryPayRefundAmountRespVoList) {
            //处理打款-红票关系
            if (payInvoiceMap.containsKey(payRefundAmountRespVo.getId()) && invoiceAmountTotal.compareTo(redInvoiceAmount) < 0) {
                CustomerPayRedInvoiceRelation customerPayRedInvoiceRelation = new CustomerPayRedInvoiceRelation();
                customerPayRedInvoiceRelation.setPayRecordId(payRefundAmountRespVo.getId());
                customerPayRedInvoiceRelation.setRedInvoiceId(redInvoiceId);

                BigDecimal payInvoiceAmount = payInvoiceMap.get(payRefundAmountRespVo.getId());

                if (invoiceAmountTotal.add(payInvoiceAmount).compareTo(redInvoiceAmount) >= 0) {
                    customerPayRedInvoiceRelation.setAmount(redInvoiceAmount.subtract(invoiceAmountTotal));
                    invoiceAmountTotal = redInvoiceAmount;
                } else {
                    //关联红票金额为已开票金额
                    customerPayRedInvoiceRelation.setAmount(payInvoiceAmount);
                    invoiceAmountTotal = invoiceAmountTotal.add(payInvoiceAmount);
                }
                customerPayRedInvoiceRelationList.add(customerPayRedInvoiceRelation);
            }
        }
        //保存打款-红票关联关系
        if (CollectionUtil.isNotEmpty(customerPayRedInvoiceRelationList)) {
            customerPayRedInvoiceRelationMapper.insert(customerPayRedInvoiceRelationList);
        }
        return true;
    }

    @Override
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 获取审批记录
        LambdaQueryWrapper<RedInvoiceApproval> invoiceApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        invoiceApprovalLambdaQueryWrapper.eq(RedInvoiceApproval::getApprovalCode, approvalCode)
                .eq(RedInvoiceApproval::getDeleted, 1);
        RedInvoiceApproval redInvoiceApproval = this.getOne(invoiceApprovalLambdaQueryWrapper);
        if (redInvoiceApproval == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "巨量红票审批不存在");
        }
        if (ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(redInvoiceApproval.getApprovalStatusCode())){
            // 已审批通过的状态，不可修改
            return true;
        }
        // 为待审批时直接返回
        if (ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(approvalStatus)) {
            return true;
        }
        // 判断审批状态， 当不为审批通过时，删除关联的记录
        if (!ApprovalStatusEnum.APPROVED_APPROVAL.getCode().equals(approvalStatus)) {
            // 删除红票关联的蓝票记录
            redInvoiceBlueInvoiceRelationMapper.delete(new LambdaQueryWrapper<RedInvoiceBlueInvoiceRelation>().eq(RedInvoiceBlueInvoiceRelation::getRedInvoiceId, redInvoiceApproval.getId()));
            // 删除红票和打款关联关系
            customerPayRedInvoiceRelationMapper.delete(new LambdaQueryWrapper<CustomerPayRedInvoiceRelation>().eq(CustomerPayRedInvoiceRelation::getRedInvoiceId, redInvoiceApproval.getId()));
        } else {
            // 获取审批详情，获取红票编号
            Long corporateId = customerInfoMapper.findCustomerCorporateId(redInvoiceApproval.getCustId());
            if (corporateId == null) {
                log.error("获取客户公司信息失败，custId={}", redInvoiceApproval.getCustId());
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
            }
            // 租户token
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            if (!StringUtils.hasLength(tenantAccessToken)) {
                log.error("租户token获取失败，corporateId={}", corporateId);
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
            }
            Result<FeishuApprovalInstanceRespVo> approvalInstance = feishuApprovalFeignService.getApprovalInstance(tenantAccessToken, redInvoiceApproval.getApprovalCode());
            // 获取审批详情
            if (!approvalInstance.getCode().equals("000000") || approvalInstance.getData() == null) {
                log.error("查询飞书开票审批实例失败，tenantAccessToken={},approvalCode={}", tenantAccessToken, redInvoiceApproval.getApprovalCode());
                throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
            }
            JSONArray froms = new JSONArray(approvalInstance.getData().getForm());
            // 便利控件信息，找到
            for (Object from : froms) {
                JSONObject fromJson = (JSONObject) from;
                if (fromJson.getString("name").equals("红票编号")) {
                    redInvoiceApproval.setRedInvoiceNum(fromJson.getString("value"));
                }
            }
        }
        // 判断该笔红票是否关联蓝票，且蓝票为先开后付，未关联打款单，同时蓝票金额等于红票金额，则修改蓝票打款关联状态未已关联
        Long blueInvoiceId = baseMapper.queryBlueInvoiceIdByRedInvoiceId(redInvoiceApproval.getId());
        if (blueInvoiceId != null){
            invoiceApprovalMapper.update(new LambdaUpdateWrapper<InvoiceApproval>().eq(InvoiceApproval::getId, blueInvoiceId).set(InvoiceApproval::getIsRelation, 2));
        }
        redInvoiceApproval.setApprovalStatusCode(approvalStatus);
        redInvoiceApproval.setApprovalTime(new Date());
        redInvoiceApproval.setUpdateTime(new Date());
        return this.updateById(redInvoiceApproval);
    }

    @Override
    public Page<QueryRedInvoiceApprovalRespVo> findRedInvoiceApprovalPage(Long corporateId,String custId, Long invoiceTitleId,
                                                                          String invoiceSubject, String approvalStatusCode,
                                                                          BigDecimal amount, String blueInvoiceNumber,
                                                                          String redInvoiceNum, Long id, String startDay,String endDay,
                                                                          Integer pageIndex, Integer pageSize) {
        Page<QueryRedInvoiceApprovalRespVo> redInvoiceApprovalPage = baseMapper.findRedInvoiceApprovalPage(new Page<>(pageIndex, pageSize), corporateId, custId, invoiceTitleId, invoiceSubject, approvalStatusCode, amount, blueInvoiceNumber, redInvoiceNum, id,startDay, endDay);
        List<QueryRedInvoiceApprovalRespVo> redInvoiceApprovalRespVos = redInvoiceApprovalPage.getRecords();
        for (int i = 0; i < redInvoiceApprovalRespVos.size(); i++) {
            List<RedInvoiceVoucher> redInvoiceVouchers = redInvoiceVoucherMapper.selectList(new LambdaQueryWrapper<RedInvoiceVoucher>().eq(RedInvoiceVoucher::getRedInvoiceId, redInvoiceApprovalPage.getRecords().get(i).getId()));
            if (CollectionUtil.isEmpty(redInvoiceVouchers)){
                continue;
            }
            redInvoiceApprovalPage.getRecords().get(i).setVoucherUrls(redInvoiceVouchers.stream().map(RedInvoiceVoucher::getVoucherUrl).collect(Collectors.toList()));
        }
        return redInvoiceApprovalPage;
    }

    @Override
    public QueryRedInvoiceApprovalDetailRespVo findRedInvoiceApprovalDetail(Long id) {
        QueryRedInvoiceApprovalDetailRespVo queryRedInvoiceApprovalDetailRespVo = baseMapper.findRedInvoiceApprovalDetail(id);
        if (queryRedInvoiceApprovalDetailRespVo != null) {
            List<RedInvoiceVoucher> redInvoiceVouchers = redInvoiceVoucherMapper.selectList(new LambdaQueryWrapper<RedInvoiceVoucher>().eq(RedInvoiceVoucher::getRedInvoiceId, queryRedInvoiceApprovalDetailRespVo.getId()));
            if (CollectionUtil.isNotEmpty(redInvoiceVouchers)){
                queryRedInvoiceApprovalDetailRespVo.setVoucherUrls(redInvoiceVouchers.stream().map(RedInvoiceVoucher::getVoucherUrl).collect(Collectors.toList()));
            }
        }
        return queryRedInvoiceApprovalDetailRespVo;
    }

}
