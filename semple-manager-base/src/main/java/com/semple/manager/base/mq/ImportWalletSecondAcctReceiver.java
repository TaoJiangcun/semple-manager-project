package com.semple.manager.base.mq;

import com.rabbitmq.client.Channel;
import com.semple.manager.base.service.ocean.WalletSecondAcctInfoService;
import com.semple.manager.base.vo.resp.ocean.ImportWalletSecondAcctInfoRespVo;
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

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/12/3 16:46
 * @description:
 */
@Component
@Slf4j
public class ImportWalletSecondAcctReceiver {

    @Autowired
    private WalletSecondAcctInfoService walletSecondAcctInfoService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.IMPORT_WALLET_SECONDARY_ACCT_INFO_QUEUE), key = RabbitMqConstant.IMPORT_WALLET_SECONDARY_ACCT_INFO_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.IMPORT_WALLET_SECONDARY_ACCT_INFO_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) {
        try {
            log.info("收到导入巨量二代钱包消息，{}", msg);
            Map<String, Object> map = JsonUtils.fromJson(msg, Map.class);
            String userId = (String) map.get("userId");
            Long corporateId = ((Number) map.get("corporateId")).longValue();
            String fileName = (String) map.get("fileName");

            List<ImportWalletSecondAcctInfoRespVo> importList = JsonUtils.toList((String) map.get("importList"), ImportWalletSecondAcctInfoRespVo.class);
            walletSecondAcctInfoService.doImportExcel(importList, userId, corporateId, fileName);
        } catch (Exception e) {
            log.error("导入导入巨量二代钱包mq处理异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }
}
