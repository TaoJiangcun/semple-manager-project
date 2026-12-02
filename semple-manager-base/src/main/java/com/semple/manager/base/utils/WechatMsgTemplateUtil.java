package com.semple.manager.base.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.out.vo.req.SendTextMsgReqVo;
import com.semple.manager.out.vo.req.SendWxMessageVo;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName WechatMsgTemplateUtil
 * @Description 微信群业务通知模板
 * @Author aofaming
 * @Date 2024/11/14 11:05
 * @Version 1.0
 */
@Component
@Slf4j
public class WechatMsgTemplateUtil {


    @Autowired
    private WechatFeignService wechatFeignService;


    /**
     * 客户打款到账通知
     *
     * @param groupId         接收群编号
     * @param wechatUserId    微信机器人用户编号
     * @param guid            微信机器人标识
     * @param payAcctName     打款账户名称
     * @param payAcctNo       打款账号
     * @param collectAcctName 收款账户名称
     * @param collectAcctNo   收款账号
     * @param amount          打款金额
     * @param receiptTime     打款日期
     * @param totalAmount     入账后的备款余额
     * @author aofaming
     * @date 2024/11/14 11:11
     */
    public void custPayRecordMsg(String groupId, String wechatUserId,String guid, String payAcctName, String payAcctNo,
                                 String collectAcctName, String collectAcctNo, BigDecimal amount, String receiptTime, BigDecimal totalAmount) {
        SendWxMessageVo message = buildCustPayRecordMessage(groupId, wechatUserId, guid, payAcctName, payAcctNo,
                collectAcctName, collectAcctNo, amount, receiptTime, totalAmount);
        wechatFeignService.sendWxMessage(message);
    }

    /**
     * 二代对公客户打款通知，同时检查接口状态码及发送结果。
     *
     * @param groupId         接收群编号
     * @param wechatUserId    微信机器人用户编号
     * @param guid            微信机器人标识
     * @param payAcctName     打款账户名称
     * @param payAcctNo       打款账号
     * @param collectAcctName 收款账户名称
     * @param collectAcctNo   收款账号
     * @param amount          打款金额
     * @param receiptTime     打款日期
     * @param totalAmount     入账后的备款余额
     */
    public void custPayRecordSecondaryMsg(String groupId, String wechatUserId, String guid, String payAcctName,
                                         String payAcctNo, String collectAcctName, String collectAcctNo,
                                         BigDecimal amount, String receiptTime, BigDecimal totalAmount) {
        SendWxMessageVo message = buildCustPayRecordMessage(groupId, wechatUserId, guid, payAcctName, payAcctNo,
                collectAcctName, collectAcctNo, amount, receiptTime, totalAmount);
        requireSendSuccess(wechatFeignService.sendWxMessage(message), groupId);
    }

    /**
     * 构建客户打款消息，供原有通知和二代对公通知共用模板。
     *
     * @param groupId         接收群编号
     * @param wechatUserId    微信机器人用户编号
     * @param guid            微信机器人标识
     * @param payAcctName     打款账户名称
     * @param payAcctNo       打款账号
     * @param collectAcctName 收款账户名称
     * @param collectAcctNo   收款账号
     * @param amount          打款金额
     * @param receiptTime     打款日期
     * @param totalAmount     入账后的备款余额
     * @return 已填充消息内容及机器人信息的发送请求
     */
    private SendWxMessageVo buildCustPayRecordMessage(String groupId, String wechatUserId, String guid,
                                                     String payAcctName, String payAcctNo, String collectAcctName,
                                                     String collectAcctNo, BigDecimal amount, String receiptTime,
                                                     BigDecimal totalAmount) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("打款账户：").append(payAcctName).append("\n");
        sbMsg.append("打款账号：").append(payAcctNo).append("\n");
        sbMsg.append("收款账户：").append(collectAcctName).append("\n");
        sbMsg.append("收款账号：").append(collectAcctNo).append("\n");
        sbMsg.append("打款金额：").append(amount).append("\n");
        sbMsg.append("打款日期：").append(receiptTime).append("\n");
        sbMsg.append("资金账户余额变更为：").append(totalAmount);
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        sendWxMsg.setGuid(guid);
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        return sendWxMsg;
    }

    /**
     * 二代对公打款补录审批通过后，推送代理商群备款变更通知。
     * 客户打款和我司打款均使用代理商入账后的余额。
     *
     * @param conversationId  群id
     * @param guid            微信机器人guid
     * @param ip              微信机器人ip
     * @param payAcctName     打款账户
     * @param payAcctNo       打款账号（没有则空着）
     * @param collectAcctName 收款账户
     * @param collectAcctNo   收款账号
     * @param amount          打款金额
     * @param receiptTime     打款日期
     * @param remainAmount    端口剩余备款
     */
    public void agentCompanyPayRecordMsg(String conversationId, String guid, String ip,
                                        String payAcctName, String payAcctNo,
                                        String collectAcctName, String collectAcctNo,
                                        Object amount, String receiptTime, Object remainAmount,Integer bussinessType,String payScreenshot,Integer payAttribute) {
        StringBuilder sbMsg = new StringBuilder();
        if(bussinessType==1){
            sbMsg.append("【对公打款通知】").append("\n");
        }else{
            sbMsg.append("【退款成功通知】").append("\n");
        }

        sbMsg.append("打款账户：").append(payAcctName == null ? "" : payAcctName).append("\n");
        sbMsg.append("打款账号：").append(payAcctNo == null ? "" : payAcctNo).append("\n");
        sbMsg.append("收款账户：").append(collectAcctName == null ? "" : collectAcctName).append("\n");
        sbMsg.append("收款账号：").append(collectAcctNo == null ? "" : collectAcctNo).append("\n");
        sbMsg.append("打款金额：").append(amount).append("\n");
        sbMsg.append("打款日期：").append(receiptTime).append("\n");
        sbMsg.append("端口剩余备款：").append(remainAmount);
        SendTextMsgReqVo sendTextMsgReqVo = new SendTextMsgReqVo();
        sendTextMsgReqVo.setTextContent(sbMsg.toString());
        sendTextMsgReqVo.setConversationId(conversationId);
        sendTextMsgReqVo.setGuid(guid);
        sendTextMsgReqVo.setIp(ip);
        Result<Boolean> result = wechatFeignService.sendTextMsg(sendTextMsgReqVo);
        //只有是打款-客户打款给端口才发送截图
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<String> urlList = mapper.readValue(payScreenshot, new TypeReference<List<String>>() {
            });
            Result<Boolean> sendImgResult = null;
            for (String str : urlList) {
                //发送微信消息 截图
                Result<Map<String, Object>> uploadJsonResult = wechatFeignService.cloudCdnC2cUpload(guid, str, ip);
                if (uploadJsonResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && uploadJsonResult.getData() != null) {
                    Map<String, Object> uploadJson = uploadJsonResult.getData();
                    sendImgResult = wechatFeignService.sendImage(guid, conversationId, (String) uploadJson.get("file_id"), (Integer) uploadJson.get("file_size"),
                            (Integer) uploadJson.get("image_width"), (Integer) uploadJson.get("image_height"), (String) uploadJson.get("aes_key"), (String) uploadJson.get("file_md5"), ip, str);
                } else {
                    sendImgResult = Result.success(Boolean.FALSE);
                    log.info("微信cdn图片上传失败！");
                }
            }
        } catch (Exception e) {
            log.error("发送图片异常：{}", e.getMessage());
        }
        requireSendSuccess(result, conversationId);
    }

    /**
     * 检查微信接口响应，空响应、错误码或发送结果非真均视为失败。
     *
     * @param result  微信接口返回结果
     * @param groupId 接收群编号
     */
    private void requireSendSuccess(Result<Boolean> result, String groupId) {
        if (result == null || !result.successful() || !Boolean.TRUE.equals(result.getData())) {
            throw new IllegalStateException("微信群通知发送失败，groupId=" + groupId
                    + ", code=" + (result == null ? null : result.getCode())
                    + ", data=" + (result == null ? null : result.getData())
                    + ", message=" + (result == null ? null : result.getMsg()));
        }
    }

    /**
     * 发送小红书对私打款到账通知。
     *
     * @param groupId         接收群编号
     * @param wechatUserId    微信机器人用户编号
     * @param clientId        机器人客户端编号
     * @param payUserName     打款人姓名
     * @param collectAcctName 收款账户名称
     * @param collectAcctNo   收款账号
     * @param amount          打款金额
     * @param receiptTime     打款日期
     * @param totalAmount     入账后的备款余额
     */
    public void custPayRecordMsgByXhsPrivate(String groupId, String wechatUserId,Integer  clientId, String payUserName,
                                 String collectAcctName, String collectAcctNo, BigDecimal amount, String receiptTime, BigDecimal totalAmount) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("打款人：").append(payUserName).append("\n");
        sbMsg.append("收款账户：").append(collectAcctName).append("\n");
        sbMsg.append("收款账号：").append(collectAcctNo).append("\n");
        sbMsg.append("打款金额：").append(amount).append("\n");
        sbMsg.append("打款日期：").append(receiptTime).append("\n");
        sbMsg.append("资金账户余额变更为：").append(totalAmount);
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        sendWxMsg.setClientId(clientId);
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        Result<Boolean> sendWxResult = wechatFeignService.sendWxMessage(sendWxMsg);
    }

    /**
     * 发送广告账户积分扣除提醒。
     *
     * @param groupId        接收群编号
     * @param wechatUserId   微信机器人用户编号
     * @param guid           微信机器人标识
     * @param advertiserName 广告账户名称
     * @param advertiserId   广告账户编号
     * @param custName       所属客户名称
     * @param adId           广告计划编号
     * @param materialId     素材编号
     * @param score          本次扣除积分
     * @param sumScore       累计扣除积分
     * @param illegalType    违规类型
     * @param illegalReason  违规原因
     * @param eventId        违规单编号
     * @param materialUrl    素材链接
     */
    public void pointsDeduction(String groupId, String wechatUserId, String guid, String advertiserName, Long advertiserId, String custName,Long adId, String  materialId,  BigDecimal score, BigDecimal sumScore, String illegalType, String illegalReason,Long eventId,String materialUrl) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("【积分扣除提醒】").append(advertiserName).append("\n");
        sbMsg.append("账户名称：").append(advertiserName).append("\n");
        sbMsg.append("账户ID：").append(advertiserId).append("\n");
        sbMsg.append("计划ID：").append(adId).append("\n");
        if (StringUtils.isNotEmpty(materialId)){
            sbMsg.append("素材ID：").append(materialId).append("\n");
        }
        sbMsg.append("所属客户：").append(custName).append("\n");
        sbMsg.append("扣除积分：").append(score).append("\n");
        sbMsg.append("违规类型：").append(illegalType).append("\n");
        sbMsg.append("累计扣除积分：").append(sumScore).append("\n");
        sbMsg.append("违规原因：").append(illegalReason).append("\n");
        sbMsg.append("违规单ID：").append(eventId).append("\n");
        sbMsg.append("素材链接：").append(materialUrl);
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        sendWxMsg.setGuid(guid);
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        Result<Boolean> sendWxResult = wechatFeignService.sendWxMessage(sendWxMsg);
    }


    /**
     * 发送广告账户申诉状态变更提醒。
     *
     * @param groupId        接收群编号
     * @param wechatUserId   微信机器人用户编号
     * @param guid           微信机器人标识
     * @param agentName      代理商名称
     * @param advertiserName 广告账户名称
     * @param advertiserId   广告账户编号
     * @param custName       所属客户名称
     * @param score          本次扣除积分
     * @param sumScore       累计扣除积分
     * @param adId           广告计划编号
     * @param materialId     素材编号
     * @param eventId        违规单编号
     * @param illegalType    违规类型
     * @param status         申诉状态
     */
    public void appealStatus(String groupId, String wechatUserId, String guid, String agentName,String advertiserName, Long advertiserId, String custName, BigDecimal score,BigDecimal sumScore, Long adId, Long  materialId,Long eventId, String illegalType, String status) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("【申诉状态变更提醒】").append(advertiserName).append("\n");
        sbMsg.append("申诉状态：").append(status).append("\n");
        sbMsg.append("违规单ID：").append(eventId).append("\n");
        sbMsg.append("代理商：").append(agentName).append("\n");
        sbMsg.append("账户名称：").append(advertiserName).append("\n");
        sbMsg.append("账户ID：").append(advertiserId).append("\n");
        sbMsg.append("计划ID：").append(adId).append("\n");
        sbMsg.append("素材ID：").append(materialId).append("\n");
        sbMsg.append("所属客户：").append(custName).append("\n");
        sbMsg.append("扣除积分：").append(score).append("\n");
        sbMsg.append("累计扣除积分：").append(sumScore).append("\n");
        sbMsg.append("违规类型：").append(illegalType);
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        sendWxMsg.setGuid(guid);
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        Result<Boolean> sendWxResult = wechatFeignService.sendWxMessage(sendWxMsg);
    }

    /**
     * 发送广告账户封停及处置提醒。
     *
     * @param groupId           接收群编号
     * @param wechatUserId      微信机器人用户编号
     * @param guid              微信机器人标识
     * @param advertiserName    广告账户名称
     * @param advertiserId      广告账户编号
     * @param custName          所属客户名称
     * @param disposalTerm      处置时长
     * @param disposalStartTime 处置开始时间
     * @param disposalEndTime   处置结束时间
     * @param disposalReason    处置原因
     */
    public void accountSuspension(String groupId, String wechatUserId, String guid, String advertiserName, Long advertiserId, String custName, String disposalTerm, String disposalStartTime, String disposalEndTime, String disposalReason) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("【账户封停提醒】").append(advertiserName).append("\n");
        sbMsg.append("您有账户因为违规已被封停，请知悉！").append(advertiserName).append("\n");
        sbMsg.append("账户名称：").append(advertiserName).append("\n");
        sbMsg.append("账户ID：").append(advertiserId).append("\n");
        sbMsg.append("所属客户：").append(custName).append("\n");
        sbMsg.append("执行时长：").append(disposalTerm).append("\n");
        sbMsg.append("处置开始时间：").append(disposalStartTime).append("\n");
        sbMsg.append("处置结束时间：").append(disposalEndTime).append("\n");
        sbMsg.append("处置原因：").append(disposalReason);
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        sendWxMsg.setGuid(guid);
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        Result<Boolean> sendWxResult = wechatFeignService.sendWxMessage(sendWxMsg);
    }

    /**
     * 发送广告账户违规与保证金处罚提醒。
     *
     * @param groupId         接收群编号
     * @param wechatUserId    微信机器人用户编号
     * @param guid            微信机器人标识
     * @param orderId         违规单编号
     * @param companyName     广告账户名称
     * @param uid             广告账户编号
     * @param tid             违规素材 TID
     * @param dcid            违规 DCID
     * @param illegalReason   违规原因
     * @param illegalTime     违规日期
     * @param newIllegalObj   违规节点或对象
     * @param actionType      处罚类型
     * @param deductId        扣罚单号
     * @param deductMoney     扣罚金额
     * @param punishMoney     处罚金额
     * @param punishRatio     处罚比例
     * @param pushTime        处罚时间
     * @param level           处罚等级
     * @param illegalScene    违规场景
     * @param certificateList 违规凭证
     */
    public void accountViolationAlert(String groupId, String wechatUserId, String guid, String orderId, String companyName, Long uid,
                                      String tid, String dcid, String illegalReason, String illegalTime, String newIllegalObj, String actionType,
                                      Integer deductId,Integer deductMoney, Integer punishMoney, Integer punishRatio,String pushTime,
                                      String level,String illegalScene, String certificateList) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("【账户违规提醒】").append("\n");
        sbMsg.append("违规单ID：").append(orderId).append("\n");
        sbMsg.append("广告账户：").append(companyName).append("\n");
        sbMsg.append("账户ID：").append(uid).append("\n");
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
        sbMsg.append("违规凭证：").append(certificateList);
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        sendWxMsg.setGuid(guid);
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        Result<Boolean> sendWxResult = wechatFeignService.sendWxMessage(sendWxMsg);
    }

    /**
     * 发送包含申诉处理结果及驳回原因的提醒。
     *
     * @param groupId         接收群编号
     * @param wechatUserId    微信机器人用户编号
     * @param guid            微信机器人标识
     * @param orderId         违规单编号
     * @param companyName     广告账户名称
     * @param uid             广告账户编号
     * @param custName        所属客户名称
     * @param responsName     客户负责人姓名
     * @param deptName        负责人部门名称
     * @param illegalReason   违规原因
     * @param actionType      处罚类型
     * @param pushTime        处罚时间
     * @param level           处罚等级
     * @param complaintStatus 申诉状态
     * @param rejectReason    驳回原因
     */
    public void appealStatusNoChangeReminder(String groupId, String wechatUserId, String guid, String orderId, String companyName, Long uid,
                                             String custName, String responsName, String deptName,
                                             String illegalReason,String actionType, String pushTime,
                                             String level,String complaintStatus, String rejectReason) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("【申诉状态变更提醒】").append("\n");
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
        sbMsg.append("驳回原因：").append(rejectReason);
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        sendWxMsg.setGuid(guid);
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        Result<Boolean> sendWxResult = wechatFeignService.sendWxMessage(sendWxMsg);
    }
}
