package com.semple.manager.payrecord.util;

import cn.hutool.core.collection.CollectionUtil;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.payrecord.bean.Corporate;
import com.semple.manager.payrecord.bean.CustomerInfo;
import com.semple.manager.payrecord.bean.CustomerPayAcct;
import com.semple.manager.payrecord.bean.RecipientContentType;
import com.semple.manager.payrecord.bean.SysUser;
import com.semple.manager.payrecord.mapper.CorporateMapper;
import com.semple.manager.payrecord.mapper.SysUserMapper;
import com.semple.manager.payrecord.service.AgentConfigInfoService;
import com.semple.manager.payrecord.service.CorporateConfigService;
import com.semple.manager.payrecord.service.MessageGroupInfoService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName FeishuMsgTemplateUtil
 * @Description 飞书消息模版帮助类
 * @Author aofaming
 * @Date 2024/11/14 9:32
 * @Version 1.0
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class FeishuMsgTemplateUtil {

    private final RedisUtils redisUtils;

    private final FeiShuImFeignService feiShuImFeignService;

    private final SysUserMapper sysUserMapper;

    private final AgentConfigInfoService agentConfigInfoService;

    private final MessageGroupInfoService messageGroupInfoService;

    private final CorporateConfigService corporateConfigService;

    private final CorporateMapper corporateMapper;

    /***
     *  用户打款通知
     * @author aofaming
     * @date 2024/11/14 10:14
     * @param corporateId
     * @param payAcctName
     * @param payAcctNo
     * @param collectAcctName
     * @param collectAcctNo
     * @param amount
     * @param receiptTime
     * @param openUserId

     */
    public void custPayMsg(List<Integer> recipientContentTypeList,Long corporateId, String payAcctName, String payAcctNo, String collectAcctName, String collectAcctNo, BigDecimal amount, BigDecimal collectBankBalance, String receiptTime, String openUserId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = payAcctName + "打了一笔款";
            StringBuilder content = new StringBuilder();
            if (CollectionUtils.isEmpty(recipientContentTypeList)||recipientContentTypeList.contains(1)){
                content.append("打款账户：").append(payAcctName).append("\n");
            }
            if (CollectionUtils.isEmpty(recipientContentTypeList)||recipientContentTypeList.contains(2)){
                content.append("打款账号：").append(payAcctNo).append("\n");
            }
            if (CollectionUtils.isEmpty(recipientContentTypeList)||recipientContentTypeList.contains(3)){
                content.append("收款账户：").append(collectAcctName).append("\n");
            }
            if (CollectionUtils.isEmpty(recipientContentTypeList)||recipientContentTypeList.contains(4)){
                content.append("收款账号：").append(collectAcctNo).append("\n");
            }
            if (CollectionUtils.isEmpty(recipientContentTypeList)||recipientContentTypeList.contains(5)){
                content.append("打款金额：").append(amount).append("\n");
            }
            if (CollectionUtils.isEmpty(recipientContentTypeList)||recipientContentTypeList.contains(6)){
                content.append("到账时间：").append(receiptTime).append("\n");
            }
            if (CollectionUtils.isEmpty(recipientContentTypeList)||recipientContentTypeList.contains(7)){
                content.append("剩余金额：").append(collectBankBalance).append("\n");
            }
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content.toString(), false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }




    /***
     * 对公打款未匹配打款账户提醒
     * @author aofaming
     * @date 2024/11/14 10:45
     * @param corporateId
     * @param payAcctName
     * @param payAcctNo
     * @param collectAcctName
     * @param collectAcctNo
     * @param amount
     * @param receiptTime
     * @param openUserId
     */
    public void custPayNotMatchPayAcctMsg(Long corporateId, String payAcctName, String payAcctNo, String collectAcctName, String collectAcctNo, BigDecimal amount,String receiptTime, String openUserId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "打款补录提醒";
            String content = "有一笔对公打款，打款账号尾号未匹配到打款账号，请确认该笔打款的打款账号并进行补录\n打款账户：" + payAcctName + "\n打款账号尾号：" + payAcctNo + "\n收款账户："
                    + collectAcctName + "\n收款账号：" + collectAcctNo + "\n打款金额：" + amount + "\n到账时间：" + receiptTime;
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }



    /***
     * 对公打款匹配多个打款账户提醒
     * @author aofaming
     * @date 2024/11/14 10:45
     * @param corporateId
     * @param payAcctList
     * @param payAcctName
     * @param collectAcctName
     * @param collectAcctNo
     * @param amount
     * @param receiptTime
     * @param openUserId
     */
    public void custPayMatchManyPayAcctMsg(Long corporateId, List<CustomerPayAcct> payAcctList,String payAcctName,String collectAcctName, String collectAcctNo, BigDecimal amount, String receiptTime, String openUserId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "打款补录提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("有一笔对公打款，打款账号尾号匹配到多个打款账号，请确认该笔打款的打款账号并进行补录\n").append("打款账户：").append(payAcctName).append("\n");
            for (int i =0; i< payAcctList.size();i++){
                sbMsg.append("打款账号").append(i+1).append("：").append(payAcctList.get(i).getBankNo()).append("\n");
            }
            sbMsg.append("收款账户：").append(collectAcctName).append("\n");
            sbMsg.append("收款账号：").append(collectAcctNo).append("\n");
            sbMsg.append("打款金额：").append(amount).append("\n");
            sbMsg.append("到账时间：").append(receiptTime).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 对公打款匹配多客户提醒
     * @author aofaming
     * @date 2024/11/14 10:45
     * @param corporateId
     * @param custList
     * @param id

     */
    public void payRecordMatchManyCustMsg(Long corporateId, List<CustomerInfo> custList, String id) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "对公打款匹配多客户提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("有一笔打款匹配到了多个客户，请相关客户负责人及时认领").append("\n");
            sbMsg.append("匹配客户：").append("\n");
            for (int i = 0; i < custList.size(); i++) {
                SysUser user = sysUserMapper.selectById(custList.get(i).getResponsId());
                sbMsg.append("客户").append(i + 1).append(":").append(custList.get(i).getCustName()).append(",").append(user.getUserName()).append("\n");
            }
            MessageGroupInfoRespVo msgGroupInfoList = messageGroupInfoService.queryMessageInfo(corporateId, "对公打款匹配多客户提醒");
            if (msgGroupInfoList != null) {
                CorporateConfigRespVo corporateConfigRespVo = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, "DOMAIN");
                if (corporateConfigRespVo !=null) {
                    Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessageAndId(corporateId, tenantAccessToken, msgGroupInfoList.getGroupId(), title, sbMsg.toString(), "去认领", corporateConfigRespVo.getConfig() + "/#/layout/cliam", true, id);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            }
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 对公打款匹配多企业多客户提醒
     * @param custList
     */
    public void payRecordMatchManyCustManyCompanyMsg(List<CustomerInfo> custList, String id) {

        List<Long> corporateIds = custList.stream().map(CustomerInfo::getCorporateId).distinct().collect(Collectors.toList());
        Map<Long, String> corporateMap = corporateMapper.selectBatchIds(corporateIds).stream().collect(Collectors.toMap(Corporate::getId, Corporate::getCorporateName));

        //客户负责人
        List<String> responsIds = custList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
        List<SysUser> sysUserList = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectBatchIds(responsIds) : Collections.EMPTY_LIST;
        Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        CustomerInfo customerInfo = null;
        Map<Long, List<CustomerInfo>> custByCorporateMap = custList.stream().collect(Collectors.groupingBy(CustomerInfo::getCorporateId));

        String title = "对公打款匹配多企业客户提醒";
        StringBuilder sbMsg = new StringBuilder();
        sbMsg.append("有一笔打款匹配到了多企业下客户，请自行进行合适并认领").append("\n");
        for (Map.Entry<Long, List<CustomerInfo>> entry : custByCorporateMap.entrySet()) {
            sbMsg.append("企业名称：").append(corporateMap.get(entry.getKey())).append("\n");
            for (int i = 0; i < entry.getValue().size(); i++) {
                customerInfo = entry.getValue().get(i);
                sbMsg.append("客户").append(i + 1).append(":").append(customerInfo.getCustName()).append(",").append(userMap.get(customerInfo.getResponsId())).append("\n");
            }
            sbMsg.append("\n");
        }

        for (Long corporateId : corporateIds) {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                MessageGroupInfoRespVo msgGroupInfoList = messageGroupInfoService.queryMessageInfo(corporateId, "对公打款匹配多客户提醒");
                if (msgGroupInfoList != null) {
                    CorporateConfigRespVo corporateConfigRespVo = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, "DOMAIN");
                    if (corporateConfigRespVo != null) {
                        Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextAndButtonMessageAndId(corporateId, tenantAccessToken, msgGroupInfoList.getGroupId(), title, sbMsg.toString(), "去认领", corporateConfigRespVo.getConfig() + "/#/layout/cliam", true, id);
                        log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                    }
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }
    }

    /***
     * 打款到账通知
     * @author aofaming
     * @date 2024/11/14 15:30
     * @param corporateId
     * @param openUserId
     * @param payAcctName
     * @param collectAcctName
     * @param amount
     * @param receiptTime
     * @param custName
     * @param totalAmount
     */
    public void custPayRecordMsg(Long corporateId, String openUserId, String payAcctName, String collectAcctName, String reserveAcctName, BigDecimal amount, String receiptTime, String custName, BigDecimal totalAmount) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = custName + "资金余额变更通知";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("打款账户：").append(payAcctName).append("\n");
            sbMsg.append("收款账户：").append(collectAcctName).append("\n");
            sbMsg.append("资金账户：").append(reserveAcctName).append("\n");
            sbMsg.append("打款金额：").append(amount).append("\n");
            sbMsg.append("打款日期：").append(receiptTime).append("\n");
            sbMsg.append("资金账户余额变更为：").append(totalAmount).append("\n");
            Result<Boolean> feishuResult = feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(), false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        }else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }
}
