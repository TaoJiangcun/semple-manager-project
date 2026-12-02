package com.semple.manager.payrecord.util;

import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.out.vo.req.SendWxMessageVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * @ClassName WechatMsgTemplateUtil
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/14 11:05
 * @Version 1.0
 */
@Component
@Slf4j
public class WechatMsgTemplateUtil {


    @Autowired
    private WechatFeignService wechatFeignService;


    /***
     * 客户打款到账通知
     * @author aofaming
     * @date 2024/11/14 11:11
     * @param groupId
     * @param wechatUserId
     * @param payAcctName
     * @param payAcctNo
     * @param collectAcctName
     * @param collectAcctNo
     * @param amount
     * @param receiptTime
     * @param totalAmount
     */
    public void custPayRecordMsg(String groupId, String wechatUserId, String guid, String payAcctName, String payAcctNo,
                                 String collectAcctName, String collectAcctNo, BigDecimal amount, String receiptTime, BigDecimal totalAmount) {
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("打款账户：").append(payAcctName).append("\n");
        sbMsg.append("打款账号：").append(payAcctNo).append("\n");
        sbMsg.append("收款账户：").append(collectAcctName).append("\n");
        sbMsg.append("收款账号：").append(collectAcctNo).append("\n");
        sbMsg.append("打款金额：").append(amount).append("\n");
        sbMsg.append("打款日期：").append(receiptTime).append("\n");
        sbMsg.append("资金账户余额变更为：").append(totalAmount).append("\n");
        SendWxMessageVo sendWxMsg = new SendWxMessageVo();
        sendWxMsg.setWechatUserId(wechatUserId);
        sendWxMsg.setConversationId(groupId);
        sendWxMsg.setType("content");
        String content = sbMsg.toString();
        sendWxMsg.setTextContent(content);
        sendWxMsg.setGuid(guid);
        Result<Boolean> sendWxResult = wechatFeignService.sendWxMessage(sendWxMsg);
    }
}
