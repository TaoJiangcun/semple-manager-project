package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.AgentConfigInfoFeignService;
import com.semple.manager.feign.base.CustomerReserveFeignService;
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
 * @ClassName WechatRechargeMsgReceiver
 * @Description 二级代理商充值
 * @Author aofaming
 * @Date 2024/8/26 18:27
 * @Version 1.0
 */
@Slf4j
public class WechatSencodRechargeMsgReceiver implements Runnable {


    private TransRecordFeginService transRecordFeginService;

    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;

    @Autowired
    private WechatService wechatAbstractServiceImpl;

    @Autowired
    private WxSaasService wxSaasService;


    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private AgentConfigInfoFeignService agentConfigInfoFeignService;


    private String message;



    public WechatSencodRechargeMsgReceiver(TransRecordFeginService transRecordFeginService, String message,CustomerReserveFeignService customerReserveFeignService,
                                           WechatService wechatAbstractServiceImpl,RedisUtils redisUtils,FeishuMessageTemplateUtil feishuMessageTemplateUtil,AgentConfigInfoFeignService agentConfigInfoFeignService){
        this.transRecordFeginService = transRecordFeginService;
        this.message = message;
        this.customerReserveFeignService = customerReserveFeignService;
        this.wechatAbstractServiceImpl = wechatAbstractServiceImpl;
        this.redisUtils = redisUtils;
        this.feishuMessageTemplateUtil = feishuMessageTemplateUtil;
        this.agentConfigInfoFeignService = agentConfigInfoFeignService;
    }



    public void run()  {
        try {
            log.info("收到充值消息，{}", message);
            JSONObject transferJson = new JSONObject(message);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");
            String customerReserveId = transferJson.getString("customerReserveId");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            BigDecimal totalRebateAmount = transferJson.getBigDecimal("totalRebateAmount");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            String agentDomain = transferJson.optString("agentDomain");
            Long agentId = transferJson.getLong("agentId");
            String groupName =transferJson.optString("groupName");
            String custName =transferJson.optString("custName");
            Long corporateId =transferJson.getLong("corporateId");
            String responsOpenUserId =transferJson.getString("responsOpenUserId");


            List<Long> accountIds = new ArrayList<>();
            JSONArray accountIdsJson = transferJson.getJSONArray("accountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                accountIds.add(accountIdsJson.getLong(i));
            }
            List<AddTransRecordReqVo> transRecordList = new ArrayList<>();
            String[] ids = new String[transferRecordArray.length()];
            String isBrand = null;
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                AddTransRecordReqVo addTransRecordReqVo = new AddTransRecordReqVo();
                addTransRecordReqVo.setId(transferRecord.getString("id"));
                ids[i] = transferRecord.getString("id");
                addTransRecordReqVo.setAgentId(transferRecord.getLong("agentId"));
                addTransRecordReqVo.setAcctTypeName(transferRecord.getString("acctTypeName"));
                addTransRecordReqVo.setAcctTypeId(transferRecord.getLong("acctTypeId"));
                addTransRecordReqVo.setTranType(transferRecord.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transferRecord.getString("acctId"));
                addTransRecordReqVo.setCustomerReserveId(transferRecord.getString("customerReserveId"));
                addTransRecordReqVo.setTranInAdvId(transferRecord.getLong("tranInAdvId"));
                addTransRecordReqVo.setTranInAdvName(transferRecord.getString("tranInAdvName"));
                addTransRecordReqVo.setTranOutAdvId(transferRecord.getLong("tranOutAdvId"));
                addTransRecordReqVo.setTranOutAdvName(transferRecord.getString("tranOutAdvName"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setCustId(transferRecord.getString("custId"));
                addTransRecordReqVo.setAmount(transferRecord.getBigDecimal("amount"));
                isBrand = transferRecord.getString("isBrand");
                addTransRecordReqVo.setRebatePolicy(transferRecord.getBigDecimal("rebatePolicy"));
                addTransRecordReqVo.setRebateTypeName(transferRecord.getString("rebateTypeName"));
                addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                transRecordList.add(addTransRecordReqVo);
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            Result addTransRecordResult = transRecordFeginService.add(transRecordList);
            if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                return;
            }
            //获取资金账户余额
            Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
            if (!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取资金账户余额失败,code:{},msg:{}", getReserveAmountResult.getCode(), getReserveAmountResult.getMsg());
                return;
            }
            //垫款
            BigDecimal availAmount = getReserveAmountResult.getData().getAvailableAmout();
            if (BigDecimal.ZERO.compareTo(availAmount.subtract(totalRebateAmount)) > 0) {
                //备款余额不足
                Result<Integer> updateStatusResult = transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(), "资金账户余额不足");
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,"资金账户余额为：" + availAmount + " 资金账户余额不足!", roomConversationId, atList,clientIp);
                return;
            }
            //更新备款冻结金额为冻结金额+充值金额
            Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId, totalRebateAmount);
            if (!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("更新备款冻结金额失败,code:{},msg:{}", updateFrozenAmountResult.getCode(), updateFrozenAmountResult.getMsg());
                return;
            }

            //获取代理商一站式配置
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, "ONE_STOP_ACCT");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置一站式信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                return;
            }
            if (agentConfigResult.getData() == null) {
                wxSaasService.sendRoomAtMessage(guid,"退款失败，请联系销售处理！", roomConversationId, atList,clientIp);
                return;
            }
            JSONObject agentConfigJson = new JSONObject(agentConfigResult.getData().get(0).getConfig());
            Map<String, Object> rpaParams = new HashMap<>();
            String id = UUidUtil.getUUid();
            rpaParams.put("id", id);
            rpaParams.put("callback_domain", agentDomain.replace("http://", ""));
            rpaParams.put("email", agentConfigJson.getString("email"));
            rpaParams.put("password", agentConfigJson.getString("password"));
            rpaParams.put("transfer_out_id", transRecordList.get(0).getTranOutAdvId());
            rpaParams.put("transfer_in_id", transRecordList.get(0).getTranInAdvId());
            rpaParams.put("amount", transRecordList.get(0).getAmount());
            if (isBrand.equals(BaseConstant.CASH_TYPE_NOBRAND)) {
                rpaParams.put("transfer_type", 2);
            } else {
                rpaParams.put("transfer_type", 1);
            }
            String transResult = HttpClientUtils.doPostRpa("http://"+clientIp+":5000/api/start-transfer", JsonUtils.toJson(rpaParams));
            JSONObject transResultJson = new JSONObject(transResult);
            if (transResultJson.getString("code").equals("202")) {
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id), "false");
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_RPA_RECHARGE_KEY, id), message, 600);
                int i = 0;
                while (true) {
                    log.info("充值回调监听次数：{},充值回调处理状态：{}",i,redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id)));
                    if (redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id)).equals("true")) {
                        break;
                    }
                    Thread.sleep(1000);
                    if (i > 86400) {
                        if (redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id)).equals("false")) {
                            //备款余额不足
                            Result<Integer>  updateStatusResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"交易超时，未返回结果");
                            break;
                        }
                    }
                    i++;
                }
            } else {
                Result<Integer>  updateStatusResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"交易超时，未返回结果");
                wxSaasService.sendRoomAtMessage(guid,"充值失败，请联系销售处理！", roomConversationId, atList,clientIp);
                // token失效发送飞书消息
               //  发送飞书消息
                feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "链接超时，发起充值失败", TransferTypeEnum.RECHARGE);
            }
        } catch (Exception e) {
            log.error("充值消息 mq 消费异常：{}", ExceptionUtils.getThrowables(e));
        }
    }
}
