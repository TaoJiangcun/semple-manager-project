package com.semple.manager.base.mq;

import com.rabbitmq.client.Channel;
import com.semple.manager.base.bean.vo.ImportTxAdvertiserAcctRecordVo;
import com.semple.manager.base.bean.xhs.vo.ImportXhsAdvertiserAcctRecordVo;
import com.semple.manager.base.service.tx.TxAdvertiserAcctInfoService;
import com.semple.manager.base.service.xhs.XhsAdvertiserAcctInfoService;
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
public class ImportTxAdvertiserAcctReceiver {



    @Autowired
    private TxAdvertiserAcctInfoService txAdvertiserAcctInfoService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.IMPORT_TX_ADV_ACCT_QUEUE),key = RabbitMqConstant.IMPORT_TX_ADV_ACCT_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.IMPORT_TX_ADV_ACCT_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        try{
            log.info("收到导入腾讯广告账户消息，{}",msg);
            Map<String, Object> map = JsonUtils.fromJson(msg, Map.class);
            String createUser = (String) map.get("createUser");
            Long corporateId = ((Number)  map.get("corporateId")).longValue();
            String fileName = (String) map.get("fileName");
            List<ImportTxAdvertiserAcctRecordVo> importTxAdvertiserAcctRecordVos = JsonUtils.toList((String)map.get("importTxAdvertiserAcctRecordVos"), ImportTxAdvertiserAcctRecordVo.class);
            log.info("导入腾讯广告账户开始，{}", JsonUtils.toJson(importTxAdvertiserAcctRecordVos));
            txAdvertiserAcctInfoService.doImportExcel(importTxAdvertiserAcctRecordVos,createUser, corporateId, fileName);
        }catch (Exception e){
            log.error("导入腾讯广告账户mq处理异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }
}
