package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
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
 * @ClassName WechatTransferMsgReceiver
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/22 15:33
 * @Version 1.0
 */
@Slf4j
public class WechatSecondTransferMsgReceiver implements Runnable {

    private TransRecordFeginService transRecordFeginService;

    private WxSaasService wxSaasService;
    private RedisUtils redisUtils;

    private CustomerReserveFeignService customerReserveFeignService;


    private AgentConfigInfoFeignService agentConfigInfoFeignService;


    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    private String message;

    public WechatSecondTransferMsgReceiver(TransRecordFeginService transRecordFeginService, String message,
                                           WxSaasService wxSaasService,RedisUtils redisUtils,FeishuMessageTemplateUtil feishuMessageTemplateUtil,
                                         AgentConfigInfoFeignService agentConfigInfoFeignService,CustomerReserveFeignService customerReserveFeignService) {
        this.transRecordFeginService = transRecordFeginService;
        this.message = message;
        this.wxSaasService = wxSaasService;
        this.redisUtils = redisUtils;
        this.feishuMessageTemplateUtil = feishuMessageTemplateUtil;
        this.agentConfigInfoFeignService = agentConfigInfoFeignService;
        this.customerReserveFeignService = customerReserveFeignService;
    }


    public void run() {
        try {
            log.info("转账收到mq消息:{}",message);
            JSONObject transferJson = new JSONObject(message);
            String guid = transferJson.getString("guid");
            String clientIp = transferJson.getString("ip");
            String roomConversationId = transferJson.getString("roomConversationId");
            String senderName = transferJson.getString("senderName");


            Long agentId = transferJson.getLong("agentId");
            String acctId = transferJson.getString("acctId");
            String acctTypeClassName = transferJson.getString("acctTypeClassName");
            String customerReserveId = transferJson.optString("customerReserveId");
            String responsOpenUserId = transferJson.optString("responsOpenUserId");
            String groupName = transferJson.optString("groupName");
            String authOwner = transferJson.optString("authOwner");
            String agentDomain = transferJson.optString("agentDomain");
            String custName = transferJson.optString("custName");
            Long corporateId = transferJson.getLong("corporateId");
            BigDecimal totalTranAmount = transferJson.getBigDecimal("totalTranAmount");
            BigDecimal brandAmount = transferJson.optBigDecimal("brandAmount",BigDecimal.ZERO);
            BigDecimal noBrandAmount = transferJson.optBigDecimal("noBrandAmount",totalTranAmount);
            BigDecimal totalTransferOutRebateAmount = transferJson.getBigDecimal("totalTransferOutRebateAmount");
            BigDecimal totalTransferInRebateAmount = transferJson.getBigDecimal("totalTransferInRebateAmount");
            Long remitterAccountId = transferJson.getLong("remitterAccountId");
            List<Long> payeeAccountIds = new ArrayList<>();
            JSONArray accountIdsJson =transferJson.getJSONArray("payeeAccountIds");
            for (int i = 0; i < accountIdsJson.length(); i++) {
                payeeAccountIds.add(accountIdsJson.getLong(i));
            }
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String[] ids = new String[transferRecordArray.length()];
            List<AddTransRecordReqVo>  transRecordList = new ArrayList<>();

            String isBrand = null;
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                AddTransRecordReqVo addTransRecordReqVo = new AddTransRecordReqVo();
                addTransRecordReqVo.setId(transferRecord.getString("id"));
                ids[i] = transferRecord.getString("id");
                isBrand = transferRecord.optString("isBrand");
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
                addTransRecordReqVo.setCustId(transferRecord.getString("custId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setAmount(transferRecord.getBigDecimal("amount"));
                addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                transRecordList.add(addTransRecordReqVo);
            }

            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            Result<Integer> addTransRecordResult = transRecordFeginService.add(transRecordList);
            if (!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("添加交易记录失败,code:{},msg:{}", addTransRecordResult.getCode(), addTransRecordResult.getMsg());
                return;
            }
            //如果转出账户返点后金额小于转入账户返点后金额，则需要扣减资金账户，需要判断资金账户余额是否足够，如果足够则需要冻结 多出的金额
            if(totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount)< 0){
                //获取资金账户余额
                Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
                if(!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("获取资金账户余额失败,code:{},msg:{}",getReserveAmountResult.getCode(),getReserveAmountResult.getMsg());
                    return;
                }
                //垫款
                BigDecimal availAmount =getReserveAmountResult.getData().getAvailableAmout();
                if(BigDecimal.ZERO.compareTo(availAmount.subtract(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount))) > 0){
                    //备款余额不足
                    Result<Integer>  updateStatusResult =transRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"资金账户余额不足");
                    //发送企业微信消息
                    String wxMsg = "\n总转出："+totalTransferOutRebateAmount+"\n"+"总转入："+totalTransferInRebateAmount+"\n"
                            +"需补金额："+totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount)+"\n"+"资金账户余额："+availAmount+"\n"+"资金账户余额不足！";

                    wxSaasService.sendRoomAtMessage(guid,wxMsg, roomConversationId, atList,clientIp);
                    return;
                }
                //更新备款冻结金额为冻结金额+充值金额
                Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId,totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount));
                if(!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("更新备款冻结金额失败,code:{},msg:{}",updateFrozenAmountResult.getCode(),updateFrozenAmountResult.getMsg());
                    return;
                }
            }


            //获取代理商一站式配置
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(agentId, "ONE_STOP_ACCT");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置一站式信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                wxSaasService.sendRoomAtMessage(guid,"转账失败，请联系销售处理！", roomConversationId, atList,clientIp);
                return;
            }
            if (agentConfigResult.getData()==null){
                wxSaasService.sendRoomAtMessage(guid,"转账失败，请联系销售处理！", roomConversationId, atList,clientIp);
                return;
            }

            JSONObject agentConfigJson =new JSONObject(agentConfigResult.getData().get(0).getConfig());
            Map<String,Object> rpaParams = new HashMap<>();
            String id  = UUidUtil.getUUid();
            rpaParams.put("id",id);
            rpaParams.put("callback_domain",agentDomain.replace("http://",""));
            rpaParams.put("email",agentConfigJson.getString("email"));
            rpaParams.put("password",agentConfigJson.getString("password"));
            rpaParams.put("transfer_out_id",transRecordList.get(0).getTranOutAdvId());
            rpaParams.put("transfer_in_id",transRecordList.get(0).getTranInAdvId());
            rpaParams.put("amount",transRecordList.get(0).getAmount());
            if(isBrand.equals(BaseConstant.CASH_TYPE_NOBRAND)){
                rpaParams.put("transfer_type",2);
            }else {
                rpaParams.put("transfer_type",1);
            }
            String transResult = HttpClientUtils.doPostRpa("http://"+clientIp+":5000/api/start-transfer", JsonUtils.toJson(rpaParams));
            JSONObject transResultJson = new JSONObject(transResult);
            if (transResultJson.getString("code").equals("202")) {
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id), "false");
                redisUtils.set(String.format(RedisKeyConstant.WECHAT_RPA_RECHARGE_KEY, id), message, 600);
                int i = 0;
                while (true) {
                    log.info("转账回调监听次数：{},转账回调处理状态：{}",i,redisUtils.get(String.format(RedisKeyConstant.WECHAT_RPA_TRAN_DONE_KEY, id)));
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
                wxSaasService.sendRoomAtMessage(guid,"转账失败，请联系销售处理！", roomConversationId, atList,clientIp);
                //  发送飞书消息
                feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "链接超时，发起转账失败", TransferTypeEnum.TRANS);
            }
        } catch (Exception e) {
            log.error("转账mq消息消费 失败，{}", ExceptionUtils.getThrowables(e));
        }
    }
}
