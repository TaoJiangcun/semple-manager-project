package com.semple.manager.base.mq;

import cn.hutool.core.util.ObjectUtil;
import com.rabbitmq.client.Channel;
import com.semple.manager.base.service.ocean.TransRecordOceanSecondaryService;
import com.semple.manager.base.service.ocean.TransRecordSecondaryService;
import com.semple.manager.base.vo.resp.ImportOceanSecondaryReqVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryByKwaiRespVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryByTencentRespVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryCommonRespVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.util.GlobalConstant;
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
public class ImportSecondaryTransRecordReceiver {

    @Autowired
    private TransRecordSecondaryService transRecordSecondaryService;

    @Autowired
    private TransRecordOceanSecondaryService transRecordOceanSecondaryService;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_QUEUE),key = RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.IMPORT_SECONDARY_TRANS_RECORD_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        try{
            log.info("收到导入二代订单交易记录消息，{}",msg);
            Map<String, Object> map = JsonUtils.fromJson(msg, Map.class);
            String userId = (String) map.get("userId");
            String platformId = (String) map.get("platformId");
            Long corporateId = ((Number)  map.get("corporateId")).longValue();
            String fileName = (String) map.get("fileName");
            if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_OCEAN_ID)) {
                List<ImportOceanSecondaryReqVo>  importList = JsonUtils.toList((String)map.get("importList"), ImportOceanSecondaryReqVo.class);
                transRecordOceanSecondaryService.doImportOceanExcel(importList, userId, corporateId, fileName, platformId);
            } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                List<ImportTransRecordSecondaryByKwaiRespVo> importList = JsonUtils.toList((String)map.get("importList"), ImportTransRecordSecondaryByKwaiRespVo.class);
                transRecordSecondaryService.doImportKwaiExcel(importList, userId, corporateId, fileName, platformId);
            } else if (ObjectUtil.equal(platformId, GlobalConstant.PLATFORM_TENCENT_ID)) {
                List<ImportTransRecordSecondaryByTencentRespVo> importList = JsonUtils.toList((String)map.get("importList"), ImportTransRecordSecondaryByTencentRespVo.class);
                transRecordSecondaryService.doImportTencentExcel(importList, userId, corporateId, fileName, platformId);
            } else {
                List<ImportTransRecordSecondaryCommonRespVo> importList = JsonUtils.toList((String)map.get("importList"), ImportTransRecordSecondaryCommonRespVo.class);
                log.info("导入二代订单交易记录开始，{}", JsonUtils.toJson(importList));
                transRecordSecondaryService.doImportCommonExcel(importList,userId, corporateId, fileName,platformId);
            }
        }catch (Exception e){
            log.error("导入二代订单交易记录mq处理异常：{}", ExceptionUtils.getStackTrace(e));
        }
    }
}
