/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AfterPointApplicationService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AfterPointApplicationPageReqVo;
import com.semple.manager.base.vo.req.AfterPointApplicationReceiveInfoReqVo;
import com.semple.manager.base.vo.req.AfterPointApplicationReqVo;
import com.semple.manager.base.vo.resp.AfterPointApplicationRespVo;
import com.semple.manager.base.vo.resp.AfterPointApplicationTitleSumRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.CommonUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 后返申请 服务实现类
 *
 * @author zengzhewen
 * @since 2025-08-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AfterPointApplicationServiceImpl extends ServiceImpl<AfterPointApplicationMapper, AfterPointApplication> implements AfterPointApplicationService {

    private final CustomerInfoMapper customerInfoMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final RecipientInfoMapper recipientInfoMapper;

    private final AfterPointApplicationReceiveInfoMapper afterPointApplicationReceiveInfoMapper;

    private final RedisUtils redisUtils;

    private final FeishuApprovalFeignService feishuApprovalFeignService;

    private final SysUserMapper sysUserMapper;

    private final ApprovalTemplateMapper approvalTemplateMapper;

    private final PlatformInfoMapper platformsMapper;

    private final ReserveAcctCalculateService reserveAcctCalculateService;

    private final CustomerBillMapper customerBillMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveRecord(AfterPointApplicationReqVo reqVo) {
        if (reqVo.getTotalConsume().compareTo(BigDecimal.ZERO) <= 0 || reqVo.getAfterPolicy().compareTo(BigDecimal.ZERO) <= 0 || reqVo.getAfterAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "金额只能为正数");
        }

        List<String> custIdList = Arrays.asList(reqVo.getCustIds().split(","));
        custIdList = custIdList.stream().filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());

        if (custIdList.size() > 1 && reqVo.getPaymentMethod() == 2) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "多个客户后返同时结算时，结算方式不可选择存入备款");
        }

        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIdList);
        if (!ObjectUtil.equal(custIdList.size(), customerInfoList.size())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "存在客户不存在");
        }

        // 判断打款账户是否存在
        RecipientInfo recipientInfo = recipientInfoMapper.selectOne(new LambdaQueryWrapper<RecipientInfo>().eq(RecipientInfo::getId, reqVo.getPayAccountId()).eq(RecipientInfo::getDeleted, 1));
        if (recipientInfo ==  null){
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "打款账户不存在");
        }
        if (reqVo.getPaymentMethod() == 1) {
            if (CollectionUtil.isEmpty(reqVo.getReceiveInfoList())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款人信息不能为空");
            }
            boolean hasNullFields = CommonUtils.hasNullFields(reqVo.getReceiveInfoList(), Arrays.asList("file", "point"));
            if (hasNullFields) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款人信息存在字段为空");
            }
            reqVo.getReceiveInfoList().forEach(x -> x.setPoint(x.getPoint() != null ? x.getPoint() : BigDecimal.ZERO));
            List<BigDecimal> amountList = reqVo.getReceiveInfoList().stream().flatMap(respVo -> Stream.of(respVo.getAmount(), respVo.getPoint())).distinct().collect(Collectors.toList());
            amountList.forEach(x -> {
                if (x.compareTo(BigDecimal.ZERO) < 0) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "金额、税点只能为正数");
                }
            });
            
            BigDecimal totalAmount = reqVo.getReceiveInfoList().stream().map(AfterPointApplicationReceiveInfoReqVo::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (totalAmount.compareTo(reqVo.getAfterAmount()) > 0) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "收款金额相加不能大于后返金额");
            }
        } else {
            if (StringUtils.isBlank(reqVo.getReserveAcctId())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "资金账户不能为空");
            }
            reqVo.setPoint(reqVo.getPoint() != null ? reqVo.getPoint() : BigDecimal.ZERO);
            if (reqVo.getPoint().compareTo(BigDecimal.ZERO) < 0) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "税点只能为正数");
            }
            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getReserveAcctId());
            if (customerReserveAcct == null || !ObjectUtil.equal(customerInfoList.get(0).getId(), customerReserveAcct.getCustId())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "资金账户不属于当前客户");
            }
        }

        AfterPointApplication afterPointApplication = BeanUtil.copyProperties(reqVo, AfterPointApplication.class);
        afterPointApplication.setId(IdUtil.getSnowflakeNextId());
        afterPointApplication.setPayBankNo(recipientInfo.getBankCardNum());
        afterPointApplication.setPayBankName(recipientInfo.getReceiptName());
        afterPointApplication.setVoucher(reqVo.getFile() != null ? String.join(",", reqVo.getFile().getFileUrls()) : null);
        afterPointApplication.setApprovalCode(null);
        afterPointApplication.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        afterPointApplication.setCreateBy(reqVo.getUserId());
        baseMapper.insert(afterPointApplication);

        if (reqVo.getPaymentMethod() == 1) {
            List<AfterPointApplicationReceiveInfo> receiveInfos = reqVo.getReceiveInfoList().stream().map(x -> {
                AfterPointApplicationReceiveInfo afterPointApplicationReceiveInfo = BeanUtil.copyProperties(x, AfterPointApplicationReceiveInfo.class);
                afterPointApplicationReceiveInfo.setRelationId(afterPointApplication.getId());
                afterPointApplicationReceiveInfo.setInvoiceUrl(x.getFile() != null ? String.join(",", x.getFile().getFileUrls()) : null);
                return afterPointApplicationReceiveInfo;
            }).collect(Collectors.toList());

            afterPointApplicationReceiveInfoMapper.insert(receiveInfos);
        }

        //发起飞书审批
        String approvalCode = this.buildApproval(reqVo, recipientInfo,26);
        afterPointApplication.setApprovalCode(approvalCode);
        return baseMapper.updateById(afterPointApplication) > 0;
    }

    /**
     * 构建飞书审批
     * @return
     */
    public String buildApproval(AfterPointApplicationReqVo reqVo, RecipientInfo recipientInfo, Integer approvalType) {
        // 判断审批模版是否存在
        LambdaQueryWrapper<ApprovalTemplate> rebateTypeLambdaQueryWrapper = new LambdaQueryWrapper<>();
        rebateTypeLambdaQueryWrapper.eq(ApprovalTemplate::getCorporateId, reqVo.getCorporateId())
                .eq(ApprovalTemplate::getApprovalTypeId, approvalType);
        ApprovalTemplate approvalTemplate = approvalTemplateMapper.selectOne(rebateTypeLambdaQueryWrapper);
        if (approvalTemplate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批类型模版不存在");
        }

        //调用飞书提交审批
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, reqVo.getCorporateId()));
        if (!org.springframework.util.StringUtils.hasLength(tenantAccessToken)) {
            log.error("租户token获取失败，corporateId={}", reqVo.getCorporateId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        // 获取用户的openid
        SysUser sysUser = sysUserMapper.selectById(reqVo.getUserId());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", reqVo.getUserId());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }
        //客户
        List<String> custIds = Arrays.asList(reqVo.getCustIds().split(","));
        custIds = custIds.stream().filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        String custNames = customerInfoMapper.selectBatchIds(custIds).stream().map(CustomerInfo::getCustName).collect(Collectors.joining(","));

        //平台
        PlatformInfo platformInfo = platformsMapper.selectById(reqVo.getPlatformId());

        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 组装审批实例创建参数
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            org.json.JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("基础信息")) {
                int fixedLength = "所属平台".length();
                StringBuilder sb = new StringBuilder();
                sb.append(CommonUtils.alignWithFixedText(fixedLength, "申请人")).append("：").append(sysUser.getUserName());
                sb.append("\n\n");
                sb.append("结算周期：").append(reqVo.getSettlementStartDay() + "至" + reqVo.getSettlementEndDay());
                sb.append("\n\n");
                sb.append("所属客户：").append(custNames);
                sb.append("\n\n");
                sb.append("合计消耗：").append(reqVo.getTotalConsume().toPlainString());
                sb.append("\n\n");
                sb.append("后返政策：").append(reqVo.getAfterPolicy().toPlainString());
                sb.append("\n\n");
                sb.append("后返金额：").append(reqVo.getAfterAmount().toPlainString());

                param.put("value", sb.toString());
            } else if (itemJson.getString("name").equals("所属平台")) {
                param.put("value", platformInfo.getId());
            } else if (itemJson.getString("name").equals("打款账户")) {
                param.put("value", recipientInfo.getComToken());
            } else if (itemJson.getString("name").equals("相关凭证")) {
                if (reqVo.getFile() == null) {
                    param.put("value", Collections.EMPTY_LIST);
                } else {
                    param.put("value", reqVo.getFile().getFileCodes());
                }
            } else if (itemJson.getString("name").equals("备注")) {
                param.put("value", reqVo.getRemark());
            } else if (itemJson.getString("name").equals("结算方式")) {
                param.put("value", reqVo.getPaymentMethod() == 1 ? "直接打款" : "存入备款");
            } else if (itemJson.getString("name").equals("收款人信息") && reqVo.getPaymentMethod() == 1) {
                List<List<JSONObject>> list = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(reqVo.getReceiveInfoList())) {
                    reqVo.getReceiveInfoList().forEach(
                            receiveInfo -> {
                                List<JSONObject> detailJsons = new ArrayList<>();
                                JSONArray children = itemJson.getJSONArray("children");
                                children.forEach(
                                        child -> {
                                            JSONObject childJson = (JSONObject) child;
                                            JSONObject paramChild = new JSONObject();
                                            paramChild.put("id", childJson.getString("id"));
                                            paramChild.put("type", childJson.getString("type"));
                                            if (childJson.getString("name").equals("收款人")) {
                                                paramChild.put("value", receiveInfo.getReceiptName());
                                            } else if (childJson.getString("name").equals("收款账号")) {
                                                paramChild.put("value", receiveInfo.getBankCardNum());
                                            } else if (childJson.getString("name").equals("开户银行")) {
                                                paramChild.put("value", receiveInfo.getOpeningBank());
                                            } else if (childJson.getString("name").equals("收款金额")) {
                                                paramChild.put("value", receiveInfo.getAmount().toPlainString());
                                            } else if (childJson.getString("name").equals("税点")) {
                                                paramChild.put("value", receiveInfo.getPoint().toPlainString());
                                            } else if (childJson.getString("name").equals("实际应收")) {
                                                paramChild.put("value", this.calculateActualAmount(receiveInfo.getAmount(), receiveInfo.getPoint()).toPlainString());
                                            } else if (childJson.getString("name").equals("发票")) {
                                                if (receiveInfo.getFile() == null) {
                                                    paramChild.put("value", Collections.EMPTY_LIST);
                                                } else {
                                                    paramChild.put("value", receiveInfo.getFile().getFileCodes());
                                                }
                                            }
                                            detailJsons.add(paramChild);
                                        }
                                );
                                list.add(detailJsons);
                            }
                    );
                }
                param.put("value", list);
            } else if (itemJson.getString("name").equals("收款信息") && reqVo.getPaymentMethod() == 2) {
                StringBuilder sb = new StringBuilder();
                int fixedLength = "备款账户".length();
                CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(reqVo.getReserveAcctId());
                sb.append("备款账户：").append(customerReserveAcct.getName());
                sb.append("\n\n");
                sb.append("存入金额：").append(reqVo.getAfterAmount().toPlainString());
                sb.append("\n\n");
                sb.append(CommonUtils.alignWithFixedText(fixedLength, "税点")).append("：").append(reqVo.getPoint().toPlainString());
                sb.append("\n\n");
                sb.append("实际应收：").append(this.calculateActualAmount(reqVo.getAfterAmount(), reqVo.getPoint()).toPlainString());
                param.put("value", sb.toString());
            } else {
                return;
            }
            formDataList.add(param);
        });
        CreateApprovalInstancesReqVo createApprovalInstancesReqVo = new CreateApprovalInstancesReqVo();
        createApprovalInstancesReqVo.setTenantAccessToken(tenantAccessToken);
        createApprovalInstancesReqVo.setApprovalCode(approvalTemplate.getTemplateCode());
        createApprovalInstancesReqVo.setCreateUserId(sysUser.getOpenUserId());
        createApprovalInstancesReqVo.setFrom(formDataList.toString());
//        log.info("飞书审批：{}", JSONUtil.toJsonStr(createApprovalInstancesReqVo));
        Result<String> approvalInstances = feishuApprovalFeignService.createApprovalInstances(createApprovalInstancesReqVo);
        if (!approvalInstances.getCode().equals("000000") || !org.springframework.util.StringUtils.hasLength(approvalInstances.getData())) {
            log.error("飞书创建审批实例失败，tenantAccessToken={},approvalTemplateCode={},sysUserOpenUserId={},formDataList={}", tenantAccessToken, approvalTemplate.getTemplateCode(), sysUser.getOpenUserId(), formDataList);
            throw new BaseServiceException(ExceptionEnum.APPROVAL_INSTANCE_CREATE_FAIL);
        }

        return approvalInstances.getData();
    }

    @Override
    public Page<AfterPointApplicationRespVo> pageList(AfterPointApplicationPageReqVo reqVo) {
        reqVo.setStartTime(StringUtils.isNotBlank(reqVo.getStartTime()) ? reqVo.getStartTime() : null);
        reqVo.setEndTime(StringUtils.isNotBlank(reqVo.getEndTime()) ? reqVo.getEndTime() : null);
        Page<AfterPointApplication> pageList = baseMapper.pageList(new Page<>(reqVo.getPageIndex(), reqVo.getPageSize()), reqVo);
        if (CollectionUtil.isEmpty(pageList.getRecords())) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        List<AfterPointApplicationRespVo> list = BeanUtil.copyToList(pageList.getRecords(), AfterPointApplicationRespVo.class);
        this.fillInfo(list);

        Page<AfterPointApplicationRespVo> retPage = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        retPage.setTotal(pageList.getTotal());
        retPage.setRecords(list);
        return retPage;
    }

    @Override
    public AfterPointApplicationTitleSumRespVo queryPageTitleSum(AfterPointApplicationPageReqVo reqVo) {
        AfterPointApplicationTitleSumRespVo afterPointApplicationTitleSumRespVo = new AfterPointApplicationTitleSumRespVo();
        afterPointApplicationTitleSumRespVo.setPendingRebateAmount(BigDecimal.ZERO);
        afterPointApplicationTitleSumRespVo.setRebatedAmount(BigDecimal.ZERO);
        String approvalStatus = reqVo.getApprovalStatusCode();
        if (StringUtils.isEmpty(approvalStatus)|| approvalStatus.equals(ApprovalStatusEnum.APPROVED_APPROVAL.getCode())){
            reqVo.setApprovalStatusCode(ApprovalStatusEnum.APPROVED_APPROVAL.getCode());
            afterPointApplicationTitleSumRespVo.setRebatedAmount(baseMapper.sumAmount(reqVo));
        }
        if (StringUtils.isEmpty(approvalStatus)|| approvalStatus.equals(ApprovalStatusEnum.PENDING_APPROVAL.getCode())){
            reqVo.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
            afterPointApplicationTitleSumRespVo.setPendingRebateAmount(baseMapper.sumAmount(reqVo));
        }
        return afterPointApplicationTitleSumRespVo;
    }

    /**
     * 填充信息
     * @param list
     */
    public void fillInfo(List<AfterPointApplicationRespVo> list) {
        List<String> platformId = list.stream().map(AfterPointApplicationRespVo::getPlatformId).distinct().collect(Collectors.toList());
        Map<String, String> platformMap = platformsMapper.selectBatchIds(platformId).stream().collect(Collectors.toMap(PlatformInfo::getId, PlatformInfo::getPlatformName));

        List<String> custIds = list.stream().map(x -> Arrays.asList(x.getCustIds().split(","))).flatMap(List::stream).distinct().collect(Collectors.toList());
        Map<String, String> custMap = customerInfoMapper.selectBatchIds(custIds).stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));

        List<String> userIds = list.stream().map(AfterPointApplicationRespVo::getCreateBy).distinct().collect(Collectors.toList());
        Map<String, String> userMap = sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        list.forEach(x -> {
            x.setApprovalStatusStr(ApprovalStatusEnum.getByCode(x.getApprovalStatusCode()).getValue());
            x.setPlatformName(platformMap.get(x.getPlatformId()));
            List<String> custIdList = Arrays.asList(x.getCustIds().split(","));
            String customerNames = custIdList.stream().map(c -> custMap.get(c)).collect(Collectors.joining(","));
            x.setCustomerNames(customerNames);
            x.setSettlementDay(x.getSettlementStartDay() + "至" + x.getSettlementEndDay());
            x.setPaymentMethodStr(x.getPaymentMethod() == 1 ? "直接打款" : "存入备款");
            x.setCreateName(userMap.get(x.getCreateBy()));
            x.setCreateTimeStr(DateUtil.formatDateTime(x.getCreateTime()));
        });
    }

    @Override
    public AfterPointApplicationRespVo detail(Long id) {
        AfterPointApplication pointApplication = this.getById(id);
        if (pointApplication == null) {
            return null;
        }

        AfterPointApplicationRespVo afterPointApplicationRespVo = BeanUtil.copyProperties(pointApplication, AfterPointApplicationRespVo.class);
        List<AfterPointApplicationRespVo> list = new ArrayList<AfterPointApplicationRespVo>() {{
            add(afterPointApplicationRespVo);
        }};
        this.fillInfo(list);

        AfterPointApplicationRespVo respVo = list.get(0);
        if (respVo.getPaymentMethod() == 1) {
            List<AfterPointApplicationReceiveInfo> receiveInfos = afterPointApplicationReceiveInfoMapper.selectList(new LambdaQueryWrapper<AfterPointApplicationReceiveInfo>()
                    .eq(AfterPointApplicationReceiveInfo::getRelationId, id));

            List<AfterPointApplicationRespVo.PaymentByReception> paymentByReceptionList = BeanUtil.copyToList(receiveInfos, AfterPointApplicationRespVo.PaymentByReception.class);
            paymentByReceptionList.forEach(x -> x.setActualAmount(calculateActualAmount(x.getAmount(), x.getPoint())));
            respVo.setPaymentByReceptionList(paymentByReceptionList);
        } else {
            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(respVo.getReserveAcctId());
            AfterPointApplicationRespVo.PaymentByReserve paymentByReserve = new AfterPointApplicationRespVo.PaymentByReserve();
            paymentByReserve.setReserveAcctName(customerReserveAcct != null ? customerReserveAcct.getName() : null);
            paymentByReserve.setPayAmount(respVo.getAfterAmount());
            paymentByReserve.setPoint(respVo.getPoint());
            paymentByReserve.setActualAmount(calculateActualAmount(respVo.getAfterAmount(), respVo.getPoint()));
            respVo.setPaymentByReserve(paymentByReserve);
        }

        return respVo;
    }

    /**
     * 计算实收金额 金额*(1-税点/100)
     * @param amount
     * @return
     */
    public BigDecimal calculateActualAmount(BigDecimal amount, BigDecimal point) {
        return amount.multiply(new BigDecimal("1").subtract(point.divide(new BigDecimal("100"))));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        // 判断审批是存在
        AfterPointApplication afterPointApplication = baseMapper.selectOne(new LambdaQueryWrapper<AfterPointApplication>()
                .eq(AfterPointApplication::getApprovalCode, approvalCode)
                .eq(AfterPointApplication::getApprovalStatusCode, ApprovalStatusEnum.PENDING_APPROVAL));
        if (afterPointApplication == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        afterPointApplication.setApprovalStatusCode(approvalStatus);
        afterPointApplication.setApprovalTime(new Date());

        ApprovalStatusEnum approvalStatusEnum = ApprovalStatusEnum.getByCode(approvalStatus);
        if (approvalStatusEnum.ordinal() > ApprovalStatusEnum.CANCELED_APPROVAL.ordinal()) {
            //没有这几种状态 直接返回成功
            return true;
        }
        if (approvalStatus.equals(ApprovalStatusEnum.PENDING_APPROVAL)) {
            return true;
        }

        //审核通过+资金结算
        if (approvalStatusEnum == ApprovalStatusEnum.APPROVED_APPROVAL && afterPointApplication.getPaymentMethod() == 2) {

            BigDecimal amount = calculateActualAmount(afterPointApplication.getAfterAmount(), afterPointApplication.getPoint());
            reserveAcctCalculateService.incrTotalAmount(afterPointApplication.getReserveAcctId(), amount, afterPointApplication.getId().toString(), ReserveTranType.RETURN_INCRE.getCode());
            //保存账单信息
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(afterPointApplication.getCustIds());
            customerBill.setTranAmount(amount);
            customerBill.setTruthAmount(amount);
            customerBill.setTranId(afterPointApplication.getId().toString());
            customerBill.setReserveFundId(afterPointApplication.getReserveAcctId());
            customerBill.setTranContent(BillType.RETURN_INCRE.getDesc());
            customerBill.setTranCode(BillType.RETURN_INCRE.getCode());
            customerBill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
            customerBill.setTranTime(new Date());
            customerBillMapper.insert(customerBill);
        }
        //变更审批状态
        return baseMapper.updateById(afterPointApplication) > 0;
    }
}
