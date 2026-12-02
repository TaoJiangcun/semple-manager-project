package com.semple.manager.common.mq;

import com.rabbitmq.client.Channel;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.WalletCanTransferResultBean;
import com.semple.manager.common.service.OceanWalletService;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.util.UUidUtil;
import com.semple.manager.feign.base.CustomerReserveFeignService;
import com.semple.manager.feign.base.WalletTransRecordFeginService;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class WechatWalletRechargeMsgReceiver {


    @Autowired
    private WalletTransRecordFeginService walletTransRecordFeginService;


    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;


    @Autowired
    private WechatService wechatAbstractServiceImpl;


    @Autowired
    private WxSaasService wxSaasService;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;


    @Autowired
    private OceanWalletService oceanWalletService;

    @Autowired
    private RedisUtils redisUtils;


    @RabbitListener(bindings = @QueueBinding(value = @Queue(name = RabbitMqConstant.WECHAT_WALLET_RECHAGRE_QUEUE),key = RabbitMqConstant.WECHAT_WALLET_RECHAGRE_ROUTING_KEY,
            exchange = @Exchange(value = RabbitMqConstant.WECHAT_WALLET_RECHAGRE_EXCHANGE, type = ExchangeTypes.DIRECT)))
    public void handerMsg(String msg, Message message, Channel channel) throws IOException {
        log.info("接收到钱包充值消息：{}",msg);
        try{
            JSONObject transferJson = new JSONObject(msg);
            String guid =transferJson.getString("guid");
            String clientIp =transferJson.getString("ip");
            String roomConversationId =transferJson.getString("roomConversationId");
            String senderName =transferJson.getString("senderName");
            String custId =transferJson.getString("custId");
            Long agentId =transferJson.getLong("agentId");
            BigDecimal totalTranAmount =transferJson.getBigDecimal("totalTranAmount");
            BigDecimal totalRebateAmount =transferJson.getBigDecimal("totalRebateAmount");
            String customerReserveId =transferJson.optString("customerReserveId");
            String authOwner =transferJson.optString("authOwner");
            JSONArray transferRecordArray = transferJson.getJSONArray("transferRecordList");
            String groupName =transferJson.optString("groupName");
            String custName =transferJson.optString("custName");
            Long corporateId =transferJson.getLong("corporateId");
            String agentDomain =transferJson.optString("agentDomain");
            String acctId =transferJson.getString("acctId");
            String mainWalletName =transferJson.optString("mainWalletName");
            Long mainWalletId =transferJson.getLong("mainWalletId");
            BigDecimal noBrandAmount = transferJson.optBigDecimal("noBrandAmount",BigDecimal.ZERO);
            BigDecimal brandAmount = transferJson.optBigDecimal("brandAmount",BigDecimal.ZERO);
            String responsOpenUserId =transferJson.getString("responsOpenUserId");
            List<Long> walletIds = new ArrayList<>();
            JSONArray walletIdsJson =transferJson.getJSONArray("walletIds");
            for (int i = 0; i < walletIdsJson.length(); i++) {
                walletIds.add(walletIdsJson.getLong(i));
            }
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            Map<String,BigDecimal> payeeDetailMap = new HashMap<>();
            Map<String,String> payeeIsBrandMap = new HashMap<>();
            Map<String,String> payeeBussinessLineMap = new HashMap<>();
            List<AddWalletTransRecordReqVo> addWalletTransRecordList = new ArrayList<>();
            for (int i = 0; i < transferRecordArray.length(); i++){
                AddWalletTransRecordReqVo addTransRecordReqVo = new AddWalletTransRecordReqVo();
                JSONObject transferRecordJson = transferRecordArray.getJSONObject(i);
                addTransRecordReqVo.setId(transferRecordJson.getString("id"));
                addTransRecordReqVo.setAgentId(transferRecordJson.getLong("agentId"));
                addTransRecordReqVo.setTranType(transferRecordJson.getInt("tranType"));
                addTransRecordReqVo.setAcctId(transferRecordJson.getString("acctId"));
                addTransRecordReqVo.setAcctTypeName(transferRecordJson.getString("acctTypeName"));
                addTransRecordReqVo.setAcctTypeId(transferRecordJson.getLong("acctTypeId"));
                addTransRecordReqVo.setCustomerReserveId(transferRecordJson.getString("customerReserveId"));
                addTransRecordReqVo.setTranInWalletId(transferRecordJson.getLong("tranInWalletId"));
                addTransRecordReqVo.setTranInWalletName(transferRecordJson.getString("tranInWalletName"));
                payeeDetailMap.put(String.valueOf(transferRecordJson.getLong("tranInWalletId")),transferRecordJson.getBigDecimal("amount"));
                payeeIsBrandMap.put(String.valueOf(transferRecordJson.getLong("tranInWalletId")),transferRecordJson.getString("isBrand"));
                payeeBussinessLineMap.put(String.valueOf(transferRecordJson.getLong("tranInWalletId")), transferRecordJson.optString("businessLines", ""));
                addTransRecordReqVo.setTranOutWalletId(transferRecordJson.getLong("tranOutWalletId"));
                addTransRecordReqVo.setTranOutWalletName(transferRecordJson.getString("tranOutWalletName"));
                addTransRecordReqVo.setCustId(transferRecordJson.getString("custId"));
                addTransRecordReqVo.setTranTime(new Date());
                addTransRecordReqVo.setAmount(transferRecordJson.getBigDecimal("amount"));
                addTransRecordReqVo.setRebatePolicy(transferRecordJson.getBigDecimal("rebatePolicy"));
                addTransRecordReqVo.setRebateTypeName(transferRecordJson.getString("rebateTypeName"));
                addTransRecordReqVo.setTranStatus(TransferStatusEnum.TRANSFER_ING.getStatus());
                addWalletTransRecordList.add(addTransRecordReqVo);
            }
            Result addTransRecordResult = walletTransRecordFeginService.add(addWalletTransRecordList);
            if(!addTransRecordResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("添加交易记录失败,code:{},msg:{}",addTransRecordResult.getCode(),addTransRecordResult.getMsg());
                return;
            }
            String[] ids = new String[transferRecordArray.length()];
            for (int i = 0; i < transferRecordArray.length(); i++) {
                JSONObject transferRecordJson = transferRecordArray.getJSONObject(i);
                ids[i] = transferRecordJson.getString("id");
            }

            //获取资金账户余额
            Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(customerReserveId);
            if(!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("获取资金账户余额失败,code:{},msg:{}",getReserveAmountResult.getCode(),getReserveAmountResult.getMsg());
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setReason("内部调用失败");
                walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                return;
            }
            //垫款
            BigDecimal availAmount =getReserveAmountResult.getData().getAvailableAmout();
            if(BigDecimal.ZERO.compareTo(availAmount.subtract(totalRebateAmount)) > 0){
                //备款余额不足
                Result  updateStatusResult =walletTransRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"资金账户余额不足");
                if(!updateStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                    updateRecordStatus.setIds(ids);
                    updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                    updateRecordStatus.setReason("内部调用失败");
                    walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                }
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,"资金账户余额为：" + availAmount + " 资金账户余额不足!", roomConversationId, atList,clientIp);
                return;
            }
            // 判断是否使用垫款，且垫款当前时间时否能使用
            if(totalRebateAmount.compareTo(availAmount.subtract(getReserveAmountResult.getData().getAvailableAdvances())) > 0 && !getReserveAmountResult.getData().getIsAvailableAdvances()){
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,TransferTypeEnum.RECHARGE.getName()+"失败，请联系销售人员处理", roomConversationId, atList,clientIp);
                String tranInWalletId = String.join(",", payeeDetailMap.keySet());
                // 发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseAdvancesFailMsg(groupName,custName,corporateId,
                        responsOpenUserId,2,TransferTypeEnum.RECHARGE, tranInWalletId);
                Result  updateStatusResult =walletTransRecordFeginService.updateStatus(ids, TransferStatusEnum.FAIL.getStatus(),"今日非垫款时间");
                if(!updateStatusResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("代理商备款余额不足,更新钱包充值失败记录失败,code:{},msg:{}",updateStatusResult.getCode(),updateStatusResult.getMsg());
                }
                return;
            }
            //更新备款冻结金额为冻结金额+充值金额
            Result<Integer> updateFrozenAmountResult = customerReserveFeignService.updateIncrFrozenAmount(customerReserveId,totalRebateAmount);
            if(!updateFrozenAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setReason("内部调用失败");
                walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                return;
            }

            String adAccessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, agentId, "*");
            String qianchuanAccessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, agentId, "*");
            List<String> adAccessTokens = redisUtils.scan(adAccessTokenKey, -1);
            List<String> qianchuanAccessTokens = redisUtils.scan(qianchuanAccessTokenKey, -1);
            //判断token是否存在
            if (CollectionUtils.isEmpty(adAccessTokens)&&CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                //发送企业微信消息
                wxSaasService.sendRoomAtMessage(guid,"充值失败，请联系销售处理！", roomConversationId, atList,clientIp);
                // token失效发送飞书消息
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(groupName,custName,corporateId,
                        responsOpenUserId,"a", TransferTypeEnum.RECHARGE);
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setRebateAmount(totalRebateAmount);
                updateRecordStatus.setReason("token失效");
                updateRecordStatus.setCustomerReserveId(customerReserveId);
                updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                Result<Integer> updateResult =walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("更新钱包充值失败记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                }
                return;
            }
            adAccessTokens =adAccessTokens.stream().filter(token -> !token.split(":")[4].equals("5677")).collect(Collectors.toList());
            qianchuanAccessTokens = qianchuanAccessTokens.stream().filter(token -> !token.split(":")[4].equals("56681")).collect(Collectors.toList());
            String accessToken =null;
            if(!CollectionUtils.isEmpty(adAccessTokens)){
                accessToken = redisUtils.hget(adAccessTokens.get(0), "accessToken");
            }else if(CollectionUtils.isEmpty(adAccessTokens)  &&!CollectionUtils.isEmpty(qianchuanAccessTokens)){
                accessToken = redisUtils.hget(qianchuanAccessTokens.get(0), "accessToken");
            }
            //查询最大可转余额
            List<WalletCanTransferResultBean> walletCanTransferResultList = oceanWalletService.queryCanTransferBlance(accessToken,Long.parseLong(acctId),mainWalletId,walletIds, BaseConstant.TRANSFER_DIRECTION_IN,1
                    ,groupName,custName,corporateId,responsOpenUserId,TransferTypeEnum.RECHARGE,roomConversationId,guid,atList,clientIp);
            if(CollectionUtils.isEmpty(walletCanTransferResultList)){
                //发送企业微信消息
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setRebateAmount(totalRebateAmount);
                updateRecordStatus.setReason("字节返回失败，查询最大可转余额失败");
                updateRecordStatus.setCustomerReserveId(customerReserveId);
                updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                Result<Integer> updateResult =walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("查询最大可转余额失败，更新钱包充值失败记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                }
                return;
            }
            Map<String,BigDecimal> remitterDetailMap = new HashMap<>();
            remitterDetailMap.put(String.valueOf(mainWalletId),totalTranAmount);
            remitterDetailMap.put(mainWalletId +"_brand",brandAmount);
            remitterDetailMap.put(mainWalletId +"_noBrand",noBrandAmount);
            Map<String,String> remitterIsBrandMap = new HashMap<>();
            List<Map<String, Object>> targetAccountList = new ArrayList<>();
            JSONObject checkResultMap =oceanWalletService.checkTransferAmount(walletCanTransferResultList,remitterIsBrandMap,remitterDetailMap,null,payeeIsBrandMap,payeeDetailMap,payeeBussinessLineMap,atList
                    ,roomConversationId,guid,corporateId,groupName,custName,targetAccountList,TransferTypeEnum.RECHARGE,responsOpenUserId,clientIp);
            if(!checkResultMap.getBoolean("result")){
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setReason(checkResultMap.getString("reason"));
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setCustomerReserveId(customerReserveId);
                updateRecordStatus.setRebateAmount(totalRebateAmount);
                updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                Result<Integer> updateResult =walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("代理商备款余额不足,更新钱包充值失败记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                }
                return;
            }
            String bizRequestNo = UUidUtil.getUUid();
            String transferSerial = oceanWalletService.createTransfer(accessToken,bizRequestNo,mainWalletId,Long.parseLong(acctId),targetAccountList,
                    BaseConstant.TRANSFER_DIRECTION_IN,groupName,custName,corporateId,responsOpenUserId,TransferTypeEnum.RECHARGE,roomConversationId,guid,atList,clientIp);
            if(StringUtils.isEmpty(transferSerial)) {
                //发送企业微信消息
                UpdateWalletTransRecordFailStatusReqVo updateRecordStatus = new UpdateWalletTransRecordFailStatusReqVo();
                updateRecordStatus.setIds(ids);
                updateRecordStatus.setReason("发起转账字节返回失败！");
                updateRecordStatus.setTranStatus(TransferStatusEnum.FAIL.getStatus());
                updateRecordStatus.setCustomerReserveId(customerReserveId);
                updateRecordStatus.setRebateAmount(totalRebateAmount);
                updateRecordStatus.setTransType(TransferTypeEnum.RECHARGE.getType());
                Result<Integer> updateResult =walletTransRecordFeginService.updateFailStatus(updateRecordStatus);
                if(!updateResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                    log.error("发起转账字节返回失败,更新钱包充值失败记录失败,code:{},msg:{}",updateResult.getCode(),updateResult.getMsg());
                }
                return;
            }
            //查询转账结果
            oceanWalletService.queryWalletTransferDetail(accessToken,Long.parseLong(acctId),bizRequestNo,transferSerial,transferJson,agentDomain,1,TransferTypeEnum.RECHARGE);
        }catch (Exception e){
            log.error("钱包充值消息处理失败：{}", ExceptionUtils.getThrowables(e));
        }

    }
}
