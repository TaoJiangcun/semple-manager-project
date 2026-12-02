package com.semple.manager.base.mq;

import com.rabbitmq.client.Channel;
import com.semple.manager.base.bean.xhs.vo.ImportXhsAdvertiserAcctRecordVo;
import com.semple.manager.base.service.xhs.XhsAdvertiserAcctInfoService;
import com.semple.manager.base.service.xhs.XhsTransRecordService;
import com.semple.manager.base.vo.resp.xhs.ImportXhsTransRecordVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ImportXhsTransRecordReceiver {


    @Autowired
    private XhsTransRecordService xhsTransRecordService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.IMPORT_XHS_TRANS_RECORD_QUEUE),key = RabbitMqConstant.IMPORT_XHS_TRANS_RECORD_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.IMPORT_XHS_TRANS_RECORD_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        try{
            log.info("收到导入小红书交易记录消息，{}",msg);
            Map<String, Object> map = JsonUtils.fromJson(msg, Map.class);
            String userId = (String) map.get("userId");
            Long corporateId = ((Number)  map.get("corporateId")).longValue();
            String fileName = (String) map.get("fileName");
            List<ImportXhsTransRecordVo> importXhsTransRecordVoList = JsonUtils.toList((String)map.get("importXhsTransRecordVoList"), ImportXhsTransRecordVo.class);
            log.info("导入小红书交易记录开始，{}", JsonUtils.toJson(importXhsTransRecordVoList));
            xhsTransRecordService.doImportExcel(importXhsTransRecordVoList,userId, corporateId, fileName);
        }catch (Exception e){
            log.error("导入小红书交易记录mq处理异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }
}
