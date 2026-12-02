package com.semple.manager.common.util;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.common.config.ApassConfig;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.service.feishu.FeiShuImService;
import com.semple.manager.feign.base.MessageGroupInfoFeginService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName FeishuCardMsgUtil
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/30 20:21
 * @Version 1.0
 */
@Component
@Slf4j
public class FeishuMessageTemplateUtil {


    @Autowired
    private FeiShuImService feiShuImService;


    @Autowired
    private MessageGroupInfoFeginService messageGroupInfoFeginService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private ApassConfig apassConfig;


    /***
     * 客户与广告账不匹配
     * @author aofaming
     * @date 2024/5/31 10:19
     * @param custName
     */
    public void sendCustAndAdvNotMatchMsg(Long corporateId, String openUserId, String custName, String groupName, List<String> advids, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));

            StringBuilder sb = new StringBuilder();
            sb.append("客户（" + custName + "）在微信群（" + groupName + "）发起了一笔（" + typeEnum.getName() + "）\n未匹配广告ID: ");
            for (String advid : advids) {
                sb.append(advid).append(",");
            }
            sb.deleteCharAt(sb.toString().lastIndexOf(","));
            String prompt = "系统匹配账户ID不属于当前客户，请前往微信群了解详细情况";
            String title = "广告账户与客户不匹配";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    public void sendCustAndAdvNotMatchMsgByXhs(Long corporateId, String openUserId, String custName, String groupName, List<String> advids, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));

            StringBuilder sb = new StringBuilder();
            sb.append("客户（" + custName + "）在微信群（" + groupName + "）发起了一笔（" + typeEnum.getName() + "）\n未匹配投放账户ID: ");
            for (String advid : advids) {
                sb.append(advid).append(",");
            }
            sb.deleteCharAt(sb.toString().lastIndexOf(","));
            String prompt = "系统匹配到投放账户ID不属于当前客户，请前往微信群了解详细情况";
            String title = "小红书账户与客户不匹配提醒";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 客户与钱包账不匹配
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param walletId
     * @param typeEnum
     */
    public void sendCustAndWalletNotMatchMsg(Long corporateId, String openUserId, String custName, String groupName, Long walletId, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + "）发起了一笔（" + typeEnum.getName() + "）\n未匹配钱包账户ID: （" + walletId + "）";
            String prompt = "系统匹配账户ID不属于当前客户，请前往微信群了解详细情况";
            String title = "钱包账户与客户不匹配";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, content, prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 钱包账户未绑定客户提醒
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param walletId
     * @param typeEnum
     */
    public void sendCustNotFindMatchMsg(Long corporateId, String openUserId, String custName, String groupName, Long walletId, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + "）发起了一笔（" + typeEnum.getName() + "）\n钱包ID未绑定客户，钱包账户ID: （" + walletId + "）";
            String title = "钱包账户未绑定客户提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 一站式授权信息获取为空提醒
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param typeEnum
     */
    public void sendOneStopAuthNotFindMatchMsg(Long corporateId, String openUserId, String custName, String groupName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + "）发起了一笔（" + typeEnum.getName() + "）\n由于未查询到账户授权信息导致（" + typeEnum.getName() + "）失败，请前往【账户授权】授权后提醒客户再次发起（" + typeEnum.getName() + "）";
            String title = "账户授权失败提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 钱包账户有多个账户类型错误信息
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param walletId
     * @param typeEnum
     */
    public void sendWalletHasManyAcctTypMsg(Long corporateId, String openUserId, String custName, String groupName, Long walletId, TransferTypeEnum typeEnum, List<String> acctTypes) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("客户（").append(custName).append("）在微信群（").append(groupName)
                    .append("）发起了一笔（" + typeEnum.getName() + "）\n钱包账户匹配到多个账户类型，钱包账户ID: （" + walletId + "）").append("\n");
            sb.append("账户类型: ");
            for (int i = 0; i < acctTypes.size(); i++) {
                sb.append(acctTypes.get(i)).append(",");
            }
            String title = "钱包账户匹配到多个账户类型";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 查询广告账户余额失败
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param advid
     * @param typeEnum
     */
    public void sendAnnualViolationScoreAlert(GetCustByGroupIdRespVo cust, long accountId, String year, String title) {
        Long corporateId = cust.getCorporateId();
        String token = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (StringUtils.isBlank(token) || StringUtils.isBlank(cust.getResponsOpenUserId())) {
            log.warn("年度违规积分查询告警缺少飞书授权或客户负责人，corporateId:{}，custId:{}", corporateId, cust.getId());
            return;
        }
        if ("获取广告账户失败".equals(title)) {
            String content = cust.getCustName() + "在微信群（" + cust.getGroupName() + "）查询年度违规积分"
                    + "\n账户 ID：" + accountId;
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, token, cust.getResponsOpenUserId(), title,
                    content, "系统查询不到该广告账户，请确认该 ID 是否已录入后台", false);
            return;
        }
        if ("广告账户与客户不匹配".equals(title)) {
            String content = "客户（" + cust.getCustName() + "）在微信群（" + cust.getGroupName() + "）查询年度违规积分"
                    + "\n未匹配账户 ID：" + accountId;
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, token, cust.getResponsOpenUserId(), title,
                    content, "系统匹配账户 ID 不属于当前客户，请前往微信群了解详细情况", false);
            return;
        }
        String content = "客户（" + cust.getCustName() + "）在微信群（" + cust.getGroupName() + "）查询年度违规积分";
        if ("AD token 失效提醒".equals(title) || "千川 token 失效提醒".equals(title)) {
            content += "，由于 token 失效导致查询失败，请授权后提醒客户再次发起查询";
        } else {
            content += "\n年度：" + year + "\n账户ID：" + accountId + "\n请核实后联系客户。";
        }
        feiShuImService.sendInteractiveTextMessage(corporateId, token, cust.getResponsOpenUserId(), title, content, false);
    }

    public void sendQueryCustAndAdvNotMatchMsg(Long corporateId, String openUserId, String custName, String groupName, List<Long> advIds, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String advIdStr = advIds.stream().map(String::valueOf).collect(Collectors.joining(","));
            String content = "客户（" + custName + "）在微信群（" + groupName + "）查询广告账户余额（" + typeEnum.getName() + "）\n未匹配账户ID: （" + advIdStr + "）";
            String prompt = "系统匹配账户ID不属于当前客户，请前往微信群了解详细情况";
            String title = "广告账户与客户不匹配";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, content, prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    public void sendXhsQueryCustAndAdvNotMatchMsg(Long corporateId, String openUserId, String custName, String groupName, List<String> advIds,String msgType, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String advIdStr = advIds.stream().collect(Collectors.joining(","));

            String content = null;
            if (msgType==null||msgType.equals("1")){
                content = "客户（" + custName + "）在微信群（" + groupName + "）查询广告账户余额（" + typeEnum.getName() + "）\n未匹配投放账户ID: （" + advIdStr + "）";
            }else{
                content = "客户（" + custName + "）在微信群（" + groupName + "）查询广告账户余额（" + typeEnum.getName() + "）\n未匹配子账户ID: （" + advIdStr + "）";
            }
            String prompt = "系统匹配投放账户ID不属于当前客户，请前往微信群了解详细情况";
            String title = "广告账户与客户不匹配";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, content, prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 获取广告账户信息失败
     * @author aofaming
     * @date 2024/5/31 10:26
     * @param custName

     */
    public void sendGetAdvInfoFailMsg(Long corporateId, String openUserId, String custName, String groupName, List<?> advIds, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("客户（").append(custName).append("）在微信群（").append(groupName)
                    .append("）发起了一笔（").append(typeEnum.getName()).append("）").append("\n").append("账户ID:（");
            for (int i = 0; i < advIds.size(); i++) {
                sb.append(advIds.get(i)).append(",");
            }
            sb.deleteCharAt(sb.toString().lastIndexOf(","));
            sb.append("）");
            String prompt = "系统查询不到该广告账户，请确认该ID是否已录入后台";
            String title = "获取广告账户失败";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    public void sendXhsGetAdvInfoFailMsg(Long corporateId, String openUserId, String custName, String groupName, List<String> advIds,String msgType, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            String advIdStr = advIds.stream().collect(Collectors.joining(","));
            if (msgType.equals("1")) {
                sb.append("客户（").append(custName).append("）在微信群（").append(groupName)
                        .append("）查询广告账户余额").append("\n").append("投放账户ID:（");
            }else{
                sb.append("客户（").append(custName).append("）在微信群（").append(groupName)
                        .append("）查询广告账户余额").append("\n").append("子账户ID:（");
            }
            sb.append(advIdStr);
            sb.append("）");
            String prompt = "系统查询不到该广告账户，请确认该ID是否已录入后台";
            String title = "获取广告账户失败";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 小红书投放账户id不存在通知
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param campaignAccountIds
     * @param typeEnum
     */
    public void sendGetAdvInfoFailMsgByXhs(Long corporateId, String openUserId, String custName, String groupName, String msgType, List<String> campaignAccountIds, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("客户（").append(custName).append("）在微信群（").append(groupName)
                    .append("）发起了一笔（").append(typeEnum.getName()).append("）").append("\n");
            String prompt = null;
            if (msgType.equals("1")) {
                sb.append("投放账户ID:（");
                prompt = "系统查询不到该投放ID对应的小红书账户，请确认该投放ID是否已录入后台";
            }else{
                sb.append("子账户ID:（");
                prompt = "系统查询不到该子账户ID对应的小红书账户，请确认该子账户ID是否已录入后台";
            }
            for (int i = 0; i < campaignAccountIds.size(); i++) {
                sb.append(campaignAccountIds.get(i)).append(",");
            }
            sb.deleteCharAt(sb.toString().lastIndexOf(","));
            sb.append("）");
            String title = "账户获取失败提醒";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 获取钱包账户信息失败
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param advId
     * @param typeEnum
     * @param walletIds
     */
    public void sendGetWalletInfoFailMsg(Long corporateId, String openUserId, String custName, String groupName, TransferTypeEnum typeEnum, List<Long> walletIds) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("（").append(custName).append("）在微信群（").append(groupName).append("）发起了一笔（").append(typeEnum.getName()).append("）\n");
            sb.append("钱包ID: ");
            for (Long walletId : walletIds) {
                sb.append(walletId).append(",");
            }
            String prompt = "系统查询不到该钱包账户，请确认该ID是否已录入后台";
            String title = "获取钱包账户失败";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


//    /***
//     * 获取广告账户返点失败
//     * @author aofaming
//     * @date 2024/5/31 10:41
//     * @param custName
//     * @param wechatRoomName
//     * @param advid
//     * @param phone
//     * @param email
//     * @param robotType
//
//     */
//    public void sendGetReturnPointFailMsg(Long corporateId, String openUserId, String custName, String wechatRoomName, String advid) {
//        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
//            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
//            String content = " 广告账户（" + advid + "）查询返点失败";
//            String prompt = "1.该广告账户的返点是否匹配成功以及该广告账户返点是否审批通过(如果满足请先去关联返点，如果不满足找管理员)\n"
//                    + "2.账户返点匹配成功后，  让客户在群内重新发起充值";
//            String title = "获取广告账户返点失败";
//            feiShuImService.sendInteractiveTextAndPromptMessage(tenantAccessToken, openUserId, title, content, prompt);
//        } else {
//            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
//        }
//    }


    /***
     * ad  token 失效
     * @author aofaming
     * @date 2024/8/31 10:19
     * @param groupName
     * @param custName
     * @param corporateId
     * @param openUserId
     * @param acctTypeName
     * @param typeEnum

     */
    public void sendCustResponseGetTokenFailMsg(String groupName, String custName, Long corporateId, String openUserId, String acctTypeName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + " ）内发起一笔（" + typeEnum.getName() + "），由于token失效导致" + typeEnum.getName() + "失败，请授权后提醒客户再次发起（" + typeEnum.getName() + "）";
            String title = null;
            if (acctTypeName.equals("巨量广告") || acctTypeName.equals("信息流") || acctTypeName.equals("本地推")) {
                title = "Ad Token失效提醒";
            } else if (acctTypeName.equals("巨量千川")) {
                title = "千川 Token失效提醒";
            }else{
                title = "Token失效提醒";
            }
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }

    /***
     * 代理商未绑定群聊
     * @author aofaming
     * @date 2024/8/31 10:19
     * @param groupName
     * @param custName
     * @param corporateId
     * @param openUserId
     * @param acctTypeName
     * @param typeEnum
     */
    public void sendAgentNotBindGroupMsg(Long corporateId, String openUserId, String agentName) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "你有一个代理商未绑定群聊，为了不影响客户充退业务，请及时绑定\n";
            content += "代理商名称："+agentName;
            String title = "代理商未绑定群聊提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }



    public void sendTxQueryAccountBanlanceFailMsg(String groupName, String custName, Long corporateId, String openUserId, String failReason) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + " ）内,查询腾讯广告账户余额失败，失败原因："+failReason;
            String title = "查询腾讯广告余额失败";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /***
     * ad  垫款不可使用
     * @author aofaming
     * @date 2024/8/31 10:19
     * @param groupName
     * @param custName
     * @param corporateId
     * @param openUserId
     * @param type
     * @param typeEnum

     */
    public void sendCustResponseAdvancesFailMsg(String groupName, String custName, Long corporateId, String openUserId, Integer type, TransferTypeEnum typeEnum, String id) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + " ）内发起一笔（" + typeEnum.getName() + ")\n";
            if (type == 1){
                content = content+"账户ID: " + id;
            } else {
                content = content+"钱包ID: " + id;
            }
            String prompt = "系统判断该笔"+typeEnum.getName()+"需要使用垫款，但当前属于非垫款时间，无法"+typeEnum.getName();
            String title = "客户"+typeEnum.getName()+"失败提醒";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, content, prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }

    /**
     * 小红书获取token失败提醒
     * @param groupName
     * @param custName
     * @param corporateId
     * @param openUserId
     * @param acctTypeName
     * @param typeEnum
     */
    public void sendCustResponseGetTokenFailMsgByXhs(String groupName, String custName, Long corporateId, String openUserId, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + " ）内发起一笔（" + typeEnum.getName() + "），由于token失效导致" + typeEnum.getName() + "失败，请授权后提醒客户再次发起（" + typeEnum.getName() + "）";
            String title = "小红书Token失效提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }

    public void sendGetTokenFailMsgTwoByXhs(String groupName, String custName, Long corporateId, String openUserId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + " ）内查询广告账户余额，由于token失效导致无法查询，请授权后提醒客户再次发起查询";
            String title = "小红书Token失效提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }


    /***
     *
     * @param groupName
     * @param custName
     * @param corporateId
     * @param openUserId
     * @param acctTypeName
     */
    public void sendQueryCustResponseGetTokenFailMsg(String groupName, String custName, Long corporateId, String openUserId, String acctTypeName) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在微信群（" + groupName + " ）内查询广告账户余额，由于token失效导致导致无法查询，请授权后提醒客户再次发起查询";
            String title = null;
            if (acctTypeName.equals("巨量广告") || acctTypeName.equals("信息流") || acctTypeName.equals("本地推")) {
                title = "Ad Token失效提醒";
            } else if (acctTypeName.equals("巨量千川")) {
                title = "千川 Token失效提醒";
            }
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     *  转账失败
     * @author aofaming
     * @date 2024/5/31 15:22
     * @param failReason

     */
    public void sendTransFailMsg(String groupName, String custName, Long corporateId, String openUserId, String failReason, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = typeEnum.getName() + "失败提醒";
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起（" + typeEnum.getName() + "）失败 \n原因：" + failReason + "";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    public void sendTransPartMsg(String groupName, String custName, Long corporateId, String openUserId, String content, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = typeEnum.getName() + "部分成功，部分失败提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 退款时  广告账户充值金额不够，造成获取返点失败
     * @author aofaming
     * @date 2024/8/31 10:18
     * @param corporateId
     * @param openUserId
     * @param advId
     * @param groupName
     * @param typeEnum

     */
    public void sendRefundGetReturnPointFailMsg(Long corporateId, String openUserId, String advId, String groupName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "账户（ " + advId + "）在微信群 (" + groupName + ") (" + typeEnum.getName() + ") 失败；\n原因：未查询到部分历史充值订单的返点，请联系对应媒介手动处理";
            String title = "获取广告账户返点失败";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    public void sendWalletRefundGetReturnPointFailMsg(Long corporateId, String openUserId, String wId, String groupName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "账户（ " + wId + "）在微信群 (" + groupName + ") (" + typeEnum.getName() + ") 失败；\n原因：未查询到部分历史充值订单的返点，请联系对应媒介手动处理";
            String title = "获取钱包账户返点失败";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 发送存在交易中的充值单提醒
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param advertiserIds
     */
    public void sendHasTranningStatuRecordMsg(Long corporateId, String openUserId, String custName, String groupName, List<String> advertiserIds) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("（").append(custName).append("）").append("在群聊").append("（").append(groupName).append("）")
                    .append("内发起了一笔退款该账户存在待处理的充值单，请先将充值单处理完成后再让客户发起退款").append("\n");
            for (String id : advertiserIds){
                sb.append("账户ID：").append(id).append("\n");
            }
            String title = "退款失败提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }



    /***
     * 充值时获取返点失败
     * @author aofaming
     * @date 2024/8/31 10:10
     * @param corporateId
     * @param openUserId
     * @param advId

     */
    public void sendRechargeGetReturnPointFailMsg(Long corporateId, String openUserId, List<Long> advId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder(" 广告账户（");
            for (Long id : advId) {
                sb.append(id).append(",");
            }
            sb.deleteCharAt(sb.length() - 1);
            sb.append("）查询返点失败");
            String prompt = "请检查：\n1.该广告账户的返点是否匹配成功以及该广告账户返点是否审批通过(如果满足请先去关联返点，如果不满足找管理员)\n2.账户返点匹配成功后，让客户在群内重新发起充值";
            String title = "获取广告账户返点失败";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 小红书广告账户获取失败提醒
     * @param corporateId
     * @param openUserId
     * @param campaignAccountIds
     */
    public void sendRechargeGetReturnPointFailMsgByXhs(Long corporateId, String openUserId, String custName, String groupName, List<String> campaignAccountIds) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("（").append(custName).append("）").append("在微信群").append("（").append(groupName).append("）").append("发起了给子账户（");
            for (String id : campaignAccountIds) {
                sb.append(id).append(",");
            }
            sb.deleteCharAt(sb.length() - 1);
            sb.append("）的充值");
            String prompt = "请检查：\n1.该子账户是否已创建返点\n2.账户返点匹配成功后，让客户在群内重新发起充值";
            String title = "获取小红书子账户返点失败提醒";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /**
     * 小红书退款时获取充值记录失败提醒
     */
    public void sendRefundQueryPayRecordFailMsgByXhs(Long corporateId, String openUserId, String campaignAccountId, String groupName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("账户（").append(campaignAccountId).append("）").append("在微信群").append("（").append(groupName).append("）").append(typeEnum.getName()).append("失败");
            sb.append("原因：未查询到部分历史充值订单的返点，请联系对应媒介手动处理");
            String title = "获取小红书子账户返点失败提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    public void sendWalletRechargeGetReturnPointFailMsg(Long corporateId, String openUserId, String custName, String groupName, Map<String, String> walletMap) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            StringBuilder sb = new StringBuilder();
            sb.append("（").append(custName).append("）").append("在微信群").append("（").append(groupName).append("）").append("发起了给钱包账户（");
            walletMap.forEach((k, v) -> {
                sb.append(v).append(",");
            });
            sb.deleteCharAt(sb.length() - 1);
            sb.append("）");
            sb.append("账户ID（");
            walletMap.forEach((k, v) -> {
                sb.append(k).append(",");
            });
            sb.deleteCharAt(sb.length() - 1);
            sb.append("）");
            String prompt = "请检查：\n1.该钱包账户的返点是否匹配成功以及该钱包账户返点是否审批通过(如果满足请先去关联返点，如果不满足找管理员)\n2.钱包返点匹配成功后，让客户在群内重新发起充值";
            String title = "获取钱包账户返点失败";
            feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sb.toString(), prompt, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /***
     * 最小转入余额不足提醒
     * @author aofaming
     * @date 2024/8/31 10:18
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param typeEnum

     */
    public void sendTransInNotEnoughMsg(Long corporateId, String openUserId, String custName, String groupName, TransferTypeEnum typeEnum, BigDecimal nonBrandMinTransferBalance) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起（" + typeEnum.getName() + "）失败，原因：加款方非品牌最小转入金额不足,最小转入金额："+nonBrandMinTransferBalance;
            String title = "最小转入金额不足提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }



    public void sendAgentAmountNotEnoughMsg(Long corporateId, String openUserId, String custName, String groupName, TransferTypeEnum typeEnum,String reason) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起（" + typeEnum.getName() + "）失败，原因："+reason;
            String title = "代理商余额不足提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 钱包账户分类不一致提醒
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param typeEnum
     */
    public void sendWalletIdAcctTypeNotDiffMsg(Long corporateId, String openUserId, String custName, String groupName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起一笔（" + typeEnum.getName() + "），由于多个钱包ID所属账户分类不一致，导致无法交易，请让客户确定账户分类一致再重新发送消息";
            String title = "账户分类不一致提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 广告账户分类不一致提醒
     * @param corporateId
     * @param openUserId
     * @param custName
     * @param groupName
     * @param typeEnum
     */
    public void sendAdvIdAcctTypeNotDiffMsg(Long corporateId, String openUserId, String custName, String groupName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起一笔（" + typeEnum.getName() + "），由于多账户ID所属账户分类不一致，导致无法交易，请让客户确定账户分类一致再重新发送消息";
            String title = "账户分类不一致提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }

    /***
     * 获取备款账户失败
     * @author aofaming
     * @date 2024/8/31 10:44
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName

     */
    public void sendGetReserveAcctFailMsg(Long corporateId, String openUserId, String groupName, String custName, TransferTypeEnum typeEnum) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起了一笔" + typeEnum.getName() + "，未查询到该客户的资金账户，请及时处理";
            String title = "未查询到客户资金账户";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }


    public void sendGetAcctInfoFailMsg(Long corporateId, String openUserId, String groupName, String custName, TransferTypeEnum typeEnum, String failReason) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起了一笔" + typeEnum.getName() + "，字节查询该广告账户的信息失败，失败信息：" + failReason + "请及时处理";
            String title = "查询广告账户信息失败";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }

    /**
     * 模板消息，自定义标题和部分文本
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     * @param typeEnum
     * @param title
     * @param appendStr
     */
    public void sendTempletesg(Long corporateId, String openUserId, String groupName, String custName, TransferTypeEnum typeEnum, String title, String appendStr) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起了一笔" + typeEnum.getName() + "，" + appendStr;
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 查询钱包账户余额失败提醒
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     * @param code
     * @param message
     */
    public void sendGetWalletBalanceFailMsg(Long corporateId, String openUserId, String groupName, String custName, int code,String message) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String content = "客户（" + custName + "）在群聊（" + groupName + "）内发起了查询钱包账户余额" + "，字节查询钱包账户余额失败，失败信息： code: " + code+",message:" + message;
            String title = "查询钱包账户余额失败提醒";
            feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, openUserId, title, content, false);
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }

    }


    /***
     * 企业微信退出登录提醒
     * @param corporateId
     * @param type
     */
    public void sendWechatExitLoginMsg(Long corporateId, String type) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = type+"企业微信退出登录提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append(type).append("企业微信已经退出登录，请及时登录!").append("\n");
            Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "企业微信退出登录", null);
            log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
            if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                Boolean feishuResult = feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title, sbMsg.toString(),  true);
                log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
            }
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    public void sendXbotExitLoginMsg(Long corporateId, String type) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = type+"xbot运行停止提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append(type).append("xbot已经退出运行，请及时启动!").append("\n");
            Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "企业微信退出登录", null);
            log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
            if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                Boolean feishuResult = feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title, sbMsg.toString(),  true);
                log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
            }
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 代理商账户余额预警提醒
     * @param corporateId
     * @param agentName
     * @param acctTypeName
     * @param acctId
     * @param groupId
     * @param advBalanceMap
     */
    public void sendAdvAgentBalanceWarnMsg(Long corporateId, String agentName,String acctTypeName,Long acctId,String groupId,BigDecimal warnBalance,Map<String,BigDecimal> advBalanceMap) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "代理商账户余额预警提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("代理商：").append(agentName).append("\n");
            sbMsg.append("账户名称：").append(acctTypeName).append("\n");
            sbMsg.append("账户ID：").append(acctId).append("\n");
            sbMsg.append("总可转余额：").append(advBalanceMap.get("totalTransferAmount")).append("\n");
            sbMsg.append("授信竞价：").append(advBalanceMap.get("creditBidding")).append("\n");
            sbMsg.append("授信品牌：").append(advBalanceMap.get("creditBrand")).append("\n");
            sbMsg.append("授信通用：").append(advBalanceMap.get("creditGeneral")).append("\n");
            sbMsg.append("预付竞价：").append(advBalanceMap.get("prepayBidding")).append("\n");
            sbMsg.append("预付品牌：").append(advBalanceMap.get("prepayBrand")).append("\n");
            sbMsg.append("预付通用：").append(advBalanceMap.get("prepayGeneral")).append("\n");
            String prompt = "代理商账户总可转余额不足"+warnBalance+",请及时充值";
            Boolean feishuResult = feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, groupId, title, sbMsg.toString(),  prompt,true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 钱包余额预警提醒
     * @param corporateId
     * @param agentName
     * @param acctTypeName
     * @param acctId
     * @param groupId
     * @param warnBalance
     * @param advBalanceMap
     */
    public void sendWalletBalanceWarnMsg(Long corporateId, String agentName,String mainWalletName,String mainWalletId,String groupId,BigDecimal warnBalance,String platform,Map<String, BigDecimal> walletBalanceMap) {
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "代理商账户余额预警提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("代理商：").append(agentName).append("\n");
            sbMsg.append("钱包名称：").append(mainWalletName).append("\n");
            sbMsg.append("钱包ID：").append(mainWalletId).append("\n");
            sbMsg.append("业务线：").append(platform).append("\n");
            sbMsg.append("总可转余额：").append(walletBalanceMap.get(platform.toUpperCase() + "_TotalBalance")).append("\n");
            String prompt = "代理商钱包总可转余额不足"+warnBalance+",请及时充值";
            Boolean feishuResult = feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, groupId, title, sbMsg.toString(),  prompt,true);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }



    /****
     * 主体开票余额查询未查询到主体提醒
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     * @param subjectNameList
     */
    public void sendSubjectNotFindMsg(Long corporateId, String openUserId, String groupName, String custName,List<String> subjectNameList){
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "主体开票余额查询失败提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("（").append(custName).append("）").append("在微信群").append("（").append(groupName).append("）").append("查询主体开票余额").append("\n");
            for (String subjectName : subjectNameList){
                sbMsg.append("主体名称：").append(subjectName).append("\n");
            }
            String prompt = "系统查询不到该主体，请确认该主体是否已录入后台";
            Boolean feishuResult = feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(),  prompt,false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 主体开票余额查询主体与客户不匹配提醒
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendSubjectNotMatchCustMsg(Long corporateId, String openUserId, String groupName, String custName,List<String> subjectNameList){
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "主体开票余额查询失败提醒";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("（").append(custName).append("）").append("在微信群").append("（").append(groupName).append("）").append("查询主体开票余额").append("\n");
            for (String subjectName : subjectNameList){
                sbMsg.append("主体名称：").append(subjectName).append("\n");
            }
            String prompt = "系统查询到该主体不属于此客户，请确认后再重新发起";
            Boolean feishuResult = feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, openUserId, title, sbMsg.toString(),  prompt,false);
            log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
    }


    /****
     * 发送二代充值消息
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendSecondaryRechargeConfirmMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                                String custName,String agentName,String advertiseName,
                                                String advertiserId,String reserveName,String bussinessType,BigDecimal amount, String rebateTypeName,BigDecimal rebatePolicy,
                                                BigDecimal rebateAmount,String agentDomain,String id,Boolean isPin){
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                String title = "有一笔交易订单待确认";
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("广告账户：").append(advertiseName).append("\n");
                sbMsg.append("账户ID：").append(advertiserId).append("\n");
                sbMsg.append("资金账户：").append(reserveName).append("\n");
                sbMsg.append("资金账户类型：").append(bussinessType).append("\n");
                sbMsg.append("充值金额：").append(amount).append("\n");
                sbMsg.append("返点类型：").append(rebateTypeName).append("\n");
                sbMsg.append("返点政策：").append(rebatePolicy).append("\n");
                sbMsg.append("应付金额：").append(rebateAmount).append("\n");
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title,
                            sbMsg.toString(), "交易失败", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transerror/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString())
                            , "交易成功",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url="+URLEncoder.encode(agentDomain + "/#/transuccess/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true, id, isPin);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送二代充值消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }



    /****
     * 发送二代退款消息
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendSecondaryRefundConfirmMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                                String custName,String agentName,String advertiseName,
                                                String advertiserId,String reserveName,String bussinessType,BigDecimal amount,
                                                BigDecimal rebateAmount,String agentDomain,String id){
        try{
        if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
            String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
            String title = "有一笔交易订单待确认";
            StringBuilder sbMsg = new StringBuilder();
            sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
            if(platform.equals("jl")){
                sbMsg.append("所属平台：").append("巨量").append("\n");
            }else if (platform.equals("tx")){
                sbMsg.append("所属平台：").append("腾讯").append("\n");
            }else if (platform.equals("xhs")){
                sbMsg.append("所属平台：").append("小红书").append("\n");
            }
            sbMsg.append("所属代理商：").append(agentName).append("\n");
            sbMsg.append("所属客户：").append(custName).append("\n");
            sbMsg.append("广告账户：").append(advertiseName).append("\n");
            sbMsg.append("账户ID：").append(advertiserId).append("\n");
            sbMsg.append("资金账户：").append(reserveName).append("\n");
            sbMsg.append("资金账户类型：").append(bussinessType).append("\n");
            sbMsg.append("退款金额：").append(amount).append("\n");
            sbMsg.append("实退金额：").append(rebateAmount).append("\n");

            Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
            log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
            if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title,
                        sbMsg.toString(),"交易失败" ,"https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transerror/" + id + "?platform=" + platform),"交易成功",
                        "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url="+URLEncoder.encode(agentDomain + "/#/transuccess/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true, id, "jl".equals(platform));
                log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
            }

        } else {
            log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
        }
        }catch (Exception e){
            log.error("发送二代退款消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }


    public void sendSecondaryTransferConfirmMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                              String custName,String agentName,String tranInAdvId,
                                              String tranInAdvName,String tranOutAdvId,String tranOutAdvName,String reserveName,String bussinessType,BigDecimal amount,
                                              String agentDomain,String id){
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                String title = "有一笔交易订单待确认";
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                } else if (platform.equals("xhs")) {
                    sbMsg.append("所属平台：").append("小红书").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("转出账户ID：").append(tranOutAdvId).append("\n");
                sbMsg.append("转出账户名称：").append(tranOutAdvName).append("\n");
                sbMsg.append("转入账户ID：").append(tranInAdvId).append("\n");
                sbMsg.append("转入账户名称：").append(tranInAdvName).append("\n");
                sbMsg.append("转账金额：").append(amount).append("\n");
                sbMsg.append("资金账户：").append(reserveName).append("\n");
                sbMsg.append("资金账户类型：").append(bussinessType).append("\n");
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title,
                            sbMsg.toString(), "交易失败", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transerror/" + id + "?platform=" + platform), "交易成功",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transuccess/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true,id);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送二代转账消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }



    /****
     * 发送小红书二代充值消息
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendXhsSecondaryRechargeConfirmMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                                   String custName, String agentName, String reserveName, String agentDomain,String businessType,String batchId,JSONArray transferRecordArray,Boolean isPin){
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                String title = "有一笔交易订单待确认";
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                } else if (platform.equals("xhs")) {
                    sbMsg.append("所属平台：").append("小红书").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("\n");
                for (int i = 0; i < transferRecordArray.length(); i++) {
                    JSONObject transferRecord = transferRecordArray.getJSONObject(i);
                    String campaignAccountId = transferRecord.optString("campaignAccountId");
                    String subAdvertiserId = transferRecord.optString("tranInAdvId");
                    String tranInAdvName = transferRecord.optString("tranInAdvName");
                    String email = transferRecord.optString("email");
                    String rebateTypeName = transferRecord.optString("rebateTypeName");
                    BigDecimal amount = transferRecord.getBigDecimal("amount");
                    BigDecimal rebateAmount = transferRecord.getBigDecimal("rebateAmount");
                    BigDecimal rebatePolicy = transferRecord.getBigDecimal("rebatePolicy");
                    String bussinessTypeName =null;
                    if(!StringUtils.isBlank(businessType)){
                        bussinessTypeName =  businessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                    }
                    sbMsg.append("子账户ID：").append(subAdvertiserId).append("\n");
                    sbMsg.append("投放账户ID：").append(campaignAccountId).append("\n");
                    sbMsg.append("账户名称：").append(tranInAdvName).append("\n");
                    sbMsg.append("邮箱：").append(email).append("\n");
                    sbMsg.append("资金账户：").append(reserveName).append("\n");
                    sbMsg.append("资金账户类型：").append(bussinessTypeName).append("\n");
                    sbMsg.append("充值金额：").append(amount).append("\n");
                    sbMsg.append("返点类型：").append(rebateTypeName).append("\n");
                    sbMsg.append("返点政策：").append(rebatePolicy).append("\n");
                    sbMsg.append("应付金额：").append(rebateAmount).append("\n");
                    sbMsg.append("\n");
                }
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title, sbMsg.toString()
                            , "交易失败", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transerror/" + batchId + "?platform=" + platform), "交易成功",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transuccess/" + batchId + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true,batchId, isPin);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送二代充值消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }

    /****
     * 发送小红书二代退款消息
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendXhsSecondaryRefundConfirmMsg(Long corporateId,TransferTypeEnum transferType, String platform,
                                                   String custName,String agentName,
                                                   String reserveName,String bussinessType,String agentDomain,String batchId,JSONArray transRecordArray){
        sendXhsSecondaryRefundConfirmMsg(corporateId, transferType, platform, custName, agentName,
                reserveName, bussinessType, agentDomain, batchId, transRecordArray, true);
    }

    /** pin仅控制是否Pin，不控制提醒消息的发送；默认入口开启Pin。 */
    public void sendXhsSecondaryRefundConfirmMsg(Long corporateId, TransferTypeEnum transferType, String platform,
            String custName, String agentName, String reserveName, String bussinessType, String agentDomain,
            String batchId, JSONArray transRecordArray, Boolean isPin) {
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                String title = "有一笔交易订单待确认";
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                } else if (platform.equals("xhs")) {
                    sbMsg.append("所属平台：").append("小红书").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("\n");
                for (int i = 0; i < transRecordArray.length(); i++) {
                    JSONObject transferRecord = transRecordArray.getJSONObject(i);
                    String campaignAccountId = transferRecord.optString("campaignAccountId");
                    String subAdvertiserId = transferRecord.optString("tranOutAdvId");
                    String subAdvertiserName = transferRecord.optString("tranOutAdvName");
                    String email = transferRecord.optString("email");
                    BigDecimal amount = transferRecord.getBigDecimal("amount");
                    BigDecimal rebateAmount = transferRecord.getBigDecimal("rebateAmount");
                    String id = transferRecord.getString("id");
                    String bussinessTypeName =null;
                    if(!StringUtils.isBlank(bussinessType)){
                        bussinessTypeName =  bussinessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                    }
                    sbMsg.append("子账户ID：").append(subAdvertiserId).append("\n");
                    sbMsg.append("投放账户ID：").append(campaignAccountId).append("\n");
                    sbMsg.append("账户名称：").append(subAdvertiserName).append("\n");
                    sbMsg.append("邮箱：").append(email).append("\n");
                    sbMsg.append("资金账户：").append(reserveName).append("\n");
                    sbMsg.append("资金账户类型：").append(bussinessTypeName).append("\n");
                    sbMsg.append("退款金额：").append(amount).append("\n");
                    sbMsg.append("实退金额：").append(rebateAmount).append("\n");
                    sbMsg.append("\n");
                }
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title, sbMsg.toString()
                            , "交易失败", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transerror/" + batchId + "?platform=" + platform), "交易成功",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/transuccess/" + batchId + "?platform=" + platform), true,batchId, isPin == null || isPin);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送小红书二代退款消息异常{}",ExceptionUtils.getStackTrace(e));
        }
    }



    /****
     * 发送政策预警消息(客户政策大于代理商政策)
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendRebateNotSetPolicyWarnMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                        String custName,String agentName,String advertiseName,
                                        String advertiserId,String reserveName,String bussinessType,BigDecimal amount, String rebateTypeName,BigDecimal rebatePolicy,
                                        BigDecimal rebateAmount,String agentDomain,String id,BigDecimal agentRebatePolicy,
                                        String agentRebateTypeName,BigDecimal agentRebateAmount,String title,String tip,Boolean isPin){
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append(tip).append("\n");
                sbMsg.append("\n");
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                } else if (platform.equals("xhs")) {
                    sbMsg.append("所属平台：").append("小红书").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("广告账户：").append(advertiseName).append("\n");
                sbMsg.append("账户ID：").append(advertiserId).append("\n");
                sbMsg.append("资金账户：").append(reserveName).append("\n");
                sbMsg.append("资金账户类型：").append(bussinessType).append("\n");
                sbMsg.append("充值金额：").append(amount).append("\n");
                sbMsg.append("客户政策：").append(rebatePolicy).append("(").append(rebateTypeName).append(")").append("\n");
                sbMsg.append("客户应付：").append(rebateAmount).append("\n");
                sbMsg.append("端口政策：").append(agentRebatePolicy==null?"":agentRebatePolicy).append("(").append(agentRebateTypeName).append(")").append("\n");
                sbMsg.append("端口应付：").append(agentRebateAmount).append("\n");
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title,
                            sbMsg.toString(), "终止交易", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/trancancel/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString())
                            , "继续交易",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url="+URLEncoder.encode(agentDomain + "/#/trancontinue/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true, id,isPin);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送二代充值消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }




    /****
     * 发送政策预警消息(客户政策大于代理商政策)
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendRebatePolicyWarnMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                        String custName,String agentName,String advertiseName,
                                        String advertiserId,String reserveName,String bussinessType,BigDecimal amount, String rebateTypeName,BigDecimal rebatePolicy,
                                        BigDecimal rebateAmount,String agentDomain,String id,BigDecimal agentRebatePolicy,
                                        String agentRebateTypeName,BigDecimal agentRebateAmount,String title,String tip,BigDecimal privateProfit,BigDecimal transferAmt,Boolean isPin){
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append(tip).append("\n");
                sbMsg.append("\n");
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                } else if (platform.equals("xhs")) {
                    sbMsg.append("所属平台：").append("小红书").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("广告账户：").append(advertiseName).append("\n");
                sbMsg.append("账户ID：").append(advertiserId).append("\n");
                sbMsg.append("资金账户：").append(reserveName).append("\n");
                sbMsg.append("资金账户类型：").append(bussinessType).append("\n");
                sbMsg.append("充值金额：").append(amount).append("\n");
                sbMsg.append("客户政策：").append(rebatePolicy).append("(").append(rebateTypeName).append(")").append("\n");
                sbMsg.append("客户应付：").append(rebateAmount).append("\n");
                if(privateProfit!=null){
                    sbMsg.append("对私转换比例：").append(privateProfit).append("\n");
                    sbMsg.append("对私转换金额：").append(transferAmt).append("\n");
                }else{
                    sbMsg.append("对私转换比例：").append("-").append("\n");
                    sbMsg.append("对私转换金额：").append("-").append("\n");
                }
                sbMsg.append("端口政策：").append(agentRebatePolicy).append("(").append(agentRebateTypeName).append(")").append("\n");
                sbMsg.append("端口应付：").append(agentRebateAmount).append("\n");
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title,
                            sbMsg.toString(), "终止交易", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/trancancel/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString())
                            , "继续交易",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url="+URLEncoder.encode(agentDomain + "/#/trancontinue/" + id + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true, id,isPin);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送二代充值消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }


    /****
     * 发送小红书政策未设置预警消息
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendXhsRebatePolicyNotSetMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                           String custName, String agentName, String reserveName, String agentDomain,
                                           String businessType,String batchId,String title,String tip,List<Map<String,Object>> transRecordArray,Boolean isPin){
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append(tip).append("\n");
                sbMsg.append("\n");
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                } else if (platform.equals("xhs")) {
                    sbMsg.append("所属平台：").append("小红书").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("\n");
                for (int i = 0; i < transRecordArray.size(); i++) {
                    Map<String,Object> transferRecord = transRecordArray.get(i);
                    String campaignAccountId = (String)transferRecord.get("campaignAccountId");
                    String subAdvertiserId = (String)transferRecord.get("subAdvertiserId");
                    String subAdvertiserName = (String)transferRecord.get("subAdvertiserName");
                    String email = (String)transferRecord.get("email");
                    String rebateTypeName = (String)transferRecord.get("rebateTypeName");
                    BigDecimal amount = (BigDecimal) transferRecord.get("amount");
                    BigDecimal rebateAmount = (BigDecimal) transferRecord.get("rebateAmount");
                    BigDecimal rebatePolicy = (BigDecimal)transferRecord.get("rebatePolicy");
                    BigDecimal agentRebatePolicy = (BigDecimal)transferRecord.get("agentRebatePolicy");
                    String agentRebateTypeName = (String)transferRecord.get("agentRebateTypeName");
                    BigDecimal agentRebateAmount = (BigDecimal)transferRecord.get("agentRebateAmount");
                    String bussinessTypeName =null;
                    if(!StringUtils.isBlank(businessType)){
                        bussinessTypeName =  businessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                    }
                    sbMsg.append("子账户ID：").append(subAdvertiserId).append("\n");
                    sbMsg.append("投放账户ID：").append(campaignAccountId).append("\n");
                    sbMsg.append("账户名称：").append(subAdvertiserName).append("\n");
                    sbMsg.append("邮箱：").append(email).append("\n");
                    sbMsg.append("资金账户：").append(reserveName).append("\n");
                    sbMsg.append("资金账户类型：").append(bussinessTypeName).append("\n");
                    sbMsg.append("充值金额：").append(amount).append("\n");
                    sbMsg.append("客户政策：").append(rebatePolicy).append("(").append(rebateTypeName).append(")").append("\n");
                    sbMsg.append("应付金额：").append(rebateAmount).append("\n");
                    sbMsg.append("端口政策：").append(agentRebatePolicy==null?"":agentRebatePolicy).append("(").append(agentRebateTypeName).append(")").append("\n");
                    sbMsg.append("应付金额：").append(agentRebateAmount).append("\n");
                    sbMsg.append("\n");
                }
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title, sbMsg.toString()
                            , "终止交易", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/trancancel/" + batchId + "?platform=" + platform), "继续交易",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/trancontinue/" + batchId + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true,batchId, isPin);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送二代充值消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }

    /****
     * 发送小红书政策预警消息(客户政策大于代理商政策)
     * @param corporateId
     * @param openUserId
     * @param groupName
     * @param custName
     */
    public void sendXhsRebatePolicyWarnMsg(Long corporateId, TransferTypeEnum transferType, String platform,
                                                   String custName, String agentName, String reserveName, String agentDomain,
                                           String businessType,String batchId,String title,String tip,List<Map<String,Object>> transRecordArray,Boolean isPin){
        try {
            if (redisUtils.exists(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId))) {
                String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append(tip).append("\n");
                sbMsg.append("\n");
                sbMsg.append("交易类型：").append(transferType.getName()).append("\n");
                if (platform.equals("jl")) {
                    sbMsg.append("所属平台：").append("巨量").append("\n");
                } else if (platform.equals("tx")) {
                    sbMsg.append("所属平台：").append("腾讯").append("\n");
                } else if (platform.equals("xhs")) {
                    sbMsg.append("所属平台：").append("小红书").append("\n");
                }
                sbMsg.append("所属代理商：").append(agentName).append("\n");
                sbMsg.append("所属客户：").append(custName).append("\n");
                sbMsg.append("\n");
                for (int i = 0; i < transRecordArray.size(); i++) {
                    Map<String,Object> transferRecord = transRecordArray.get(i);
                    String campaignAccountId = (String)transferRecord.get("campaignAccountId");
                    String subAdvertiserId = (String)transferRecord.get("subAdvertiserId");
                    String subAdvertiserName = (String)transferRecord.get("subAdvertiserName");
                    String email = (String)transferRecord.get("email");
                    String rebateTypeName = (String)transferRecord.get("rebateTypeName");
                    BigDecimal amount = (BigDecimal) transferRecord.get("amount");
                    BigDecimal rebateAmount = (BigDecimal) transferRecord.get("rebateAmount");
                    BigDecimal rebatePolicy = (BigDecimal)transferRecord.get("rebatePolicy");
                    BigDecimal agentRebatePolicy = (BigDecimal)transferRecord.get("agentRebatePolicy");
                    String agentRebateTypeName = (String)transferRecord.get("agentRebateTypeName");
                    BigDecimal agentRebateAmount = (BigDecimal)transferRecord.get("agentRebateAmount");
                    String bussinessTypeName =null;
                    if(!StringUtils.isBlank(businessType)){
                        bussinessTypeName =  businessType.equals("BUSINESS_TO_BUSINESS")?"对公备款":"对私备款";
                    }
                    sbMsg.append("子账户ID：").append(subAdvertiserId).append("\n");
                    sbMsg.append("投放账户ID：").append(campaignAccountId).append("\n");
                    sbMsg.append("账户名称：").append(subAdvertiserName).append("\n");
                    sbMsg.append("邮箱：").append(email).append("\n");
                    sbMsg.append("资金账户：").append(reserveName).append("\n");
                    sbMsg.append("资金账户类型：").append(bussinessTypeName).append("\n");
                    sbMsg.append("充值金额：").append(amount).append("\n");
                    sbMsg.append("客户政策：").append(rebatePolicy).append("(").append(rebateTypeName).append(")").append("\n");
                    sbMsg.append("应付金额：").append(rebateAmount).append("\n");
                    if(transferRecord.containsKey("privateProfit")){
                        sbMsg.append("对私转换比例：").append(transferRecord.get("privateProfit")).append("\n");
                        sbMsg.append("转换金额：").append(transferRecord.get("transferAmt")).append("\n");
                    }else{
                        sbMsg.append("对私转换比例：").append("-").append("\n");
                        sbMsg.append("对私转换金额：").append("-").append("\n");
                    }
                    sbMsg.append("端口政策：").append(agentRebatePolicy).append("(").append(agentRebateTypeName).append(")").append("\n");
                    sbMsg.append("应付金额：").append(agentRebateAmount).append("\n");
                    sbMsg.append("\n");
                }
                Result<List<MessageGroupInfoRespVo>> getMsgGroupInfoResult = messageGroupInfoFeginService.getMsgGroupInfo(corporateId, "二代交易提醒", null);
                log.info("查询消息群组信息结果：{}", JsonUtils.toJson(getMsgGroupInfoResult));
                if (getMsgGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && !CollectionUtils.isEmpty(getMsgGroupInfoResult.getData())) {
                    Boolean feishuResult = feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, getMsgGroupInfoResult.getData().get(0).getGroupId(), title, sbMsg.toString()
                            , "终止交易", "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/trancancel/" + batchId + "?platform=" + platform), "继续交易",
                            "https://applink.feishu.cn/client/web_url/open?mode=sidebar-semi&reload=false&url=" + URLEncoder.encode(agentDomain + "/#/trancontinue/" + batchId + "?platform=" + platform, StandardCharsets.UTF_8.toString()), true,batchId, isPin);
                    log.info("发送飞书消息结果：{}", JsonUtils.toJson(feishuResult));
                }
            } else {
                log.info("未获取飞书租户token，corporateId:{},发送飞书消息失败", corporateId);
            }
        }catch (Exception e){
            log.error("发送二代充值消息异常{}", ExceptionUtils.getStackTrace(e));
        }
    }
}
