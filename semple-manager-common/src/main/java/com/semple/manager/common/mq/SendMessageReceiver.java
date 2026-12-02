package com.semple.manager.common.mq;


import com.rabbitmq.client.Channel;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class SendMessageReceiver {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private WechatService wechatAbstractServiceImpl;


    @Autowired
    private WxSaasService wxSaasService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_SEND_MESSAGE_QUEUE), key = RabbitMqConstant.WECHAT_SEND_MESSAGE_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_SEND_MESSAGE_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        try {
            log.info("收到发送微信消息，{}", msg);
            JSONObject msgJson = new JSONObject(msg);

            String msgType = msgJson.getString("type");

            if ((redisUtils.exists(String.format(RedisKeyConstant.WX_MINUTE_MESSAGE_COUNT_KEY, DateUtils.dateTimeToStr(new Date(), "HH:mm")))
                    && Integer.parseInt(redisUtils.get(String.format(RedisKeyConstant.WX_MINUTE_MESSAGE_COUNT_KEY, DateUtils.dateTimeToStr(new Date(), "HH:mm")))) == 2)) {
                while (true) {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        log.error("监听消息睡眠被打断，e{}", ExceptionUtils.getStackTrace(e));
                    }
                    if (!redisUtils.exists(String.format(RedisKeyConstant.WX_MINUTE_MESSAGE_COUNT_KEY, DateUtils.dateTimeToStr(new Date(), "HH:mm")))
                            || Integer.parseInt(redisUtils.get(String.format(RedisKeyConstant.WX_MINUTE_MESSAGE_COUNT_KEY, DateUtils.dateTimeToStr(new Date(), "HH:mm")))) < 2) {
                        try {
                            switch (msgType) {
                                case "roomAt":
                                    List<String> atList = new ArrayList<>();
                                    for (int i = 0; i < msgJson.getJSONArray("at_list").length(); i++) {
                                        atList.add(msgJson.getJSONArray("at_list").getString(i));
                                    }
                                    wxSaasService.sendRoomAtMessage(msgJson.getString("guid")
                                            , msgJson.getString("content"), msgJson.getString("conversation_id"), atList, msgJson.getString("ip"));
                                    break;
                                case "text":
                                    wxSaasService.sendTextMessage(msgJson.getString("guid")
                                            , msgJson.getString("content"), msgJson.getString("conversation_id"), msgJson.getString("ip"));
                                    break;
                                case "image":
                                    wxSaasService.sendImage(msgJson.getString("guid")
                                            , msgJson.getString("conversation_id"), msgJson.getString("file_id"), msgJson.getInt("size")
                                            , msgJson.getInt("image_width"), msgJson.getInt("image_height"), msgJson.getString("aes_key"), msgJson.getString("md5"), msgJson.getString("ip"),null);
                                    break;
                                default:
                                    log.error("未知消息类型：{}", msgType);
                                    break;
                            }
                        } catch (Exception e) {
                            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
                        }
                        break;
                    }
                }
            } else {
                try {
                    switch (msgType) {
                        case "roomAt":
                            List<String> atList = new ArrayList<>();
                            for (int i = 0; i < msgJson.getJSONArray("at_list").length(); i++) {
                                atList.add(msgJson.getJSONArray("at_list").getString(i));
                            }
                            wxSaasService.sendRoomAtMessage(msgJson.getString("guid")
                                    , msgJson.getString("content"), msgJson.getString("conversation_id"), atList, msgJson.getString("ip"));
                            break;
                        case "text":
                            wxSaasService.sendTextMessage(msgJson.getString("guid")
                                    , msgJson.getString("content"), msgJson.getString("conversation_id"), msgJson.getString("ip"));
                            break;
                        case "image":
                            wxSaasService.sendImage(msgJson.getString("guid")
                                    , msgJson.getString("conversation_id"), msgJson.getString("file_id"), msgJson.getInt("size")
                                    , msgJson.getInt("image_width"), msgJson.getInt("image_height"), msgJson.getString("aes_key"), msgJson.getString("md5"), msgJson.getString("ip"),null);
                            break;
                        default:
                            log.error("未知消息类型：{}", msgType);
                            break;
                    }


                } catch (Exception e) {
                    log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
                }
            }
        } catch (Exception e) {
            log.error("发送微信消息 mq 消费异常：{}", ExceptionUtils.getThrowables(e));
        }

    }
}
