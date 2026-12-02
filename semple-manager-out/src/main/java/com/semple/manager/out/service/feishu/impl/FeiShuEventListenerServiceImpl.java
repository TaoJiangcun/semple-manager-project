package com.semple.manager.out.service.feishu.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import com.semple.manager.common.service.feishu.FeiShuImService;
import com.semple.manager.feign.base.*;
import com.semple.manager.out.service.feishu.FeiShuEventListenerService;
import com.semple.manager.out.util.FeishuUtil;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.out.service.feishu.impl
 *
 * @author feilong
 * @version JDK 8
 * @className EventListenerServiceImpl
 * @date 2024/7/12
 * @description TODO
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeiShuEventListenerServiceImpl implements FeiShuEventListenerService {

    private final SysDeptFeignService sysDeptFeignService;

    private final SysUserFeignService sysUserFeignService;

    private final RebateInsertApprovalFeginService rebateInsertApprovalFeginService;

    private final RebateUpdateApprovalFeginService rebateUpdateApprovalFeginService;

    private final AdvancesApprovalFeginService advancesApprovalFeginService;
    @Autowired
    private XhsRebateUpdateApprovalFeginService xhsRebateUpdateApprovalFeginService;
    @Autowired
    private XhsRedInvoiceApprovalFeginService xhsRedInvoiceApprovalFeginService;
    @Autowired
    private XhsInvoiceApprovalFeginService xhsInvoiceApprovalFeginService;
    @Autowired
    private XhsCustomerRefundCashApprovalFeginService xhsCustomerRefundCashApprovalFeginService;

    @Autowired
    private TxRebateInsertApprovalFeginService txRebateInsertApprovalFeginService;
    @Autowired
    private TxRebateUpdateApprovalFeginService txRebateUpdateApprovalFeginService;
    @Autowired
    private TxWalletRebateInsertApprovalFeginService txWalletRebateInsertApprovalFeginService;
    @Autowired
    private TxWalletRebateUpdateApprovalFeginService txWalletRebateUpdateApprovalFeginService;

    @Autowired
    private CorporateConfigFeignService corporateConfigFeignService;
    @Autowired
    private WalletRebateInsertApprovalFeginService walletRebateInsertApprovalFeginService;
    @Autowired
    private WalletRebateUpdateApprovalFeignService walletRebateUpdateApprovalFeignService;
    @Autowired
    private ContractApprovalFeginService contractApprovalFeginService;
    @Autowired
    private RebateInsertSecondApprovalFeginService rebateInsertSecondApprovalFeginService;
    @Autowired
    private RebateUpdateSecondApprovalFeginService rebateUpdateSecondApprovalFeginService;
    @Autowired
    private XhsRebateInsertSecondApprovalFeginService xhsRebateInsertSecondApprovalFeginService;
    @Autowired
    private XhsRebateUpdateSecondApprovalFeginService xhsRebateUpdateSecondApprovalFeginService;
    @Autowired
    private TxRebateInsertSecondApprovalFeginService txRebateInsertSecondApprovalFeginService;
    @Autowired
    private TxRebateUpdateApprovalSecondFeginService txRebateUpdateApprovalSecondFeginService;

    private final AdvancesDelayApprovalFeginService advancesDelayApprovalFeginService;

    private final InvoiceApprovalFeginService invoiceApprovalFeginService;

    private final XhsRebateInsertApprovalFeginService xhsRebateInsertApprovalFeginService;

    private final ApprovalTemplateFeginService approvalTemplateFeginService;

    private final RedisUtils redisUtils;

    private final CustomerRefundCashApprovalFeginService customerRefundCashApprovalFeginService;

    private final WalletSecondRebateInsertApprovalFeginService walletSecondRebateInsertApprovalFeginService;

    private final WalletSecondRebateUpdateApprovalFeginService walletSecondRebateUpdateApprovalFeginService;

    private final PaymentApplicationApprovalFeginService paymentApplicationApprovalFeginService;

    private final ContractAssociationApprovalFeginService contractAssociationApprovalFeginService;

    @Qualifier("com.semple.manager.feign.base.RedInvoiceApprovalFeginService")
    @Autowired
    private RedInvoiceApprovalFeginService redInvoiceApprovalFeginService;

    private final AfterPointApplicationFeignService afterPointApplicationFeignService;

    private final CustFollowUpRecordFeignService custFollowUpRecordFeignService;

    private final FeiShuMessageCardInfoFeignService feiShuMessageCardInfoFeignService;

    private final FeiShuImService feiShuImService;

    private final CustomerPayRecordSecondaryFeignSeivice customerPayRecordSecondaryFeignSeivice;


    @Override
    public String event(String timestamp, String nonce, String signature, String body, Long corporateId) {
        Result<CorporateConfigRespVo> feishuEncryptKey = corporateConfigFeignService.selectOne(corporateId, "FEISHU_ENCRYPT_KEY");
        if (!feishuEncryptKey.getCode().equals("000000")) {
            log.error("获取公司配置表失败");
            return "";
        }
        if (feishuEncryptKey.getData() == null) {
            log.error("公司秘钥配置不存在");
            return "";
        }
        // 获取请求参数
        Map<String, String> req = JsonUtils.fromJsonMapDeserializer(body, Map.class);
        String decodeBody = FeishuUtil.EventOrCallbackDecrypt(feishuEncryptKey.getData().getConfig(), req.get("encrypt"));
        if ("".equals(decodeBody)) {
            return "";
        }
        log.info("飞书回调请求参数：" + decodeBody);
        // 判断是否为绑定事件请求
        Map<String, Object> bodyMap = JsonUtils.fromJsonMapDeserializer(decodeBody, Map.class);
        if (bodyMap.containsKey("challenge")) {
            return JsonUtils.toJson(bodyMap);
        }
        // 校验数据完整性
        if (!FeishuUtil.EventOrCallbackSignCheck(timestamp, nonce, feishuEncryptKey.getData().getConfig(), body, signature)) {
            return "";
        }
        // 判断事件的版本
        if (bodyMap.containsKey("schema")) {
            // 2.0事件处理
            Map<String, String> headerMap = (Map<String, String>) bodyMap.get("header");
            Map<String, Object> eventMap = (Map<String, Object>) bodyMap.get("event");
            String redisKey = String.format(RedisKeyConstant.FEISHU_EVENT_CALLBACK_KEY, corporateId, headerMap.get("event_id"), headerMap.get("event_id"));
            if (redisUtils.exists(redisKey)) {
                return "success";
            }
            // 设置事件锁，防止重复推送
            redisUtils.set(redisKey, "1", 60 * 60 * 7);
            Map<String, Object> params = new HashMap<>();
            params.put("corporate", corporateId);
            switch (headerMap.get("event_type")) {
                case "contact.department.created_v3":
                    // 创建部门
                    params.put("event_id", headerMap.get("event_id"));
                    params.put("dept", eventMap.get("object"));
                    sysDeptFeignService.insert(params);
                    break;
                case "contact.department.deleted_v3":
                    // 删除部门
                    params.put("event_id", headerMap.get("event_id"));
                    params.put("dept", eventMap.get("object"));
                    sysDeptFeignService.update(params);
                    break;
                case "contact.department.updated_v3":
                    // 更新部门
                    params.put("event_id", headerMap.get("event_id"));
                    params.put("dept", eventMap.get("object"));
                    params.put("oldDept", eventMap.get("old_object"));
                    sysDeptFeignService.update(params);
                    break;
                case "contact.user.created_v3":
                    // 员工入职
                    params.put("event_id", headerMap.get("event_id"));
                    params.put("user", eventMap.get("object"));
                    sysUserFeignService.insert(params);
                    break;
                case "contact.user.deleted_v3":
                    // 员工离职
                    params.put("event_id", headerMap.get("event_id"));
                    params.put("user", eventMap.get("object"));
                    params.put("is_employed", false);
                    sysUserFeignService.update(params);

                    //客户离职、刷新公海池数据
                    custFollowUpRecordFeignService.refreshPublic();
                    break;
                case "contact.user.updated_v3":
                    // 员工修改信息
                    params.put("event_id", headerMap.get("event_id"));
                    params.put("user", eventMap.get("object"));
                    params.put("oldUser", eventMap.get("old_object"));
                    sysUserFeignService.update(params);
                    break;
                case "card.action.trigger":
                    log.info("点击按钮回调参数：{}",eventMap);
                    break;
            }
        } else {
            // 1.0事件处理
            Map<String, Object> eventMap = (Map<String, Object>) bodyMap.get("event");
            eventMap.put("corporateId", corporateId);
            String redisKey = String.format(RedisKeyConstant.FEISHU_EVENT_CALLBACK_KEY, corporateId, eventMap.get("type").toString(), bodyMap.get("uuid").toString());
            if (redisUtils.exists(redisKey)) {
                return "success";
            }
            // 设置事件锁，防止重复推送
            redisUtils.set(redisKey, "1", 60 * 60 * 7);
            switch (eventMap.get("type").toString()) {
                case "approval_instance":
                    // 审批实例变更
                    approvalInstances(eventMap);
                    break;
                case "user_status_change":
                    // 员工状态变更
                    Map<String, Object> params = new HashMap<>();
                    params.put("corporate", corporateId);
                    params.put("event_id", bodyMap.get("uuid"));
                    Map<String, Object> status = new HashMap<>();
                    status.put("status", eventMap.get("current_status"));
                    status.put("open_id", eventMap.get("open_id").toString());
                    params.put("user", status);
                    sysUserFeignService.update(params);
                    break;
            }
        }
        return "success";
    }


    private boolean approvalInstances(Map<String, Object> params) {
        Result<List<QueryApprovalTemplateRespVo>> approvals = approvalTemplateFeginService.findList((Long) params.get("corporateId"), params.get("approval_code").toString());

        if (!approvals.getCode().equals("000000")) {
            log.error("获取审批类型失败");
            return false;
        }
        if (approvals.getData().isEmpty()) {
            log.error("审批类型不存在");
            return false;
        }
        String approvalStatus = convertApprovalStatus(params.get("status").toString());
        String instanceCode = params.get("instance_code").toString();
        if (approvals.getData().get(0).getPlatformName().equals("巨量引擎")) {
            if (approvals.getData().get(0).getApprovalTypeId() == 10L) {
                Result<Boolean> booleanResult = advancesApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!booleanResult.getCode().equals("000000")) {
                    log.error("更新垫款审批失败");
                    return false;
                }
                log.info("更新垫款审批成功");
            } else if (approvals.getData().get(0).getApprovalTypeId() == 11L) {
                log.info("更新垫款延期审批");
                Result<Boolean> booleanResult = advancesDelayApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!booleanResult.getCode().equals("000000")) {
                    log.error("更新垫款延期审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 9L) {
                // 更新返点
                Result<String> result = rebateUpdateApprovalFeginService.updateUpdateRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新返点审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 3L) {
                // 添加返点
                Result<String> result = rebateInsertApprovalFeginService.updateInsertRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新返点审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 13L || approvals.getData().get(0).getApprovalTypeId() == 14L) {
                Result<Boolean> booleanResult = invoiceApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!booleanResult.getCode().equals("000000")) {
                    log.error("开票申请审批失败");
                    return false;
                }
                log.info("开票申请审批成功");
            } else if (approvals.getData().get(0).getApprovalTypeId() == 12L) {
                // 退款申请
                Result<Boolean> result = customerRefundCashApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新退款审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 23L) {
                // 退款申请
                Result<Boolean> result = redInvoiceApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新红票审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 15L) {
                Result<Boolean> result = walletRebateInsertApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("新增钱包返点审批失败{}", result);
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 16L) {
                Result<Boolean> result = walletRebateUpdateApprovalFeignService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新钱包返点审批失败{}", result);
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 26L) {
                Result<Boolean> result = afterPointApplicationFeignService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新后返申请审批失败{}", result);
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 31L) {
                Result<String> result = contractApprovalFeginService.syncContractApprovalInfo((Long) params.get("corporateId"), instanceCode, approvals.getData().get(0).getTemplateCode());
                if (!result.getCode().equals("000000")) {
                    log.error("同步合同申请审批失败{}", result);
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 32L) {
                // 新增巨量二代钱包返点
                Result<Boolean> result = walletSecondRebateInsertApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("巨量二代新增钱包返点，更新审批状态失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 33L) {
                // 更新巨量二代钱包返点
                Result<Boolean> result = walletSecondRebateUpdateApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("巨量二代更新钱包返点，更新审批状态失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 34L) {
                // 付款款申请
                Result<Boolean> result = paymentApplicationApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("付款申请，更新审批状态失败");
                    return false;
                }
            }else if (approvals.getData().get(0).getApprovalTypeId() == 35L) {
                // 报备合同申请
                Result<Boolean> result = contractAssociationApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("报备合同申请，更新审批状态失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 36L) {
                // 报备合同申请
                Result<String> result = rebateInsertSecondApprovalFeginService.updateInsertRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("添加巨量代理商返点申请，更新审批状态失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 37L) {
                // 报备合同申请
                Result<String> result = rebateUpdateSecondApprovalFeginService.updateUpdateRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新巨量代理商返点，更新审批状态失败");
                    return false;
                }
            }else if (approvals.getData().get(0).getApprovalTypeId() == 38L) {
                // 报备合同申请
                Result<Boolean> result = customerPayRecordSecondaryFeignSeivice.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("报备合同申请，更新审批状态失败");
                    return false;
                }
            }
        } else if (approvals.getData().get(0).getPlatformName().equals("小红书")) {
            // 小红书审批
            if (approvals.getData().get(0).getApprovalTypeId() == 18L) {
                // 更新返点
                Result<String> result = xhsRebateUpdateApprovalFeginService.approvalCallback(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新返点审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 17L) {
                // 添加返点
                Result<String> result = xhsRebateInsertApprovalFeginService.approvalCallback(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新返点审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 20L || approvals.getData().get(0).getApprovalTypeId() == 21L) {
                Result<Boolean> booleanResult = xhsInvoiceApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!booleanResult.getCode().equals("000000")) {
                    log.error("开票申请审批失败");
                    return false;
                }
                log.info("开票申请审批成功");
            } else if (approvals.getData().get(0).getApprovalTypeId() == 22L) {
                // 退款申请
                Result<Boolean> result = xhsCustomerRefundCashApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新退款审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 24L) {
                // 退款申请
                Result<Boolean> result = xhsRedInvoiceApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新红票审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 39L) {
                // 退款申请
                Result<String> result = xhsRebateInsertSecondApprovalFeginService.approvalCallback(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新添加小红书代理商返点审批失败");
                    return false;
                }
            }else if (approvals.getData().get(0).getApprovalTypeId() == 40L) {
                // 退款申请
                Result<String> result = xhsRebateUpdateSecondApprovalFeginService.approvalCallback(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新小红书代理商返点审批失败");
                    return false;
                }
            }
        } else if (approvals.getData().get(0).getPlatformName().equals("腾讯广告")) {
            // 小红书审批
            if (approvals.getData().get(0).getApprovalTypeId() == 28) {
                // 更新返点
                Result<String> result = txRebateUpdateApprovalFeginService.updateUpdateRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新返点审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 27) {
                // 添加返点
                Result<String> result = txRebateInsertApprovalFeginService.updateInsertRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新返点审批失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 29) {
                // 添加返点
                Result<Boolean> result = txWalletRebateInsertApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("腾讯新增钱包返点，更新审批状态失败");
                    return false;
                }
            } else if (approvals.getData().get(0).getApprovalTypeId() == 30) {
                // 添加返点
                Result<Boolean> result = txWalletRebateUpdateApprovalFeginService.updateApprovalStatus(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("腾讯更新钱包返点，更新审批状态失败");
                    return false;
                }
            }else if (approvals.getData().get(0).getApprovalTypeId() == 41L) {
                // 退款申请
                Result<String> result = txRebateInsertSecondApprovalFeginService.updateInsertRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新添加腾讯代理商返点审批失败");
                    return false;
                }
            }else if (approvals.getData().get(0).getApprovalTypeId() == 42L) {
                // 退款申请
                Result<String> result = txRebateUpdateApprovalSecondFeginService.updateUpdateRebateApproval(instanceCode, approvalStatus);
                if (!result.getCode().equals("000000")) {
                    log.error("更新腾讯代理商返点审批失败");
                    return false;
                }
            }
        } else {
            log.error("审批平台未匹配{}", approvals.getData().get(0).getPlatformName());
            return false;
        }
        return true;
    }


    private String convertApprovalStatus(String status) {
        switch (status) {
            case "PENDING":
                return "PENDING_APPROVAL";
            case "REJECTED":
                return "REJECTED_APPROVAL";
            case "APPROVED":
                return "APPROVED_APPROVAL";
            case "CANCELED":
                return "CANCELED_APPROVAL";
            case "DELETED":
                return "DELETED_APPROVAL";
            case "OVERTIME_CLOSE":
                return "OVERTIME_CLOSE_APPROVAL";
            case "OVERTIME_RECOVER":
                return "OVERTIME_RECOVER_APPROVAL";
            default:
                return "";
        }
    }
}
