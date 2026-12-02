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
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AgentGroupInfoService;
import com.semple.manager.base.service.ocean.AgentReserveAcctCalculateService;
import com.semple.manager.base.service.ocean.CustomerGroupInfoService;
import com.semple.manager.base.service.ocean.CustomerPayRecordSecondaryService;
import com.semple.manager.base.service.ocean.LianshanTosService;
import com.semple.manager.base.utils.TextFixedTextUtils;
import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryAmountRespVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryRespVo;
import com.semple.manager.base.vo.resp.GetAgentGroupInfoRespVo;
import com.semple.manager.base.vo.resp.GetCustGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryWechatXbotRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.out.vo.req.CreateApprovalInstancesReqVo;
import com.semple.manager.out.vo.resp.FeishuApprovalInstanceRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 二代_对公打款记录 服务实现类
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerPayRecordSecondaryServiceImpl extends ServiceImpl<CustomerPayRecordSecondaryMapper, CustomerPayRecordSecondary> implements CustomerPayRecordSecondaryService {

    private final RecipientInfoSecondaryMapper recipientInfoSecondaryMapper;

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerInfoMapper customerInfoMapper;

    private final AgentInfoMapper agentInfoMapper;

    private final SysUserMapper sysUserMapper;

    private final SysDeptMapper sysDeptMapper;

    private final ReserveAcctCalculateServiceImpl reserveAcctCalculateService;

    private final RedisUtils redisUtils;

    private final AgentReserveAcctMapper agentReserveAcctMapper;

    private final ApprovalTemplateMapper approvalTemplateMapper;

    private final FeishuApprovalFeignService feishuApprovalFeignService;

    private final AgentReserveAcctCalculateService agentReserveAcctCalculateService;

    private final CustomerGroupInfoService customerGroupInfoService;

    private final AgentGroupInfoService agentGroupInfoService;

    private final WechatMsgTemplateUtil wechatMsgTemplateUtil;


    private final WechatXbotMapper wechatXbotMapper;

    private final LianshanTosService lianshanTosService;

    /**
     * 保存二代对公补录记录并发起飞书审批。
     *
     * @param param 补录信息及当前公司、申请人信息
     * @return 审批实例和打款记录更新成功时返回真
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveRecord(CustomerPayRecordSecondaryReqVo param) {
        if ((param.getPayAttribute() == 1 && StringUtils.isBlank(param.getCustId()))
                || (param.getPayAttribute() == 2 && param.getAgentId() == null)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "业务属性不能为空");
        }
        if (param.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "金额不能为负数");
        }
        if (param.getReceivedTime().after(new Date())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "打款时间不能大于当前时间");
        }

        //判断收款账户是否正确
        List<RecipientInfoSecondary> infoSecondaryList = recipientInfoSecondaryMapper.selectList(new LambdaQueryWrapper<RecipientInfoSecondary>()
                .eq(RecipientInfoSecondary::getReceiptName,param.getReceiptName().trim())
                .eq(RecipientInfoSecondary::getBankNo,param.getBankNo()).eq(RecipientInfoSecondary::getCorporateId,param.getCorporateId()));
        if(!CollectionUtil.isEmpty(infoSecondaryList)){
            //throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "收款账户不存在");
            RecipientInfoSecondary  infoSecondary = infoSecondaryList.get(0);
            param.setRecipientId(infoSecondary.getId());
        }

        //判断收款账户是否正确
        AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>().eq(AgentReserveAcct::getAgentId, param.getAgentId()));
        if (agentReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金账户不存在");
        }

        String reserveAcctId = null;
        if (param.getPayAttribute() == 1) {
            CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(new LambdaQueryWrapper<CustomerReserveAcct>()
                    .eq(CustomerReserveAcct::getCustId, param.getCustId())
                    .eq(CustomerReserveAcct::getBusinessType, BaseConstant.BUSINESS_TYPE_BUSINESS));
            if (customerReserveAcct == null) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户资金账户不存在");
            }
            reserveAcctId = customerReserveAcct.getId();
            //如果是退款时 需要判断当前客户的备款金额是否足够扣除本次交易金额
            if(param.getBusinessType()==2){
                GetReserveAmoutRespVo getReserveAmoutRespVo = reserveAcctCalculateService.getActualEffectiveAmount(reserveAcctId);
                if(getReserveAmoutRespVo.getAvailableAmout().compareTo(param.getPayAmount()) < 0){
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"资金账户余额不足");
                }

            }
        } else {
            reserveAcctId = agentReserveAcct.getId();
        }

        CustomerPayRecordSecondary customerPayRecordSecondary = BeanUtil.copyProperties(param, CustomerPayRecordSecondary.class);
        customerPayRecordSecondary.setReserveFundId(reserveAcctId);
        customerPayRecordSecondary.setApprovalStatusCode(ApprovalStatusEnum.PENDING_APPROVAL.getCode());
        customerPayRecordSecondary.setPayScreenshot((param.getFile() != null && param.getFile().getFileUrls() != null && param.getFile().getFileUrls().length > 0) ? JSONUtil.toJsonStr(Arrays.asList(param.getFile().getFileUrls())) : "[]");
        baseMapper.insert(customerPayRecordSecondary);
        if(param.getBusinessType()==2&&param.getPayAttribute()==1){
            //若是端口退款客户，则冻结客户资金账户金额
            reserveAcctCalculateService.toFrozen(reserveAcctId,param.getPayAmount(),customerPayRecordSecondary.getId().toString(),ReserveTranType.DK_REFUND.getCode(),Boolean.TRUE);
        }
        //发起飞书审批
        String approvalCode = this.buildApproval(param, 38);
        customerPayRecordSecondary.setApprovalCode(approvalCode);
        return baseMapper.updateById(customerPayRecordSecondary) > 0;
    }

    /**
     * 根据公司的审批模板创建二代对公补录审批实例。
     *
     * @param reqVo        补录信息及申请人信息
     * @param approvalType 审批类型编号
     * @return 飞书审批实例编号
     */
    public String buildApproval(CustomerPayRecordSecondaryReqVo reqVo, Integer approvalType) {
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
        SysUser sysUser = sysUserMapper.selectById(reqVo.getCreateBy());
        if (sysUser == null) {
            log.error("申请人用户信息获取失败，applicantId={}", reqVo.getCreateBy());
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR);
        }

        JSONArray from = new JSONArray(approvalTemplate.getForm());
        // 组装审批实例创建参数
        List<JSONObject> formDataList = new ArrayList<>();
        from.forEach(item -> {
            JSONObject itemJson = (JSONObject) item;
            JSONObject param = new JSONObject();
            param.put("id", itemJson.getString("id"));
            param.put("type", itemJson.getString("type"));
            if (itemJson.getString("name").equals("认领信息")) {
                int fixedLength = 0;
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "业务类型")).append("：").append(reqVo.getBusinessType() == 1 ? "打款" : "退款");
                sbMsg.append("\n\n");
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "业务属性")).append("：").append(reqVo.getPayAttribute() == 1 ? "客户打款" : "代理商打款");
                sbMsg.append("\n\n");
                if (reqVo.getPayAttribute() == 1) {
                    CustomerInfo customerInfo = customerInfoMapper.selectById(reqVo.getCustId());
                    sbMsg.append("所属客户").append("：").append(customerInfo.getCustName());
                    fixedLength = "所属客户".length();
                    sbMsg.append("\n\n");
                }
                AgentInfo agentInfo = agentInfoMapper.selectById(reqVo.getAgentId());
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "所属代理商")).append("：").append(agentInfo!=null?agentInfo.getAgentName():"");
                sbMsg.append("\n\n");
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "打款账户")).append("：").append(reqVo.getPayAcctName());
                sbMsg.append("\n\n");
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "打款账号")).append("：").append(StringUtils.defaultIfBlank(reqVo.getPayAcctNo(), ""));
                sbMsg.append("\n\n");
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "交易时间")).append("：").append(DateUtil.formatDateTime(reqVo.getReceivedTime()));
                sbMsg.append("\n\n");
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "交易金额")).append("：").append(reqVo.getPayAmount().toPlainString());
                sbMsg.append("\n\n");
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "收款账户")).append("：").append(reqVo.getReceiptName());
                sbMsg.append("\n\n");
                sbMsg.append(TextFixedTextUtils.alignWithFixedText(fixedLength, "收款账号")).append("：").append(reqVo.getBankNo());
                sbMsg.append("\n\n");

                param.put("value", sbMsg.toString());
            } else if (itemJson.getString("name").equals("打款凭证")) {
                if (reqVo.getFile() == null) {
                    param.put("value", Collections.EMPTY_LIST);
                } else {
                    param.put("value", reqVo.getFile().getFileCodes());
                }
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


    /**
     * 分页查询当前权限范围内的二代对公打款记录，并补充客户及账户名称。
     *
     * @param param 分页、筛选及公司条件
     * @return 包含客户、负责人和资金账户名称的分页记录
     */
    @Override
    public Page<CustomerPayRecordSecondaryRespVo> pageList(CustomerPayRecordSecondaryPageReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);

        Page<CustomerPayRecordSecondaryRespVo> respVoPage = baseMapper.pageList(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
            return respVoPage;
        }

        //代理商
        List<Long> agentIdList = respVoPage.getRecords().stream().flatMap(respVo -> Stream.of(respVo.getAgentId(), respVo.getPayAgentId())).distinct().collect(Collectors.toList());
        Map<Long, String> agentMap = agentInfoMapper.selectBatchIds(agentIdList).stream().collect(Collectors.toMap(AgentInfo::getId, AgentInfo::getAgentName));

        //客户
        List<String> custIdList = respVoPage.getRecords().stream().map(CustomerPayRecordSecondaryRespVo::getCustId).distinct().collect(Collectors.toList());
        List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIdList);
        Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

        //客户负责人
        List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).collect(Collectors.toList());

        //资金账户
        List<String> reserveFundIdList = respVoPage.getRecords().stream().map(CustomerPayRecordSecondaryRespVo::getReserveFundId).distinct().collect(Collectors.toList());
        Map<String, String> customerReserveAcctMap = customerReserveAcctMapper.queryByIds(reserveFundIdList).stream().collect(Collectors.toMap(CustomerReserveAcct::getId, CustomerReserveAcct::getName));

        //代理商资金账户
        Map<String, String> agentReserveAcctMap = agentReserveAcctMapper.selectBatchIds(reserveFundIdList).stream().collect(Collectors.toMap(AgentReserveAcct::getId, AgentReserveAcct::getName));

        //认领人
        List<String> userIdList = respVoPage.getRecords().stream().map(CustomerPayRecordSecondaryRespVo::getCreateBy).distinct().collect(Collectors.toList());
        userIdList.addAll(responsIds);
        userIdList = userIdList.stream().distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = sysUserMapper.selectBatchIds(userIdList);
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
        Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

        //负责人部门
        List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
        Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectBatchIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

        respVoPage.getRecords().forEach(x -> {
            x.setAgentName(agentMap.get(x.getAgentId()));
            x.setCreateName(userMap.get(x.getCreateBy()));
            x.setResponseId(custResponseMap.get(x.getCustId()));
            x.setResponseName(userMap.get(x.getResponseId()));
            x.setDeptId(userDeptMap.get(x.getResponseId()));
            x.setDeptName(deptMap.get(x.getDeptId()));
            x.setCustName(custMap.get(x.getCustId()));
            x.setPayAgentName(agentMap.get(x.getPayAgentId()));
            x.setReserveFundName(x.getPayAttribute() == 1 ? customerReserveAcctMap.get(x.getReserveFundId()) : agentReserveAcctMap.get(x.getReserveFundId()));
            x.setShowName(x.getPayAttribute() == 1 ? x.getCustName() : x.getPayAgentName());
        });

        return respVoPage;
    }

    /**
     * 统计当前权限范围内的二代对公打款金额。
     *
     * @param param 筛选及公司条件
     * @return 保留两位小数的金额合计；无记录时返回零
     */
    @Override
    public CustomerPayRecordSecondaryAmountRespVo statisticalAmount(CustomerPayRecordSecondaryPageReqVo param) {
        param.setStartTime(StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);

        CustomerPayRecordSecondaryAmountRespVo amountRespVo = baseMapper.statisticalAmount(param);
        if (amountRespVo == null) {
            amountRespVo = new CustomerPayRecordSecondaryAmountRespVo();
        }
        amountRespVo.setPayAmount(amountRespVo.getPayAmount() != null
                ? amountRespVo.getPayAmount().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2));
        amountRespVo.setRefundAmount(amountRespVo.getRefundAmount() != null
                ? amountRespVo.getRefundAmount().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2));
        return amountRespVo;
    }

    /**
     * 在同一事务内锁定审批记录、完成入账并更新状态，成功提交后再推送群通知。
     * 重复或已结束审批的回调直接返回成功，避免回调重试造成重复入账。
     *
     * @param approvalCode   飞书审批实例编号
     * @param approvalStatus 飞书审批状态编码
     * @return 已处理或无需重复处理时返回真；处理失败抛出异常并回滚
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateApprovalStatus(String approvalCode, String approvalStatus) {
        ApprovalStatusEnum approvalStatusEnum = ApprovalStatusEnum.getByCode(approvalStatus);
        if (StringUtils.isBlank(approvalCode) || approvalStatusEnum == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "审批编号或状态有误");
        }
        if (approvalStatusEnum == ApprovalStatusEnum.PENDING_APPROVAL
                || approvalStatusEnum.ordinal() > ApprovalStatusEnum.CANCELED_APPROVAL.ordinal()) {
            return true;
        }

        // 数据库行锁持有至事务完成，后到的回调读取已提交的审批状态。
        CustomerPayRecordSecondary customerPayRecordSecondary = baseMapper.selectByApprovalCodeForUpdate(approvalCode);
        if (customerPayRecordSecondary == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "审批不存在");
        }
        if (!ApprovalStatusEnum.PENDING_APPROVAL.getCode().equals(customerPayRecordSecondary.getApprovalStatusCode())) {
            log.info("二代对公打款补录审批已处理，忽略回调，payRecordId={}, currentStatus={}, callbackStatus={}",
                    customerPayRecordSecondary.getId(), customerPayRecordSecondary.getApprovalStatusCode(), approvalStatus);
            return true;
        }

        BigDecimal custReserveAmount = null;
        BigDecimal agentReserveAmount = null;

        //审核通过 资金账户加钱
        if (approvalStatusEnum == ApprovalStatusEnum.APPROVED_APPROVAL) {
            //如果业务类型是打款
            if(customerPayRecordSecondary.getBusinessType()==1) {
                String tranType = customerPayRecordSecondary.getPayAttribute() == 1 ? ReserveTranType.CUST_PAY.getCode() : ReserveTranType.COMPANY_PAY.getCode();
                if (customerPayRecordSecondary.getPayAttribute() == 1) {
                    //客户打款时，需要同时给客户|代理商资金账户加钱
                    CustomerReserveAcct customerReserveAcct = reserveAcctCalculateService.incrTotalAmount(customerPayRecordSecondary.getReserveFundId(), customerPayRecordSecondary.getPayAmount(), customerPayRecordSecondary.getId().toString(), tranType);
                    if (customerReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户资金入账失败");
                    }
                    custReserveAmount = customerReserveAcct.getReserveAmount();

                    //查询代理商资金账户
                    AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>().eq(AgentReserveAcct::getAgentId, customerPayRecordSecondary.getAgentId()));
                    if (agentReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "代理商资金账户不存在");
                    }

                    AgentReserveAcct updatedAgent = agentReserveAcctCalculateService.incrTotalAmount(agentReserveAcct.getId(), customerPayRecordSecondary.getPayAmount(), customerPayRecordSecondary.getId().toString(), tranType, null);
                    if (updatedAgent == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金入账失败");
                    }
                    agentReserveAmount = updatedAgent.getReserveAmount();
                } else {

                    //代理商打款时，只需要给代理商资金账户加钱
                    AgentReserveAcct updatedAgent = agentReserveAcctCalculateService.incrTotalAmount(customerPayRecordSecondary.getReserveFundId(), customerPayRecordSecondary.getPayAmount(), customerPayRecordSecondary.getId().toString(), tranType, null);
                    if (updatedAgent == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金入账失败");
                    }
                    agentReserveAmount = updatedAgent.getReserveAmount();
                }
            }else{
                String tranType = customerPayRecordSecondary.getPayAttribute() == 1 ? ReserveTranType.DK_REFUND.getCode() : ReserveTranType.DK_COMPANY_REFUND.getCode();
                if (customerPayRecordSecondary.getPayAttribute() == 1) {
                    CustomerReserveAcct customerReserveAcct = reserveAcctCalculateService.reduceTotalAmount(customerPayRecordSecondary.getReserveFundId(),customerPayRecordSecondary.getPayAmount(),customerPayRecordSecondary.getId().toString(), tranType,Boolean.TRUE);
                    if (customerReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "客户资金入账失败");
                    }
                    custReserveAmount = customerReserveAcct.getReserveAmount();

                    //查询代理商资金账户
                    AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectOne(new LambdaQueryWrapper<AgentReserveAcct>().eq(AgentReserveAcct::getAgentId, customerPayRecordSecondary.getAgentId()));
                    if (agentReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "代理商资金账户不存在");
                    }

                    AgentReserveAcct updatedAgent = agentReserveAcctCalculateService.reduceTotalAmount(agentReserveAcct.getId(), customerPayRecordSecondary.getPayAmount(), customerPayRecordSecondary.getId().toString(), tranType, null);
                    if (updatedAgent == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金入账失败");
                    }
                    agentReserveAmount = updatedAgent.getReserveAmount();
                }else{
                    //代理商退款时，只需要给代理商资金账户加钱
                    AgentReserveAcct updatedAgent = agentReserveAcctCalculateService.reduceTotalAmount(customerPayRecordSecondary.getReserveFundId(), customerPayRecordSecondary.getPayAmount(), customerPayRecordSecondary.getId().toString(), tranType, null);
                    if (updatedAgent == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金入账失败");
                    }
                    agentReserveAmount = updatedAgent.getReserveAmount();
                }
            }
        }

        int updated = baseMapper.update(new LambdaUpdateWrapper<CustomerPayRecordSecondary>()
                .eq(CustomerPayRecordSecondary::getId, customerPayRecordSecondary.getId())
                .eq(CustomerPayRecordSecondary::getApprovalStatusCode, ApprovalStatusEnum.PENDING_APPROVAL.getCode())
                .set(CustomerPayRecordSecondary::getApprovalStatusCode, approvalStatus)
                .set(CustomerPayRecordSecondary::getApprovalTime, new Date()));
        if (updated != 1) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "审批状态更新失败");
        }
        if (approvalStatusEnum == ApprovalStatusEnum.APPROVED_APPROVAL) {
            registerPayRecordGroupNotice(customerPayRecordSecondary, custReserveAmount, agentReserveAmount,customerPayRecordSecondary.getPayScreenshot(),customerPayRecordSecondary.getBusinessType());
        }
        return true;
    }

    /**
     * 注册事务提交后的通知，回滚时不发送，通知异常不改变已经提交的入账结果。
     *
     * @param record             打款记录
     * @param custReserveAmount  客户入账后的备款余额
     * @param agentReserveAmount 代理商入账后的备款余额
     */
    private void registerPayRecordGroupNotice(CustomerPayRecordSecondary record, BigDecimal custReserveAmount,
                                            BigDecimal agentReserveAmount,String payScreenshot,Integer bussinessType) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    String effectiveScreenshot = payScreenshot;
                    if (isEmptyScreenshot(effectiveScreenshot)) {
                        // 提交时未传凭证：尝试从飞书审批实例补全；失败降级为仅文字通知，不影响已提交入账
                        try {
                            effectiveScreenshot = resolveFeishuVoucher(record);
                        } catch (Exception e) {
                            log.error("二代对公打款补录飞书凭证补全失败，降级仅发送文字通知，payRecordId={}", record.getId(), e);
                            effectiveScreenshot = "[]";
                        }
                    }
                    sendPayRecordGroupNotice(record, custReserveAmount, agentReserveAmount, effectiveScreenshot, bussinessType);
                } catch (Exception e) {
                    log.error("二代对公打款补录提交后推送群通知异常，payRecordId={}", record.getId(), e);
                }
            }
        });
    }

    /**
     * 判断提交时是否未上传交易凭证（空串、null 或空 JSON 数组）。
     *
     * @param payScreenshot 凭证地址 JSON 数组串
     * @return 无凭证时返回真
     */
    private boolean isEmptyScreenshot(String payScreenshot) {
        if (StringUtils.isBlank(payScreenshot)) {
            return true;
        }
        try {
            return new JSONArray(payScreenshot).length() == 0;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 提交时未传凭证时，从飞书审批实例的打款凭证控件取图，即时下载并同步转存 TOS，
     * 回写 payScreenshot 后返回 TOS 地址 JSON 数组串。飞书凭证链接仅 12 小时有效，故不在库中留存飞书地址。
     * 任一步失败抛异常，由调用方降级为仅文字通知。
     *
     * @param record 打款记录（含 corporateId 与 approvalCode）
     * @return TOS 凭证地址 JSON 数组串；飞书亦无凭证时返回 "[]"
     */
    private String resolveFeishuVoucher(CustomerPayRecordSecondary record) {
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, record.getCorporateId()));
        if (!org.springframework.util.StringUtils.hasLength(tenantAccessToken)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "租户token获取失败，corporateId=" + record.getCorporateId());
        }
        Result<FeishuApprovalInstanceRespVo> instance = feishuApprovalFeignService.getApprovalInstance(tenantAccessToken, record.getApprovalCode());
        if (instance == null || !instance.getCode().equals("000000") || instance.getData() == null
                || StringUtils.isBlank(instance.getData().getForm())) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "查询飞书审批实例失败，approvalCode=" + record.getApprovalCode());
        }
        // 解析 form 控件，取打款凭证（image 控件）的地址列表
        List<String> feishuUrls = new ArrayList<>();
        JSONArray forms = new JSONArray(instance.getData().getForm());
        for (int i = 0; i < forms.length(); i++) {
            JSONObject widget = forms.getJSONObject(i);
            if (!"image".equals(widget.optString("type")) && !"打款凭证".equals(widget.optString("name"))) {
                continue;
            }
            JSONArray values = widget.optJSONArray("value");
            if (values == null) {
                continue;
            }
            for (int j = 0; j < values.length(); j++) {
                String url = values.optString(j);
                if (StringUtils.isNotBlank(url)) {
                    // 飞书返回可能残留字面 \u0026 转义，需还原为 & 否则签名 query 断裂访问不通
                    feishuUrls.add(url.replace("\\u0026", "&"));
                }
            }
        }
        if (feishuUrls.isEmpty()) {
            return "[]";
        }
        String timestamp = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_LONG_FORMAT);
        String day = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
        List<String> tosUrls = new ArrayList<>();
        for (int i = 0; i < feishuUrls.size(); i++) {
            String url = feishuUrls.get(i);
            byte[] bytes = downloadBytes(url);
            String objectKey = day.concat("/").concat(timestamp).concat("/pay_")
                    .concat(record.getId().toString()).concat("_").concat(String.valueOf(i)).concat(suffixOf(url));
            tosUrls.add(lianshanTosService.uploadBytesSync(bytes, objectKey));
        }
        String json = JSONUtil.toJsonStr(tosUrls);
        // 仅补空回写，避免覆盖提交时已传或并发写入的凭证
        baseMapper.update(null, new LambdaUpdateWrapper<CustomerPayRecordSecondary>()
                .eq(CustomerPayRecordSecondary::getId, record.getId())
                .and(w -> w.in(CustomerPayRecordSecondary::getPayScreenshot, "[]", "")
                        .or().isNull(CustomerPayRecordSecondary::getPayScreenshot))
                .set(CustomerPayRecordSecondary::getPayScreenshot, json));
        record.setPayScreenshot(json);
        log.info("二代对公打款补录飞书凭证转存完成，payRecordId={}, 凭证数={}", record.getId(), tosUrls.size());
        return json;
    }

    /**
     * 取凭证对象键扩展名：解析 URL path 末段后缀，非法或缺失时回退 png。
     *
     * @param url 凭证地址
     * @return 形如 ".png" 的扩展名
     */
    private String suffixOf(String url) {
        String path = url.split("\\?")[0];
        int dot = path.lastIndexOf('.');
        if (dot >= 0 && dot < path.length() - 1) {
            String ext = path.substring(dot + 1);
            if (ext.matches("[a-zA-Z0-9]{1,5}")) {
                return "." + ext.toLowerCase();
            }
        }
        return ".png";
    }

    /**
     * 下载凭证图片字节，保持签名 query 原样；非 200 或 IO 异常抛业务异常。
     *
     * @param url 凭证地址（已反转义）
     * @return 图片字节
     */
    private byte[] downloadBytes(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(15000);
            connection.setRequestMethod("GET");
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "下载飞书凭证失败，httpCode=" + code);
            }
            try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
                return out.toByteArray();
            }
        } catch (BaseServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "下载飞书凭证异常：" + e.getMessage());
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * 补录审批通过后，客户打款同时通知客户群和代理商群，我司打款通知代理商群。
     * 查不到对应群聊则当次不推送；同一群去重，一个群发送失败不影响其他群。
     *
     * @param record             二代对公打款记录
     * @param custReserveAmount  客户资金账户最新余额（客户打款场景）
     * @param agentReserveAmount 代理商资金账户最新余额
     */
    private void sendPayRecordGroupNotice(CustomerPayRecordSecondary record, BigDecimal custReserveAmount, BigDecimal agentReserveAmount,String payScreenshot,Integer bussinessType) {
        RecipientInfoSecondary recipient = recipientInfoSecondaryMapper.selectById(record.getRecipientId());
        String collectAcctName = recipient != null ? recipient.getReceiptName() : record.getReceiptName();
        String collectAcctNo = recipient != null ? recipient.getBankNo() : record.getBankNo();
        String receiptTime = record.getReceivedTime() != null ? DateUtil.formatDate(record.getReceivedTime()) : null;
        String payAcctNo = StringUtils.isBlank(record.getPayAcctNo()) ? "" : record.getPayAcctNo();

        if (record.getPayAttribute() != null && record.getPayAttribute() == 1) {
            try {
                sendCustomerPayRecordGroupNotice(record, collectAcctName, collectAcctNo, receiptTime, payAcctNo, custReserveAmount);
            } catch (Exception e) {
                log.error("二代对公打款补录查询客户群通知信息异常，继续通知代理商群，payRecordId={}", record.getId(), e);
            }
        }
        sendAgentPayRecordGroupNotice(record, collectAcctName, collectAcctNo, receiptTime, payAcctNo, agentReserveAmount,bussinessType,payScreenshot);
    }

    /**
     * 向客户的全部有效绑定群发送客户资金入账通知。
     *
     * @param record          打款记录
     * @param collectAcctName 收款账户名称
     * @param collectAcctNo   收款账号
     * @param receiptTime     打款日期
     * @param payAcctNo       打款账号
     * @param reserveAmount   客户入账后的备款余额
     */
    private void sendCustomerPayRecordGroupNotice(CustomerPayRecordSecondary record, String collectAcctName,
                                                  String collectAcctNo, String receiptTime, String payAcctNo,
                                                  BigDecimal reserveAmount) {
        List<CustomerGroupInfo> groupList = customerGroupInfoService.getCustGroup(record.getCustId(), "WECHAT_MESSAGE");
        if (CollectionUtil.isEmpty(groupList)) {
            log.info("二代对公打款补录未查询到客户绑定群聊，跳过客户群推送，custId={}, payRecordId={}", record.getCustId(), record.getId());
            return;
        }

        Set<String> sentGroupIds = new HashSet<>();
        for (CustomerGroupInfo group : groupList) {
            if (group == null || StringUtils.isBlank(group.getGroupId()) || !sentGroupIds.add(group.getGroupId())) {
                continue;
            }
            sendGroupNoticeSafely(record.getId(), group.getGroupId(), () ->
                    wechatMsgTemplateUtil.custPayRecordSecondaryMsg(group.getGroupId(), group.getWechatUserId(), group.getGuid(),
                            record.getPayAcctName(), payAcctNo, collectAcctName, collectAcctNo,
                            record.getPayAmount(), receiptTime, reserveAmount));
        }
    }

    /**
     * 客户打款及我司打款均向代理商的全部有效绑定群发送代理商资金入账通知。
     *
     * @param record          打款记录
     * @param collectAcctName 收款账户名称
     * @param collectAcctNo   收款账号
     * @param receiptTime     打款日期
     * @param payAcctNo       打款账号
     * @param reserveAmount   代理商入账后的备款余额
     */
    private void sendAgentPayRecordGroupNotice(CustomerPayRecordSecondary record, String collectAcctName,
                                               String collectAcctNo, String receiptTime, String payAcctNo,
                                               BigDecimal reserveAmount,Integer bussinessType,String payScreenshot) {
        List<GetAgentGroupInfoRespVo> groupList = agentGroupInfoService.getAgentGroupInfo(record.getAgentId(), "WECHAT_MESSAGE");
        if (CollectionUtil.isEmpty(groupList)) {
            log.info("二代对公打款补录未查询到代理商绑定群聊，跳过代理商群推送，agentId={}, payRecordId={}", record.getAgentId(), record.getId());
            return;
        }
        Set<String> sentGroupIds = new HashSet<>();
        for (GetAgentGroupInfoRespVo group : groupList) {
            if (group == null || StringUtils.isBlank(group.getGroupId()) || !sentGroupIds.add(group.getGroupId())) {
                continue;
            }
            sendGroupNoticeSafely(record.getId(), group.getGroupId(), () ->
                    wechatMsgTemplateUtil.agentCompanyPayRecordMsg(group.getGroupId(), group.getGuid(), group.getIp(),
                            record.getPayAcctName(), payAcctNo, collectAcctName, collectAcctNo,
                            record.getPayAmount(), receiptTime, reserveAmount,bussinessType,payScreenshot,record.getPayAttribute()));
        }
    }

    /**
     * 独立发送单个群的通知，仅在接口确认成功后记录成功日志。
     *
     * @param payRecordId 打款记录编号
     * @param groupId     接收群编号
     * @param sender      校验推送结果的发送操作
     */
    private void sendGroupNoticeSafely(Long payRecordId, String groupId, Runnable sender) {
        try {
            sender.run();
            log.info("二代对公打款补录群通知接口返回成功，payRecordId={}, groupId={}", payRecordId, groupId);
        } catch (Exception e) {
            log.error("二代对公打款补录群通知发送失败，payRecordId={}, groupId={}", payRecordId, groupId, e);
        }
    }

}
