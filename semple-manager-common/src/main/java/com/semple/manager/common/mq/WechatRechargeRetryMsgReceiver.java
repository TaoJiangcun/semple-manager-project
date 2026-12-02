package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @ClassName WechatRechargeRetryMsgReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/27 15:20
 * @Version 1.0
 */

@Component
@Slf4j
public class WechatRechargeRetryMsgReceiver {


    @Autowired
    private OceanTransferService oceanAdTransferService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_RECHAGRE_RETRY_QUEUE),key = RabbitMqConstant.WECHAT_RECHAGRE_RETRY_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_RECHAGRE_RETRY_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        try{
            JSONObject transferJson = new JSONObject(msg);
            ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
            executor.submit(() -> {
               String accessToken = transferJson.getString("accessToken");
               Long agentId = transferJson.getLong("agentId");
               String transferBizRequestNo = transferJson.getString("transferBizRequestNo");
               String transferSerial = transferJson.getString("transferSerial");
               JSONObject transfer = transferJson.getJSONObject("transferJson");
               JSONObject tranJson = transfer.getJSONObject("map");
               String domainName = transferJson.getString("domainName");
               int retryCount = transferJson.getInt("retryCount");
               TransferTypeEnum typeEnum = transferJson.getEnum(TransferTypeEnum.class,"typeEnum");
               oceanAdTransferService.queryTransferDetailRetry(accessToken,agentId,transferBizRequestNo,transferSerial,tranJson,domainName,retryCount,typeEnum,null,null);
            });
        }catch (Exception e){
            log.error("交易失败消费 失败，{}", ExceptionUtils.getThrowables(e));
        }
    }
}
