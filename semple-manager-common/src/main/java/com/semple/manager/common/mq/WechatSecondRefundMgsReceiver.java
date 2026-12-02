package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.UpdateTransRecordFailStatusReqVo;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.QueryCanTransferResultBean;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.feign.base.TransRecordFeginService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName WechatRefundMgsReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/30 13:03
 * @Version 1.0
 */
@Slf4j
public class WechatSecondRefundMgsReceiver implements Runnable {

    @Autowired
    private TransRecordFeginService transRecordFeginService;


    private WxSaasService wxSaasService;

    private RedisUtils redisUtils;


    private AgentConfigInfoFeignService agentConfigInfoFeignService;


    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    private String message;


    public WechatSecondRefundMgsReceiver(TransRecordFeginService transRecordFeginService, String message,
                                         WxSaasService wxSaasService,RedisUtils redisUtils,FeishuMessageTemplateUtil feishuMessageTemplateUtil,
                                         AgentConfigInfoFeignService agentConfigInfoFeignService) {
        this.transRecordFeginService = transRecordFeginService;
        this.message = message;
        this.wxSaasService = wxSaasService;
        this.redisUtils = redisUtils;
        this.feishuMessageTemplateUtil = feishuMessageTemplateUtil;
        this.agentConfigInfoFeignService = agentConfigInfoFeignService;
    }

    public void run(){
        try{
            log.info("收到退款消息，{}",message);
            JSONObject transferJson = new JSONObject(message);
            String guid =transferJson.getString("guid");
            String clientIp =transferJson.getString("ip");
            Long agentId = transferJson.getLong("agentId");
            String roomConversationId =transferJson.getString("roomConversationId");
            String senderName =transferJson.getString("senderName");
            String agentDomain =transferJson.optString("agentDomain");

            String responsOpenUserId =transferJson.optString("responsOpenUserId");
            String groupName =transferJson.optString("groupName");
            String custName =transferJson.optString("custName");
            Long corporateId =transferJson.getLong("corporateId");
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            JSONArray transRecordArray = transferJson.getJSONArray("transferRecordList");
            List<AddTransRecordReqVo> addTransRecordList = new ArrayList<>();
            String[] ids = new String[transRecordArray.length()];

            String isBrand=null;
            for (int i = 0; i < transRecordArray.length(); i++){
                JSONObject transRecordJson = transRecordArray.getJSONObject(i);
                AddTransRecordReqVo addTransRecordReqVo = new AddTransRecordReqVo();
                addTransRecordReqVo.setId(transRecordJson.getString("id"));
                ids[i] = transRecordJson.getString("id");
                addTransRecordReqVo.setAgentId(transRecordJson.getLong("agentId"));
                addTransRecordReqVo.setAcctTypeName(transRecordJson.getString("acctTypeName"));
                isBrand = transRecordJson.getString("isBrand");
                addTransRecordReqVo.setAcctTypeId(transRecordJson.getLong("acctTypeId"));
                addTransRecordReqVo.setTranType(transRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transRecordJson.getString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transRecordJson.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transRecordJson.getLong("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transRecordJson.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transRecordJson.getLong("tranOutAdvId"));
                addTransRecordReqVo.setTranOutAdvName(transRecordJson.getString("tranOutAdvName"));
                addTransRecordReqVo.setCustId(transRecordJson.getString("custId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setAmount(transRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                addTransRecordList.add(addTransRecordReqVo);
            }
            Result<Integer> addTransRecordResult  =transRecordFeginService.add(addTransRecordList);
            if(!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("添加交易记录失败,code:{},msg:{}",addTransRecordResult.getCode(),addTransRecordResult.getMsg());
                return;
            }


            //获取代理商一站式配置
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, "ONE_STOP_ACCT");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置一站式信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                return;
            }
            if (agentConfigResult.getData()==null){
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                return;
            }
            JSONObject agentConfigJson =new JSONObject(agentConfigResult.getData().get(0).getConfig());
            Map<String,Object> rpaParams = new HashMap<>();
            String id  = UUidUtil.getUUid();
            rpaParams.put("id",id);
            rpaParams.put("callback_domain",agentDomain.replace("http://",""));
            rpaParams.put("email",agentConfigJson.getString("email"));
            rpaParams.put("password",agentConfigJson.getString("password"));
            rpaParams.put("transfer_out_id",addTransRecordList.get(0).getTranOutAdvId());
            rpaParams.put("transfer_in_id",addTransRecordList.get(0).getTranInAdvId());
            rpaParams.put("amount",addTransRecordList.get(0).getAmount());
            if(isBrand.equals(BaseConstant.CASH_TYPE_NOBRAND)){
                rpaParams.put("transfer_type",2);
            }else {
                rpaParams.put("transfer_type",1);
            }
            String transResult = HttpClientUtils.doPostRpa("http://"+clientIp+":5000/api/start-transfer", JsonUtils.toJson(rpaParams));
            JSONObject transResultJson = new JSONObject(transResult);
            if (transResultJson.getString("code").equals("202")) {
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id), "false");
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_RPA_RECHARGE_KEY, id),message,600);
                int i = 0;
                while (true) {
                    log.info("退款回调监听次数：{},退款回调处理状态：{}",i,redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id)));
                    if (redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id)).equals("true")) {
                        break;
                    }
                    Thread.sleep(1000);
                    if (i > 86400) {
                        if (redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id)).equals("false")) {
                            Result<Integer>  updateStatusResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"交易超时，未返回结果");
                            break;
                        }
                    }
                    i++;
                }
            } else {
                Result<Integer>  updateStatusResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"交易超时，未返回结果");
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                //  发送飞书消息
                feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "链接超时，发起退款失败", TransferTypeEnum.REFUND);
            }
        }catch (Exception e){
            log.error("退款mq消息消费 失败，{}", ExceptionUtils.getThrowables(e));
        }
    }
}
