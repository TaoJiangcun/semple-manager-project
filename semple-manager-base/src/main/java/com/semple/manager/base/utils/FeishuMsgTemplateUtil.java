package com.semple.manager.base.utils;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.AgentConfigInfoService;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.service.ocean.MessageGroupInfoService;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName FeishuMsgTemplateUtil
 * @Description 飞书消息模版帮助类
 * @Author aofaming
 * @Date 2024/11/14 9:32
 * @Version 1.0
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class FeishuMsgTemplateUtil {

    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;

    private final SysUserMapper sysUserMapper;

    private final MessageGroupInfoService messageGroupInfoService;

    private final AgentConfigInfoService agentConfigInfoService;


    private final CorporateConfigService corporateConfigService;

    /***
     *  用户打款通知
     * @author aofaming
     * @date 2024/11/14 10:14
     * @param corporateId
     * @param payAcctName
     * @param payAcctNo
     * @param collectAcctName
     * @param collectAcctNo
     * @param amount
     * @param receiptTime
     * @param openUserId

     */
    public void custPayMsg(Long corporateId, String payAcctName, String payAcctNo, String collectAcctName, String collectAcctNo, BigDecimal amount, String receiptTime, String openUserId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = payAcctName + "打了一笔款";
            String content = "打款账户：" + payAcctName + "\n打款账号：" + payAcctNo + "\n收款账户："
                    + collectAcctName + "\n收款账号：" + collectAcctNo + "\n打款金额：" + amount + "\n到账时间：" + receiptTime;
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 对公打款匹配多客户提醒
     * @author aofaming
     * @date 2024/11/14 10:45
     * @param corporateId
     * @param custList
     * @param agentId

     */
    public void payRecordMatchManyCustMsg(Long corporateId, List<CustomerInfo> custList, Long agentId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "对公打款匹配多客户提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("有一笔打款匹配到了多个客户，请相关客户负责人及时认领").append("\n");
            sbMsg.append("匹配客户：").append("\n");
            for (int i = 0; i < custList.size(); i++) {
                SysUser user = sysUserMapper.selectById(custList.get(i).getResponsId());
                sbMsg.append("客户").append(i + 1).append(":").append(custList.get(i).getCustName()).append(",").append(user.getUserName()).append("\n");
            }
            MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "对公打款重复打款提醒");
            if (messageGroupInfoRespVo != null) {
                List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(agentId, "MANAGERDOMAIN");
                if (!CollectionUtils.isEmpty(agentConfigInfo)) {
                    Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, messageGroupInfoRespVo.getGroupId(), title, sbMsg.toString(), "去认领", agentConfigInfo.get(0).getConfig() + "/#/layout/cliam", true);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            }
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }




    /***
     * 代运营结算审批
     * @author aofaming
     * @date 2024/11/14 10:45
     * @param corporateId
     * @param custName
     * @param responsName
     * @param deptName
     * @param settleStartTime
     * @param settleEndTime
     * @param advCount
     * @param totalAmount
     * @param reserveFundName
     * @param remark
     * @param submitPerson
     */
    public void serviceFeesSettleApprovalMsg(Long corporateId,String custId, String custName, String responsName,String deptName,
                                              String settleTime,Integer advCount,BigDecimal totalAmount,
                                             String reserveFundName,String remark,String submitPerson) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "你有一条代运营结算记录待审批";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("所属客户:").append(custName).append("\n");
            sbMsg.append("负责人:").append(responsName).append("/").append(deptName).append("\n");
            sbMsg.append("结算时间:").append(settleTime).append("\n");
            sbMsg.append("账户ID:").append(advCount).append("\n");
            sbMsg.append("服务费总额:").append(totalAmount).append("\n");
            sbMsg.append("资金账户:").append(StringUtils.isEmpty(reserveFundName)? "":reserveFundName).append("\n");
            sbMsg.append("备注:").append(StringUtils.isEmpty(remark)?"": remark).append("\n");
            sbMsg.append("申请人:").append(StringUtils.isEmpty(submitPerson)?"":submitPerson).append("\n");
            sbMsg.append("请及时审批").append("\n");
            MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "代运营结算审批提醒");
            if (messageGroupInfoRespVo != null) {
                CorporateConfigRespVo  corporateConfigRespVo = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, "DOMAIN");
                if (corporateConfigRespVo != null) {
                    Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, messageGroupInfoRespVo.getGroupId(), title, sbMsg.toString(), "去审批", corporateConfigRespVo.getConfig() + "/#/layout/operations?custId="+custId+"&approvalStatus=PENDING_APPROVAL&activeKey=1", true);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            }
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 代运营结算审批结果通知
     * @param corporateId
     * @param custName
     * @param responsName
     * @param deptName
     * @param settleStartTime
     * @param settleEndTime
     * @param advCount
     * @param totalAmount
     * @param reserveFundName
     * @param approvalStatusEnum
     * @param submitPerson
     */
    public void serviceFeesSettleApprovalResultMsg(Long corporateId, String custName, String responsName,String deptName,
                                             String settleTime,Integer advCount,BigDecimal totalAmount,
                                             String reserveFundName,ApprovalStatusEnum  approvalStatusEnum,String openUserId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "代运营结算记录审批结果通知";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("审批结果:").append(approvalStatusEnum.getValue()).append("\n");
            sbMsg.append("所属客户:").append(custName).append("\n");
            sbMsg.append("负责人:").append(responsName).append("/").append(deptName).append("\n");
            sbMsg.append("结算时间:").append(settleTime).append("\n");
            sbMsg.append("账户ID:").append(advCount).append("\n");
            sbMsg.append("服务费总额:").append(totalAmount).append("\n");
            sbMsg.append("资金账户:").append(reserveFundName).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    public void payRecordMatchManyCustMsgByXhs(Long corporateId, List<CustomerInfo> custList, Long agentId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "对公打款匹配多客户提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("有一笔打款匹配到了多个客户，请相关客户负责人及时认领").append("\n");
            sbMsg.append("匹配客户：").append("\n");
            for (int i = 0; i < custList.size(); i++) {
                SysUser user = sysUserMapper.selectById(custList.get(i).getResponsId());
                sbMsg.append("客户").append(i + 1).append(":").append(custList.get(i).getCustName()).append(",").append(user.getUserName()).append("\n");
            }
            MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "对公打款重复打款提醒");
            if (messageGroupInfoRespVo != null) {
                List<AgentConfigInfoRespVo> agentConfigInfo = agentConfigInfoService.findList(agentId, "MANAGERDOMAIN");
                if (!CollectionUtils.isEmpty(agentConfigInfo)) {
                    Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, messageGroupInfoRespVo.getGroupId(), title, sbMsg.toString(), "去认领", agentConfigInfo.get(0).getConfig() + "/#/layout/cliam", true);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            }
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /***
     * 打款到账通知
     * @author aofaming
     * @date 2024/11/14 15:30
       * @param corporateId 
 * @param openUserId 
 * @param payAcctName 
 * @param payAcctNo 
 * @param collectAcctName 
 * @param collectAcctNo 
 * @param amount 
 * @param receiptTime 
 * @param custName 
 * @param totalAmount 
       
     */
    public void custPayRecordMsg(Long corporateId,String openUserId,String payAcctName,String collectAcctName,String reserveAcctName,BigDecimal amount,String receiptTime,String custName,BigDecimal totalAmount){
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = custName + "资金余额变更通知";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("打款账户：").append(payAcctName).append("\n");
            sbMsg.append("收款账户：").append(collectAcctName).append("\n");
            sbMsg.append("资金账户：").append(reserveAcctName).append("\n");
            sbMsg.append("打款金额：").append(amount).append("\n");
            sbMsg.append("打款日期：").append(receiptTime).append("\n");
            sbMsg.append("资金账户余额变更为：").append(totalAmount).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        }else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }

    /**
     * 打款到账通知（小红书 对私）
     * @param corporateId
     * @param openUserId
     * @param payUserName
     * @param collectAcctName
     * @param reserveAcctName
     * @param amount
     * @param receiptTime
     * @param custName
     * @param totalAmount
     */
    public void custPayRecordMsgByXhsPrivate(Long corporateId, String openUserId, String payUserName, String collectAcctName, String reserveAcctName, BigDecimal amount, String receiptTime, String custName, BigDecimal totalAmount) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = custName + "资金余额变更通知";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("打款人：").append(payUserName).append("\n");
            sbMsg.append("收款账户：").append(collectAcctName).append("\n");
            sbMsg.append("资金账户：").append(reserveAcctName).append("\n");
            sbMsg.append("打款金额：").append(amount).append("\n");
            sbMsg.append("打款日期：").append(receiptTime).append("\n");
            sbMsg.append("资金账户余额变更为：").append(totalAmount).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 积分扣除提醒
     * @param corporateId
     * @param openUserId
     * @param advertiserName
     * @param advertiserId
     * @param adId
     * @param materialId
     * @param custName
     * @param score
     * @param sumScore
     * @param illegalType
     * @param illegalReason
     * @param eventId
     */
    public void pointsDeduction(Long corporateId, String agentName,String openUserId, String advertiserName, Long advertiserId, Long adId, String  materialId, String custName, BigDecimal score, BigDecimal sumScore, String illegalType, String illegalReason, Long eventId, String materialUrl, String buttonUrl) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "积分扣除提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("代理商名称：").append(agentName).append("\n");
            sbMsg.append("账户名称：").append(StringUtils.isEmpty(advertiserName)?"-":advertiserName).append("\n");
            sbMsg.append("账户ID：").append(advertiserId).append("\n");
            sbMsg.append("计划ID：").append(adId).append("\n");
            if (StringUtils.isNotEmpty(materialId)) {
                sbMsg.append("素材ID：").append(materialId).append("\n");
            }
            sbMsg.append("所属客户：").append(StringUtils.isEmpty(custName)?"-":custName).append("\n");
            sbMsg.append("扣除积分：").append(score).append("\n");
            sbMsg.append("违规类型：").append(illegalType).append("\n");
            sbMsg.append("累计扣除积分：").append(sumScore).append("\n");
            sbMsg.append("违规原因：").append(illegalReason).append("\n");
            sbMsg.append("违规单ID：").append(eventId).append("\n");
            sbMsg.append("素材链接：").append(StringUtils.isEmpty(materialUrl)?"-":materialUrl).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), "查看详情", buttonUrl, true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 账户封停提醒
     * @param corporateId
     * @param openUserId
     * @param advertiserName
     * @param advertiserId
     * @param custName
     * @param disposalTerm
     * @param disposalStartTime
     * @param disposalEndTime
     */
    public void accountSuspension(Long corporateId, String agentName, String openUserId, String advertiserName, Long advertiserId, String custName, String disposalTerm, String disposalStartTime, String disposalEndTime, String disposalReason) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "账户封停提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("代理商名称：").append(agentName).append("\n");
            sbMsg.append("账户名称：").append(advertiserName).append("\n");
            sbMsg.append("账户ID：").append(advertiserId).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("执行时长：").append(disposalTerm).append("\n");
            sbMsg.append("处置开始时间：").append(disposalStartTime).append("\n");
            sbMsg.append("处置结束时间：").append(disposalEndTime).append("\n");
            sbMsg.append("处置原因：").append(disposalReason).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 未申诉预警提醒
     * @param corporateId
     * @param openUserId
     * @param advertiserName
     * @param advertiserId
     * @param custName
     * @param score
     * @param pushTime
     * @param sumScore
     * @param eventId
     */
    public void unappealed(Long corporateId,String agentName, String openUserId, String advertiserName, Long advertiserId, String custName, BigDecimal score, String pushTime,BigDecimal sumScore,Long eventId, String buttonUrl) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "未申诉预警提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("代理商名称：").append(agentName).append("\n");
            sbMsg.append("剩余申述时间：").append(advertiserName).append("\n");
            sbMsg.append("账户名称：").append(advertiserName).append("\n");
            sbMsg.append("账户ID：").append(advertiserId).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("扣除积分：").append(score).append("\n");
            sbMsg.append("累计扣除积分：").append(sumScore).append("\n");
            sbMsg.append("扣除时间：").append(pushTime).append("\n");
            sbMsg.append("违规单ID：").append(eventId).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), "立即去处理",buttonUrl,true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 申诉状态变更提醒
     * @param corporateId
     * @param openUserId
     * @param advertiserName
     * @param advertiserId
     * @param custName
     * @param score
     * @param eventId
     */
    public void appealStatus(Long corporateId,  String agentName,String openUserId, String advertiserName, Long advertiserId, String custName, BigDecimal score,BigDecimal sumScore,Long adId, Long  materialId,Long eventId, String illegalType, String status, String buttonUrl) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "申诉状态变更提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("申诉状态：").append(status).append("\n");
            sbMsg.append("违规单ID：").append(eventId).append("\n");
            sbMsg.append("代理商名称：").append(agentName).append("\n");
            sbMsg.append("账户名称：").append(advertiserName).append("\n");
            sbMsg.append("账户ID：").append(advertiserId).append("\n");
            sbMsg.append("计划ID：").append(adId).append("\n");
            sbMsg.append("素材ID：").append(materialId).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("扣除积分：").append(score).append("\n");
            sbMsg.append("累计扣除积分：").append(sumScore).append("\n");
            sbMsg.append("违规类型：").append(illegalType).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), "查看详情",buttonUrl,true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /**
     *   合同未归档提醒
     */
    public void archiveContractAlert(Long corporateId, String openUserId, String platformName,String custName, String contractBusiness,String companyPrincipal,String custPrincipal, String startTime, String endTime, Integer lengthOfTime,String applicantTime, String buttonUrl) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "合同未归档提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("你有一份合同未归档，请及时处理\n");
            sbMsg.append("所属平台：").append(platformName).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("合同业务：").append(contractBusiness).append("\n");
            sbMsg.append("我司主体：").append(companyPrincipal).append("\n");
            sbMsg.append("客户主体：").append(custPrincipal).append("\n");
            sbMsg.append("合同开始时间：").append(startTime).append("\n");
            sbMsg.append("合同结束时间：").append(endTime).append("\n");
            sbMsg.append("合同时长：").append(lengthOfTime).append("\n");
            sbMsg.append("提交审批时间：").append(applicantTime).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), "查看审批单",buttonUrl,false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }
    /**
     *   合同即将过期提醒
     */
    public void contractExpirationAlert(Long corporateId, String openUserId, String platformName,String custName, String contractBusiness,String companyPrincipal,String custPrincipal, String startTime, String endTime, Integer lengthOfTime) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "合同到期提醒\n";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("你有一份合同到期时间剩余一个月，请及时续签\n");
            sbMsg.append("所属平台：").append(platformName).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("合同业务：").append(contractBusiness).append("\n");
            sbMsg.append("我司主体：").append(companyPrincipal).append("\n");
            sbMsg.append("客户主体：").append(custPrincipal).append("\n");
            sbMsg.append("合同开始时间：").append(startTime).append("\n");
            sbMsg.append("合同结束时间：").append(endTime).append("\n");
            sbMsg.append("合同时长：").append(lengthOfTime).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /**
     *  腾讯账户违规提醒
     * @param corporateId
     * @param openUserId
     * @param orderId
     * @param companyName
     * @param uid
     * @param custName
     * @param responsName
     * @param deptName
     * @param tid
     * @param dcid
     * @param illegalReason
     * @param illegalTime
     * @param newIllegalObj
     * @param actionType
     * @param deductId
     * @param deductMoney
     * @param punishMoney
     * @param punishRatio
     * @param pushTime
     * @param level
     * @param illegalScene
     * @param certificateList
     * @param buttonUrl
     * @return
     **/
    public void accountViolationAlert(Long corporateId,String openUserId, String orderId, String companyName, Long uid,
                                      String custName, String responsName, String deptName, String tid, String dcid,
                                      String illegalReason, String illegalTime, String newIllegalObj, String actionType,
                                      Integer deductId,Integer deductMoney, Integer punishMoney, Integer punishRatio,String pushTime,
                                      String level,String illegalScene, String certificateList, String buttonUrl) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "账户违规提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("违规单ID：").append(orderId).append("\n");
            sbMsg.append("广告账户：").append(companyName).append("\n");
            sbMsg.append("账户ID：").append(uid).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("客户负责人：").append(responsName).append("/").append(deptName).append("\n");
            sbMsg.append("违规素材TID：").append(tid).append("\n");
            sbMsg.append("违规DCID：").append(dcid).append("\n");
            sbMsg.append("违规日期：").append(illegalTime).append("\n");
            sbMsg.append("违规节点/对象：").append(newIllegalObj).append("\n");
            sbMsg.append("账户处罚：").append(actionType).append("\n");
            sbMsg.append("保证金处罚：").append("\n");
            sbMsg.append("扣罚单号：").append(deductId).append("\n");
            sbMsg.append("扣罚金额：").append(deductMoney).append("\n");
            sbMsg.append("处罚金额：").append(punishMoney).append("\n");
            sbMsg.append("处罚比例：").append(punishRatio).append("\n");
            sbMsg.append("处罚时间：").append(pushTime).append("\n");
            sbMsg.append("处罚等级：").append(level).append("\n");
            sbMsg.append("处罚场景：").append(illegalScene).append("\n");
            sbMsg.append("违规原因：").append(illegalReason).append("\n");
            sbMsg.append("违规凭证：").append(certificateList).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), "查看详情", buttonUrl, true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    public void appealStatusNoChangeReminder(Long corporateId,String openUserId, String orderId, String companyName, Long uid,
                                      String custName, String responsName, String deptName,
                                      String illegalReason,String actionType, String pushTime,
                                      String level,String complaintStatus, String rejectReason) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "申诉状态变更提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("政策违规ID：").append(orderId).append("\n");
            sbMsg.append("广告账户：").append(companyName).append("\n");
            sbMsg.append("账户ID：").append(uid).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("客户负责人：").append(responsName).append("/").append(deptName).append("\n");
            sbMsg.append("处罚类型：").append(actionType).append("\n");
            sbMsg.append("保证金处罚：").append("\n");
            sbMsg.append("处罚时间：").append(pushTime).append("\n");
            sbMsg.append("处罚等级：").append(level).append("\n");
            sbMsg.append("处罚原因：").append(illegalReason).append("\n");
            sbMsg.append("申诉状态：").append(complaintStatus).append("\n");
            sbMsg.append("驳回原因：").append(rejectReason).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    public void sendTransFailMsg(String groupName, String custName, Long corporateId, String openUserId, String failReason, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = typeEnum.getName() + "失败提醒";
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起（" + typeEnum.getName() + "）失败 \n原因：" + failReason + "";
            feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }
}
