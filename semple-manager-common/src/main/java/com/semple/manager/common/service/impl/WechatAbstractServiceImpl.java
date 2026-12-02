package com.semple.manager.common.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.common.core.constants.enums.TencentFundType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.req.xhs.XhsAcctTypeInfoReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.XbotInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.config.WebSocket;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.*;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.mq.WechatSecondRefundMgsReceiver;
import com.semple.manager.common.mq.WechatSecondTransferMsgReceiver;
import com.semple.manager.common.mq.WechatSencodRechargeMsgReceiver;
import com.semple.manager.common.service.*;
import com.semple.manager.common.service.ocean.ad.OceanToolsService;
import com.semple.manager.utils.util.BuildMsgUtil;
import com.semple.manager.common.util.FeishuMessageTemplateUtil;
import com.semple.manager.common.util.IpUtil;
import com.semple.manager.common.util.MsgMatcherUtil;
import com.semple.manager.common.util.ReturnPointUtil;
import com.semple.manager.common.util.WalletTransferAllocator;
import com.semple.manager.feign.base.*;
import com.semple.manager.out.vo.req.MessageCallbackReqVo;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.out.vo.resp.OceanAdScoreTotalRespVo;
import com.semple.manager.out.vo.resp.TxWalletBasicInfoRespVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @ClassName WechatServiceImpl
 * @Description 企业微信消息处理
 * @Author aofaming
 * @Date 2023/12/26 16:38
 * @Version 1.0
 */
@Service
@Slf4j
public abstract class WechatAbstractServiceImpl implements WechatService {

    private static final Pattern EXPIRED_OCEAN_TOKEN = Pattern.compile(
            "(?:access[ _-]?token|访问令牌)(?:\\s*(?:is|has))?\\s*(?:无效|已?过期|已?失效|已?超时|invalid|expired)"
                    + "|(?:invalid|expired)\\s+access[ _-]?token", Pattern.CASE_INSENSITIVE);

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private RedissonClientTemplate redissonClientTemplate;

    @Autowired
    private OceanQianchuanService oceanQianchuanAbstractServiceImpl;

    @Autowired
    private OceanAdApiService oceanAdApiAbstractServiceImpl;

    @Autowired
    private OceanToolsService oceanToolsService;

    @Autowired
    private OceanStarService oceanStarService;

    @Autowired
    private OceanTransferService oceanTransferService;

    @Autowired
    private WebSocket webSocket;


    @Autowired
    private WxSaasService wxSaasService;

    @Autowired
    private FeishuMessageTemplateUtil feishuMessageTemplateUtil;

    @Autowired
    private AgentConfigInfoFeignService agentConfigInfoFeignService;

    @Autowired
    private CustomerGroupInfoFeignService customerGroupInfoFeignService;

    @Autowired
    private AgentGroupInfoFeginService agentGroupInfoFeginService;

    @Autowired
    private CustomerInfoFeginService customerInfoFeginService;

    @Autowired
    private AdvertiserAcctFeginService advertiserAcctFeginService;

    @Autowired
    private OneStopAuthInfoFeignService oneStopAuthInfoFeignService;

    @Autowired
    private CustomerReserveFeignService customerReserveFeignService;

    @Autowired
    private RebateInfoFeginService rebateInfoFeginService;

    @Autowired
    private TransRecordFeginService transRecordFeginService;


    @Autowired
    private TransRecordOceanNewSecondaryFeignService transRecordOceanNewSecondaryFeignService;

    @Autowired
    private WalletAcctInfoFeginService walletAcctInfoService;

    @Autowired
    private WalletRebateInfoFeginService walletRebateInfoService;

    @Autowired
    private WalletTransRecordFeginService walletTransRecordService;

    @Autowired
    private OceanWalletService oceanWalletService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private XhsAdvertiserAcctFeginService xhsAdvertiserAcctFeginService;


    @Autowired
    private XhsRebateInfoFeginService xhsRebateInfoFeginService;

    @Autowired
    private XhsTransRecordFeginService xhsTransRecordFeginService;

    @Autowired
    private WechatXbotFeginService wechatXbotFeginService;

    @Autowired
    private TxAdvertiserAcctFeginService txAdvertiserAcctFeginService;

    @Autowired
    private TxRebateInfoFeginService txRebateInfoFeginService;


    @Autowired
    private TxTransRecordNewSecondaryFeignService txTransRecordNewSecondaryFeignService;

    @Autowired
    private TencentApiService tencentApiService;


    @Autowired
    private TxTransRecordFeginService txTransRecordFeginService;

    @Autowired
    private XhsTransferService xhsTransferService;


    @Autowired
    private XhsTransRecordNewSecondaryFeignService xhsTransRecordNewSecondaryFeignService;


    @Autowired
    private TxWalletAcctInfoFeginService txWalletAcctInfoService;


    @Autowired
    private TxWalletRebateInfoFeginService txWalletRebateInfoFeginService;

    @Autowired
    private TxWalletTransRecordFeginService txWalletTransRecordService;

    @Autowired
    private CustomerPayAcctFeginService customerPayAcctFeginService;

    @Autowired
    private CustPayRecordFeginService customerPayRecordFeginService;

    @Autowired
    private  XhsGroupMessageFeignService xhsGroupMessageFeignService;


    @Override
    public void msgCallback(MessageCallbackReqVo reqVo, HttpServletRequest request) {
        String guid = reqVo.getGuid();//本地的第几个微信群
        String ip = "14.103.52.174";
        log.info("发送消息ip:{}", ip);
        switch (reqVo.getNotify_type()) {
            case 11013:  //收到文本消息
                Object obj = reqVo.getData();
                List<String> xbotWechtUserList;
                if (redisUtils.exists(RedisKeyConstant.WECHAT_XBOT_LIST_KEY)) {
                    List<WechatXbotRespVo> xbotList = (List<WechatXbotRespVo>) redisUtils.getObj(RedisKeyConstant.WECHAT_XBOT_LIST_KEY);
                    xbotWechtUserList = xbotList.stream().map(WechatXbotRespVo::getWechatUserId).collect(Collectors.toList());
                } else {
                    Result<List<WechatXbotRespVo>> xbotResult = wechatXbotFeginService.queryAll();
                    if (!xbotResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("查询xbot失败:{}", xbotResult.getMsg());
                    }
                    List<WechatXbotRespVo> xbotList = xbotResult.getData();
                    xbotWechtUserList = xbotList.stream().map(WechatXbotRespVo::getWechatUserId).collect(Collectors.toList());
                }
                if (obj instanceof List) {
                    List<Map<String, Object>> dataList = (List) obj;
                    for (Map<String, Object> json : dataList) {
                        String referid = String.valueOf(json.get("referid"));
                        if (!referid.equals("0")) {
                            //重复推消息 不处理
                            continue;
                        }
                        Long sendTime = ((Number) json.get("sendtime")).longValue();
                        Date sendDate = new Date(sendTime * 1000);
                        Date deadlineDate = DateUtils.strToDateTime(redisUtils.get(String.format(RedisKeyConstant.WX_MESSAGE_DEAL_DEADLINE_KEY, guid)), DateUtils.DATETIME_FORMAT);
                        // 新实例上线 截止时间前的历史消息不处理
                        if (sendDate.before(deadlineDate)) {
                            continue;
                        }
                        // 如果是机器人本身发送的消息不予处理
                        if (xbotWechtUserList.contains(String.valueOf(json.get("sender")))) {
                            continue;
                        }
                        //判断群聊是否是二代代理商绑定的群聊，如果是则机器人不处理充值，退款转账等消息
                        Result<Integer> checkAgenGroupIdResult = agentGroupInfoFeginService.selectCountByGroupId("R:".concat(String.valueOf(json.get("roomid"))));
                        if(checkAgenGroupIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())&&checkAgenGroupIdResult.getData()>0){
                            continue;
                        }
                        msgDeal(guid, ip, json);
                    }
                } else if (obj instanceof Map) {
                    Map<String, Object> dataJson = (Map<String, Object>) obj;
                    String referid = String.valueOf(dataJson.get("referid"));
                    if (!referid.equals("0")) {
                        //重复推消息 不处理
                        return;
                    }
                    Long sendTime = ((Number) dataJson.get("sendtime")).longValue();
                    Date sendDate = new Date(sendTime * 1000);
                    Date deadlineDate = DateUtils.strToDateTime(redisUtils.get(String.format(RedisKeyConstant.WX_MESSAGE_DEAL_DEADLINE_KEY, guid)), DateUtils.DATETIME_FORMAT);
                    // 新实例上线 截止时间前的历史消息不处理
                    if (sendDate.before(deadlineDate)) {
                        return;
                    }
                    // 如果是机器人本身发送的消息不予处理
                    if (xbotWechtUserList.contains(String.valueOf(dataJson.get("sender")))) {
                        return;
                    }
                    //判断群聊是否是二代代理商绑定的群聊，如果是则机器人不处理充值，退款转账等消息
                    Result<Integer> checkAgenGroupIdResult = agentGroupInfoFeginService.selectCountByGroupId("R:".concat(String.valueOf(dataJson.get("roomid"))));
                    if(checkAgenGroupIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())&&checkAgenGroupIdResult.getData()>0){
                        return;
                    }
                    msgDeal(guid, ip, dataJson);
                }
                break;
            case 11011:  //其他设备登录
                break;
            case 11004: //退出登录
                log.info("收到断开连接消息，ip:{}", ip);
                Map<String, String> guidMap = new HashMap<>();
                if (redisUtils.exists(RedisKeyConstant.WECHAT_XBOT_LIST_KEY)) {
                    List<WechatXbotRespVo> xbotList = (List<WechatXbotRespVo>) redisUtils.getObj(RedisKeyConstant.WECHAT_XBOT_LIST_KEY);
                    guidMap = xbotList.stream().collect(Collectors.toMap(WechatXbotRespVo::getGuid, WechatXbotRespVo::getName));
                } else {
                    Result<List<WechatXbotRespVo>> xbotResult = wechatXbotFeginService.queryAll();
                    if (!xbotResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                        log.error("查询xbot失败:{}", xbotResult.getMsg());
                    }
                    List<WechatXbotRespVo> xbotList = xbotResult.getData();
                    guidMap = xbotList.stream().collect(Collectors.toMap(WechatXbotRespVo::getGuid, WechatXbotRespVo::getName));
                }
                //优嘉泽
                feishuMessageTemplateUtil.sendWechatExitLoginMsg(100000L, guidMap.get(guid));
                break;
            case 11003:  //登录
                Map<String, String> profile = wxSaasService.getProfile(guid, ip);
                String userName = String.valueOf(profile.get("userName"));
                String xbotUserIds = String.valueOf(profile.get("vid"));
                String avatar = String.valueOf(profile.get("iconUrl"));
                UpdateXbotRecordReqVo updateXbotRecordReqVo = new UpdateXbotRecordReqVo();
                updateXbotRecordReqVo.setWechatUserId(xbotUserIds);
                updateXbotRecordReqVo.setIp(ip);
                updateXbotRecordReqVo.setGuid(guid);
                updateXbotRecordReqVo.setWechatUserName(userName);
                updateXbotRecordReqVo.setWechatUserAvatar(avatar);
                Result<Integer> r = wechatXbotFeginService.updateRecord(updateXbotRecordReqVo);
                log.info("添加xbot配置结果：{}", JsonUtils.toJson(r));
            default:
                break;
        }
    }

    private void msgDeal(String guid, String ip, Map<String, Object> json) {
        //去掉空格或者换行符
        String content = String.valueOf(json.get("content")).replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
        String roomConversationId = "R:".concat(String.valueOf(json.get("roomid")));
        String senderName = String.valueOf(json.get("sender_name"));
        String sender = String.valueOf(json.get("sender"));

        if (MsgMatcherUtil.annualViolationScoreMsgMatch(content)) {
            annualViolationScoreMsgDeal(String.valueOf(json.get("content")), roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.wxRechargeMsgMatch(content)) {
            //充值
            rechargeMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.wxRefundMsgMatch(content)) {
            //退款
            refundMsgDeal(content, roomConversationId, sender, guid, ip);
        } else if (MsgMatcherUtil.userBindingMsgMatch(content)) {
            //绑定广告账户
            userBindingMsgDeal(content, roomConversationId, sender, ip, guid);
        }else if(MsgMatcherUtil.agentBindingMsgMatch(content)){
            //绑定代理商
            agentBindingMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.queryAccountBalanceMsgMatch(content)) {
            //查询广告账户余额
            queryAccountBalanceMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.transferTransationMsgMatch(content)) {
            //转账
            transferTransationMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.reserverFundSelectMsgMatch(content)) {
            //资金账户余额查询
            reserverFundMsgDeal(content, roomConversationId, sender, guid, ip);
        } else if (MsgMatcherUtil.wxWalletRechargeMsgMatch(content)) {
            //钱包充值
            walletRechargeMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.wxWalletRefundMsgMatch(content)) {
            //钱包退款
            walletRefundMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.wxWalletQueryAccountBalanceMsgMatch(content)) {
            //查询钱包余额
            walletQueryAccountBalanceMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.wxXhsRechargeMsgMatch(content)) {
            //小红书充值
            xhsRechargeMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.wxXhsRefundMsgMatch(content)) {
            //小红书退款
            xhsRefundMsgDeal(content, roomConversationId, sender, ip, guid);
        } else if (MsgMatcherUtil.queryXhsAccountBalanceMsgMatch(content)) {
            //小红书余额查询
            queryXhsAccountBalanceMsgDeal(content, roomConversationId, sender, guid, ip);
        }else if(MsgMatcherUtil.querySubjectInvoiceAmountMsgMatch(content)){
            //查询主体开票余额
            querySubjectInvoiceAmountMsgDeal(content, roomConversationId, sender, ip, guid);
        }else if (MsgMatcherUtil.queryCustSubjectInvoiceAmountMsgMatch(content)){
            //查询客户主体开票余额
            queryCustSubjectInvoiceAmountMsgDeal(content, roomConversationId, sender, ip, guid);
        }  else {
            if(!sendXhsGroupMsgDeal(content, roomConversationId, sender, ip, guid)){
                // 未匹配发送小红书群消息时调用
                log.info("未匹配到的消息 content:{}", content);
                // 为匹配消息时,
                if (content.contains("【账户退款】") || content.contains("【账户充值】") || content.contains("【绑定客户】") || content.contains("【查询账户余额】") || content.contains("【转账申请】")) {
                    List<String> atList = new ArrayList<>();
                    atList.add(sender);
                    //发送消息提示
                    wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
                }
            }
        }
    }

    private void annualViolationScoreMsgDeal(String content, String roomConversationId, String sender, String ip, String guid) {
        Matcher fields = MsgMatcherUtil.annualViolationScoreFields(content);
        long accountId = 0;
        String year = null;
        if (fields.matches()) {
            try {
                accountId = Long.parseLong(fields.group(1) != null ? fields.group(1) : fields.group(4));
                year = fields.group(2) != null ? fields.group(2) : fields.group(3);
            } catch (NumberFormatException e) {
                log.debug("年度违规积分查询的账户 ID 超出数字范围");
            }
        }
        List<String> atList = Collections.singletonList(sender);
        if (accountId <= 0) {
            wxSaasService.sendRoomAtMessage(guid, "消息格式错误，请按以下格式发送：\n【年度违规积分查询】\n账户 ID：112233\n年度：2026",
                    roomConversationId, atList, ip);
            return;
        }

        String failure = "查询失败，请联系销售处理";
        String reply = failure + "！";
        String alert = null;
        GetCustByGroupIdRespVo cust = null;
        try {
            Result<GetCustByGroupIdRespVo> binding = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!binding.successful()) {
                log.warn("年度违规积分查询获取群绑定失败，群：{}，code：{}", roomConversationId, binding.getCode());
            } else if ((cust = binding.getData()) == null) {
                reply = "查询失败，当前群聊未绑定客户，请联系销售处理";
            } else if (StringUtils.isNotBlank(cust.getWechatUserId())
                    && !cust.getWechatUserId().equals(wxSaasService.getProfile(guid, ip).get("vid"))) {
                reply = "查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符！";
            } else {
                Result<Map<String, GetAdvertiserInfoRespVo>> accounts = advertiserAcctFeginService.queryByAdvId(
                        Collections.singletonList(accountId), cust.getCorporateId(), TransferTypeEnum.RECHARGE.getType());
                if (!accounts.successful() || accounts.getData() == null) {
                    log.warn("年度违规积分查询获取账户失败，账户ID：{}，code：{}", accountId, accounts.getCode());
                } else {
                    GetAdvertiserInfoRespVo account = accounts.getData().get(Long.toString(accountId));
                    if (account == null || StringUtils.isBlank(cust.getId()) || !cust.getId().equals(account.getCustId())) {
                        reply = failure + "\n账户 ID：" + accountId;
                        alert = account == null ? "获取广告账户失败" : "广告账户与客户不匹配";
                    } else {
                        String businessLine = switch (StringUtils.defaultString(account.getAcctTypeClassName())) {
                            case "巨量广告" -> "AD";
                            case "本地推" -> "LOCALAD";
                            case "巨量千川" -> "QIANCHUAN";
                            default -> null;
                        };
                        if (!Objects.equals(GlobalConstant.PLATFORM_OCEAN_ID, account.getPlaftormId()) || businessLine == null) {
                            reply = "查询失败，该账户分类暂不支持年度违规积分查询，请联系销售处理！";
                        } else {
                            boolean qianchuan = "QIANCHUAN".equals(businessLine);
                            String tokenAlert = qianchuan ? "千川 token 失效提醒" : "AD token 失效提醒";
                            String token = getAnnualViolationScoreToken(account.getAgentId(), qianchuan);
                            if (StringUtils.isBlank(token)) {
                                reply = failure;
                                alert = tokenAlert;
                            } else {
                                try {
                                    reply = formatAnnualViolationScore(accountId, year, qianchuan,
                                            oceanToolsService.getScoreTotalList(token, accountId, businessLine, year));
                                } catch (OutServiceException e) {
                                    log.warn("年度违规积分查询上游返回失败，账户ID：{}，code：{}", accountId, e.getCode());
                                    if (EXPIRED_OCEAN_TOKEN.matcher(e.getMessage()).find()) {
                                        reply = failure;
                                        alert = tokenAlert;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (RuntimeException e) {
            log.error("年度违规积分查询失败，账户ID：{}，年度：{}", accountId, year, e);
        }
        wxSaasService.sendRoomAtMessage(guid, reply, roomConversationId, atList, ip);
        if (alert != null) {
            feishuMessageTemplateUtil.sendAnnualViolationScoreAlert(cust, accountId, year, alert);
        }
    }

    private String getAnnualViolationScoreToken(Long agentId, boolean qianchuan) {
        String authType = qianchuan ? GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN : GlobalConstant.AGENT_TYPE_OCEAN_AD;
        Result<List<OneStopAuthInfoRespVo>> auth = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(agentId, authType);
        if (!auth.successful()) {
            throw new IllegalStateException("获取年度违规积分查询授权失败，code：" + auth.getCode());
        }
        if (CollectionUtils.isEmpty(auth.getData())) {
            return null;
        }
        String key = qianchuan ? RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY : RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY;
        return redisUtils.hget(String.format(key, agentId, auth.getData().get(0).getAccountOwnerId()), "accessToken");
    }

    private String formatAnnualViolationScore(long accountId, String year, boolean qianchuan, List<OceanAdScoreTotalRespVo> scores) {
        String heading = "\n年度：" + year + "\n账户 ID：" + accountId;
        String generalType = qianchuan ? "TWOTHREECLASS" : "GENERAL";
        String seriousType = qianchuan ? "ONECLASS" : "SERIOUS";
        Map<String, String> byType = new HashMap<>();
        for (OceanAdScoreTotalRespVo score : scores) {
            String type = score.getIllegalType();
            if ((!generalType.equals(type) && !seriousType.equals(type)) || byType.containsKey(type)) {
                throw new IllegalStateException("年度违规积分返回未知或重复分类：" + type);
            }
            byType.put(type, Objects.toString(score.getScore(), "0"));
        }
        return heading + "\n一般违规：" + byType.getOrDefault(generalType, "0") + " 分"
                + "\n严重违规：" + byType.getOrDefault(seriousType, "0") + " 分";
    }

    private void agentBindingMsgDeal(String content, String roomConversationId, String sender, String ip, String guid) {
        String accountIdStrRegx = "代理商ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
        String accoutIdRegx1 = "[a-zA-Z0-9]+";
        String accoutIdRegx2 = "\\d+";
        String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRegx, content);

        String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
        if (StringUtils.isBlank(accountId)) {
            accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
        }

        List<String> atList = new ArrayList<>();
        atList.add(sender);
        if (StringUtils.isBlank(accountId)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
            return;
        }
        String groupname = wxSaasService.getRoomInfo(roomConversationId, guid, ip);
        addAgentWechatRoom(Long.parseLong(accountId),groupname, roomConversationId, guid, ip);
    }


    public void walletRefundMsgDeal(String context, String roomConversationId, String senderName, String ip, String guid) {
        List<Map<String, String>> result = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        Pattern pattern = Pattern.compile("钱包ID(\\：|\\:){1}(\\d+)\\s*退款金额(\\：|\\:){1}((\\d|\\.)*)(\\s*备注(\\：|\\:){1}(.*)|)");
        Matcher matcher = pattern.matcher(context);
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("walletId", matcher.group(2));
            map.put("amount", matcher.group(4));
            if (matcher.group(8) != null && matcher.group(8).equals("品牌")) {
                map.put("isBrand", BaseConstant.CASH_TYPE_BRAND);
            } else {
                map.put("isBrand", BaseConstant.CASH_TYPE_NOBRAND);
            }
            result.add(map);
        }

        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (CollectionUtils.isEmpty(result)) {
            log.error("消息格式不对，解析出错，消息内容：{}", context);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            if (StringUtils.isBlank(item.get("walletId"))) {
                log.error("钱包ID为空，消息内容：{}", context);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
            if (StringUtils.isBlank(item.get("amount"))) {
                log.error("钱包退款金额为空，消息内容：{}", context);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
        }
        List<String> walletIds = result.stream().map(item -> item.get("walletId")).collect(Collectors.toList());
        if (walletIds.get(0).length() == 8) {
            txWalletRefundMsgDeal(result, context, roomConversationId, senderName, ip, guid);
        } else  {
            oceanWalletRefundMsgDeal(result, context, roomConversationId, senderName, ip, guid);
        }
    }


    public void oceanWalletRefundMsgDeal(List<Map<String, String>> result, String context, String roomConversationId, String senderName, String ip, String guid) {
        List<Long> walletIds = result.stream().map(item -> Long.valueOf(item.get("walletId"))).collect(Collectors.toList());
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (walletIds.stream().distinct().count() < walletIds.size()) {
            log.error("钱包Id重复，消息内容：{}", context);
            wxSaasService.sendRoomAtMessage(guid, "钱包ID重复，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        if (walletIds.size() > 20) {
            log.error("钱包Id超过20个限制，消息内容：{}", context);
            wxSaasService.sendRoomAtMessage(guid, "钱包ID超过最大20个限制，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();

            String custName = cust.getCustName();


            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }

            GetWalletInfosReqVo getWalletInfosReqVo = new GetWalletInfosReqVo();
            getWalletInfosReqVo.setWalletIds(walletIds);
            //获取获取钱包账户信息
            Result<Map<String, GetWalletInfoRespVo>> getWalletAcctInfoResult = walletAcctInfoService.queryByWalletIds(getWalletInfosReqVo);
            if (!getWalletAcctInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("退款获取钱包账户信息失败，code:{},msg:{}", getWalletAcctInfoResult.getCode(), getWalletAcctInfoResult.getMsg());
                return;
            }
            Map<String, GetWalletInfoRespVo> walletAcctInfoMap = getWalletAcctInfoResult.getData();
            if (CollectionUtils.isEmpty(walletAcctInfoMap)) {
                feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.REFUND, walletIds);
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //验证是否查询到钱包id所对应的钱包信息
            for (Long walletId : walletIds) {
                GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletId));
                if (walletInfo == null) {
                    List<Long> wIds = new ArrayList<>();
                    wIds.add(walletId);
                    feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.REFUND, wIds);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
                try {
                    WalletTransferAllocator.platform(JSONUtil.toJsonStr(walletInfo.getBusinessLines()));
                } catch (IllegalArgumentException e) {
                    wxSaasService.sendRoomAtMessage(guid, e.getMessage(), roomConversationId, atList, ip);
                    return;
                }
            }
            //验证群所属客户 和钱包id所属客户 是否匹配
            for (Map.Entry<String, GetWalletInfoRespVo> entry : walletAcctInfoMap.entrySet()) {
                if (StringUtils.isBlank(entry.getValue().getCustId())) {
                    feishuMessageTemplateUtil.sendCustNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.REFUND);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
                if (!cust.getId().equals(entry.getValue().getCustId().trim())) {
                    feishuMessageTemplateUtil.sendCustAndWalletNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.REFUND);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }

            GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletIds.get(0)));
            Long walletAgentId = walletInfo.getAgentId();

            String adAccessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, walletAgentId, "*");
            String qianchuanAccessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, walletAgentId, "*");
            List<String> adAccessTokens = redisUtils.scan(adAccessTokenKey, -1);
            List<String> qianchuanAccessTokens = redisUtils.scan(qianchuanAccessTokenKey, -1);
            //判断token是否存在
            if (CollectionUtils.isEmpty(adAccessTokens) && CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息 AD/千川token失效提醒
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                        cust.getResponsOpenUserId(), "a", TransferTypeEnum.RECHARGE);
                return;
            }
            adAccessTokens =adAccessTokens.stream().filter(token -> !token.split(":")[4].equals("5677")).collect(Collectors.toList());
            qianchuanAccessTokens = qianchuanAccessTokens.stream().filter(token -> !token.split(":")[4].equals("56681")).collect(Collectors.toList());
            String accessToken = null;
            String accountType = null;
            if (!CollectionUtils.isEmpty(adAccessTokens)) {
                accessToken = redisUtils.hget(adAccessTokens.get(0), "accessToken");
                accountType = "巨量广告";
            } else if (CollectionUtils.isEmpty(adAccessTokens) && !CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                accessToken = redisUtils.hget(qianchuanAccessTokens.get(0), "accessToken");
                accountType = "巨量千川";
            }

            Result<List<GetCorporateAgentConfigRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.getAgentConfigByAgentId(walletAgentId, accountType);
            if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg());
                return;
            }
            if (CollectionUtils.isEmpty(agentConfigInfoResult.getData())) {
                log.info("未查询到代理商配置信息");
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            GetCorporateAgentConfigRespVo corporateAgentConfigRespVo = agentConfigInfoResult.getData().get(0);
            //钱包账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                return;
            }

            Result<List<AgentConfigInfoRespVo>> welletConfigResult = agentConfigInfoFeignService.findPage(walletAgentId, "WALLET");
            if (!welletConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", welletConfigResult.getCode(), welletConfigResult.getMsg());
                return;
            }
            String agentWallet = welletConfigResult.getData().get(0).getConfig();
            JSONObject walletConfigJson = new JSONObject(agentWallet);
            String mainWalletId = walletConfigJson.getString("walletId");
            String mainWalletName = walletConfigJson.getString("walletName");

            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            Map<String, String> remitterIsBrandMap = new HashMap<>();
            Map<String,String> remitterBussinessLineMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            for (Map<String, String> k : result) {
                remitterDetailMap.put(k.get("walletId"), new BigDecimal(k.get("amount")));
                remitterIsBrandMap.put(k.get("walletId"), k.get("isBrand"));
                remitterBussinessLineMap.put(k.get("walletId"), JSONUtil.toJsonStr(walletAcctInfoMap.get(k.get("walletId")).getBusinessLines()));
                if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_NOBRAND)) {
                    remitterDetailMap.put(k.get("walletId") + "_noBrand", new BigDecimal(k.get("amount")));
                    remitterDetailMap.put(k.get("walletId") + "_brand", BigDecimal.ZERO);
                } else {
                    remitterDetailMap.put(k.get("walletId") + "_brand", new BigDecimal(k.get("amount")));
                    remitterDetailMap.put(k.get("walletId") + "_noBrand", BigDecimal.ZERO);
                }
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }
            String acctId = String.valueOf(corporateAgentConfigRespVo.getAcctId());
            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("acctId", acctId);
            transferMap.put("acctTypeClassName", corporateAgentConfigRespVo.getAcctTypeClassName());
            transferMap.put("custId", cust.getId());
            transferMap.put("amount", totalTranAmount);
            transferMap.put("mainWalletId", Long.parseLong(mainWalletId));
            transferMap.put("agentId", walletAgentId);
            transferMap.put("mainWalletName", mainWalletName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("walletIds", walletIds);
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.REFUND.getType());


            //查询最大可转余额
            List<WalletCanTransferResultBean> walletCanTransferResultList = oceanWalletService.queryCanTransferBlance(accessToken, Long.parseLong(acctId), Long.parseLong(mainWalletId), walletIds, BaseConstant.TRANSFER_DIRECTION_OUT, 1
                    , groupName, custName, cust.getCorporateId(), responsOpenUserId, TransferTypeEnum.REFUND, roomConversationId, guid, atList, ip);
            if (CollectionUtils.isEmpty(walletCanTransferResultList)) {
                return;
            }

            Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
            payeeDetailMap.put(mainWalletId, totalTranAmount);
            Map<String, String> payeeIsBrandMap = new HashMap<>();
            List<Map<String, Object>> targetAccountList = new ArrayList<>();
            log.info("钱包退款发送消息数据：{}", JsonUtils.toJson(remitterDetailMap));
            JSONObject checkResultMap = oceanWalletService.checkTransferAmount(walletCanTransferResultList, remitterIsBrandMap, remitterDetailMap, remitterBussinessLineMap,payeeIsBrandMap, payeeDetailMap, null,atList
                    , roomConversationId, guid, cust.getCorporateId(), groupName, custName, targetAccountList, TransferTypeEnum.REFUND, responsOpenUserId, ip);
            if (!checkResultMap.getBoolean("result")) {
                return;
            }
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(walletAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }

            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            Result<Map<String, List<GetWalletRechargeRespVo>>> queryRechagreListResult = walletTransRecordService.queryRechagreList(walletIds);
            if (!queryRechagreListResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取钱包id充值记录失败，code:{},msg:{}", queryRechagreListResult.getCode(), queryRechagreListResult.getMsg());
                return;
            }
            Map<String, List<GetWalletRechargeRespVo>> rechargeMap = queryRechagreListResult.getData();
            if (CollectionUtils.isEmpty(rechargeMap)){
                String aId = "";
                for (Long accountId : walletIds){
                    aId = aId + accountId +",";
                }
                aId = aId.substring(0,aId.length()-1);
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), aId, cust.getGroupName(), TransferTypeEnum.REFUND);
                return;
            }
            //判断打款记录客户和当前广告账户可以是否一致（广告账户更换客户）
            List<String> custIds = rechargeMap.values().stream().flatMap(List::stream).map(GetWalletRechargeRespVo::getCustId).distinct().collect(Collectors.toList());
            if (custIds.size() != 1 || !ObjectUtil.equal(cust.getId(), custIds.get(0))) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "所属客户不一致提醒", "系统查询到历史充值单所属客户和退款账户的所属客户不一致，请确认该账户是否更换过所属客户，且进行手动退款后进行补录");
                return;
            }

            //校验资金账户是否被删
            List<String> customerReserveIds = rechargeMap.values().stream().flatMap(List::stream).map(GetWalletRechargeRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Result<List<String>> effectiveIdResult = customerReserveFeignService.queryEffectiveIds(customerReserveIds);
            if (!effectiveIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                log.error("获取有效资金账户失败，code:{},msg:{}", effectiveIdResult.getCode(), effectiveIdResult.getMsg());
                return;
            }
            if (effectiveIdResult.getData().size() != customerReserveIds.size()) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "退款账户资金账户被删除提醒", "系统未查询到该账户资金账户，请确认该账户资金账户是否删除");
                return;
            }

            List<Map<String, Object>> transRecordList = new ArrayList<>();
            transferMap.put("rechargeList", rechargeMap);
            BigDecimal totalRebateAmount = new BigDecimal(0);
            StringBuilder sb = new StringBuilder("\n");
            sb.append("交易类型：[钱包退款] \n");
            sb.append("平台：巨量引擎 -").append(corporateAgentConfigRespVo.getAcctTypeClassName()).append("\n");

            for (Map.Entry<String, List<GetWalletRechargeRespVo>> entry : rechargeMap.entrySet()) {
                String wId = entry.getKey();
                BigDecimal refundAmount = remitterDetailMap.get(wId);
                String isBrand = remitterIsBrandMap.get(wId);
                List<GetWalletRechargeRespVo> walletRechargeList = entry.getValue();
                BigDecimal rechargeTotalAmount = new BigDecimal(0);
                for (GetWalletRechargeRespVo respVo : walletRechargeList) {
                    rechargeTotalAmount = rechargeTotalAmount.add(respVo.getAmount());
                }
                if (refundAmount.compareTo(rechargeTotalAmount) > 0) {
                    log.error("退款金额大于钱包账户充值记录总金额，退款金额：{}，充值记录总金额：{}", refundAmount, rechargeTotalAmount);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendWalletRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), wId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                BigDecimal transferOutAmount = refundAmount;
                List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                for (GetWalletRechargeRespVo respVo : walletRechargeList) {
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                        continue;
                    } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                        //可转金额 = 返点前金额 - 已退总金额
                        BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                        if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                            continue;
                        }
                        // 如果转出金额大于可转金额
                        if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                            transferOutDetailMap.put("amount", canRefundAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            continue;
                        } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                            // 如果转出金额小于等于可转金额
                            transferOutDetailMap.put("amount", transferOutAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            break;
                        }
                    } else {
                        log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                        continue;
                    }
                }
                if (transferOutAmount.compareTo(BigDecimal.ZERO) > 0 || CollectionUtils.isEmpty(transferOutRefundDetailList)) {
                    log.error(" 退款未找到充值返点，钱包账户id:{}", wId);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendWalletRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), wId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                GetWalletInfoRespVo wallet = walletAcctInfoMap.get(wId);
                Map<String, Object> transefRecord = new HashMap<>();
                String tranId = String.valueOf(IdWorker.getId());
                transefRecord.put("id", tranId);
                transefRecord.put("acctTypeId", wallet.getAcctTypeId());
                transefRecord.put("acctId", String.valueOf(corporateAgentConfigRespVo.getAcctId()));
                transefRecord.put("acctTypeName", corporateAgentConfigRespVo.getAcctTypeName());
                transefRecord.put("acctTypeId", corporateAgentConfigRespVo.getAcctTypeId());
                transefRecord.put("acctTypeClassName", corporateAgentConfigRespVo.getAcctTypeClassName());
                transefRecord.put("tranOutWalletName", wallet.getWalletName());
                transefRecord.put("tranOutWalletId", wallet.getWalletId());
                transefRecord.put("businessLines", JSONUtil.toJsonStr(wallet.getBusinessLines()));
                transefRecord.put("custId", wallet.getCustId());
                transefRecord.put("amount", remitterDetailMap.get(wId));
                transefRecord.put("isBrand", isBrand);
                transefRecord.put("tranInWalletId", Long.parseLong(mainWalletId));
                transefRecord.put("tranInWalletName", mainWalletName);
                transefRecord.put("agentId", wallet.getAgentId());
                transefRecord.put("tranType", TransferTypeEnum.REFUND.getType());

                sb.append("钱包账户ID：").append(wId).append("\n");
                sb.append("钱包账户名称：").append(wallet.getWalletName()).append("\n");
                sb.append("退款金额：").append(remitterDetailMap.get(wId)).append("\n");
                BigDecimal transferOutReturnAmount = new BigDecimal(0);
                transefRecord.put("customerReserveId", (String) transferOutRefundDetailList.get(0).get("customerReserveId"));
                List<Map<String, Object>> transferOutDetailList = new ArrayList<>();
                for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                    Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                    BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                    BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                    String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                    String tranOutId = (String) transferOutRefundDetailMap.get("id");
                    String transNo = (String) transferOutRefundDetailMap.get("transNo");
                    String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                    String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                    String custId = (String) transferOutRefundDetailMap.get("custId");

                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                    transferOutDetailMap.put("tranOutId", transNo);
                    transferOutDetailMap.put("rebatePolicy", rebatePolicy);
                    transferOutDetailMap.put("rebateTypeName", rebateTypeName);
                    transferOutDetailMap.put("amount", amount);
                    transferOutDetailMap.put("rebateAmount", pointAmount);
                    transferOutDetailMap.put("customerReserveId", customerReserveId);

                    transferMap.put("customerReserveId", customerReserveId);
                    transferOutDetailMap.put("customerReserveName", customerReserveName);
                    transferOutDetailMap.put("custId", custId);
                    transferOutDetailMap.put("walletId", Long.parseLong(wId));
                    transferOutDetailMap.put("walletName", wallet.getWalletName());
                    transferOutDetailMap.put("acctTypeName", corporateAgentConfigRespVo.getAcctTypeName());
                    transferOutDetailMap.put("acctTypeId", corporateAgentConfigRespVo.getAcctTypeId());
                    transferOutDetailMap.put("agentName", wallet.getAgentName());
                    transferOutDetailMap.put("agentId", wallet.getAgentId());
                    transferOutDetailMap.put("platformName", "巨量引擎");
                    transferOutDetailMap.put("tranId", tranId);
                    transferOutDetailMap.put("tranType", TransferTypeEnum.REFUND.getType());
                    transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
                    transferOutDetailList.add(transferOutDetailMap);
                }
                sb.append("应退金额：").append(transferOutReturnAmount).append("\n");
                totalRebateAmount = totalRebateAmount.add(transferOutReturnAmount);
                transefRecord.put("rebateAmount", transferOutReturnAmount);
                transefRecord.put("transferDetail", transferOutDetailList);
                transRecordList.add(transefRecord);
            }
            transferMap.put("totalRebateAmount", totalRebateAmount);
            transferMap.put("transferRecordList", transRecordList);

            String batchId = String.valueOf(IdWorker.getId());
            int refoundType = 1;
            Long timestamp = System.currentTimeMillis();
            String urlKey = batchId + "_" + refoundType + "_" + timestamp;
            String refundUrl = agentDomain + "/out/wechat/wallet/refund?key=" + urlKey;
            sb.append("确认转账请点击链接：" + refundUrl + "\n");
            sb.append("若信息有误请重新发送指令\n");
            String key = BaseConstant.WORK_WECHAT_CUST_WALLET_REFUND_KEY.concat(batchId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "");
            redisUtils.setObjex(key, transferMap, 120);
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("钱包退款失败，异常信息：{}", ExceptionUtils.getThrowables(e));
            wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
        }
    }


    public void txWalletRefundMsgDeal(List<Map<String, String>> result, String context, String roomConversationId, String senderName, String ip, String guid) {
        List<Long> walletIds = result.stream().map(item -> Long.valueOf(item.get("walletId"))).collect(Collectors.toList());
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (walletIds.size() > 1) {
            wxSaasService.sendRoomAtMessage(guid, "腾讯广告暂不支持批量钱包退款，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            BigDecimal amt = new BigDecimal(item.get("amount"));
            if (amt.compareTo(new BigDecimal(5000)) < 0) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，退款金额不可小于5000元！", roomConversationId, atList, ip);
                return;
            }
        }
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();
            String custName = cust.getCustName();


            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }

            GetWalletInfosReqVo getWalletInfosReqVo = new GetWalletInfosReqVo();
            getWalletInfosReqVo.setWalletIds(walletIds);
            //获取获取钱包账户信息
            Result<Map<String, GetWalletInfoRespVo>> getWalletAcctInfoResult = txWalletAcctInfoService.queryByWalletIds(getWalletInfosReqVo);
            if (!getWalletAcctInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("退款获取钱包账户信息失败，code:{},msg:{}", getWalletAcctInfoResult.getCode(), getWalletAcctInfoResult.getMsg());
                return;
            }
            Map<String, GetWalletInfoRespVo> walletAcctInfoMap = getWalletAcctInfoResult.getData();
            if (CollectionUtils.isEmpty(walletAcctInfoMap)) {
                feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.REFUND, walletIds);
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //验证是否查询到钱包id所对应的钱包信息
            for (Long walletId : walletIds) {
                GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletId));
                if (walletInfo == null) {
                    List<Long> wIds = new ArrayList<>();
                    wIds.add(walletId);
                    feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.REFUND, wIds);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }
            //验证群所属客户 和钱包id所属客户 是否匹配
            for (Map.Entry<String, GetWalletInfoRespVo> entry : walletAcctInfoMap.entrySet()) {
                if (StringUtils.isBlank(entry.getValue().getCustId())) {
                    feishuMessageTemplateUtil.sendCustNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.REFUND);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
                if (!cust.getId().equals(entry.getValue().getCustId().trim())) {
                    feishuMessageTemplateUtil.sendCustAndWalletNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.REFUND);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }
            GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletIds.get(0)));
            Long walletAgentId = walletInfo.getAgentId();
            String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, walletAgentId);
            if (!redisUtils.exists(accessTokenKey)) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                // AD/千川token失效提醒
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                        cust.getResponsOpenUserId(), "腾讯广告", TransferTypeEnum.REFUND);
                return;
            }
            //获取accessToken
            String accessToken = redisUtils.hget(accessTokenKey,"access_token");
            //获取代理商配置信息
            Result<List<AgentConfigInfoRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.findPage(walletAgentId, "AGENT_ACCT_INFO");
            if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg());
                return;
            }
            JSONObject agentInfo = new JSONObject(agentConfigInfoResult.getData().get(0).getConfig());
            String acctName = agentInfo.getString("acctName");
            String acctId = agentInfo.getString("acctId");
            //钱包账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                return;
            }

            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            for (Map<String, String> k : result) {
                remitterDetailMap.put(k.get("walletId"), new BigDecimal(k.get("amount")));
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }
            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("acctId", acctId);
            transferMap.put("acctName", acctName);
            transferMap.put("custId", cust.getId());
            transferMap.put("amount", totalTranAmount);
            transferMap.put("agentId", walletAgentId);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("walletIds", walletIds);
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.REFUND.getType());
            //验证最大可转余额
            for (Map.Entry<String, BigDecimal> entry : remitterDetailMap.entrySet()) {
                TxWalletBasicInfoRespVo walletBasicInfo = tencentApiService.getWalletBasicInfo(accessToken, Long.parseLong(acctId), Long.parseLong(entry.getKey()), 1);
                if (walletBasicInfo == null || !Integer.valueOf(0).equals(walletBasicInfo.getCode())
                        || walletBasicInfo.getBalanceInfoMap() == null) {
                    //  发送飞书消息 代理商余额不足
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    if (walletBasicInfo != null) {
                        //  发送飞书消息
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, cust.getCorporateId(), responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败，失败原因：" + walletBasicInfo.getMessage(), TransferTypeEnum.REFUND);
                    } else {
                        //  发送飞书消息
                        feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, cust.getCorporateId(), responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败", TransferTypeEnum.REFUND);
                    }
                    return;
                } else {
                    BigDecimal cashBalance = walletBasicInfo.getBalanceInfoMap().get(TencentFundType.FUND_TYPE_CASH.getValue());
                    BigDecimal giftBalance = walletBasicInfo.getBalanceInfoMap().get(TencentFundType.FUND_TYPE_GIFT.getValue());
                    BigDecimal cashCostBalance = walletBasicInfo.getBalanceInfoMap().get(TencentFundType.FUND_TYPE_CASH_COST.getValue());
                    // 腾讯未返回某资金类型时按 0 处理，兼容键缺失和显式空值。
                    cashBalance = cashBalance == null ? BigDecimal.ZERO : cashBalance;
                    giftBalance = giftBalance == null ? BigDecimal.ZERO : giftBalance;
                    cashCostBalance = cashCostBalance == null ? BigDecimal.ZERO : cashCostBalance;
                    if (cashBalance.compareTo(entry.getValue()) < 0 && giftBalance.compareTo(entry.getValue()) < 0 && cashCostBalance.compareTo(entry.getValue()) < 0) {
                        BigDecimal maxAmount;
                        if (cashBalance.compareTo(giftBalance) > 0 && cashBalance.compareTo(cashCostBalance) > 0) {
                            maxAmount = cashBalance;
                        } else if (giftBalance.compareTo(cashBalance) > 0 && giftBalance.compareTo(cashCostBalance) > 0) {
                            maxAmount = giftBalance;
                        } else if (cashCostBalance.compareTo(cashBalance) > 0 && cashCostBalance.compareTo(giftBalance) > 0) {
                            maxAmount = cashCostBalance;
                        } else {
                            maxAmount = cashBalance;
                        }
                        wxSaasService.sendRoomAtMessage(guid, "【退款失败】\n失败原因：转出账户最大可转金额不足\n钱包ID:" + entry.getKey() + "\n最大可转现金账户金额：" + maxAmount, roomConversationId, atList, ip);
                        return;
                    }
                }
            }
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(walletAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }

            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            Result<Map<String, List<GetWalletRechargeRespVo>>> queryRechagreListResult = txWalletTransRecordService.queryRechagreList(walletIds);
            if (!queryRechagreListResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取钱包id充值记录失败，code:{},msg:{}", queryRechagreListResult.getCode(), queryRechagreListResult.getMsg());
                return;
            }
            Map<String, List<GetWalletRechargeRespVo>> rechargeMap = queryRechagreListResult.getData();
            if (CollectionUtils.isEmpty(rechargeMap)){
                String aId = "";
                for (Long accountId : walletIds){
                    aId = aId + accountId +",";
                }
                aId = aId.substring(0,aId.length()-1);
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), aId, cust.getGroupName(), TransferTypeEnum.REFUND);
                return;
            }
            //判断打款记录客户和当前广告账户可以是否一致（广告账户更换客户）
            List<String> custIds = rechargeMap.values().stream().flatMap(List::stream).map(GetWalletRechargeRespVo::getCustId).distinct().collect(Collectors.toList());
            if (custIds.size() != 1 || !ObjectUtil.equal(cust.getId(), custIds.get(0))) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "所属客户不一致提醒", "系统查询到历史充值单所属客户和退款账户的所属客户不一致，请确认该账户是否更换过所属客户，且进行手动退款后进行补录");
                return;
            }

            //校验资金账户是否被删
            List<String> customerReserveIds = rechargeMap.values().stream().flatMap(List::stream).map(GetWalletRechargeRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Result<List<String>> effectiveIdResult = customerReserveFeignService.queryEffectiveIds(customerReserveIds);
            if (!effectiveIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                log.error("获取有效资金账户失败，code:{},msg:{}", effectiveIdResult.getCode(), effectiveIdResult.getMsg());
                return;
            }
            if (effectiveIdResult.getData().size() != customerReserveIds.size()) {
                wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "退款账户资金账户被删除提醒", "系统未查询到该账户资金账户，请确认该账户资金账户是否删除");
                return;
            }
            List<Map<String, Object>> transRecordList = new ArrayList<>();
            transferMap.put("rechargeList", rechargeMap);
            BigDecimal totalRebateAmount = new BigDecimal(0);
            StringBuilder sb = new StringBuilder("\n");
            sb.append("交易类型：[钱包退款] \n");
            sb.append("平台：腾讯广告").append("\n");

            for (Map.Entry<String, List<GetWalletRechargeRespVo>> entry : rechargeMap.entrySet()) {
                String wId = entry.getKey();
                BigDecimal refundAmount = remitterDetailMap.get(wId);
                List<GetWalletRechargeRespVo> walletRechargeList = entry.getValue();
                BigDecimal rechargeTotalAmount = new BigDecimal(0);
                for (GetWalletRechargeRespVo respVo : walletRechargeList) {
                    rechargeTotalAmount = rechargeTotalAmount.add(respVo.getAmount());
                }
                if (refundAmount.compareTo(rechargeTotalAmount) > 0) {
                    log.error("退款金额大于钱包账户充值记录总金额，退款金额：{}，充值记录总金额：{}", refundAmount, rechargeTotalAmount);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendWalletRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), wId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                BigDecimal transferOutAmount = refundAmount;
                List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                for (GetWalletRechargeRespVo respVo : walletRechargeList) {
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                        continue;
                    } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                        //可转金额 = 返点前金额 - 已退总金额
                        BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                        if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                            continue;
                        }
                        // 如果转出金额大于可转金额
                        if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                            transferOutDetailMap.put("amount", canRefundAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            continue;
                        } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                            // 如果转出金额小于等于可转金额
                            transferOutDetailMap.put("amount", transferOutAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            break;
                        }
                    } else {
                        log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                        continue;
                    }
                }
                if (transferOutAmount.compareTo(BigDecimal.ZERO) > 0 || CollectionUtils.isEmpty(transferOutRefundDetailList)) {
                    log.error(" 退款未找到充值返点，钱包账户id:{}", wId);
                    wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendWalletRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), wId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                GetWalletInfoRespVo wallet = walletAcctInfoMap.get(wId);
                Map<String, Object> transefRecord = new HashMap<>();
                String tranId = String.valueOf(IdWorker.getId());
                transefRecord.put("id", tranId);
                transefRecord.put("acctTypeId", wallet.getAcctTypeId());
                transefRecord.put("acctId", acctId);
                transefRecord.put("tranOutWalletName", wallet.getWalletName());
                transefRecord.put("tranOutWalletId", wallet.getWalletId());
                transefRecord.put("custId", wallet.getCustId());
                transefRecord.put("amount", remitterDetailMap.get(wId));
                transefRecord.put("tranInWalletId", acctId);
                transefRecord.put("tranInWalletName", acctName);
                transefRecord.put("agentId", wallet.getAgentId());
                transefRecord.put("tranType", TransferTypeEnum.REFUND.getType());

                sb.append("钱包账户ID：").append(wId).append("\n");
                sb.append("钱包账户名称：").append(wallet.getWalletName()).append("\n");
                sb.append("退款金额：").append(remitterDetailMap.get(wId)).append("\n");
                BigDecimal transferOutReturnAmount = new BigDecimal(0);
                transefRecord.put("customerReserveId", (String) transferOutRefundDetailList.get(0).get("customerReserveId"));
                List<Map<String, Object>> transferOutDetailList = new ArrayList<>();
                for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                    Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                    BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                    BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                    String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                    String tranOutId = (String) transferOutRefundDetailMap.get("id");
                    String transNo = (String) transferOutRefundDetailMap.get("transNo");
                    String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                    String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                    String custId = (String) transferOutRefundDetailMap.get("custId");

                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                    transferOutDetailMap.put("tranOutId", tranOutId);
                    transferOutDetailMap.put("rebatePolicy", rebatePolicy);
                    transferOutDetailMap.put("rebateTypeName", rebateTypeName);
                    transferOutDetailMap.put("amount", amount);
                    transferOutDetailMap.put("rebateAmount", pointAmount);
                    transferOutDetailMap.put("customerReserveId", customerReserveId);

                    transferMap.put("customerReserveId", customerReserveId);
                    transferOutDetailMap.put("customerReserveName", customerReserveName);
                    transferOutDetailMap.put("custId", custId);
                    transferOutDetailMap.put("walletId", Long.parseLong(wId));
                    transferOutDetailMap.put("walletName", wallet.getWalletName());
                    transferOutDetailMap.put("agentName", wallet.getAgentName());
                    transferOutDetailMap.put("agentId", wallet.getAgentId());
                    transferOutDetailMap.put("platformName", "腾讯广告");
                    transferOutDetailMap.put("tranId", tranId);
                    transferOutDetailMap.put("tranType", TransferTypeEnum.REFUND.getType());
                    transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
                    transferOutDetailList.add(transferOutDetailMap);
                }
                sb.append("应退金额：").append(transferOutReturnAmount).append("\n");
                totalRebateAmount = totalRebateAmount.add(transferOutReturnAmount);
                transefRecord.put("rebateAmount", transferOutReturnAmount);
                transefRecord.put("transferDetail", transferOutDetailList);
                transRecordList.add(transefRecord);
            }
            transferMap.put("totalRebateAmount", totalRebateAmount);
            transferMap.put("transferRecordList", transRecordList);

            String batchId = String.valueOf(IdWorker.getId());
            int refoundType = 1;
            Long timestamp = System.currentTimeMillis();
            String urlKey = batchId + "_" + refoundType + "_" + timestamp;
            String refundUrl = agentDomain + "/out/wechat/tx/wallet/refund?key=" + urlKey;
            sb.append("确认转账请点击链接：" + refundUrl + "\n");
            sb.append("若信息有误请重新发送指令\n");
            String key = BaseConstant.WORK_WECHAT_CUST_TX_WALLET_REFUND_KEY.concat(batchId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "");
            redisUtils.setObjex(key, transferMap, 120);
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("钱包退款失败，异常信息：{}", ExceptionUtils.getThrowables(e));
            wxSaasService.sendRoomAtMessage(guid, "钱包退款失败，请联系销售处理！", roomConversationId, atList, ip);
        }
    }


    public void walletQueryAccountBalanceMsgDeal(String context, String roomConversationId, String senderName, String ip, String guid) {
        String walletIdStrRex = "钱包ID(\\：|\\:){1}(\\d)+";
        String walletIdRegx1 = "\\d+";
        String walletIdStr = MsgMatcherUtil.getMatcher(walletIdStrRex, context);
        String walletId = MsgMatcherUtil.getMatcher(walletIdRegx1, walletIdStr);
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        try {
            if (StringUtils.isBlank(walletId)) {
                log.error("消息格式不对，解析出错，消息内容：{}", context);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
                return;
            }

            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("查询广告账户余额，获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }
            List<Long> walletIds = new ArrayList<>();
            walletIds.add(Long.parseLong(walletId));
            GetWalletInfosReqVo getWalletInfosReqVo = new GetWalletInfosReqVo();
            getWalletInfosReqVo.setWalletIds(walletIds);
            //获取获取钱包账户信息
            Result<Map<String, GetWalletInfoRespVo>> getWalletAcctInfoResult = walletAcctInfoService.queryByWalletIds(getWalletInfosReqVo);
            if (!getWalletAcctInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取钱包账户信息失败，code:{},msg:{}", getWalletAcctInfoResult.getCode(), getWalletAcctInfoResult.getMsg());
                return;
            }
            Map<String, GetWalletInfoRespVo> walletAcctInfoMap = getWalletAcctInfoResult.getData();
            if (CollectionUtils.isEmpty(walletAcctInfoMap)) {
                feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.QUERY_WALLET_BALANCE, walletIds);
                wxSaasService.sendRoomAtMessage(guid, "查询钱包余额失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //验证是否查询到钱包id所对应的钱包信息
            GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(walletId);
            if (walletInfo == null) {
                List<Long> wIds = new ArrayList<>();
                wIds.add(Long.parseLong(walletId));
                feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.QUERY_WALLET_BALANCE, wIds);
                wxSaasService.sendRoomAtMessage(guid, "查询钱包余额失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            if (StringUtils.isBlank(walletInfo.getCustId())) {
                feishuMessageTemplateUtil.sendCustNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(walletId), TransferTypeEnum.QUERY_WALLET_BALANCE);
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            if (!walletInfo.getCustId().equals(cust.getId())) {
                feishuMessageTemplateUtil.sendCustAndWalletNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(walletId), TransferTypeEnum.QUERY_WALLET_BALANCE);
                wxSaasService.sendRoomAtMessage(guid, "查询钱包余额失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            Long walletAgentId = walletInfo.getAgentId();
            String adAccessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, walletAgentId, "*");
            String qianchuanAccessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, walletAgentId, "*");
            List<String> adAccessTokens = redisUtils.scan(adAccessTokenKey, -1);
            List<String> qianchuanAccessTokens = redisUtils.scan(qianchuanAccessTokenKey, -1);
            //判断token是否存在
            if (CollectionUtils.isEmpty(adAccessTokens) && CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息 AD/千川token失效提醒
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                        cust.getResponsOpenUserId(), "a", TransferTypeEnum.RECHARGE);
                return;
            }
            adAccessTokens =adAccessTokens.stream().filter(token -> !token.split(":")[4].equals("5677")).collect(Collectors.toList());
            qianchuanAccessTokens = qianchuanAccessTokens.stream().filter(token -> !token.split(":")[4].equals("56681")).collect(Collectors.toList());
            String accessToken = null;
            String accountType = null;
            if (!CollectionUtils.isEmpty(adAccessTokens)) {
                accessToken = redisUtils.hget(adAccessTokens.get(0), "accessToken");
                accountType = "巨量广告";
            } else if (CollectionUtils.isEmpty(adAccessTokens) && !CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                accessToken = redisUtils.hget(qianchuanAccessTokens.get(0), "accessToken");
                accountType = "巨量千川";
            }
            Result<List<GetCorporateAgentConfigRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.getAgentConfigByAgentId(walletAgentId, accountType);
            if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtils.isEmpty(agentConfigInfoResult.getData())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}，代理商配置信息：{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg(),agentConfigInfoResult.getData());
                wxSaasService.sendRoomAtMessage(guid, "查询钱包余额失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            GetCorporateAgentConfigRespVo corporateAgentConfigRespVo = agentConfigInfoResult.getData().get(0);
            Map<String, BigDecimal> resultMap = oceanWalletService.getWalletBalance(accessToken, corporateAgentConfigRespVo.getAcctId(), Long.parseLong(walletId)
                    , cust.getCorporateId(), responsOpenUserId, groupName, cust.getCustName(), 1);
            if (CollectionUtils.isEmpty(resultMap)) {
                wxSaasService.sendRoomAtMessage(guid, "查询钱包余额失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            StringBuilder sb = new StringBuilder("\n");
            sb.append("钱包ID:").append(walletId).append("\n");
            sb.append("钱包剩余总金额:").append(resultMap.get("ADALL_TotalValidBalance")).append("\n");
            sb.append("授信-竞价专用:").append(resultMap.get("ADALL_CreditBidding")).append("\n");
            sb.append("授信-通用:").append(resultMap.get("ADALL_CreditGeneral")).append("\n");
            sb.append("预付-竞价专用:").append(resultMap.get("ADALL_PrepayBidding")).append("\n");
            sb.append("预付-通用:").append(resultMap.get("ADALL_PrepayGeneral")).append("\n");
            wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("钱包查询失败，异常信息：{}", ExceptionUtils.getThrowables(e));
            wxSaasService.sendRoomAtMessage(guid, "查询钱包余额失败，请联系销售处理！", roomConversationId, atList, ip);
        }
    }


    public void walletRechargeMsgDeal(String context, String roomConversationId, String senderName, String ip, String guid) {
        List<Map<String, String>> result = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        Pattern pattern = Pattern.compile("钱包ID(\\：|\\:){1}(\\d+)\\s*充值金额(\\：|\\:){1}((\\d|\\.)*)(\\s*备注(\\：|\\:){1}(.*)|)");
        Matcher matcher = pattern.matcher(context);
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("walletId", matcher.group(2));
            map.put("amount", matcher.group(4));
            if (matcher.group(8) != null && matcher.group(8).equals("品牌")) {
                map.put("isBrand", BaseConstant.CASH_TYPE_BRAND);
            } else {
                map.put("isBrand", BaseConstant.CASH_TYPE_NOBRAND);
            }
            result.add(map);
        }
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (CollectionUtils.isEmpty(result)) {
            log.error("消息格式不对，解析出错，消息内容：{}", context);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            if (StringUtils.isBlank(item.get("walletId"))) {
                log.error("钱包ID为空，消息内容：{}", context);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
            if (StringUtils.isBlank(item.get("amount"))) {
                log.error("钱包充值金额为空，消息内容：{}", context);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
        }

        List<String> walletIds = result.stream().map(item -> item.get("walletId")).collect(Collectors.toList());
        if (walletIds.get(0).length() == 8) {
            txWalletRechargeMsgDeal(result, context, roomConversationId, senderName, ip, guid);
        }  else {
            oceanWalletRechargeMsgDeal(result, context, roomConversationId, senderName, ip, guid);
        }
    }

    public void oceanWalletRechargeMsgDeal(List<Map<String, String>> result, String context, String roomConversationId, String senderName, String ip, String guid) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        List<Long> walletIds = result.stream().map(item -> Long.valueOf(item.get("walletId"))).collect(Collectors.toList());
        if (walletIds.stream().distinct().count() < walletIds.size()) {
            log.error("钱包Id重复，消息内容：{}", context);
            wxSaasService.sendRoomAtMessage(guid, "钱包ID重复，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        if (walletIds.size() > 20) {
            log.error("钱包Id超过20个限制，消息内容：{}", context);
            wxSaasService.sendRoomAtMessage(guid, "钱包ID超过最大20个限制，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();
            GetWalletInfosReqVo getWalletInfosReqVo = new GetWalletInfosReqVo();
            getWalletInfosReqVo.setWalletIds(walletIds);

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }
            //获取获取钱包账户信息
            Result<Map<String, GetWalletInfoRespVo>> getWalletAcctInfoResult = walletAcctInfoService.queryByWalletIds(getWalletInfosReqVo);
            if (!getWalletAcctInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取钱包账户信息失败，code:{},msg:{}", getWalletAcctInfoResult.getCode(), getWalletAcctInfoResult.getMsg());
                return;
            }
            Map<String, GetWalletInfoRespVo> walletAcctInfoMap = getWalletAcctInfoResult.getData();
            if (CollectionUtils.isEmpty(walletAcctInfoMap)) {
                feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.RECHARGE, walletIds);
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //验证是否查询到钱包id所对应的钱包信息
            for (Long walletId : walletIds) {
                GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletId));
                if (walletInfo == null) {
                    List<Long> wIds = new ArrayList<>();
                    wIds.add(walletId);
                    feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.RECHARGE, wIds);
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
                try {
                    WalletTransferAllocator.platform(JSONUtil.toJsonStr(walletInfo.getBusinessLines()));
                } catch (IllegalArgumentException e) {
                    wxSaasService.sendRoomAtMessage(guid, e.getMessage(), roomConversationId, atList, ip);
                    return;
                }
            }
            //验证群所属客户 和钱包id所属客户 是否匹配
            for (Map.Entry<String, GetWalletInfoRespVo> entry : walletAcctInfoMap.entrySet()) {
                if (StringUtils.isBlank(entry.getValue().getCustId())) {
                    feishuMessageTemplateUtil.sendCustNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.RECHARGE);
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
                if (!cust.getId().equals(entry.getValue().getCustId().trim())) {
                    feishuMessageTemplateUtil.sendCustAndWalletNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.RECHARGE);
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }

            GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletIds.get(0)));
            Long walletAgentId = walletInfo.getAgentId();
            //判断钱包id所对应的代理商类型是否一致
            for (Long walletId : walletIds) {
                GetWalletInfoRespVo walletInfo1 = walletAcctInfoMap.get(String.valueOf(walletId));
                if (walletAgentId.longValue() != walletInfo1.getAgentId().longValue()) {
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }


            String adAccessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, walletAgentId, "*");
            String qianchuanAccessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, walletAgentId, "*");
            List<String> adAccessTokens = redisUtils.scan(adAccessTokenKey, -1);
            List<String> qianchuanAccessTokens = redisUtils.scan(qianchuanAccessTokenKey, -1);
            //判断token是否存在
            if (CollectionUtils.isEmpty(adAccessTokens) && CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息 AD/千川token失效提醒
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                        cust.getResponsOpenUserId(), "a", TransferTypeEnum.RECHARGE);
                return;
            }
            adAccessTokens =adAccessTokens.stream().filter(token -> !token.split(":")[4].equals("5677")).collect(Collectors.toList());
            qianchuanAccessTokens = qianchuanAccessTokens.stream().filter(token -> !token.split(":")[4].equals("56681")).collect(Collectors.toList());
            String accessToken = null;
            String accountType = null;
            if (!CollectionUtils.isEmpty(adAccessTokens)) {
                accessToken = redisUtils.hget(adAccessTokens.get(0), "accessToken");
                accountType = "巨量广告";
            } else if (CollectionUtils.isEmpty(adAccessTokens) && !CollectionUtils.isEmpty(qianchuanAccessTokens)) {
                accessToken = redisUtils.hget(qianchuanAccessTokens.get(0), "accessToken");
                accountType = "巨量千川";
            }

            Result<List<GetCorporateAgentConfigRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.getAgentConfigByAgentId(walletAgentId, accountType);
            if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg());
                return;
            }
            if (CollectionUtils.isEmpty(agentConfigInfoResult.getData())) {
                log.info("未查询到代理商配置信息");
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            GetCorporateAgentConfigRespVo corporateAgentConfigRespVo = agentConfigInfoResult.getData().get(0);
            //钱包账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                return;
            }

            if (CollectionUtils.isEmpty(custReserveResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendGetReserveAcctFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.RECHARGE);
                return;
            }
            QueryWalletRebateInfoReqVo reqVo = new QueryWalletRebateInfoReqVo();
            reqVo.setCustId(cust.getId());
            reqVo.setAgentId(walletAgentId);
            reqVo.setWalletId(walletIds);
            Result<Map<String, GetWalletRebateInfoRespVo>> queryRebateInfoResult = walletRebateInfoService.queryRebateInfo(reqVo);
            if (!queryRebateInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取返点信息失败，code:{},msg:{}", queryRebateInfoResult.getCode(), queryRebateInfoResult.getMsg());
                return;
            }
            Map<String, GetWalletRebateInfoRespVo> rebateInfoMap = queryRebateInfoResult.getData();
            if (CollectionUtils.isEmpty(rebateInfoMap)) {
                Map<String, String> tipMap = new HashMap<>();
                walletAcctInfoMap.forEach((k, v) -> {
                    tipMap.put(k, v.getWalletName());
                });
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未获取广告账户返点
                feishuMessageTemplateUtil.sendWalletRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getCustName(), cust.getGroupName(), tipMap);
                return;
            }
            for (Long walletId : walletIds) {
                GetWalletRebateInfoRespVo rebateInfo = rebateInfoMap.get(String.valueOf(walletId));
                if (rebateInfo == null) {
                    Map<String, String> tipMap = new HashMap<>();
                    tipMap.put(String.valueOf(walletId), walletAcctInfoMap.get(String.valueOf(walletId)).getWalletName());
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendWalletRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getCustName(), cust.getGroupName(), tipMap);
                    return;
                }
            }

            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(walletAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }


            Result<List<AgentConfigInfoRespVo>> welletConfigResult = agentConfigInfoFeignService.findPage(walletAgentId, "WALLET");
            if (!welletConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", welletConfigResult.getCode(), welletConfigResult.getMsg());
                return;
            }

            Map<String, String> sendWalletMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            BigDecimal brandAmount = new BigDecimal(0);
            BigDecimal noBrandAmount = new BigDecimal(0);
            Map<String, String> payeeIsBrandMap = new HashMap<>();
            for (Map<String, String> k : result) {
                sendWalletMap.put(k.get("walletId"), k.get("amount"));
                payeeIsBrandMap.put(k.get("walletId"), k.get("isBrand"));
                if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_NOBRAND)) {
                    noBrandAmount = noBrandAmount.add(new BigDecimal(k.get("amount")));
                } else if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_BRAND)) {
                    brandAmount = brandAmount.add(new BigDecimal(k.get("amount")));
                }
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }

            String agentWallet = welletConfigResult.getData().get(0).getConfig();
            JSONObject walletConfigJson = new JSONObject(agentWallet);
            String mainWalletId = walletConfigJson.getString("walletId");
            String mainWalletName = walletConfigJson.getString("walletName");

            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("acctId", String.valueOf(corporateAgentConfigRespVo.getAcctId()));
            transferMap.put("mainWalletName", mainWalletName);
            transferMap.put("mainWalletId", Long.parseLong(mainWalletId));
            transferMap.put("custId", cust.getId());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("brandAmount", brandAmount);
            transferMap.put("noBrandAmount", noBrandAmount);
            transferMap.put("agentId", walletAgentId);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("walletIds", walletIds);
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.RECHARGE.getType());

            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            String batchId = String.valueOf(IdWorker.getId());

            Map<String,Object> keyMap = new HashMap<>();
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                Map<String,String> reserveMap =new HashMap<>();
                Long timestamp = System.currentTimeMillis();
                String urlKey =batchId.concat("_").concat(custReserve.getId() + "").concat("_").concat(timestamp + "");
                String redisKey = BaseConstant.WORK_WECHAT_CUST_WALLET_RECHARGE_KEY.concat(batchId).concat(":").concat(custReserve.getId() + "").concat(":").concat(timestamp + "");
                reserveMap.put("urlKey",urlKey);
                reserveMap.put("redisKey",redisKey);
                keyMap.put(custReserve.getBusinessType(),reserveMap);
            }

            StringBuilder rechargeMsg = new StringBuilder("\n");
            rechargeMsg.append("交易类型：[钱包充值] \n");
            rechargeMsg.append("平台：巨量引擎-").append(corporateAgentConfigRespVo.getAcctTypeClassName()).append("\n");
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                if (custReserve.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    for (Long wid : walletIds) {
                        String k = String.valueOf(wid);
                        GetWalletInfoRespVo v = walletAcctInfoMap.get(k);
                        String tranId = String.valueOf(IdWorker.getId());
                        Map<String, Object> transefRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        transefRecord.put("id", tranId);
                        transefRecord.put("custId", v.getCustId());
                        transefRecord.put("agentId", v.getAgentId());
                        transefRecord.put("acctId", String.valueOf(corporateAgentConfigRespVo.getAcctId()));
                        transefRecord.put("acctTypeId", corporateAgentConfigRespVo.getAcctTypeId());
                        transefRecord.put("acctTypeName", corporateAgentConfigRespVo.getAcctTypeName());
                        transefRecord.put("tranOutWalletName", mainWalletName);
                        transefRecord.put("tranOutWalletId", Long.parseLong(mainWalletId));
                        transefRecord.put("tranInWalletId", v.getWalletId());
                        transefRecord.put("businessLines", JSONUtil.toJsonStr(v.getBusinessLines()));
                        transefRecord.put("tranInWalletName", v.getWalletName());
                        transefRecord.put("isBrand", payeeIsBrandMap.get(k));
                        transefRecord.put("rebatePolicy", rebateInfoMap.get(k).getPublicPolicy());
                        transefRecord.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transefRecord.put("customerReserveId", custReserve.getId());
                        transefRecord.put("customerReserveName", custReserve.getName());
                        transefRecord.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transefRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transefRecord.put("transefRecord", TransferTypeEnum.RECHARGE.getType());

                        transferDetailMap.put("custId", v.getCustId());
                        transferDetailMap.put("walletId", v.getWalletId());
                        transferDetailMap.put("walletName", v.getWalletName());
                        transferDetailMap.put("acctTypeName", corporateAgentConfigRespVo.getAcctTypeName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", v.getAgentName());
                        transferDetailMap.put("agentId", v.getAgentId());
                        transferDetailMap.put("platformName", "巨量引擎");
                        transferDetailMap.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transferDetailMap.put("acctTypeId", corporateAgentConfigRespVo.getAcctTypeId());
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("rebatePolicy", rebateInfoMap.get(k).getPublicPolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        rechargeMsg.append("钱包ID：").append(k).append("\n");
                        rechargeMsg.append("钱包名称：").append(v.getWalletName()).append("\n");
                        rechargeMsg.append("充值金额：" + sendWalletMap.get(k) + " \n");
                        rechargeMsg.append("返点：" + rebateInfoMap.get(k).getPublicPolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfoMap.get(k).getRebateTypeName(), rebateInfoMap.get(k).getPublicPolicy(), new BigDecimal(sendWalletMap.get(k)));
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        transefRecord.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transefRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transefRecord);
                    }
                    rechargeMsg.append("应付总金额：" + totalRebateAmount + " \n");
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap = (Map<String,String>)keyMap.get("BUSINESS_TO_BUSINESS");
                    if(keyMap.containsKey("BUSINESS_TO_CONSUMER")){
                        Map<String,String> consumerMap = (Map<String,String>) keyMap.get("BUSINESS_TO_CONSUMER");
                        transferMap.put("redisKey",consumerMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/wallet/recharge?key=" + urlKey;
                    rechargeMsg.append("确认充值请点击链接：" + rechargeUrl + "\n");
                } else if (custReserve.getBusinessType().equals("BUSINESS_TO_CONSUMER")) {
                    rechargeMsg.append("\n");
                    rechargeMsg.append("\n");
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    for (Long wid : walletIds) {
                        String k = String.valueOf(wid);
                        GetWalletInfoRespVo v = walletAcctInfoMap.get(k);
                        Map<String, Object> transefRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        String tranId = String.valueOf(IdWorker.getId());
                        transefRecord.put("id", tranId);
                        transefRecord.put("custId", v.getCustId());
                        transefRecord.put("agentId", v.getAgentId());
                        transefRecord.put("acctTypeId", corporateAgentConfigRespVo.getAcctTypeId());
                        transefRecord.put("acctTypeName", corporateAgentConfigRespVo.getAcctTypeName());
                        transefRecord.put("acctId", String.valueOf(corporateAgentConfigRespVo.getAcctId()));
                        transefRecord.put("tranOutWalletName", mainWalletName);
                        transefRecord.put("tranOutWalletId", Long.parseLong(mainWalletId));
                        transefRecord.put("tranInWalletId", v.getWalletId());
                        transefRecord.put("businessLines", JSONUtil.toJsonStr(v.getBusinessLines()));
                        transefRecord.put("tranInWalletName", v.getWalletName());
                        transefRecord.put("isBrand", payeeIsBrandMap.get(k));
                        transefRecord.put("rebatePolicy", rebateInfoMap.get(k).getPrivatePolicy());
                        transefRecord.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transefRecord.put("customerReserveId", custReserve.getId());
                        transefRecord.put("customerReserveName", custReserve.getName());
                        transefRecord.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transefRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transefRecord.put("transefRecord", TransferTypeEnum.RECHARGE.getType());

                        transferDetailMap.put("custId", v.getCustId());
                        transferDetailMap.put("walletId", v.getWalletId());
                        transferDetailMap.put("walletName", v.getWalletName());
                        transferDetailMap.put("acctTypeName", corporateAgentConfigRespVo.getAcctTypeName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", v.getAgentName());
                        transferDetailMap.put("agentId", v.getAgentId());
                        transferDetailMap.put("platformName", "巨量引擎");
                        transferDetailMap.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transferDetailMap.put("acctTypeId", corporateAgentConfigRespVo.getAcctTypeId());
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("rebatePolicy", rebateInfoMap.get(k).getPrivatePolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        rechargeMsg.append("钱包ID：").append(k).append("\n");
                        rechargeMsg.append("钱包名称：").append(v.getWalletName()).append("\n");
                        rechargeMsg.append("充值金额：" + sendWalletMap.get(k) + " \n");
                        rechargeMsg.append("返点：" + rebateInfoMap.get(k).getPrivatePolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfoMap.get(k).getRebateTypeName(), rebateInfoMap.get(k).getPrivatePolicy(), new BigDecimal(sendWalletMap.get(k)));
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        transefRecord.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transefRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transefRecord);
                    }
                    rechargeMsg.append("应付总金额：" + totalRebateAmount + " \n");
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap = (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                    if(keyMap.containsKey("BUSINESS_TO_BUSINESS")){
                        Map<String,String> businessMap = (Map<String,String>) keyMap.get("BUSINESS_TO_BUSINESS");
                        transferMap.put("redisKey",businessMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/wallet/recharge?key=" + urlKey;
                    rechargeMsg.append("确认充值请点击链接：" + rechargeUrl + "\n");
                }
            }
            rechargeMsg.append("若信息有误请重新发送指令\n");
            //发送微信消息
            wxSaasService.sendRoomAtMessage(guid, rechargeMsg.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("钱包充值失败，异常信息：{}", ExceptionUtils.getThrowables(e));
            wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
        }
    }


    public void txWalletRechargeMsgDeal(List<Map<String, String>> result, String context, String roomConversationId, String senderName, String ip, String guid) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        List<Long> walletIds = result.stream().map(item -> Long.valueOf(item.get("walletId"))).collect(Collectors.toList());
        if (walletIds.size() > 1) {
            wxSaasService.sendRoomAtMessage(guid, "腾讯广告暂不支持批量钱包充值，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            BigDecimal amt = new BigDecimal(item.get("amount"));
            if (amt.compareTo(new BigDecimal(5000)) < 0) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，充值金额不可小于5000元！", roomConversationId, atList, ip);
                return;
            }
        }
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();
            GetWalletInfosReqVo getWalletInfosReqVo = new GetWalletInfosReqVo();
            getWalletInfosReqVo.setWalletIds(walletIds);

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }
            //获取获取钱包账户信息
            Result<Map<String, GetWalletInfoRespVo>> getWalletAcctInfoResult = txWalletAcctInfoService.queryByWalletIds(getWalletInfosReqVo);
            if (!getWalletAcctInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取钱包账户信息失败，code:{},msg:{}", getWalletAcctInfoResult.getCode(), getWalletAcctInfoResult.getMsg());
                return;
            }
            Map<String, GetWalletInfoRespVo> walletAcctInfoMap = getWalletAcctInfoResult.getData();
            if (CollectionUtils.isEmpty(walletAcctInfoMap)) {
                feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.RECHARGE, walletIds);
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //验证是否查询到钱包id所对应的钱包信息
            for (Long walletId : walletIds) {
                GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletId));
                if (walletInfo == null) {
                    List<Long> wIds = new ArrayList<>();
                    wIds.add(walletId);
                    feishuMessageTemplateUtil.sendGetWalletInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.RECHARGE, wIds);
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }
            //验证群所属客户 和钱包id所属客户 是否匹配
            for (Map.Entry<String, GetWalletInfoRespVo> entry : walletAcctInfoMap.entrySet()) {
                if (StringUtils.isBlank(entry.getValue().getCustId())) {
                    feishuMessageTemplateUtil.sendCustNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.RECHARGE);
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
                if (!cust.getId().equals(entry.getValue().getCustId().trim())) {
                    feishuMessageTemplateUtil.sendCustAndWalletNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, Long.valueOf(entry.getKey()), TransferTypeEnum.RECHARGE);
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }
            GetWalletInfoRespVo walletInfo = walletAcctInfoMap.get(String.valueOf(walletIds.get(0)));
            Long walletAgentId = walletInfo.getAgentId();
            //判断钱包id所对应的代理商类型是否一致
            for (Long walletId : walletIds) {
                GetWalletInfoRespVo walletInfo1 = walletAcctInfoMap.get(String.valueOf(walletId));
                if (walletAgentId.longValue() != walletInfo1.getAgentId().longValue()) {
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    return;
                }
            }

            String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, walletAgentId);
            if (!redisUtils.exists(accessTokenKey)) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                // AD/千川token失效提醒
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                        cust.getResponsOpenUserId(), "腾讯广告", TransferTypeEnum.REFUND);
                return;

            }
            //获取accessToken
            String accessToken = redisUtils.hget(accessTokenKey,"access_token");
            //获取域名
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(walletAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            //获取代理商配置信息
            Result<List<AgentConfigInfoRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.findPage(walletAgentId, "AGENT_ACCT_INFO");
            if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg());
                return;
            }

            JSONObject agentInfo = new JSONObject(agentConfigInfoResult.getData().get(0).getConfig());
            String acctName = agentInfo.getString("acctName");
            String acctId = agentInfo.getString("acctId");
            //钱包账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                return;
            }

            if (CollectionUtils.isEmpty(custReserveResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendGetReserveAcctFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.RECHARGE);
                return;
            }

            //查询返点信息
            QueryWalletRebateInfoReqVo reqVo = new QueryWalletRebateInfoReqVo();
            reqVo.setCustId(cust.getId());
            reqVo.setAgentId(walletAgentId);
            reqVo.setWalletId(walletIds);
            Result<Map<String, GetWalletRebateInfoRespVo>> queryRebateInfoResult = txWalletRebateInfoFeginService.queryRebateInfo(reqVo);
            if (!queryRebateInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取返点信息失败，code:{},msg:{}", queryRebateInfoResult.getCode(), queryRebateInfoResult.getMsg());
                return;
            }
            Map<String, GetWalletRebateInfoRespVo> rebateInfoMap = queryRebateInfoResult.getData();
            if (CollectionUtils.isEmpty(rebateInfoMap)) {
                Map<String, String> tipMap = new HashMap<>();
                walletAcctInfoMap.forEach((k, v) -> {
                    tipMap.put(k, v.getWalletName());
                });
                wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未获取广告账户返点
                feishuMessageTemplateUtil.sendWalletRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getCustName(), cust.getGroupName(), tipMap);
                return;
            }
            for (Long walletId : walletIds) {
                GetWalletRebateInfoRespVo rebateInfo = rebateInfoMap.get(String.valueOf(walletId));
                if (rebateInfo == null) {
                    Map<String, String> tipMap = new HashMap<>();
                    tipMap.put(String.valueOf(walletId), walletAcctInfoMap.get(String.valueOf(walletId)).getWalletName());
                    wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendWalletRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getCustName(), cust.getGroupName(), tipMap);
                    return;
                }
            }

            BigDecimal totalTranAmount = new BigDecimal(0);
            Map<String, String> sendWalletMap = new HashMap<>();
            for (Map<String, String> k : result) {
                sendWalletMap.put(k.get("walletId"), k.get("amount"));
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }

            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("acctId", acctId);
            transferMap.put("acctName", acctName);
            transferMap.put("custId", cust.getId());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("agentId", walletAgentId);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("walletIds", walletIds);
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.RECHARGE.getType());

            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            String batchId = String.valueOf(IdWorker.getId());

            Map<String,Object> keyMap = new HashMap<>();
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                Map<String,String> reserveMap =new HashMap<>();
                Long timestamp = System.currentTimeMillis();
                String urlKey =batchId.concat("_").concat(custReserve.getId() + "").concat("_").concat(timestamp + "");
                String redisKey = BaseConstant.WORK_WECHAT_CUST_TX_WALLET_RECHARGE_KEY.concat(batchId).concat(":").concat(custReserve.getId() + "").concat(":").concat(timestamp + "");
                reserveMap.put("urlKey",urlKey);
                reserveMap.put("redisKey",redisKey);
                keyMap.put(custReserve.getBusinessType(),reserveMap);
            }

            StringBuilder rechargeMsg = new StringBuilder("\n");
            rechargeMsg.append("交易类型：[钱包充值] \n");
            rechargeMsg.append("平台：腾讯广告").append("\n");
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                if (custReserve.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    for (Long wid : walletIds) {
                        String k = String.valueOf(wid);
                        GetWalletInfoRespVo v = walletAcctInfoMap.get(k);
                        String tranId = String.valueOf(IdWorker.getId());
                        Map<String, Object> transefRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        transefRecord.put("id", tranId);
                        transefRecord.put("custId", v.getCustId());
                        transefRecord.put("agentId", v.getAgentId());
                        transefRecord.put("acctId", acctId);
                        transefRecord.put("tranOutWalletName", acctName);
                        transefRecord.put("tranOutWalletId", Long.parseLong(acctId));
                        transefRecord.put("tranInWalletId", v.getWalletId());
                        transefRecord.put("tranInWalletName", v.getWalletName());
                        transefRecord.put("rebatePolicy", rebateInfoMap.get(k).getPublicPolicy());
                        transefRecord.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transefRecord.put("customerReserveId", custReserve.getId());
                        transefRecord.put("customerReserveName", custReserve.getName());
                        transefRecord.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transefRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());

                        transferDetailMap.put("custId", v.getCustId());
                        transferDetailMap.put("walletId", v.getWalletId());
                        transferDetailMap.put("walletName", v.getWalletName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", v.getAgentName());
                        transferDetailMap.put("agentId", v.getAgentId());
                        transferDetailMap.put("platformName", "腾讯广告");
                        transferDetailMap.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("rebatePolicy", rebateInfoMap.get(k).getPublicPolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        rechargeMsg.append("钱包ID：").append(k).append("\n");
                        rechargeMsg.append("钱包名称：").append(v.getWalletName()).append("\n");
                        rechargeMsg.append("充值金额：" + sendWalletMap.get(k) + " \n");
                        rechargeMsg.append("返点：" + rebateInfoMap.get(k).getPublicPolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfoMap.get(k).getRebateTypeName(), rebateInfoMap.get(k).getPublicPolicy(), new BigDecimal(sendWalletMap.get(k)));
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        transefRecord.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transefRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transefRecord);
                    }
                    rechargeMsg.append("应付总金额：" + totalRebateAmount + " \n");
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap = (Map<String,String>)keyMap.get("BUSINESS_TO_BUSINESS");
                    if(keyMap.containsKey("BUSINESS_TO_CONSUMER")){
                        Map<String,String> consumerMap = (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                        transferMap.put("redisKey",consumerMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/tx/wallet/recharge?key=" + urlKey;
                    rechargeMsg.append("确认充值请点击链接：" + rechargeUrl + "\n");
                } else if (custReserve.getBusinessType().equals("BUSINESS_TO_CONSUMER")) {
                    rechargeMsg.append("\n");
                    rechargeMsg.append("\n");
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    for (Long wid : walletIds) {
                        String k = String.valueOf(wid);
                        GetWalletInfoRespVo v = walletAcctInfoMap.get(k);
                        Map<String, Object> transefRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        String tranId = String.valueOf(IdWorker.getId());
                        transefRecord.put("id", tranId);
                        transefRecord.put("custId", v.getCustId());
                        transefRecord.put("agentId", v.getAgentId());
                        transefRecord.put("acctId", acctId);
                        transefRecord.put("tranOutWalletName", acctName);
                        transefRecord.put("tranOutWalletId", acctId);
                        transefRecord.put("tranInWalletId", v.getWalletId());
                        transefRecord.put("tranInWalletName", v.getWalletName());
                        transefRecord.put("rebatePolicy", rebateInfoMap.get(k).getPrivatePolicy());
                        transefRecord.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transefRecord.put("customerReserveId", custReserve.getId());
                        transefRecord.put("customerReserveName", custReserve.getName());
                        transefRecord.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transefRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transefRecord.put("transefRecord", TransferTypeEnum.RECHARGE.getType());

                        transferDetailMap.put("custId", v.getCustId());
                        transferDetailMap.put("walletId", v.getWalletId());
                        transferDetailMap.put("walletName", v.getWalletName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", v.getAgentName());
                        transferDetailMap.put("agentId", v.getAgentId());
                        transferDetailMap.put("platformName", "腾讯广告");
                        transferDetailMap.put("amount", new BigDecimal(sendWalletMap.get(k)));
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("rebatePolicy", rebateInfoMap.get(k).getPrivatePolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfoMap.get(k).getRebateTypeName());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        rechargeMsg.append("钱包ID：").append(k).append("\n");
                        rechargeMsg.append("钱包名称：").append(v.getWalletName()).append("\n");
                        rechargeMsg.append("充值金额：" + sendWalletMap.get(k) + " \n");
                        rechargeMsg.append("返点：" + rebateInfoMap.get(k).getPrivatePolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfoMap.get(k).getRebateTypeName(), rebateInfoMap.get(k).getPrivatePolicy(), new BigDecimal(sendWalletMap.get(k)));
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        transefRecord.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transefRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transefRecord);
                    }
                    rechargeMsg.append("应付总金额：" + totalRebateAmount + " \n");
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap = (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                    if(keyMap.containsKey("BUSINESS_TO_BUSINESS")){
                        Map<String,String> consumerMap = (Map<String,String>)keyMap.get("BUSINESS_TO_BUSINESS");
                        transferMap.put("redisKey",consumerMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/tx/wallet/recharge?key=" + urlKey;
                    rechargeMsg.append("确认充值请点击链接：" + rechargeUrl + "\n");
                }
            }
            rechargeMsg.append("若信息有误请重新发送指令\n");
            //发送微信消息
            wxSaasService.sendRoomAtMessage(guid, rechargeMsg.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("钱包充值失败，异常信息：{}", ExceptionUtils.getThrowables(e));
            wxSaasService.sendRoomAtMessage(guid, "钱包充值失败，请联系销售处理！", roomConversationId, atList, ip);
        }
    }


    private void reserverFundMsgDeal(String context, String roomConversationId, String senderName, String guid, String ip) {
        try {
            List<String> atList = new ArrayList<>();
            atList.add(senderName);
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //广告账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                return;
            }

            if (CollectionUtils.isEmpty(custReserveResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, "充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendGetReserveAcctFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.RECHARGE);
                return;
            }

            List<GetCustReserveAcctRespVo> custReserveList = custReserveResult.getData();
            StringBuilder reserveMsg = new StringBuilder("\n");
            reserveMsg.append("查询到以下备款：").append("\n");
            for (GetCustReserveAcctRespVo respVo : custReserveList) {
                if (respVo.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                    reserveMsg.append(respVo.getName()).append("(对公): ").append(respVo.getTotalAmount()).append("\n");
                } else if (respVo.getBusinessType().equals("BUSINESS_TO_CONSUMER")) {
                    reserveMsg.append(respVo.getName()).append("(对私): ").append(respVo.getTotalAmount()).append("\n");
                }
            }
            //发送微信消息
            wxSaasService.sendRoomAtMessage(guid, reserveMsg.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("转账企微监听异常：{}", ExceptionUtils.getThrowables(e));
        }
    }


    /***
     * 转账申请消息处理
     * @author aofaming
     * @date 2024/5/13 17:09
     * @param content
     * @param roomConversationId
     * @param senderName

     */
    private void transferTransationMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid) {
        String remitterAccoutIdStrRegx = "转出账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
        String remitterAccoutIdRegx1 = "[a-zA-Z0-9]+";
        String remitterAccoutIdRegx2 = "\\d+";
        String remitterAccountIdStr = MsgMatcherUtil.getMatcher(remitterAccoutIdStrRegx, content);

        String remitterAccountId = MsgMatcherUtil.getMatcher(remitterAccoutIdRegx1, remitterAccountIdStr);
        if (StringUtils.isBlank(remitterAccountId)) {
            remitterAccountId = MsgMatcherUtil.getMatcher(remitterAccoutIdRegx2, remitterAccountIdStr);
        }
        Pattern pattern = Pattern.compile("转入账户ID(\\：|\\:){1}(\\d+)\\s*转入金额(\\：|\\:){1}((\\d|\\.)*)(\\s*备注(\\：|\\:){1}(.*)|)");
        List<Map<String, String>> payeeAccoutIdList = new ArrayList<>();
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher.group(2));
            map.put("amount", matcher.group(4));
            if (matcher.group(8) != null && matcher.group(8).equals("品牌")) {
                map.put("isBrand", BaseConstant.CASH_TYPE_BRAND);
            } else {
                map.put("isBrand", BaseConstant.CASH_TYPE_NOBRAND);
            }
            payeeAccoutIdList.add(map);
        }
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (StringUtils.isEmpty(remitterAccountId) || CollectionUtils.isEmpty(payeeAccoutIdList)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> payeeAcct : payeeAccoutIdList) {
            if (StringUtils.isEmpty(payeeAcct.get("accountId")) || StringUtils.isEmpty(payeeAcct.get("amount"))) {
                log.error("消息格式不对，解析出错，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
        }
        try {
            //验证转出账户id与转入账户id是否一致
            for (Map<String, String> payeeAcct : payeeAccoutIdList) {
                if (payeeAcct.get("accountId").equals(remitterAccountId)) {
                    //转出账户ID与转入账户ID一致
                    wxSaasService.sendRoomAtMessage(guid, "转出账户ID和转入账户ID一致，请检查后重新发送！", roomConversationId, atList, ip);
                    return;
                }
            }
            List<Long> payeeAccountIds = payeeAccoutIdList.stream().map(item -> Long.valueOf(item.get("accountId"))).collect(Collectors.toList());
            if (payeeAccountIds.stream().distinct().count() < payeeAccountIds.size()) {
                log.error("转入账户ID重复，消息内容：{}", payeeAccountIds);
                wxSaasService.sendRoomAtMessage(guid, "转入账户ID重复，请检查后重新发送！", roomConversationId, atList, ip);
                return;
            }
            if (payeeAccountIds.size() > 20) {
                log.error("转入账户ID超过20个限制，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "转入账户ID超过最大20个限制，请检查后重新发送！", roomConversationId, atList, ip);
                return;
            }
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "转账失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //当前群绑定客户
            String custId = cust.getId();

            //群名称
            String groupName = cust.getGroupName();
            List<Long> allAccountId = new ArrayList<>(payeeAccountIds);
            allAccountId.add(Long.parseLong(remitterAccountId));

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "转账失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }
            //通过 转出账户id 广告账户信息
            Result<Map<String, GetAdvertiserInfoRespVo>> getPayAdvResult = advertiserAcctFeginService.queryByAdvId(allAccountId,cust.getCorporateId() ,TransferTypeEnum.REFUND.getType());
            if (!getPayAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("转账获取广告账户客户失败，code:{},msg:{}", getPayAdvResult.getCode(), getPayAdvResult.getMsg());
                return;
            }
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = getPayAdvResult.getData();
            if (CollectionUtils.isEmpty(advInfoMap)) {
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, allAccountId, TransferTypeEnum.TRANS);
                return;
            }
            //验证广告账户是否存在
            for (Long accountId : allAccountId) {
                if (!advInfoMap.containsKey(String.valueOf(accountId))) {
                    wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                    List<Long> acctIdList = new ArrayList<>();
                    acctIdList.add(accountId);
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, acctIdList, TransferTypeEnum.TRANS);
                    return;
                }
            }
            //判断钱包id所对应的账户类型是否一致
            GetAdvertiserInfoRespVo advertiserInfoRespVo = advInfoMap.get(remitterAccountId);
            String acctTypeClassName = advertiserInfoRespVo.getAcctTypeClassName();
            String acctTypeName = advertiserInfoRespVo.getAcctTypeName();
            String acctId = advertiserInfoRespVo.getAcctId();
            Long advAgentId = advertiserInfoRespVo.getAgentId();
            String agentName = advertiserInfoRespVo.getAgentName();
            String agentResponId = advertiserInfoRespVo.getAgentResponId();
            Integer agentType = advertiserInfoRespVo.getAgentType() == null ? AgentType.FIRST_LEVEL_AGENT.getType() : advertiserInfoRespVo.getAgentType();

            List<String> custAndAdvNotMatchList = new ArrayList<>();
            List<String> acctStatusDisableList = new ArrayList<>();
            Boolean isAcctTypeClassNameMatch = true;
            Boolean isAcctTypeMatch = true;
            Boolean isAgentIdMath = true;
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                String accountId = entry.getKey();
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                if (advInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_DISABLE || advInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_TRANSFER) {
                    acctStatusDisableList.add(accountId);
                }
                if (!advInfo.getCustId().equals(cust.getId())) {
                    custAndAdvNotMatchList.add(accountId);
                }
                if (!advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_OCEAN_ID)) {
                    //如果营销平台不是巨量引擎则报不支持充值发送企微消息
                    StringBuilder sb = new StringBuilder();
                    sb.append("账户ID：" + accountId + "\n");
                    if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                        sb.append("所属平台：小红书 \n");
                    } else if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                        sb.append("所属平台：快手 \n");
                    }
                    sb.append("该平台暂不支持自动充值，请联系销售手动处理");
                    wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                    return;
                }
                if (!advInfo.getAcctTypeClassName().equals(acctTypeClassName)) {
                    isAcctTypeClassNameMatch = false;
                }
                if (advInfo.getAgentType() != null && advInfo.getAgentType() != agentType) {
                    isAcctTypeMatch = false;
                }
                if (advAgentId.longValue() != advInfo.getAgentId().longValue()) {
                    isAgentIdMath = false;
                }
            }

            if (!CollectionUtils.isEmpty(custAndAdvNotMatchList)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                // 发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, custAndAdvNotMatchList, TransferTypeEnum.TRANS);
                return;
            }
            //禁用的广告账户发送飞书提醒
            if (!CollectionUtils.isEmpty(acctStatusDisableList)) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("该账号（");
                for (String aId : acctStatusDisableList) {
                    sb.append(aId).append(",");
                }
                sb.deleteCharAt(sb.toString().lastIndexOf(","));
                sb.append("）无法通过小助手退款，请联系销售处理");
                //广告账户状态为禁用
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同账户类型
            if (!isAcctTypeClassNameMatch) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【转账失败】").append("\n");
                sb.append("失败原因：").append("转出账户与转入账户类型不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("账户分类：").append(entry.getValue().getAcctTypeClassName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }

            //若存在不同的代理商类型
            if (!isAcctTypeMatch) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【转账失败】").append("\n");
                sb.append("失败原因：").append("代理商类型不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商类型：").append(AgentType.getName(entry.getValue().getAgentType()).getName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同的代理商
            if (!isAgentIdMath) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【转账失败】").append("\n");
                sb.append("失败原因：").append("账户代理商不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商：").append(entry.getValue().getAgentName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }

            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                List<String> advIds = new ArrayList<>();
                advIds.add(remitterAccountId);
                Result<Map<String,Long>>  tranStatusCountResult =transRecordOceanNewSecondaryFeignService.getTranStatusCount(advIds);
                if (!tranStatusCountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取交易中的数量异常：code:{},message:{}", tranStatusCountResult.getCode(), tranStatusCountResult.getMsg());
                    return;
                }
                Map<String,Long>  tranStatusCountMap =tranStatusCountResult.getData();
                if(!CollectionUtils.isEmpty(tranStatusCountMap)) {
                    Boolean isTranningstatus = false;
                    List<String> hasTranningstatusList = new ArrayList<>();
                    for (String accountId : advIds) {
                        if (tranStatusCountMap.get(accountId) > 0L) {
                            isTranningstatus = true;
                            hasTranningstatusList.add(accountId);
                        }
                    }
                    //如果存在交易中的充值单则发送飞书消息
                    if (isTranningstatus) {
                        wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                        feishuMessageTemplateUtil.sendHasTranningStatuRecordMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, hasTranningstatusList);
                        return;
                    }
                }
            }

            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.TRANS.getType());
            transferMap.put("acctTypeClassName", acctTypeClassName);
            transferMap.put("agentId", advAgentId);
            transferMap.put("agentName", agentName);
            transferMap.put("agentType",agentType);
            transferMap.put("payeeAccountIds", payeeAccountIds);
            transferMap.put("remitterAccountId", remitterAccountId);
            transferMap.put("acctId", acctId);

            Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
            Map<String, String> payeeIsBrandMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            BigDecimal brandAmount = new BigDecimal(0);
            BigDecimal noBrandAmount = new BigDecimal(0);
            for (Map<String, String> k : payeeAccoutIdList) {
                payeeDetailMap.put(k.get("accountId"), new BigDecimal(k.get("amount")));
                payeeIsBrandMap.put(k.get("accountId"), k.get("isBrand"));
                if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_NOBRAND)) {
                    noBrandAmount = noBrandAmount.add(new BigDecimal(k.get("amount")));
                } else if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_BRAND)) {
                    brandAmount = brandAmount.add(new BigDecimal(k.get("amount")));
                }
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }
            transferMap.put("brandAmount", brandAmount);
            transferMap.put("noBrandAmount", noBrandAmount);
            transferMap.put("totalTranAmount", totalTranAmount);
            String agentGroupId = null;
            //若是已经代理商
            if (agentType == AgentType.FIRST_LEVEL_AGENT.getType()) {
                String agentTypeOcean = null;
                if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                        || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                } else if (acctTypeClassName.equals("巨量千川")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
                } else {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                }
                //通过代理商 +授权类型 获取授权信息
                Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(advAgentId, agentTypeOcean);
                if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取授权信息失败，code:{},msg:{}", adAuthInfoResult.getCode(), adAuthInfoResult.getMsg());
                    return;
                }
                List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();
                String authOwner = authInfoList.get(0).getAccountOwnerId();
                transferMap.put("authOwner", authOwner);

                String accessTokenKey = null;
                switch (acctTypeClassName) {
                    case "巨量广告":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "信息流":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "本地推":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "巨量千川":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "巨量星图":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    default:
                        log.info("账户分类：{} 不支持充值", acctTypeClassName);
                        break;
                }

                if (!redisUtils.exists(accessTokenKey)) {
                    wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                    //发送飞书消息 AD/千川token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                            cust.getResponsOpenUserId(), acctTypeClassName, TransferTypeEnum.TRANS);
                    return;
                }
                String accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                if (acctTypeClassName.equals("巨量千川") || acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流") || acctTypeClassName.equals("本地推")) {
                    List<GetAdvAcctInfoRespVo> advAcctInfos = oceanAdApiAbstractServiceImpl.getAccountInfo(accessToken, allAccountId, cust.getCorporateId(),
                            responsOpenUserId, groupName, cust.getCustName(), TransferTypeEnum.TRANS, 1);
                    if (CollectionUtils.isEmpty(advAcctInfos)) {
                        wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                        return;
                    }
                    for (GetAdvAcctInfoRespVo getAdvAcctInfoRespVo : advAcctInfos) {
                        if (getAdvAcctInfoRespVo.getStatus().equals("STATUS_LIMIT")) {
                            String msg = "\n 账户ID： " + getAdvAcctInfoRespVo.getAccountId() + "\n  该账号已封停 \n";
                            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                            return;
                        }
                    }
                } else if (acctTypeClassName.equals("巨量星图")) {
                    List<GetAdvAcctInfoRespVo> advAcctInfos = oceanStarService.getAccountInfo(accessToken, allAccountId, cust.getCorporateId(),
                            responsOpenUserId, groupName, cust.getCustName(), TransferTypeEnum.TRANS, 1);
                    if (CollectionUtils.isEmpty(advAcctInfos)) {
                        wxSaasService.sendRoomAtMessage(guid, "充值失败，请联系销售处理！", roomConversationId, atList, ip);
                        return;
                    }
                    for (GetAdvAcctInfoRespVo getAdvAcctInfoRespVo : advAcctInfos) {
                        if (getAdvAcctInfoRespVo.getStatus().equals("FROZEN")) {
                            String msg = "\n 账户ID： " + getAdvAcctInfoRespVo.getAccountId() + "\n  该账号已封停 \n";
                            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                            return;
                        }
                    }
                }

                //获取最大可转金额
                List<QueryCanTransferResultBean> queryCanTransferResult = oceanTransferService.queryCanTransferBlance(accessToken, Long.parseLong(acctId), Long.parseLong(remitterAccountId),
                        payeeAccountIds, BaseConstant.TRANSFER_DIRECTION_IN, 1, cust.getGroupName(), cust.getCustName(), cust.getCorporateId(), cust.getResponsOpenUserId(), TransferTypeEnum.TRANS, roomConversationId, guid, atList, ip);
                if (CollectionUtils.isEmpty(queryCanTransferResult)) {
                    return;
                }
                //检查转账方金额 和 收款方金额是否满足最大转出可 转入金额
                //检查最大可转余额
                List<Map<String, Object>> targetAccountList = new ArrayList<>();
                Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
                Map<String, String> remitterIsBrandMap = new HashMap<>();
                remitterDetailMap.put(remitterAccountId, totalTranAmount);
                remitterDetailMap.put(remitterAccountId + "_brand", brandAmount);
                remitterDetailMap.put(remitterAccountId + "_noBrand", noBrandAmount);
                boolean flag = oceanTransferService.checkTransferAmount(queryCanTransferResult, remitterIsBrandMap, remitterDetailMap, payeeIsBrandMap, payeeDetailMap, roomConversationId, guid, atList,
                        cust.getCorporateId(), cust.getGroupName(), cust.getCustName(), targetAccountList, TransferTypeEnum.TRANS, responsOpenUserId, ip,null);
                if (!flag) {
                    return;
                }
            }else{
                Result<AgentGroupInfoRespVo> agentGroupInfoResult = agentGroupInfoFeginService.getByAgentId(advAgentId,"WECHAT_MESSAGE");
                if (!agentGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("二代交易获取代理商绑定群失败，code:{},msg:{}", agentGroupInfoResult.getCode(), agentGroupInfoResult.getMsg());
                    return;
                }
                AgentGroupInfoRespVo agentGroupInfo = agentGroupInfoResult.getData();
                if(agentGroupInfo!=null) {
                    agentGroupId = agentGroupInfo.getGroupId();
                }
                if(StringUtils.isBlank(agentGroupId)&&!StringUtils.isBlank(agentResponId)){
                    //发送代理商未绑定群聊提醒
                    feishuMessageTemplateUtil.sendAgentNotBindGroupMsg(cust.getCorporateId(),
                            agentResponId, agentName);
                }
            }
            transferMap.put("agentGroupId",agentGroupId);
            List<Long> remitterAccountIdList = new ArrayList<>(1);
            remitterAccountIdList.add(Long.parseLong(remitterAccountId));
            //获取转出方充值记录
            Result<Map<String, List<GetAdvRechargeRespVo>>> getAdvRechargeListResult =null;
            if (agentType == AgentType.SECONDARY_LEVEL_AGENT.getType()) {
                getAdvRechargeListResult = transRecordOceanNewSecondaryFeignService.queryAdvRechagreList(remitterAccountIdList, advAgentId);
            }else{
                getAdvRechargeListResult = transRecordFeginService.queryAdvRechagreList(remitterAccountIdList, advAgentId);
            }
            if (!getAdvRechargeListResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("调用基础服务获取 广告账户充值记录list失败！code:{},messsage:{}", getAdvRechargeListResult.getCode(), getAdvRechargeListResult.getMsg());
                return;
            }
            Map<String, List<GetAdvRechargeRespVo>> advRechargeMap = getAdvRechargeListResult.getData();
            if (CollectionUtils.isEmpty(advRechargeMap)){
                String aId = "";
                for (Long accountId : remitterAccountIdList){
                    aId = aId + accountId +",";
                }
                aId = aId.substring(0,aId.length()-1);
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), aId, cust.getGroupName(), TransferTypeEnum.TRANS);
                return;
            }
            //判断打款记录客户和当前广告账户可以是否一致（广告账户更换客户）
            List<String> custIds = advRechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustId).distinct().collect(Collectors.toList());
            if (custIds.size() != 1 || !ObjectUtil.equal(cust.getId(), custIds.get(0))) {
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.TRANS, "所属客户不一致提醒", "系统查询到历史充值单所属客户和退款账户的所属客户不一致，请确认该账户是否更换过所属客户，且进行手动退款后进行补录");
                return;
            }

            //校验资金账户是否被删
            List<String> customerReserveIds = advRechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Result<List<String>> effectiveIdResult = customerReserveFeignService.queryEffectiveIds(customerReserveIds);
            if (!effectiveIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);

                log.error("获取有效资金账户失败，code:{},msg:{}", effectiveIdResult.getCode(), effectiveIdResult.getMsg());
                return;
            }
            if (effectiveIdResult.getData().size() != customerReserveIds.size()) {
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "退款账户资金账户被删除提醒", "系统未查询到该账户资金账户，请确认该账户资金账户是否删除");
                return;
            }

            transferMap.put("rechargeList", advRechargeMap.get(remitterAccountId));
            //广告账户获取所属客户的备款账户
            Result<GetReserveAcctRespVo> getReserveResult;
            if (agentType == AgentType.SECONDARY_LEVEL_AGENT.getType()) {
                getReserveResult = customerReserveFeignService.getSecondReserveAcctByRechargeId(Long.parseLong(remitterAccountId), advAgentId);
            }else{
                getReserveResult = customerReserveFeignService.getReserveAcctByRechargeId(Long.parseLong(remitterAccountId), advAgentId);
            }
            if (!getReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", getReserveResult.getCode(), getReserveResult.getMsg());
                return;
            }

            if (getReserveResult.getData() == null) {
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendGetReserveAcctFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.TRANS);
                return;
            }

            String transferOutReserveId = getReserveResult.getData().getId();
            String transferOutReserveName = getReserveResult.getData().getName();
            String businessType  = getReserveResult.getData().getBusinessType();


            List<GetAdvRechargeRespVo> advRechargeList = advRechargeMap.get(remitterAccountId);
            GetAdvertiserInfoRespVo remitterAdvInfo = advInfoMap.get(remitterAccountId);

            List<QueryRebateInfoReqVo> getRebateInfoList = new ArrayList<>();
            for (Long advId : payeeAccountIds) {
                GetAdvertiserInfoRespVo collectAdvInfo = advInfoMap.get(String.valueOf(advId));
                //获取转入广告账户返点
                QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
                queryRebateInfoReqVo.setCustId(collectAdvInfo.getCustId());
                queryRebateInfoReqVo.setAcctTypeId(collectAdvInfo.getAcctTypeId());
                queryRebateInfoReqVo.setAgentId(collectAdvInfo.getAgentId());
                queryRebateInfoReqVo.setSystemTagId(collectAdvInfo.getSystemTagId());
                queryRebateInfoReqVo.setFirstIndustryId(collectAdvInfo.getFirstIndustryId());
                queryRebateInfoReqVo.setSecondIndustryId(collectAdvInfo.getSecondIndustryId());
                queryRebateInfoReqVo.setDistributionModeId(collectAdvInfo.getDistributionModeId());
                queryRebateInfoReqVo.setAdvertiserId(advId);
                getRebateInfoList.add(queryRebateInfoReqVo);
            }
            Result<Map<String, GetRebateInfoRespVo>> rebateInfoResult = rebateInfoFeginService.getRebateInfo(getRebateInfoList);
            if (!rebateInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取广告账户返点失败，code:{},msg:{}", rebateInfoResult.getCode(), rebateInfoResult.getMsg());
                return;
            }
            if (rebateInfoResult.getData() == null) {
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未获取广告账户返点
                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), payeeAccountIds);
                return;
            }

            //判断获取返点是否全部成功
            List<Long> getReturnPointFailList = new ArrayList<>();
            for (Long advId : payeeAccountIds) {
                GetRebateInfoRespVo rebateInfo = rebateInfoResult.getData().get(String.valueOf(advId));
                if (rebateInfo == null) {
                    getReturnPointFailList.add(advId);
                }
            }
            if (!CollectionUtils.isEmpty(getReturnPointFailList)) {
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息未获取广告账户返点
                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), getReturnPointFailList);
                return;
            }

            BigDecimal rechargeTotalAmount = new BigDecimal(0);
            BigDecimal refundTotalAmount = new BigDecimal(0);
            for (GetAdvRechargeRespVo respVo : advRechargeList) {
                rechargeTotalAmount = rechargeTotalAmount.add(respVo.getAmount());
                refundTotalAmount = refundTotalAmount.add(respVo.getRefundAmount());
            }
            BigDecimal avaliableAmount = rechargeTotalAmount.subtract(refundTotalAmount);
            if (totalTranAmount.compareTo(avaliableAmount) > 0) {
                log.error(" 转账转账金额大于广告账户充值记录总金额，转账总金额：{}，充值记录总金额：{}", totalTranAmount, avaliableAmount);
                wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), remitterAccountId, cust.getGroupName(), TransferTypeEnum.TRANS);
                return;
            }
            Map<String, GetRebateInfoRespVo> getRebateInfoRespVo = rebateInfoResult.getData();
            transferMap.put("advInfo", advInfoMap);
            transferMap.put("rebateInfo", getRebateInfoRespVo);
            transferMap.put("reserveAcctInfo", getReserveResult.getData());
            List<Map<String, Object>> transferRecordList = new ArrayList<>();
            StringBuilder transferApplyStr = new StringBuilder("\n");
            transferApplyStr.append("交易类型：转帐申请").append("\n");
            transferApplyStr.append("交易平台：巨量引擎-").append(acctTypeClassName).append("\n");
            transferApplyStr.append("\n");
            transferApplyStr.append("转出账户").append("\n");
            transferApplyStr.append("账户ID：").append(remitterAccountId).append("\n");
            transferApplyStr.append("转出金额：").append(totalTranAmount).append("\n");
            transferApplyStr.append("实际转出：").append("{}").append("\n");
            BigDecimal totalTransferOutRebateAmount = new BigDecimal(0);
            BigDecimal totalTransferInRebateAmount = new BigDecimal(0);
            transferApplyStr.append("\n");
            transferApplyStr.append("转入账户组").append("\n");
            int i = 0;
            for (Long advId : payeeAccountIds) {
                GetRebateInfoRespVo rebateInfo = getRebateInfoRespVo.get(String.valueOf(advId));
                GetAdvertiserInfoRespVo payeeAdvInfo = advInfoMap.get(String.valueOf(advId));
                BigDecimal acctCoindb = payeeDetailMap.get(String.valueOf(advId));
                String isBrand = payeeIsBrandMap.get(String.valueOf(advId));
                Map<String, Object> transferRecordMap = new HashMap<>();
                String tranId = String.valueOf(IdWorker.getId());
                transferRecordMap.put("id", tranId);
                transferRecordMap.put("acctTypeId", payeeAdvInfo.getAcctTypeId());
                transferRecordMap.put("acctTypeName", payeeAdvInfo.getAcctTypeName());
                transferRecordMap.put("acctId", payeeAdvInfo.getAcctId());
                transferRecordMap.put("acctTypeClassName", payeeAdvInfo.getAcctTypeClassName());
                transferRecordMap.put("tranOutAdvName", remitterAdvInfo.getAdvertiserName());
                transferRecordMap.put("tranOutAdvId", Long.parseLong(remitterAccountId));
                transferRecordMap.put("custId", payeeAdvInfo.getCustId());
                transferRecordMap.put("amount", acctCoindb);
                transferRecordMap.put("tranInAdvId", advId);
                transferRecordMap.put("isBrand", isBrand);
                transferRecordMap.put("tranInAdvName", payeeAdvInfo.getAdvertiserName());
                transferRecordMap.put("agentId", payeeAdvInfo.getAgentId());
                transferRecordMap.put("customerReserveId", transferOutReserveId);
                transferRecordMap.put("tranType", TransferTypeEnum.TRANS.getType());

                Map<String, Object> transferInDetailMap = new HashMap<>();
                transferInDetailMap.put("custId", payeeAdvInfo.getCustId());
                transferInDetailMap.put("advertiserId", advId);
                transferInDetailMap.put("advertiserName", payeeAdvInfo.getAdvertiserName());
                transferInDetailMap.put("systemTagName", payeeAdvInfo.getSystemTagName());
                transferInDetailMap.put("systemTagId", payeeAdvInfo.getSystemTagId());
                transferInDetailMap.put("acctTypeName", payeeAdvInfo.getAcctTypeName());
                transferInDetailMap.put("tranId", tranId);
                transferInDetailMap.put("agentName", payeeAdvInfo.getAgentName());
                transferInDetailMap.put("agentId", payeeAdvInfo.getAgentId());
                transferInDetailMap.put("industryClassName", rebateInfo.getIndustryTypeName());
                transferInDetailMap.put("industryClassId", rebateInfo.getIndustryTypeId());
                transferInDetailMap.put("platformName", "巨量引擎");
                transferInDetailMap.put("amount", acctCoindb);
                transferInDetailMap.put("acctTypeId", payeeAdvInfo.getAcctTypeId());
                transferInDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                BigDecimal transferOutAmount = acctCoindb;
                List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                for (GetAdvRechargeRespVo respVo : advRechargeList) {
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                        continue;
                    } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                        //可转金额 = 返点前金额 - 已退总金额
                        BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                        if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                            continue;
                        }
                        // 如果转出金额大于可转金额
                        if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                            transferOutDetailMap.put("amount", canRefundAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("tranTime", respVo.getTranTime());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            respVo.setRefundAmount(respVo.getAmount());
                            continue;
                        } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                            // 如果转出金额小于等于可转金额
                            transferOutDetailMap.put("amount", transferOutAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("tranTime", respVo.getTranTime());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            respVo.setRefundAmount(respVo.getRefundAmount().add(transferOutAmount));
                            break;
                        }
                    } else {
                        log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                        continue;
                    }
                }
                if (transferOutAmount.compareTo(BigDecimal.ZERO) > 0 || CollectionUtils.isEmpty(transferOutRefundDetailList)) {
                    log.error(" 转账未找到充值返点，广告账户id:{}", remitterAccountId);
                    wxSaasService.sendRoomAtMessage(guid, "转账失败，请联系销售处理！", roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), remitterAccountId, cust.getGroupName(), TransferTypeEnum.TRANS);
                    return;
                }

                Set<String> reserveFundSet = new HashSet<String>();
                List<Map<String, Object>> transferOutDetailList = new ArrayList<>();
                BigDecimal transferOutRebateAmount = new BigDecimal(0);
                for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                    Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                    BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                    BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                    String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                    String tranOutId = (String) transferOutRefundDetailMap.get("id");
                    String transNo = (String) transferOutRefundDetailMap.get("transNo");
                    String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                    String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                    Date tranTime = (Date) transferOutRefundDetailMap.get("tranTime");
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                    if (agentType == null || (agentType != null && AgentType.FIRST_LEVEL_AGENT.getType() == agentType)) {
                        transferOutDetailMap.put("tranOutId", transNo);
                    }else{
                        transferOutDetailMap.put("tranOutId", tranOutId);
                    }
                    reserveFundSet.add(customerReserveId);
                    transferOutDetailMap.put("tranId", tranId);
                    transferOutDetailMap.put("rebatePolicy", rebatePolicy);
                    transferOutDetailMap.put("rebateTypeName", rebateTypeName);
                    transferOutDetailMap.put("amount", amount);
                    transferOutDetailMap.put("rebateAmount", pointAmount);
                    transferOutDetailMap.put("customerReserveId", customerReserveId);
                    transferOutDetailMap.put("customerReserveName", customerReserveName);
                    transferOutDetailMap.put("custId", (String) transferOutRefundDetailMap.get("custId"));
                    transferOutDetailMap.put("advertiserId", Long.parseLong(remitterAccountId));
                    transferOutDetailMap.put("advertiserName", remitterAdvInfo.getAdvertiserName());
                    transferOutDetailMap.put("systemTagName", remitterAdvInfo.getSystemTagName());
                    transferOutDetailMap.put("systemTagId", remitterAdvInfo.getSystemTagId());
                    transferOutDetailMap.put("acctTypeName", remitterAdvInfo.getAcctTypeName());
                    transferOutDetailMap.put("acctTypeId", remitterAdvInfo.getAcctTypeId());
                    transferOutDetailMap.put("industryClassName", remitterAdvInfo.getIndustryTypeName());
                    transferOutDetailMap.put("industryClassId", remitterAdvInfo.getIndustryTypeId());
                    transferOutDetailMap.put("agentName", remitterAdvInfo.getAgentName());
                    transferOutDetailMap.put("agentId", remitterAdvInfo.getAgentId());
                    transferOutDetailMap.put("platformName", remitterAdvInfo.getPlatformName());
                    transferOutDetailMap.put("tranType", TransferTypeEnum.REFUND.getType());
                    transferOutDetailMap.put("tranTime", DateUtils.dateTimeToStr(tranTime,DateUtils.DATETIME_FORMAT));
                    transferOutRebateAmount = transferOutRebateAmount.add(pointAmount);
                    transferOutDetailList.add(transferOutDetailMap);
                }
                totalTransferOutRebateAmount = totalTransferOutRebateAmount.add(transferOutRebateAmount);
                if (!CollectionUtils.isEmpty(reserveFundSet) && reserveFundSet.size() > 1) {
                    log.error(" 转账查询到充值多个备款账户 ，转出方id{}", remitterAccountId);
                    String cnt = "由于转账过程中，转出账户存在多个备款账户，无法判断转入账户使用哪个备款账户的返点，请先将转出账户金额进行退款，然后再充值到转入账户中";
                    wxSaasService.sendRoomAtMessage(guid, cnt, roomConversationId, atList, ip);
                    return;
                }
                GetReserveAcctRespVo transferOutReserveAcct = getReserveResult.getData();
                BigDecimal rebateAmount = null;
                BigDecimal rebatePolicy = null;
                BigDecimal afterPolicy = null;
                String rebateName = null;
                if (transferOutReserveAcct.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                    rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPublicPolicy(), acctCoindb);
                    rebatePolicy = rebateInfo.getPublicPolicy();
                    rebateName = rebateInfo.getRebateTypeName();
                    afterPolicy = rebateInfo.getPublicAfter();
                } else {
                    rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPrivatePolicy(), acctCoindb);
                    rebatePolicy = rebateInfo.getPrivatePolicy();
                    rebateName = rebateInfo.getRebateTypeName();
                    afterPolicy = rebateInfo.getPrivateAfter();
                }
                totalTransferInRebateAmount = totalTransferInRebateAmount.add(rebateAmount);
                if (i > 0) {
                    transferApplyStr.append("\n");
                }
                transferApplyStr.append("账户ID：").append(advId).append("\n");
                transferApplyStr.append("转入金额：").append(acctCoindb).append("\n");
                transferApplyStr.append("返点比例：").append(rebatePolicy).append("\n");
                transferApplyStr.append("实付金额：").append(rebateAmount).append("\n");
                transferRecordMap.put("payRebateAmount", transferOutRebateAmount);
                transferRecordMap.put("collectRebateAmount", rebateAmount);
                transferInDetailMap.put("rebateAmount", rebateAmount);
                transferInDetailMap.put("rebatePolicy", rebatePolicy);
                transferInDetailMap.put("rebateTypeName", rebateName);
                transferInDetailMap.put("afterPolicy", afterPolicy);
                transferInDetailMap.put("customerReserveId", transferOutReserveId);
                transferInDetailMap.put("customerReserveName", transferOutReserveAcct.getName());
                transferInDetailMap.put("industryClassName", payeeAdvInfo.getIndustryTypeName());
                transferInDetailMap.put("industryClassId", payeeAdvInfo.getIndustryTypeId());
                transferOutDetailList.add(transferInDetailMap);
                transferRecordMap.put("transferDetail", transferOutDetailList);
                transferRecordList.add(transferRecordMap);
                i++;
            }
            transferApplyStr.append("\n");
            transferApplyStr.append("- 资金流转汇总").append("\n");
            transferApplyStr.append("总转出：").append(totalTransferOutRebateAmount).append("\n");
            transferApplyStr.append("总转入：").append(totalTransferInRebateAmount).append("\n");

            if (totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount) < 0) {
                transferApplyStr.append("需补金额：").append(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount)).append("\n");
            } else {
                transferApplyStr.append("需退金额：").append(totalTransferOutRebateAmount.subtract(totalTransferInRebateAmount)).append("\n");
            }
            transferApplyStr.append("\n");
            //如果转账返点后的金额小于收款返点后的金额
            if (totalTransferOutRebateAmount.compareTo(totalTransferInRebateAmount) < 0) {
                Result<GetReserveAmoutRespVo> getReserveAmountResult = customerReserveFeignService.getReserveAmount(transferOutReserveId);
                if (!getReserveAmountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取备款账户信息失败，code:{},msg:{}", getReserveAmountResult.getCode(), getReserveResult.getMsg());
                    return;
                }
                //垫款
                BigDecimal availAmount = getReserveAmountResult.getData().getAvailableAmout();
                if (BigDecimal.ZERO.compareTo(availAmount.subtract(totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount))) > 0) {
                    String wxMsg = "\n总转出：" + totalTransferOutRebateAmount + "\n" + "总转入：" + totalTransferInRebateAmount + "\n"
                            + "需补金额：" + totalTransferInRebateAmount.subtract(totalTransferOutRebateAmount) + "\n" + "资金账户余额：" + availAmount + "\n" + "资金账户余额不足！";
                    wxSaasService.sendRoomAtMessage(guid, wxMsg, roomConversationId, atList, ip);
                    return;
                }
            }
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(advAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            transferMap.put("totalTransferOutRebateAmount", totalTransferOutRebateAmount);
            transferMap.put("totalTransferInRebateAmount", totalTransferInRebateAmount);
            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();

            transferMap.put("agentDomain", agentDomain);
            transferMap.put("customerReserveId", transferOutReserveId);
            transferMap.put("customerReserveName", transferOutReserveName);
            transferMap.put("businessType", businessType);
            transferMap.put("transferRecordList", transferRecordList);
            Long timestamp = System.currentTimeMillis();
            String batchId = String.valueOf(IdWorker.getId());
            String urlKey = batchId.concat("_").concat(transferOutReserveId + "").concat("_").concat(timestamp + "").concat("_").concat(agentType + "").concat("_").concat(advAgentId + "");
            String key = BaseConstant.WORK_WECHAT_CUST_TRANSFER_KEY.concat(batchId).concat(":").concat(transferOutReserveId + "").concat(":").concat(timestamp + "").concat(":").concat(agentType + "").concat(":").concat(advAgentId + "");
            redisUtils.setObjex(key, transferMap, 120);
            String rechargeUrl = agentDomain + "/out/wechat/sendTransferMsg.do?key=" + urlKey;
            transferApplyStr.append("- 确认链接：" + rechargeUrl + "\n");
            transferApplyStr.append("若信息有误请重新发送指令 \n");
            //发送企微消息
            wxSaasService.sendRoomAtMessage(guid, transferApplyStr.toString().replace("{}", totalTransferOutRebateAmount.toString()), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("转账企微监听异常：{}", ExceptionUtils.getThrowables(e));
        }
    }


    /***
     * 获取xbot 对应的代理商id
     * @author aofaming
     * @date 2024/8/14 17:59
     * @param clientId
     * @param ip
     * @return Long
     */
    private Long getAgentId(String clientId, String ip) {
        Result<QueryWechatXbotRespVo> wechatXbotConfigResult = wechatXbotFeginService.getWechatXbotConfig(ip, null, Integer.parseInt(clientId));
        if (wechatXbotConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            if (wechatXbotConfigResult.getData() != null) {
                QueryWechatXbotRespVo queryWechatXbotRespVo = wechatXbotConfigResult.getData();
                return queryWechatXbotRespVo.getId();
            } else {
                log.error("调用获取xbot机器人对应的代理商接口返回为空，clientId:{},ip:{}", clientId, ip);
                return null;
            }
        } else {
            log.error("调用获取xbot机器人对应的代理商接口异常，code:{},msg:{}", wechatXbotConfigResult.getCode(), wechatXbotConfigResult.getMsg());
            return null;
        }
    }

    private Long getXhsAgentId(String clientId, String ip) {
        Result<List<XbotInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.getRobotConfig(ip, Integer.parseInt(clientId));
        if (agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            if (!CollectionUtils.isEmpty(agentConfigResult.getData())) {
                XbotInfoRespVo agentConfigInfo = agentConfigResult.getData().get(0);
                return agentConfigInfo.getAgentId();
            } else {
                log.error("调用获取xbot机器人代理商接口返回为空，clientId:{},ip:{}", clientId, ip);
                return null;
            }
        } else {
            log.error("调用获取xbot机器人代理商接口异常，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
            return null;
        }
    }

    private void userBindingMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid) {

        String accountIdStrRegx = "客户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
        String accoutIdRegx1 = "[a-zA-Z0-9]+";
        String accoutIdRegx2 = "\\d+";
        String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRegx, content);

        String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
        if (StringUtils.isBlank(accountId)) {
            accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
        }

        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (StringUtils.isBlank(accountId)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
            return;
        }
        String groupname = wxSaasService.getRoomInfo(roomConversationId, guid, ip);
        addWechatRoom(accountId, groupname, roomConversationId, guid, ip);
    }


    private void queryAccountBalanceMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid) {
        String accountIdStrRex = "账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
        String accoutIdRegx1 = "[a-zA-Z0-9]+";
        String accoutIdRegx2 = "\\d+";
        String accountIdStr = MsgMatcherUtil.getMatcher(accountIdStrRex, content);

        String accountId = MsgMatcherUtil.getMatcher(accoutIdRegx1, accountIdStr);
        if (StringUtils.isBlank(accountId)) {
            accountId = MsgMatcherUtil.getMatcher(accoutIdRegx2, accountIdStr);
        }

        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (StringUtils.isBlank(accountId)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
            return;
        }

        if (accountId.length() == 16) {
            oceanAccountBalanceMsgDeal(accountId, roomConversationId, senderName, ip, guid);
        } else if (accountId.length() == 8) {
            txAccountBalanceMsgDeal(accountId, roomConversationId, senderName, ip, guid);
        } else {
            wxSaasService.sendRoomAtMessage(guid, "广告账户ID错误，请检查格式后重新发送！", roomConversationId, atList, ip);
        }
    }


    private void oceanAccountBalanceMsgDeal(String accountId, String roomConversationId, String senderName, String ip, String guid) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("查询广告账户余额，获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();

            //群名称
            String groupName = cust.getGroupName();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }

            List<Long> advertiserIds = new ArrayList<>();
            advertiserIds.add(Long.parseLong(accountId));
            Result<Map<String, GetAdvertiserInfoRespVo>> getAdvResult = advertiserAcctFeginService.queryByAdvId(advertiserIds,cust.getCorporateId() ,TransferTypeEnum.RECHARGE.getType());
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }

            GetAdvertiserInfoRespVo advInfo = getAdvResult.getData().get(accountId);
            if (advInfo == null) {
                //如果获取广告账户为空，则说明广告账户未在 管理系统添加，发送未找到广告账户错误
                String errMsg = "查询失败，请联系销售处理！";
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, errMsg, roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id

                List<Long> advIds = new ArrayList<>();
                advIds.add(Long.parseLong(accountId));
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, advIds, TransferTypeEnum.RECHARGE);
                return;
            }
            String advCustId = advInfo.getCustId();
            String custId = cust.getId();
            String acctTypeName = advInfo.getAcctTypeClassName();
            if (!advCustId.equals(custId)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                List<Long> advIds = new ArrayList<>();
                advIds.add(Long.parseLong(accountId));
                //发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendQueryCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, advIds, TransferTypeEnum.RECHARGE);
                return;
            }

            if (!advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_OCEAN_ID)) {
                //如果营销平台不是巨量引擎则报不支持充值发送企微消息
                StringBuilder sb = new StringBuilder();
                sb.append("账户ID：" + accountId + "\n");
                if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                    sb.append("所属平台：小红书 \n");
                } else if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                    sb.append("所属平台：快手 \n");
                }
                sb.append("该平台暂不支持查询，请联系销售处理");
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }

            String agentTypeOcean = null;
            if (advInfo.getAcctTypeClassName().equals("巨量广告") || advInfo.getAcctTypeClassName().equals("信息流")
                    || advInfo.getAcctTypeClassName().equals("本地推") || advInfo.getAcctTypeClassName().equals("巨量星图")) {
                agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
            } else if (advInfo.getAcctTypeClassName().equals("巨量千川")) {
                agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
            } else {
                agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
            }

            //通过代理商 +授权类型 获取授权信息
            Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(advInfo.getAgentId(), agentTypeOcean);
            if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取授权信息失败，code:{},msg:{}", adAuthInfoResult.getCode(), adAuthInfoResult.getMsg());
                return;
            }
            List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();
            String authOwner = authInfoList.get(0).getAccountOwnerId();
            String accessTokenKey = "";
            switch (acctTypeName) {
                case "巨量广告":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advInfo.getAgentId(), authOwner);
                    break;
                case "信息流":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advInfo.getAgentId(), authOwner);
                    break;
                case "本地推":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advInfo.getAgentId(), authOwner);
                    break;
                case "巨量千川":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, advInfo.getAgentId(), authOwner);
                    break;
                case "巨量星图":
                    accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advInfo.getAgentId(), authOwner);
                    break;
                default:
                    log.info("账户分类：{} 不支持充值", acctTypeName);
                    break;
            }
            if (!redisUtils.exists(accessTokenKey)) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息 AD/千川token失效提醒
                feishuMessageTemplateUtil.sendQueryCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                        cust.getResponsOpenUserId(), acctTypeName);
                return;
            }

            String accessToken = redisUtils.hget(accessTokenKey, "accessToken");
            QueryTransferBalance queryTransferBalance = oceanQianchuanAbstractServiceImpl.queryTransferBalance(Long.parseLong(advInfo.getAcctId()), accessToken, Long.parseLong(accountId));
            if (queryTransferBalance.getAccount_balance().compareTo(BigDecimal.ZERO) < 0) {
                queryTransferBalance.setAccount_balance(new BigDecimal(0));
            }
            String msg = "\n广告账户ID：" + accountId
                    + "\n广告账户余额：" + queryTransferBalance.getTotal_transfer_amount()
                    + "\n最大可转金额：" + queryTransferBalance.getAccount_balance()
                    + "\n保证金金额：" + queryTransferBalance.getDeposit_amount();

            log.info(msg);
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);

        } catch (Exception e) {
            log.error("查询广告账户失败，异常信息：{}", ExceptionUtils.getThrowables(e));
        }
    }


    private void txAccountBalanceMsgDeal(String accountId, String roomConversationId, String senderName, String ip, String guid) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("查询广告账户余额，获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();

            //群名称
            String groupName = cust.getGroupName();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }

            List<Long> advertiserIds = new ArrayList<>();
            advertiserIds.add(Long.parseLong(accountId));
            Result<Map<String, GetAdvertiserInfoRespVo>> getAdvResult = txAdvertiserAcctFeginService.queryByAdvId(advertiserIds, TransferTypeEnum.RECHARGE.getType(),cust.getCorporateId());
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }

            GetAdvertiserInfoRespVo advInfo = getAdvResult.getData().get(accountId);
            if (advInfo == null) {
                //如果获取广告账户为空，则说明广告账户未在 管理系统添加，发送未找到广告账户错误
                String errMsg = "查询失败，请联系销售处理！";
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, errMsg, roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id

                List<Long> advIds = new ArrayList<>();
                advIds.add(Long.parseLong(accountId));
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, advIds, TransferTypeEnum.RECHARGE);
                return;
            }
            String advCustId = advInfo.getCustId();
            String custId = cust.getId();
            Long advAgentId = advInfo.getAgentId();
            if (!advCustId.equals(custId)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                List<Long> advIds = new ArrayList<>();
                advIds.add(Long.parseLong(accountId));
                //发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendQueryCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, advIds, TransferTypeEnum.RECHARGE);
                return;
            }
            String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, advAgentId);
            if (!redisUtils.exists(accessTokenKey)) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                // AD/千川token失效提醒
                feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                        cust.getResponsOpenUserId(), "腾讯广告", TransferTypeEnum.REFUND);
                return;

            }
            //获取accessToken
            String accessToken = redisUtils.hget(accessTokenKey,"access_token");
            BigDecimal cashbalance = BigDecimal.ZERO;
            BigDecimal gifthbalance = BigDecimal.ZERO;
            BigDecimal cashCosthbalance = BigDecimal.ZERO;
            //查询最大可转余额
            JSONObject getFundsJson = tencentApiService.getfunds(accessToken, Long.parseLong(accountId), 1);
            if (getFundsJson == null || (getFundsJson != null && getFundsJson.getInt("code") != 0)) {
                //  发送飞书消息 代理商余额不足
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                if (getFundsJson != null) {
                    feishuMessageTemplateUtil.sendTxQueryAccountBanlanceFailMsg(groupName, cust.getCustName(), cust.getCorporateId(), responsOpenUserId, "code:" + getFundsJson.getInt("code") + ",message:" + getFundsJson.getString("message_cn"));
                }
                return;
            } else if (getFundsJson.getInt("code") == 0) {
                JSONObject dataJson = getFundsJson.getJSONObject("data");
                JSONArray array = dataJson.getJSONArray("list");
                for (int i = 0; i < array.length(); i++) {
                    JSONObject fundJson = array.getJSONObject(i);
                    if (fundJson.getString("fund_type").equals(TencentFundType.FUND_TYPE_CASH.getValue())) {
                        cashbalance = fundJson.getBigDecimal("balance").divide(new BigDecimal(100));
                    }else if (fundJson.getString("fund_type").equals(TencentFundType.FUND_TYPE_GIFT.getValue())){
                        gifthbalance = fundJson.getBigDecimal("balance").divide(new BigDecimal(100));
                    }else if (fundJson.getString("fund_type").equals(TencentFundType.FUND_TYPE_CASH_COST.getValue())){
                        cashCosthbalance = fundJson.getBigDecimal("balance").divide(new BigDecimal(100));
                    }
                }
            }
            String msg = "\n广告账户ID：" + accountId
                    + "\n现金账户账户余额：" + cashbalance
                    + "\n赠送账户账户余额：" + gifthbalance
                    + "\n预存账户账户余额：" + cashCosthbalance;
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("查询广告账户失败，异常信息：{}", ExceptionUtils.getStackTrace(e));
            wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
        }
    }

    private void txRefundMsgDeal(List<Map<String, String>> result, String content, String roomConversationId, String senderName, String guid, String ip, GetCustByGroupIdRespVo cust) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        List<Long> accountIds = result.stream().map(item -> Long.valueOf(item.get("accountId"))).collect(Collectors.toList());
        if (accountIds.stream().distinct().count() < accountIds.size()) {
            log.error("账户ID重复，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds, "账户ID重复，请检查后重新发送！"), roomConversationId, atList, ip);
            return;
        }
        if (accountIds.size() > 1) {
            log.error("账户ID超过20个限制，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds, "腾讯广告暂不支持批量退款，请检查后重新发送！"), roomConversationId, atList, ip);
            return;
        }

        for (Map<String, String> item : result) {
            BigDecimal amt = new BigDecimal(item.get("amount"));
            if (amt.compareTo(new BigDecimal(50)) < 0) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,"退款失败，退款金额不可小于50元！"), roomConversationId, atList, ip);
                return;
            }
        }
        try {
            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //客户名称
            String custName = cust.getCustName();
            //公司id
            Long corporateId = cust.getCorporateId();
            //群名称
            String groupName = cust.getGroupName();

            //客户绑定的机器人企微账号
            String custWechatUserId = cust.getWechatUserId();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,"退款失败，当前机器人企微账户与客户绑定的机器人企微账户不符！"), roomConversationId, atList, ip);
                return;
            }
            //通过 账户id 查询 广告账户信息
            Result<Map<String, GetAdvertiserInfoRespVo>> getAdvResult = txAdvertiserAcctFeginService.queryByAdvId(accountIds, TransferTypeEnum.REFUND.getType(),corporateId);
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("退款获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = getAdvResult.getData();
            if (CollectionUtils.isEmpty(advInfoMap)) {
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, accountIds, TransferTypeEnum.RECHARGE);
                return;
            }
            //验证广告账户是否存在
            for (Long accountId : accountIds) {
                if (!advInfoMap.containsKey(String.valueOf(accountId))) {
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                    List<Long> acctIdList = new ArrayList<>();
                    acctIdList.add(accountId);
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, acctIdList, TransferTypeEnum.RECHARGE);
                    return;
                }
            }
            //判断钱包id所对应的账户类型是否一致
            GetAdvertiserInfoRespVo advertiserInfoRespVo = advInfoMap.get(String.valueOf(accountIds.get(0)));
            Long advAgentId = advertiserInfoRespVo.getAgentId();
            String agentName = advertiserInfoRespVo.getAgentName();
            Integer agentType = advertiserInfoRespVo.getAgentType();
            String agentResponId = advertiserInfoRespVo.getAgentResponId();
            List<String> custAndAdvNotMatchList = new ArrayList<>();
            Boolean isAgentIdMath = true;
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType){
                if (accountIds.size()>1){
                    wxSaasService.sendRoomAtMessage(guid, "暂不支持多账户交易", roomConversationId, atList, ip);
                    return;
                }
            }
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                String accountId = entry.getKey();
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                if (!advInfo.getCustId().equals(cust.getId())) {
                    custAndAdvNotMatchList.add(accountId);
                }
                if (advAgentId.longValue() != advInfo.getAgentId().longValue()) {
                    isAgentIdMath = false;
                }
            }
            //当前群聊绑定的客户和广告账户所属的客户不一致发送飞书提醒
            if (!CollectionUtils.isEmpty(custAndAdvNotMatchList)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                // 发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, custAndAdvNotMatchList, TransferTypeEnum.RECHARGE);
                return;
            }
            //若存在不同的代理商
            if (!isAgentIdMath) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【退款失败】").append("\n");
                sb.append("失败原因：").append("账户代理商不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商：").append(entry.getValue().getAgentName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                List<String> advIds = accountIds.stream().map(accountId -> String.valueOf(accountId)).collect(Collectors.toList());
                Result<Map<String,Long>>  tranStatusCountResult =txTransRecordNewSecondaryFeignService.getTranStatusCount(advIds);
                if (!tranStatusCountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取交易中的数量异常：code:{},message:{}", tranStatusCountResult.getCode(), tranStatusCountResult.getMsg());
                    return;
                }
                Map<String,Long>  tranStatusCountMap =tranStatusCountResult.getData();
                if(!CollectionUtils.isEmpty(tranStatusCountMap)) {
                    Boolean isTranningstatus = false;
                    List<String> hasTranningstatusList = new ArrayList<>();
                    for (String accountId : advIds) {
                        if (tranStatusCountMap.get(accountId) > 0L) {
                            isTranningstatus = true;
                            hasTranningstatusList.add(accountId);
                        }
                    }
                    //如果存在交易中的充值单则发送飞书消息
                    if (isTranningstatus) {
                        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                        feishuMessageTemplateUtil.sendHasTranningStatuRecordMsg(corporateId, responsOpenUserId, custName, groupName, hasTranningstatusList);
                        return;
                    }
                }
            }
            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            for (Map<String, String> k : result) {
                remitterDetailMap.put(k.get("accountId"), new BigDecimal(k.get("amount")));
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }
            String agentGroupId =null;
            if(agentType!=null&&AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result<AgentGroupInfoRespVo> agentGroupInfoResult = agentGroupInfoFeginService.getByAgentId(advAgentId,"WECHAT_MESSAGE");
                if (!agentGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("二代交易获取代理商绑定群失败，code:{},msg:{}", agentGroupInfoResult.getCode(), agentGroupInfoResult.getMsg());
                    return;
                }
                AgentGroupInfoRespVo agentGroupInfo = agentGroupInfoResult.getData();
                if(agentGroupInfo!=null) {
                    agentGroupId = agentGroupInfo.getGroupId();
                }
                if(StringUtils.isBlank(agentGroupId)&& StringUtils.isBlank(agentResponId)){
                    //发送代理商未绑定群聊提醒
                    feishuMessageTemplateUtil.sendAgentNotBindGroupMsg(cust.getCorporateId(),
                            agentResponId, agentName);
                }
            }else{
                String accessTokenKey = String.format(RedisKeyConstant.TX_ACCESS_TOKEN_KEY, advAgentId);
                if (!redisUtils.exists(accessTokenKey)) {
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                    // AD/千川token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                            cust.getResponsOpenUserId(), "腾讯广告", TransferTypeEnum.REFUND);
                    return;
                }
                //获取accessToken
                String accessToken = redisUtils.hget(accessTokenKey,"access_token");
                StringBuilder sbMsg = new StringBuilder();
                sbMsg.append("【退款失败】").append("\n");
                sbMsg.append("失败原因：转出账户最大可转金额不足").append("\n");
                for (Map.Entry<String, BigDecimal> entry : remitterDetailMap.entrySet()) {
                    //查询最大可转余额
                    JSONObject  getAdvBalanceResult = tencentApiService.getfunds(accessToken, Long.parseLong(entry.getKey()),  1);
                    if (getAdvBalanceResult == null || (getAdvBalanceResult != null && getAdvBalanceResult.getInt("code") != 0)) {
                        //  发送飞书消息 代理商余额不足
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                        if (getAdvBalanceResult != null && getAdvBalanceResult.getInt("code") != 0) {
                            //  发送飞书消息
                            String messageCn = getAdvBalanceResult.getString("message_cn");
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败，失败原因：" + messageCn, TransferTypeEnum.RECHARGE);
                        } else {
                            //  发送飞书消息
                            feishuMessageTemplateUtil.sendTransFailMsg(groupName, custName, corporateId, responsOpenUserId, "查询腾讯广告资金最大可转余额返回失败", TransferTypeEnum.RECHARGE);
                        }
                        return;
                    }else if (getAdvBalanceResult.getInt("code") == 0){
                        Map<String, BigDecimal> balanceMap = parseTencentFundBalance(getAdvBalanceResult);
                        BigDecimal cashBalance = getFundBalance(balanceMap, TencentFundType.FUND_TYPE_CASH);
                        BigDecimal giftBalance = getFundBalance(balanceMap, TencentFundType.FUND_TYPE_GIFT);
                        BigDecimal cashCostBalance = getFundBalance(balanceMap, TencentFundType.FUND_TYPE_CASH_COST);
                        if (entry.getValue().compareTo(cashBalance) > 0 && entry.getValue().compareTo(giftBalance) > 0&& entry.getValue().compareTo(cashCostBalance) > 0) {
                            //  发送飞书消息 广告账户余额不足
                            sbMsg.append("账户ID：").append(entry.getKey()).append("\n");
                            sbMsg.append("最大可转现金账户余额：").append(cashBalance).append("\n");
                            sbMsg.append("最大可转赠送账户余额：").append(giftBalance).append("\n");
                            sbMsg.append("最大可转预存账户余额：").append(cashCostBalance).append("\n");
                            wxSaasService.sendRoomAtMessage(guid, sbMsg.toString(), roomConversationId, atList, ip);
                            return;
                        }
                    }
                }
            }



            Result<Map<String, List<GetAdvRechargeRespVo>>> getAdvRechagreListResult=null;
            if(AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                getAdvRechagreListResult =  txTransRecordNewSecondaryFeignService.queryAdvRechagreList(accountIds,advAgentId);
            }else{
                getAdvRechagreListResult = txTransRecordFeginService.queryAdvRechagreList(accountIds);
            }
            if (!getAdvRechagreListResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取广告充值记录失败，code:{},msg:{}", getAdvRechagreListResult.getCode(), getAdvRechagreListResult.getMsg());
                return;
            }
            Map<String, List<GetAdvRechargeRespVo>> rechargeMap = getAdvRechagreListResult.getData();
            if (CollectionUtils.isEmpty(rechargeMap)){
                String aId = "";
                for (Long accountId : accountIds){
                    aId = aId + accountId +",";
                }
                aId = aId.substring(0,aId.length()-1);
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), aId, cust.getGroupName(), TransferTypeEnum.REFUND);
                return;
            }
            //判断打款记录客户和当前广告账户可以是否一致（广告账户更换客户）
            List<String> custIds = rechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustId).distinct().collect(Collectors.toList());
            if (custIds.size() != 1 || !ObjectUtil.equal(cust.getId(), custIds.get(0))) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "所属客户不一致提醒", "系统查询到历史充值单所属客户和退款账户的所属客户不一致，请确认该账户是否更换过所属客户，且进行手动退款后进行补录");
                return;
            }

            //校验资金账户是否被删
            List<String> customerReserveIds = rechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Result<List<String>> effectiveIdResult = customerReserveFeignService.queryEffectiveIds(customerReserveIds);
            if (!effectiveIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                log.error("获取有效资金账户失败，code:{},msg:{}", effectiveIdResult.getCode(), effectiveIdResult.getMsg());
                return;
            }
            if (effectiveIdResult.getData().size() != customerReserveIds.size()) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "退款账户资金账户被删除提醒", "系统未查询到该账户资金账户，请确认该账户资金账户是否删除");
                return;
            }

            //获取代理商配置信息
            Result<List<AgentConfigInfoRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.findPage(advAgentId, "AGENT_ACCT_INFO");
            if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg());
                return;
            }

            JSONObject agentInfo = new JSONObject(agentConfigInfoResult.getData().get(0).getConfig());
            String acctName = agentInfo.getString("acctName");
            String acctId = agentInfo.getString("acctId");

            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.REFUND.getType());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("agentId", advAgentId);
            transferMap.put("agentName",agentName);
            transferMap.put("agentType",agentType);
            transferMap.put("acctId", Long.parseLong(acctId));
            transferMap.put("agentGroupId", agentGroupId);
            transferMap.put("accountIds", accountIds);
            BigDecimal totalRebateAmount = new BigDecimal(0);
            StringBuilder sb = new StringBuilder("\n");
            sb.append("交易类型：退款申请 \n");
            sb.append("平台名称：腾讯广告").append("\n");
            sb.append("\n");
            sb.append("待退账户组").append("\n");
            List<Map<String, Object>> transRecordList = new ArrayList<>();

            transferMap.put("rechargeList", rechargeMap);
            int i = 0;
            for (Map.Entry<String, List<GetAdvRechargeRespVo>> entry : rechargeMap.entrySet()) {
                String accountId = entry.getKey();
                GetAdvertiserInfoRespVo advInfo = advInfoMap.get(accountId);
                List<GetAdvRechargeRespVo> advRechargeList = entry.getValue();
                BigDecimal acctCoindb = remitterDetailMap.get(accountId);
                BigDecimal rechargeTotalAmount = new BigDecimal(0);
                for (GetAdvRechargeRespVo respVo : advRechargeList) {
                    rechargeTotalAmount = rechargeTotalAmount.add(respVo.getAmount());
                }
                if (acctCoindb.compareTo(rechargeTotalAmount) > 0) {
                    log.error(" 转账转账金额大于广告账户充值记录总金额，转账总金额：{}，充值记录总金额：{}", acctCoindb, rechargeTotalAmount);
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), accountId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                BigDecimal transferOutAmount = acctCoindb;
                List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                for (GetAdvRechargeRespVo respVo : advRechargeList) {
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                        continue;
                    } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                        //可转金额 = 返点前金额 - 已退总金额
                        BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                        if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                            continue;
                        }
                        // 如果转出金额大于可转金额
                        if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                            transferOutDetailMap.put("amount", canRefundAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("businessType", respVo.getBusinessType());
                            transferOutDetailMap.put("agentRebatePolicy",respVo.getAgentRebatePolicy());
                            transferOutDetailMap.put("agentRebateTypeName",respVo.getAgentRebateTypeName());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            continue;
                        } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                            // 如果转出金额小于等于可转金额
                            transferOutDetailMap.put("amount", transferOutAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("businessType", respVo.getBusinessType());
                            transferOutDetailMap.put("agentRebatePolicy",respVo.getAgentRebatePolicy());
                            transferOutDetailMap.put("agentRebateTypeName",respVo.getAgentRebateTypeName());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            break;
                        }
                    } else {
                        log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                        continue;
                    }
                }
                if (transferOutAmount.compareTo(BigDecimal.ZERO) > 0 || CollectionUtils.isEmpty(transferOutRefundDetailList)) {
                    log.error(" 退款未找到充值返点，广告账户id:{}", accountId);
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds,null), roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), advInfo.getAdvertiserId(), cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                if (i > 0) {
                    sb.append("\n");
                }
                sb.append("账户ID：").append(accountId).append("\n");
                sb.append("账户名称: ").append(advInfo.getAdvertiserName()).append("\n");
                sb.append("退款金额：").append(acctCoindb).append("\n");
                Map<String, Object> transefRecord = new HashMap<>();
                String tranId = String.valueOf(IdWorker.getId());
                transefRecord.put("id", tranId);
                transefRecord.put("acctId", acctId);
                transefRecord.put("agentId", advInfo.getAgentId());
                transefRecord.put("tranOutAdvName", advInfo.getAdvertiserName());
                transefRecord.put("tranOutAdvId", accountId);
                transefRecord.put("custId", advInfo.getCustId());
                transefRecord.put("amount", acctCoindb);
                transefRecord.put("tranInAdvId", acctId);
                transefRecord.put("tranInAdvName", acctName);
                transefRecord.put("agentId", advInfo.getAgentId());
                transefRecord.put("tranType", TransferTypeEnum.REFUND.getType());
                transefRecord.put("customerReserveId", (String) transferOutRefundDetailList.get(0).get("customerReserveId"));
                BigDecimal transferOutReturnAmount = new BigDecimal(0);
                List<Map<String, Object>> transferOutDetailList = new ArrayList<>();
                for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                    Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                    BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                    BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                    String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                    String tranOutId = (String) transferOutRefundDetailMap.get("id");
                    String transNo = (String) transferOutRefundDetailMap.get("transNo");
                    String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                    String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                    String custId = (String) transferOutRefundDetailMap.get("custId");
                    String businessType = (String) transferOutRefundDetailMap.get("businessType");
                    BigDecimal agentRebatePolicy = transferOutRefundDetailMap.get("agentRebatePolicy") == null?null:(BigDecimal) transferOutRefundDetailMap.get("agentRebatePolicy");
                    String agentRebateTypeName = transferOutRefundDetailMap.get("agentRebateTypeName") == null?null:(String) transferOutRefundDetailMap.get("agentRebateTypeName");

                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                    transferOutDetailMap.put("tranOutId", tranOutId);
                    transferOutDetailMap.put("rebatePolicy", rebatePolicy);
                    transferOutDetailMap.put("rebateTypeName", rebateTypeName);
                    transferOutDetailMap.put("amount", amount);
                    transferOutDetailMap.put("rebateAmount", pointAmount);
                    transferOutDetailMap.put("customerReserveId", customerReserveId);
                    transferMap.put("customerReserveId", customerReserveId);
                    transferMap.put("customerReserveName", customerReserveName);
                    transferMap.put("businessType", businessType);
                    transferOutDetailMap.put("customerReserveName", customerReserveName);
                    transferOutDetailMap.put("custId", custId);
                    transferOutDetailMap.put("advertiserId", Long.parseLong(accountId));
                    transferOutDetailMap.put("advertiserName", advInfo.getAdvertiserName());
                    transferOutDetailMap.put("industryClassName", advInfo.getIndustryTypeName());
                    transferOutDetailMap.put("industryClassId", advInfo.getIndustryTypeId());
                    transferOutDetailMap.put("agentName", advInfo.getAgentName());
                    transferOutDetailMap.put("agentId", advInfo.getAgentId());
                    transferOutDetailMap.put("agentRebatePolicy", agentRebatePolicy);
                    transferOutDetailMap.put("agentRebateTypeName", agentRebateTypeName);
                    transferOutDetailMap.put("platformName", "腾讯广告");
                    transferOutDetailMap.put("tranId", tranId);
                    transferOutDetailMap.put("tranType", TransferTypeEnum.REFUND.getType());
                    transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
                    transferOutDetailList.add(transferOutDetailMap);
                }
                sb.append("应退金额：").append(transferOutReturnAmount).append("\n");
                totalRebateAmount = totalRebateAmount.add(transferOutReturnAmount);
                transefRecord.put("rebateAmount", transferOutReturnAmount);
                transefRecord.put("transferDetail", transferOutDetailList);
                transRecordList.add(transefRecord);
                i++;
            }
            sb.append("\n");
            sb.append("- 本组应退总额：").append(totalRebateAmount).append("\n");
            transferMap.put("transferRecordList", transRecordList);
            transferMap.put("totalRebateAmount", totalRebateAmount);
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(advAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            int refoundType = 1;
            Long timestamp = System.currentTimeMillis();
            String batchId = String.valueOf(IdWorker.getId());
            String urlKey = batchId + "_" + refoundType + "_" + timestamp + "_" + advAgentId;
            String refundUrl = agentDomain + "/out/wechat/sendTxRefundMsg?key=" + urlKey;
            sb.append("- 确认链接：" + refundUrl + "\n");
            sb.append("若信息有误请重新发送指令\n");
            String key = BaseConstant.WORK_WECHAT_CUST_TX_REFUND_KEY.concat(batchId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "").concat(":").concat(advAgentId + "");
            redisUtils.setObjex(key, transferMap, 120);
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("获取转账客户信息异常！{}", ExceptionUtils.getThrowables(e));
        }
    }

    private Map<String, BigDecimal> parseTencentFundBalance(JSONObject getFundsResult) {
        Map<String, BigDecimal> balanceMap = new HashMap<>();
        if (getFundsResult == null) {
            return balanceMap;
        }
        JSONObject dataJson = getFundsResult.optJSONObject("data");
        if (dataJson == null) {
            return balanceMap;
        }
        JSONArray listArray = dataJson.optJSONArray("list");
        if (listArray == null) {
            return balanceMap;
        }
        for (int j = 0; j < listArray.length(); j++) {
            JSONObject listJson = listArray.optJSONObject(j);
            if (listJson == null) {
                continue;
            }
            String fundType = listJson.optString("fund_type");
            if (StringUtils.isBlank(fundType)) {
                continue;
            }
            BigDecimal balance = listJson.optBigDecimal("balance", BigDecimal.ZERO);
            balanceMap.put(fundType, balance.divide(BigDecimal.valueOf(100)));
        }
        return balanceMap;
    }

    private BigDecimal getFundBalance(Map<String, BigDecimal> balanceMap, TencentFundType fundType) {
        if (CollectionUtils.isEmpty(balanceMap) || fundType == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal balance = balanceMap.get(fundType.getValue());
        return balance == null ? BigDecimal.ZERO : balance;
    }


    private void refundMsgDeal(String content, String roomConversationId, String senderName, String guid, String ip) {
        content = MsgMatcherUtil.normalizeAccountRefundOrder(content);
        List<Map<String, String>> result = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        Pattern pattern = Pattern.compile("账户ID(\\：|\\:){1}(\\d+)\\s*退款金额(\\：|\\:){1}((\\d|\\.)*)(\\s*备注(\\：|\\:){1}(.*)|)");
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher.group(2));
            map.put("amount", matcher.group(4));
            if (matcher.group(8) != null && matcher.group(8).equals("品牌")) {
                map.put("isBrand", BaseConstant.CASH_TYPE_BRAND);
            } else {
                map.put("isBrand", BaseConstant.CASH_TYPE_NOBRAND);
            }
            result.add(map);
        }
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (CollectionUtils.isEmpty(result)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            if (StringUtils.isBlank(item.get("accountId"))) {
                log.error("账户ID为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
                return;
            }
            if (StringUtils.isBlank(item.get("amount"))) {
                log.error("账户退款金额为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
                return;
            }
        }
        List<String> accountIds = result.stream().map(item -> item.get("accountId")).collect(Collectors.toList());
        try {
            Result<GetCustByGroupIdRespVo> customerResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (customerResult == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(customerResult.getCode())) {
                wxSaasService.sendRoomAtMessage(guid, "账户查询失败，请稍后重试！", roomConversationId, atList, ip);
                return;
            }
            if (customerResult.getData() == null) {
                wxSaasService.sendRoomAtMessage(guid, "退款失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            GetCustByGroupIdRespVo cust = customerResult.getData();
            Long corporateId = cust.getCorporateId();
            Result<List<String>> oceanResult = advertiserAcctFeginService.findExistingAccountIds(accountIds, corporateId);
            Result<List<String>> txResult = txAdvertiserAcctFeginService.findExistingAccountIds(accountIds, corporateId);
            if (oceanResult == null || txResult == null
                    || !ResponseExceptionEnum.SUCCESS.getCode().equals(oceanResult.getCode())
                    || !ResponseExceptionEnum.SUCCESS.getCode().equals(txResult.getCode())
                    || oceanResult.getData() == null || txResult.getData() == null) {
                wxSaasService.sendRoomAtMessage(guid, "账户查询失败，请稍后重试！", roomConversationId, atList, ip);
                return;
            }
            List<Map<String, String>> oceanItems = new ArrayList<>();
            List<Map<String, String>> txItems = new ArrayList<>();
            Set<String> missingAccountIds = new LinkedHashSet<>();
            Set<String> ambiguousAccountIds = new LinkedHashSet<>();
            for (Map<String, String> item : result) {
                String accountId = item.get("accountId");
                boolean ocean = oceanResult.getData().contains(accountId);
                boolean tx = txResult.getData().contains(accountId);
                if (!ocean && !tx) {
                    missingAccountIds.add(accountId);
                    continue;
                }
                if (ocean && tx) {
                    ambiguousAccountIds.add(accountId);
                    continue;
                }
                (ocean ? oceanItems : txItems).add(item);
            }
            if (!missingAccountIds.isEmpty()) {
                wxSaasService.sendRoomAtMessage(guid, "广告账户ID错误，请检查格式后重新发送！", roomConversationId, atList, ip);
                try {
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(corporateId, cust.getResponsOpenUserId(),
                            cust.getCustName(), cust.getGroupName(), new ArrayList<>(missingAccountIds), TransferTypeEnum.REFUND);
                } catch (Exception e) {
                    log.error("退款账户不存在，发送飞书提醒失败，corporateId:{}, accountIds:{}", corporateId, missingAccountIds, e);
                }
            }
            if (!ambiguousAccountIds.isEmpty()) {
                wxSaasService.sendRoomAtMessage(guid, "广告账户同时存在于巨量和腾讯，请联系管理员核实！\n账户ID："
                        + String.join("、", ambiguousAccountIds), roomConversationId, atList, ip);
            }
            if (!missingAccountIds.isEmpty() || !ambiguousAccountIds.isEmpty()) {
                return;
            }
            if (!oceanItems.isEmpty()) {
                oceanrefund(oceanItems, content, roomConversationId, senderName, guid, ip, cust);
            }
            if (!txItems.isEmpty()) {
                txRefundMsgDeal(txItems, content, roomConversationId, senderName, guid, ip, cust);
            }
        } catch (Exception e) {
            log.error("退款账户平台查询失败", e);
            wxSaasService.sendRoomAtMessage(guid, "账户查询失败，请稍后重试！", roomConversationId, atList, ip);
        }
    }

    private void oceanrefund(List<Map<String, String>> result, String content, String roomConversationId, String senderName, String guid, String ip, GetCustByGroupIdRespVo cust) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        List<Long> accountIds = result.stream().map(item -> Long.valueOf(item.get("accountId"))).collect(Collectors.toList());
        if (accountIds.stream().distinct().count() < accountIds.size()) {
            log.error("账户ID重复，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, "账户ID重复，请检查后重新发送！"), roomConversationId, atList, ip);
            return;
        }
        if (accountIds.size() > 20) {
            log.error("账户ID超过20个限制，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, "账户ID超过最大20个限制，请检查后重新发送！"), roomConversationId, atList, ip);
            return;
        }
        try {
            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //客户名称
            String custName = cust.getCustName();
            //公司id
            Long corporateId = cust.getCorporateId();
            //群名称
            String groupName = cust.getGroupName();

            //客户绑定的机器人企微账号
            String custWechatUserId = cust.getWechatUserId();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, "退款失败，当前机器人企微账户与客户绑定的机器人企微账户不符！"), roomConversationId, atList, ip);
                return;
            }
            //通过 账户id 查询 广告账户信息
            Result<Map<String, GetAdvertiserInfoRespVo>> getAdvResult = advertiserAcctFeginService.queryByAdvId(accountIds,cust.getCorporateId(), TransferTypeEnum.REFUND.getType());
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("退款获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = getAdvResult.getData();
            if (CollectionUtils.isEmpty(advInfoMap)) {
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, accountIds, TransferTypeEnum.RECHARGE);
                return;
            }
            //验证广告账户是否存在
            for (Long accountId : accountIds) {
                if (!advInfoMap.containsKey(String.valueOf(accountId))) {
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                    List<Long> acctIdList = new ArrayList<>();
                    acctIdList.add(accountId);
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, acctIdList, TransferTypeEnum.RECHARGE);
                    return;
                }
            }
            //判断钱包id所对应的账户类型是否一致
            GetAdvertiserInfoRespVo advertiserInfoRespVo = advInfoMap.get(String.valueOf(accountIds.get(0)));
            String acctTypeClassName = advertiserInfoRespVo.getAcctTypeClassName();
            String acctTypeName = advertiserInfoRespVo.getAcctTypeName();
            String acctId = advertiserInfoRespVo.getAcctId();
            Long advAgentId = advertiserInfoRespVo.getAgentId();
            String agentName = advertiserInfoRespVo.getAgentName();
            String agentResponId =  advertiserInfoRespVo.getAgentResponId();
            Integer agentType = advertiserInfoRespVo.getAgentType() == null ? AgentType.FIRST_LEVEL_AGENT.getType() : advertiserInfoRespVo.getAgentType();
            List<String> custAndAdvNotMatchList = new ArrayList<>();
            List<String> acctStatusDisableList = new ArrayList<>();
            Boolean isAcctTypeClassNameMatch = true;
            Boolean isAcctTypeMatch = true;
            Boolean isAgentIdMath = true;
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType){
                if (accountIds.size()>1){
                    wxSaasService.sendRoomAtMessage(guid, "暂不支持多账户交易", roomConversationId, atList, ip);
                    return;
                }
            }
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                String accountId = entry.getKey();
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                if (advInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_DISABLE || advInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_TRANSFER) {
                    acctStatusDisableList.add(accountId);
                }
                if (!advInfo.getCustId().equals(cust.getId())) {
                    custAndAdvNotMatchList.add(accountId);
                }
                if (!advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_OCEAN_ID)) {
                    //如果营销平台不是巨量引擎则报不支持充值发送企微消息
                    StringBuilder sb = new StringBuilder();
                    sb.append("账户ID：" + accountId + "\n");
                    if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                        sb.append("所属平台：小红书 \n");
                    } else if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                        sb.append("所属平台：快手 \n");
                    }
                    sb.append("该平台暂不支持自动退款，请联系销售手动处理");
                    wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                    return;
                }
                if (!advInfo.getAcctTypeClassName().equals(acctTypeClassName)) {
                    isAcctTypeClassNameMatch = false;
                }
                if (advInfo.getAgentType() != null && agentType != advInfo.getAgentType()) {
                    isAcctTypeMatch = false;
                }
                if (advAgentId.longValue() != advInfo.getAgentId().longValue()) {
                    isAgentIdMath = false;
                }
            }
            //当前群聊绑定的客户和广告账户所属的客户不一致发送飞书提醒
            if (!CollectionUtils.isEmpty(custAndAdvNotMatchList)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                // 发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, custAndAdvNotMatchList, TransferTypeEnum.RECHARGE);
                return;
            }
            //禁用的广告账户发送飞书提醒
            if (!CollectionUtils.isEmpty(acctStatusDisableList)) {
                StringBuilder sb = new StringBuilder();
                sb.append("该账号（");
                for (String aId : acctStatusDisableList) {
                    sb.append(aId).append(",");
                }
                sb.deleteCharAt(sb.toString().lastIndexOf(","));
                sb.append("）无法通过小助手退款，请联系销售处理");
                //广告账户状态为禁用
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同账户类型
            if (!isAcctTypeClassNameMatch) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【退款失败】").append("\n");
                sb.append("失败原因：").append("账户类型不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("账户分类：").append(entry.getValue().getAcctTypeClassName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同的代理商类型
            if (!isAcctTypeMatch) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【退款失败】").append("\n");
                sb.append("失败原因：").append("账户所属代理商不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商类型：").append(AgentType.getName(entry.getValue().getAgentType()).getName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同的代理商
            if (!isAgentIdMath) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【退款失败】").append("\n");
                sb.append("失败原因：").append("账户代理商不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商：").append(entry.getValue().getAgentName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                List<String> advIds = accountIds.stream().map(accountId -> String.valueOf(accountId)).collect(Collectors.toList());
                Result<Map<String,Long>>  tranStatusCountResult =transRecordOceanNewSecondaryFeignService.getTranStatusCount(advIds);
                if (!tranStatusCountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取交易中的数量异常：code:{},message:{}", tranStatusCountResult.getCode(), tranStatusCountResult.getMsg());
                    return;
                }
                Map<String,Long>  tranStatusCountMap =tranStatusCountResult.getData();
                if(!CollectionUtils.isEmpty(tranStatusCountMap)) {
                    Boolean isTranningstatus = false;
                    List<String> hasTranningstatusList = new ArrayList<>();
                    for (String accountId : advIds) {
                        if (tranStatusCountMap.get(accountId) > 0L) {
                            isTranningstatus = true;
                            hasTranningstatusList.add(accountId);
                        }
                    }
                    //如果存在交易中的充值单则发送飞书消息
                    if (isTranningstatus) {
                        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                        feishuMessageTemplateUtil.sendHasTranningStatuRecordMsg(corporateId, responsOpenUserId, custName, groupName, hasTranningstatusList);
                        return;
                    }
                }
            }
            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            Map<String, String> remitterIsBrandMap = new HashMap<>();
            for (Map<String, String> k : result) {
                remitterDetailMap.put(k.get("accountId"), new BigDecimal(k.get("amount")));
                if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_NOBRAND)) {
                    remitterDetailMap.put(k.get("accountId") + "_noBrand", new BigDecimal(k.get("amount")));
                    remitterDetailMap.put(k.get("accountId") + "_brand", BigDecimal.ZERO);
                } else {
                    remitterDetailMap.put(k.get("accountId") + "_brand", new BigDecimal(k.get("amount")));
                    remitterDetailMap.put(k.get("accountId") + "_noBrand", BigDecimal.ZERO);
                }
                remitterIsBrandMap.put(k.get("accountId"), k.get("isBrand"));
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }
            String authOwner = null;
            String agentGroupId = null;
            Result<Map<String, List<GetAdvRechargeRespVo>>> getAdvRechagreListResult =null;
            if (agentType == null || (agentType != null && AgentType.FIRST_LEVEL_AGENT.getType() == agentType)) {
                String agentTypeOcean = null;
                if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                        || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                } else if (acctTypeClassName.equals("巨量千川")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
                } else {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                }
                //通过代理商 +授权类型 获取授权信息
                Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(advAgentId, agentTypeOcean);
                if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取授权信息失败，code:{},msg:{}", adAuthInfoResult.getCode(), adAuthInfoResult.getMsg());
                    return;
                }
                if (CollectionUtils.isEmpty(adAuthInfoResult.getData())) {
                    log.error("获取授权信息为空,agentId:{},agentType:{}", advAgentId, agentTypeOcean);
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                    return;
                }
                List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();
                authOwner = authInfoList.get(0).getAccountOwnerId();
                String accessTokenKey = null;
                switch (acctTypeClassName) {
                    case "巨量广告":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "信息流":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "本地推":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "巨量千川":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "巨量星图":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    default:
                        log.info("账户分类：{} 不支持充值", acctTypeName);
                        break;
                }
                if (!redisUtils.exists(accessTokenKey)) {
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                    // AD/千川token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                            cust.getResponsOpenUserId(), acctTypeName, TransferTypeEnum.REFUND);
                    return;
                }
                String accessToken = redisUtils.hget(accessTokenKey, "accessToken");
                //判断广告账户是否封停
                if (acctTypeClassName.equals("巨量千川") || acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流") || acctTypeClassName.equals("本地推")) {
                    List<GetAdvAcctInfoRespVo> advAcctInfos = oceanAdApiAbstractServiceImpl.getAccountInfo(accessToken, accountIds, cust.getCorporateId(),
                            responsOpenUserId, groupName, cust.getCustName(), TransferTypeEnum.REFUND, 1);
                    if (CollectionUtils.isEmpty(advAcctInfos)) {
                        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                        return;
                    }
                    for (GetAdvAcctInfoRespVo getAdvAcctInfoRespVo : advAcctInfos) {
                        if (getAdvAcctInfoRespVo.getStatus().equals("STATUS_LIMIT")) {
                            String msg = "\n 账户ID： " + getAdvAcctInfoRespVo.getAccountId() + "\n  该账号已封停 \n";
                            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                            return;
                        }
                    }
                } else if (acctTypeClassName.equals("巨量星图")) {
                    List<GetAdvAcctInfoRespVo> advAcctInfos = oceanStarService.getAccountInfo(accessToken, accountIds, cust.getCorporateId(),
                            responsOpenUserId, groupName, cust.getCustName(), TransferTypeEnum.REFUND, 1);
                    if (CollectionUtils.isEmpty(advAcctInfos)) {
                        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                        return;
                    }
                    for (GetAdvAcctInfoRespVo getAdvAcctInfoRespVo : advAcctInfos) {
                        if (getAdvAcctInfoRespVo.getStatus().equals("FROZEN")) {
                            String msg = "\n 账户ID： " + getAdvAcctInfoRespVo.getAccountId() + "\n  该账号已封停 \n";
                            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                            return;
                        }
                    }
                }
                List<Long> targetAccountIdList = new ArrayList<>();
                targetAccountIdList.add(Long.parseLong(acctId));
                //查询最大可转余额
                List<QueryCanTransferResultBean> queryCanTransferResult = oceanTransferService.queryCanTransferBlance(accessToken, Long.parseLong(acctId), Long.parseLong(acctId), accountIds, BaseConstant.TRANSFER_DIRECTION_OUT,
                        1, groupName, custName, corporateId, responsOpenUserId, TransferTypeEnum.REFUND, roomConversationId, guid, atList, ip);
                if (CollectionUtils.isEmpty(queryCanTransferResult)) {
                    return;
                }

                //检查最大可转余额
                List<Map<String, Object>> targetAccountList = new ArrayList<>();
                Map<String, BigDecimal> payeeDetailMap = new HashMap<>();
                payeeDetailMap.put(acctId, totalTranAmount);
                Map<String, String> payeeIsBrandMap = new HashMap<>();
                boolean flag = oceanTransferService.checkTransferAmount(queryCanTransferResult, remitterIsBrandMap, remitterDetailMap, payeeIsBrandMap, payeeDetailMap, roomConversationId, guid, atList, corporateId, groupName, custName, targetAccountList, TransferTypeEnum.REFUND, responsOpenUserId, ip,null);
                if (!flag) {
                    return;
                }

                getAdvRechagreListResult = transRecordFeginService.queryAdvRechagreList(accountIds, advAgentId);
                if (!getAdvRechagreListResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取广告充值记录失败，code:{},msg:{}", getAdvRechagreListResult.getCode(), getAdvRechagreListResult.getMsg());
                    return;
                }
            }else{
                Result<AgentGroupInfoRespVo> agentGroupInfoResult = agentGroupInfoFeginService.getByAgentId(advAgentId,"WECHAT_MESSAGE");
                if (!agentGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("二代交易获取代理商绑定群失败，code:{},msg:{}", agentGroupInfoResult.getCode(), agentGroupInfoResult.getMsg());
                    return;
                }
                AgentGroupInfoRespVo agentGroupInfo = agentGroupInfoResult.getData();
                if(agentGroupInfo!=null) {
                    agentGroupId = agentGroupInfo.getGroupId();
                }
                if(StringUtils.isBlank(agentGroupId)&&!StringUtils.isBlank(agentResponId)){
                    //发送代理商未绑定群聊提醒
                    feishuMessageTemplateUtil.sendAgentNotBindGroupMsg(cust.getCorporateId(),
                            agentResponId, agentName);
                }
                getAdvRechagreListResult = transRecordOceanNewSecondaryFeignService.queryAdvRechagreList(accountIds, advAgentId);
                if (!getAdvRechagreListResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取广告充值记录失败，code:{},msg:{}", getAdvRechagreListResult.getCode(), getAdvRechagreListResult.getMsg());
                    return;
                }
            }
            Map<String, List<GetAdvRechargeRespVo>> rechargeMap = getAdvRechagreListResult.getData();
            if (CollectionUtils.isEmpty(rechargeMap)){
                String aId = "";
                for (Long accountId : accountIds){
                    aId = aId + accountId +",";
                }
                aId = aId.substring(0,aId.length()-1);
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), aId, cust.getGroupName(), TransferTypeEnum.REFUND);
                return;
            }
            //判断是否都找到退款充值返点
            List<String> aids=new ArrayList<>();
            for (Long accountId : accountIds){
                if(!rechargeMap.containsKey(accountId.toString())){
                    aids.add(String.valueOf(accountId));
                }
            }
            if(!CollectionUtils.isEmpty(aids)){
                String aId = "";
                for (String i:aids){
                    aId = aId + i +",";
                }
                aId = aId.substring(0,aId.length()-1);
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), aId, cust.getGroupName(), TransferTypeEnum.REFUND);
                return;
            }
            //判断打款记录客户和当前广告账户可以是否一致（广告账户更换客户）
            List<String> custIds = rechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustId).distinct().collect(Collectors.toList());
            if (custIds.size() != 1 || !ObjectUtil.equal(cust.getId(), custIds.get(0))) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "所属客户不一致提醒", "系统查询到历史充值单所属客户和退款账户的所属客户不一致，请确认该账户是否更换过所属客户，且进行手动退款后进行补录");
                return;
            }

            //校验资金账户是否被删
            List<String> customerReserveIds = rechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Result<List<String>> effectiveIdResult = customerReserveFeignService.queryEffectiveIds(customerReserveIds);
            if (!effectiveIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                log.error("获取有效资金账户失败，code:{},msg:{}", effectiveIdResult.getCode(), effectiveIdResult.getMsg());
                return;
            }
            if (effectiveIdResult.getData().size() != customerReserveIds.size()) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "退款账户资金账户被删除提醒", "系统未查询到该账户资金账户，请确认该账户资金账户是否删除");
                return;
            }

            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.REFUND.getType());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("agentId", advAgentId);
            transferMap.put("agentName", agentName);
            transferMap.put("acctTypeName", acctTypeName);
            transferMap.put("acctTypeClassName", acctTypeClassName);
            transferMap.put("acctId", Long.parseLong(acctId));
            transferMap.put("accountIds", accountIds);
            transferMap.put("authOwner", authOwner);
            transferMap.put("optType","0");
            transferMap.put("agentType",agentType);
            transferMap.put("agentGroupId",agentGroupId);
            BigDecimal totalRebateAmount = new BigDecimal(0);
            StringBuilder sb = new StringBuilder("\n");
            sb.append("交易类型：退款申请 \n");
            sb.append("平台名称：巨量引擎 -").append(acctTypeClassName).append("\n");
            sb.append("\n");
            sb.append("待退账户组").append("\n");
            List<Map<String, Object>> transRecordList = new ArrayList<>();

            transferMap.put("rechargeList", rechargeMap);
            int i = 0;
            for (Map.Entry<String, List<GetAdvRechargeRespVo>> entry : rechargeMap.entrySet()) {
                String accountId = entry.getKey();
                GetAdvertiserInfoRespVo advInfo = advInfoMap.get(accountId);
                List<GetAdvRechargeRespVo> advRechargeList = entry.getValue();
                BigDecimal acctCoindb = remitterDetailMap.get(accountId);
                String isBrand = remitterIsBrandMap.get(accountId);
                BigDecimal rechargeTotalAmount = new BigDecimal(0);
                for (GetAdvRechargeRespVo respVo : advRechargeList) {
                    rechargeTotalAmount = rechargeTotalAmount.add(respVo.getAmount());
                }
                if (acctCoindb.compareTo(rechargeTotalAmount) > 0) {
                    log.error(" 转账转账金额大于广告账户充值记录总金额，转账总金额：{}，充值记录总金额：{}", acctCoindb, rechargeTotalAmount);
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), accountId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                BigDecimal transferOutAmount = acctCoindb;
                List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                for (GetAdvRechargeRespVo respVo : advRechargeList) {
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                        continue;
                    } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                        //可转金额 = 返点前金额 - 已退总金额
                        BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                        if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                            continue;
                        }
                        // 如果转出金额大于可转金额
                        if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                            transferOutDetailMap.put("amount", canRefundAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("businessType", respVo.getBusinessType());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("tranTime", respVo.getTranTime());
                            transferOutDetailMap.put("agentRebatePolicy",respVo.getAgentRebatePolicy());
                            transferOutDetailMap.put("agentRebateTypeName",respVo.getAgentRebateTypeName());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            continue;
                        } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                            // 如果转出金额小于等于可转金额
                            transferOutDetailMap.put("amount", transferOutAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("businessType", respVo.getBusinessType());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("tranTime", respVo.getTranTime());
                            transferOutDetailMap.put("agentRebatePolicy",respVo.getAgentRebatePolicy());
                            transferOutDetailMap.put("agentRebateTypeName",respVo.getAgentRebateTypeName());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            break;
                        }
                    } else {
                        log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                        continue;
                    }
                }
                if (transferOutAmount.compareTo(BigDecimal.ZERO) > 0 || CollectionUtils.isEmpty(transferOutRefundDetailList)) {
                    log.error(" 退款未找到充值返点，广告账户id:{}", accountId);
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRefundFailMsg(accountIds, null), roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendRefundGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), advInfo.getAdvertiserId(), cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                if (i > 0) {
                    sb.append("\n");
                }
                sb.append("账户ID：").append(accountId).append("\n");
                sb.append("账户名称: ").append(advInfo.getAdvertiserName()).append("\n");
                sb.append("退款金额：").append(acctCoindb).append("\n");
                Map<String, Object> transefRecord = new HashMap<>();
                String tranId = String.valueOf(IdWorker.getId());
                transefRecord.put("id", tranId);
                transefRecord.put("acctTypeId", advInfo.getAcctTypeId());
                transefRecord.put("acctId", advInfo.getAcctId());
                transefRecord.put("agentId", advInfo.getAgentId());
                transefRecord.put("acctTypeName", advInfo.getAcctTypeName());
                transefRecord.put("acctTypeClassName", advInfo.getAcctTypeClassName());
                transefRecord.put("tranOutAdvName", advInfo.getAdvertiserName());
                transefRecord.put("tranOutAdvId", Long.parseLong(accountId));
                transefRecord.put("custId", advInfo.getCustId());
                transefRecord.put("amount", acctCoindb);
                transefRecord.put("isBrand", isBrand);
                transefRecord.put("tranInAdvId", Long.parseLong(advInfo.getAcctId()));
                transefRecord.put("tranInAdvName", advInfo.getAcctTypeName());

                transefRecord.put("agentId", advInfo.getAgentId());
                transefRecord.put("tranType", TransferTypeEnum.REFUND.getType());
                transefRecord.put("customerReserveId", (String) transferOutRefundDetailList.get(0).get("customerReserveId"));
                BigDecimal transferOutReturnAmount = new BigDecimal(0);
                List<Map<String, Object>> transferOutDetailList = new ArrayList<>();
                for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                    Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                    BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                    BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                    String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                    String tranOutId = (String) transferOutRefundDetailMap.get("id");
                    String transNo = transferOutRefundDetailMap.get("transNo")==null?"":(String) transferOutRefundDetailMap.get("transNo");
                    String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                    String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                    String businessType = transferOutRefundDetailMap.get("businessType") ==null?"":(String) transferOutRefundDetailMap.get("businessType");
                    BigDecimal agentRebatePolicy = transferOutRefundDetailMap.get("agentRebatePolicy") ==null?null:(BigDecimal) transferOutRefundDetailMap.get("agentRebatePolicy");
                    String agentRebateTypeName = transferOutRefundDetailMap.get("agentRebateTypeName") ==null?null:(String) transferOutRefundDetailMap.get("agentRebateTypeName");
                    String custId = (String) transferOutRefundDetailMap.get("custId");
                    Date tranTime = (Date)transferOutRefundDetailMap.get("tranTime");

                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                    if (agentType == null || (agentType != null && AgentType.FIRST_LEVEL_AGENT.getType() == agentType)) {
                        transferOutDetailMap.put("tranOutId", transNo);
                    }else{
                        transferOutDetailMap.put("tranOutId", tranOutId);
                    }
                    transferOutDetailMap.put("rebatePolicy", rebatePolicy);
                    transferOutDetailMap.put("rebateTypeName", rebateTypeName);
                    transferOutDetailMap.put("amount", amount);
                    transferOutDetailMap.put("rebateAmount", pointAmount);
                    transferOutDetailMap.put("customerReserveId", customerReserveId);
                    transferMap.put("customerReserveId", customerReserveId);
                    transferMap.put("customerReserveName", customerReserveName);
                    transferMap.put("businessType", businessType);
                    transferOutDetailMap.put("customerReserveName", customerReserveName);
                    transferOutDetailMap.put("custId", custId);
                    transferOutDetailMap.put("advertiserId", Long.parseLong(accountId));
                    transferOutDetailMap.put("advertiserName", advInfo.getAdvertiserName());
                    transferOutDetailMap.put("systemTagName", advInfo.getSystemTagName());
                    transferOutDetailMap.put("systemTagId", advInfo.getSystemTagId());
                    transferOutDetailMap.put("acctTypeName", advInfo.getAcctTypeName());
                    transferOutDetailMap.put("acctTypeId", advInfo.getAcctTypeId());
                    transferOutDetailMap.put("industryClassName", advInfo.getIndustryTypeName());
                    transferOutDetailMap.put("industryClassId", advInfo.getIndustryTypeId());
                    transferOutDetailMap.put("agentName", advInfo.getAgentName());
                    transferOutDetailMap.put("agentId", advInfo.getAgentId());
                    transferOutDetailMap.put("platformName", advInfo.getPlatformName());
                    transferOutDetailMap.put("tranId", tranId);
                    transferOutDetailMap.put("agentRebatePolicy",agentRebatePolicy);
                    transferOutDetailMap.put("agentRebateTypeName",agentRebateTypeName);
                    transferOutDetailMap.put("tranType", TransferTypeEnum.REFUND.getType());
                    transferOutDetailMap.put("tranTime", DateUtils.dateTimeToStr(tranTime,DateUtils.DATETIME_FORMAT));
                    transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
                    transferOutDetailList.add(transferOutDetailMap);
                }
                sb.append("应退金额：").append(transferOutReturnAmount).append("\n");
                totalRebateAmount = totalRebateAmount.add(transferOutReturnAmount);
                transefRecord.put("rebateAmount", transferOutReturnAmount);
                transefRecord.put("transferDetail", transferOutDetailList);
                transRecordList.add(transefRecord);
                i++;
            }
            sb.append("\n");
            sb.append("- 本组应退总额：").append(totalRebateAmount).append("\n");
            transferMap.put("transferRecordList", transRecordList);
            transferMap.put("totalRebateAmount", totalRebateAmount);
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(advAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            int refoundType = 1;
            Long timestamp = System.currentTimeMillis();
            String batchId = String.valueOf(IdWorker.getId());
            String urlKey = batchId + "_" + refoundType + "_" + timestamp + "_" + agentType + "_" + advAgentId;
            String refundUrl = agentDomain + "/out/wechat/sendRefundMsg.do?key=" + urlKey;
            sb.append("- 确认链接：" + refundUrl + "\n");
            sb.append("若信息有误请重新发送指令\n");
            String key = BaseConstant.WORK_WECHAT_CUST_REFUND_KEY.concat(batchId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "").concat(":").concat(agentType + "").concat(":").concat(advAgentId + "");
            redisUtils.setObjex(key, transferMap, 120);
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("获取转账客户信息异常！{}", ExceptionUtils.getThrowables(e));
        }
    }


    private void rechargeMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid) {
        content = MsgMatcherUtil.normalizeAccountRechargeOrder(content);
        List<Map<String, String>> result = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        Pattern pattern = Pattern.compile("账户ID(\\：|\\:){1}(\\d+)\\s*充值金额(\\：|\\:){1}((\\d|\\.)*)(\\s*备注(\\：|\\:){1}(.*)|)");
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher.group(2));
            map.put("amount", matcher.group(4));
            if (matcher.group(8) != null && matcher.group(8).equals("品牌")) {
                map.put("isBrand", BaseConstant.CASH_TYPE_BRAND);
            } else {
                map.put("isBrand", BaseConstant.CASH_TYPE_NOBRAND);
            }
            result.add(map);
        }

        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (CollectionUtils.isEmpty(result)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            if (StringUtils.isBlank(item.get("accountId"))) {
                log.error("广告账户ID为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
            if (StringUtils.isBlank(item.get("amount"))) {
                log.error("广告账户充值金额为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
        }
        List<String> accountIds = result.stream().map(item -> item.get("accountId")).collect(Collectors.toList());
        try {
            Result<GetCustByGroupIdRespVo> customerResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (customerResult == null || !ResponseExceptionEnum.SUCCESS.getCode().equals(customerResult.getCode())) {
                wxSaasService.sendRoomAtMessage(guid, "账户查询失败，请稍后重试！", roomConversationId, atList, ip);
                return;
            }
            if (customerResult.getData() == null) {
                wxSaasService.sendRoomAtMessage(guid, "充值失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            GetCustByGroupIdRespVo cust = customerResult.getData();
            Long corporateId = cust.getCorporateId();
            Result<List<String>> oceanResult = advertiserAcctFeginService.findExistingAccountIds(accountIds, corporateId);
            Result<List<String>> txResult = txAdvertiserAcctFeginService.findExistingAccountIds(accountIds, corporateId);
            if (oceanResult == null || txResult == null
                    || !ResponseExceptionEnum.SUCCESS.getCode().equals(oceanResult.getCode())
                    || !ResponseExceptionEnum.SUCCESS.getCode().equals(txResult.getCode())
                    || oceanResult.getData() == null || txResult.getData() == null) {
                wxSaasService.sendRoomAtMessage(guid, "账户查询失败，请稍后重试！", roomConversationId, atList, ip);
                return;
            }
            List<Map<String, String>> oceanItems = new ArrayList<>();
            List<Map<String, String>> txItems = new ArrayList<>();
            Set<String> missingAccountIds = new LinkedHashSet<>();
            Set<String> ambiguousAccountIds = new LinkedHashSet<>();
            for (Map<String, String> item : result) {
                String accountId = item.get("accountId");
                boolean ocean = oceanResult.getData().contains(accountId);
                boolean tx = txResult.getData().contains(accountId);
                if (!ocean && !tx) {
                    missingAccountIds.add(accountId);
                    continue;
                }
                if (ocean && tx) {
                    ambiguousAccountIds.add(accountId);
                    continue;
                }
                (ocean ? oceanItems : txItems).add(item);
            }
            if (!missingAccountIds.isEmpty()) {
                wxSaasService.sendRoomAtMessage(guid, "广告账户ID错误，请检查格式后重新发送！", roomConversationId, atList, ip);
                try {
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(corporateId, cust.getResponsOpenUserId(),
                            cust.getCustName(), cust.getGroupName(), new ArrayList<>(missingAccountIds), TransferTypeEnum.RECHARGE);
                } catch (Exception e) {
                    log.error("充值账户不存在，发送飞书提醒失败，corporateId:{}, accountIds:{}", corporateId, missingAccountIds, e);
                }
            }
            if (!ambiguousAccountIds.isEmpty()) {
                wxSaasService.sendRoomAtMessage(guid, "广告账户同时存在于巨量和腾讯，请联系管理员核实！\n账户ID："
                        + String.join("、", ambiguousAccountIds), roomConversationId, atList, ip);
            }
            if (!missingAccountIds.isEmpty() || !ambiguousAccountIds.isEmpty()) {
                return;
            }
            if (!oceanItems.isEmpty()) {
                oceanRechargeMsgDeal(oceanItems, content, roomConversationId, senderName, guid, ip, cust);
            }
            if (!txItems.isEmpty()) {
                txRecharge(txItems, content, roomConversationId, senderName, guid, ip, cust);
            }
        } catch (Exception e) {
            log.error("充值账户平台查询失败", e);
            wxSaasService.sendRoomAtMessage(guid, "账户查询失败，请稍后重试！", roomConversationId, atList, ip);
        }
    }

    private void oceanRechargeMsgDeal(List<Map<String, String>> result, String content, String roomConversationId, String senderName, String guid, String ip, GetCustByGroupIdRespVo cust) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        List<Long> accountIds = result.stream().map(item -> Long.valueOf(item.get("accountId"))).collect(Collectors.toList());
        if (accountIds.stream().distinct().count() < accountIds.size()) {
            log.error("账户Id重复，消息内容：{}", accountIds);
            wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, "广告账户ID重复，请检查后重新发送！"), roomConversationId, atList, ip);
            return;
        }
        if (accountIds.size() > 20) {
            log.error("广告账户Id超过20个限制，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, "广告账户ID超过最大20个限制，请检查后重新发送！"), roomConversationId, atList, ip);
            return;
        }
        try {
            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();
            //客户绑定的机器人企微账号
            String custWechatUserId = cust.getWechatUserId();
            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, "充值失败，当前机器人企微账户与客户绑定的机器人企微账户不符！"), roomConversationId, atList, ip);
                return;
            }
            //通过 账户id 广告账户信息
            Result<Map<String, GetAdvertiserInfoRespVo>> getAdvResult = advertiserAcctFeginService.queryByAdvId(accountIds, cust.getCorporateId(),TransferTypeEnum.RECHARGE.getType());
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = getAdvResult.getData();
            if (CollectionUtils.isEmpty(advInfoMap)) {
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, accountIds, TransferTypeEnum.RECHARGE);
                return;
            }
            for (Long accountId : accountIds) {
                if (advInfoMap.get(String.valueOf(accountId)) == null) {
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                    List<Long> acctIdList = new ArrayList<>();
                    acctIdList.add(accountId);
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, acctIdList, TransferTypeEnum.RECHARGE);
                    return;
                }
            }
            //判断钱包id所对应的账户类型是否一致
            GetAdvertiserInfoRespVo advertiserInfoRespVo = advInfoMap.get(String.valueOf(accountIds.get(0)));
            String acctTypeClassName = advertiserInfoRespVo.getAcctTypeClassName();
            String acctTypeName = advertiserInfoRespVo.getAcctTypeName();
            String acctId = advertiserInfoRespVo.getAcctId();
            Integer agentType = advertiserInfoRespVo.getAgentType() == null ? AgentType.FIRST_LEVEL_AGENT.getType() : advertiserInfoRespVo.getAgentType();
            Long advAgentId = advertiserInfoRespVo.getAgentId();
            String agentName = advertiserInfoRespVo.getAgentName();
            String agentResponId = advertiserInfoRespVo.getAgentResponId();
            List<String> custAndAdvNotMatchList = new ArrayList<>();
            List<String> acctStatusDisableList = new ArrayList<>();
            Boolean isAcctTypeClassNameMatch = true;
            Boolean isAcctTypeMatch = true;
            Boolean isAgentIdMath = true;
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType){
                if (accountIds.size()>1){
                    wxSaasService.sendRoomAtMessage(guid, "暂不支持多账户交易", roomConversationId, atList, ip);
                    return;
                }
            }
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                String accountId = entry.getKey();
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                if (advInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_DISABLE || advInfo.getAcctStatus() == GlobalConstant.ACCT_STATUS_TRANSFER) {
                    acctStatusDisableList.add(accountId);
                }
                if (!advInfo.getCustId().equals(cust.getId())) {
                    custAndAdvNotMatchList.add(accountId);
                }
                if (!advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_OCEAN_ID)) {
                    //如果营销平台不是巨量引擎则报不支持充值发送企微消息
                    StringBuilder sb = new StringBuilder();
                    sb.append("账户ID：" + accountId + "\n");
                    if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
                        sb.append("所属平台：小红书 \n");
                    } else if (advInfo.getPlaftormId().equals(GlobalConstant.PLATFORM_KUAISHOU_ID)) {
                        sb.append("所属平台：快手 \n");
                    }
                    sb.append("该平台暂不支持自动充值，请联系销售手动处理");
                    wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                    return;
                }
                if (!advInfo.getAcctTypeClassName().equals(acctTypeClassName)) {
                    isAcctTypeClassNameMatch = false;
                }
                if (advInfo.getAgentType() != null && agentType != advInfo.getAgentType()) {
                    isAcctTypeMatch = false;
                }
                if (advAgentId.longValue() != advInfo.getAgentId().longValue()) {
                    isAgentIdMath = false;
                }
            }
            if (!CollectionUtils.isEmpty(custAndAdvNotMatchList)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                // 发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, custAndAdvNotMatchList, TransferTypeEnum.RECHARGE);
                return;
            }

            //禁用的广告账户发送飞书提醒
            if (!CollectionUtils.isEmpty(acctStatusDisableList)) {
                StringBuilder sb = new StringBuilder();
                sb.append("该账号（");
                for (String aId : acctStatusDisableList) {
                    sb.append(aId).append(",");
                }
                sb.deleteCharAt(sb.toString().lastIndexOf(","));
                sb.append("）无法通过小助手充值，请联系销售处理");
                //广告账户状态为禁用
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同账户类型
            if (!isAcctTypeClassNameMatch) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【充值失败】").append("\n");
                sb.append("失败原因：").append("账户类型不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("账户分类：").append(entry.getValue().getAcctTypeClassName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同的代理商类型
            if (!isAcctTypeMatch) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【充值失败】").append("\n");
                sb.append("失败原因：").append("账户所属代理商不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商类型：").append(AgentType.getName(entry.getValue().getAgentType()).getName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            //若存在不同的代理商
            if (!isAgentIdMath) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【充值失败】").append("\n");
                sb.append("失败原因：").append("账户代理商不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商：").append(entry.getValue().getAgentName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            String authOwner = null;
            String agentGroupId = null;
            //若是一级代理商
            if (AgentType.FIRST_LEVEL_AGENT.getType() == agentType) {
                String agentTypeOcean = null;
                if (acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流")
                        || acctTypeClassName.equals("本地推") || acctTypeClassName.equals("巨量星图")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                } else if (acctTypeClassName.equals("巨量千川")) {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
                } else {
                    agentTypeOcean = GlobalConstant.AGENT_TYPE_OCEAN_AD;
                }
                //通过代理商 +授权类型 获取授权信息
                Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(advAgentId, agentTypeOcean);
                if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取授权信息失败，code:{},msg:{}", adAuthInfoResult.getCode(), adAuthInfoResult.getMsg());
                    return;
                }
                if (CollectionUtils.isEmpty(adAuthInfoResult.getData())) {
                    log.error("获取授权信息为空,agentId:{},agentType:{}", advAgentId, agentTypeOcean);
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                    return;
                }
                List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();
                authOwner = authInfoList.get(0).getAccountOwnerId();
                String accessTokenKey = null;
                switch (acctTypeClassName) {
                    case "巨量广告":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "信息流":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "本地推":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "巨量千川":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    case "巨量星图":
                        accessTokenKey = String.format(RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY, advAgentId, authOwner);
                        break;
                    default:
                        log.info("账户分类：{} 不支持充值", acctTypeName);
                        break;
                }

                if (!redisUtils.exists(accessTokenKey)) {
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                    //发送飞书消息 AD/千川token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsg(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                            cust.getResponsOpenUserId(), acctTypeClassName, TransferTypeEnum.RECHARGE);
                    return;
                }
                String accessToken = redisUtils.hget(accessTokenKey, "accessToken");

                //判断广告账户是否封停
                if (acctTypeClassName.equals("巨量千川") || acctTypeClassName.equals("巨量广告") || acctTypeClassName.equals("信息流") || acctTypeClassName.equals("本地推")) {
                    List<GetAdvAcctInfoRespVo> advAcctInfos = oceanAdApiAbstractServiceImpl.getAccountInfo(accessToken, accountIds, cust.getCorporateId(),
                            responsOpenUserId, groupName, cust.getCustName(), TransferTypeEnum.RECHARGE, 1);
                    if (CollectionUtils.isEmpty(advAcctInfos)) {
                        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                        return;
                    }
                    for (GetAdvAcctInfoRespVo getAdvAcctInfoRespVo : advAcctInfos) {
                        if (getAdvAcctInfoRespVo.getStatus().equals("STATUS_LIMIT")) {
                            String msg = "\n 账户ID： " + getAdvAcctInfoRespVo.getAccountId() + "\n  该账号已封停 \n";
                            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                            return;
                        }
                    }
                } else if (acctTypeClassName.equals("巨量星图")) {
                    List<GetAdvAcctInfoRespVo> advAcctInfos = oceanStarService.getAccountInfo(accessToken, accountIds, cust.getCorporateId(),
                            responsOpenUserId, groupName, cust.getCustName(), TransferTypeEnum.RECHARGE, 1);
                    if (CollectionUtils.isEmpty(advAcctInfos)) {
                        wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                        return;
                    }
                    for (GetAdvAcctInfoRespVo getAdvAcctInfoRespVo : advAcctInfos) {
                        if (getAdvAcctInfoRespVo.getStatus().equals("FROZEN")) {
                            String msg = "\n 账户ID： " + getAdvAcctInfoRespVo.getAccountId() + "\n  该账号已封停 \n";
                            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                            return;
                        }
                    }
                }
            }else{
                Result<AgentGroupInfoRespVo> agentGroupInfoResult = agentGroupInfoFeginService.getByAgentId(advAgentId,"WECHAT_MESSAGE");
                if (!agentGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("二代交易获取代理商绑定群失败，code:{},msg:{}", agentGroupInfoResult.getCode(), agentGroupInfoResult.getMsg());
                    return;
                }
                AgentGroupInfoRespVo agentGroupInfo = agentGroupInfoResult.getData();
                if(agentGroupInfo!=null) {
                    agentGroupId = agentGroupInfo.getGroupId();
                }
                if(StringUtils.isBlank(agentGroupId)&&!StringUtils.isBlank(agentResponId)){
                    //发送代理商未绑定群聊提醒
                    feishuMessageTemplateUtil.sendAgentNotBindGroupMsg(cust.getCorporateId(),
                            agentResponId, agentName);
                }
            }

            //广告账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                return;
            }
            if (CollectionUtils.isEmpty(custReserveResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendGetReserveAcctFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.RECHARGE);
                return;
            }

            List<QueryRebateInfoReqVo> queryRebateInfoReqList = new ArrayList<>();
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                //获取广告账户返点
                QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
                queryRebateInfoReqVo.setCustId(advInfo.getCustId());
                queryRebateInfoReqVo.setAcctTypeId(advInfo.getAcctTypeId());
                queryRebateInfoReqVo.setAgentId(advInfo.getAgentId());
                queryRebateInfoReqVo.setSystemTagId(advInfo.getSystemTagId());
                queryRebateInfoReqVo.setFirstIndustryId(advInfo.getFirstIndustryId());
                queryRebateInfoReqVo.setSecondIndustryId(advInfo.getSecondIndustryId());
                queryRebateInfoReqVo.setDistributionModeId(advInfo.getDistributionModeId());
                queryRebateInfoReqVo.setAdvertiserId(Long.parseLong(advInfo.getAdvertiserId()));
                queryRebateInfoReqList.add(queryRebateInfoReqVo);
            }
            Result<Map<String, GetRebateInfoRespVo>> rebateInfoResult = rebateInfoFeginService.getRebateInfo(queryRebateInfoReqList);
            if (!rebateInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取广告账户返点失败，code:{},msg:{}", rebateInfoResult.getCode(), rebateInfoResult.getMsg());
                return;
            }

            if (CollectionUtils.isEmpty(rebateInfoResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息未获取广告账户返点
                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), accountIds);
                return;
            }
            //验证广告账户返点是否存在
            List<Long> getReturnPointFailList = new ArrayList<>();
            for (Long accountId : accountIds) {
                if (rebateInfoResult.getData().get(String.valueOf(accountId)) == null) {
                    //发送飞书消息未获取广告账户返点
                    getReturnPointFailList.add(accountId);
                }
            }
            //查询到多个账户未获取到返点则一起发送飞书消息
            if (!CollectionUtils.isEmpty(getReturnPointFailList)) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), getReturnPointFailList);
                return;
            }
            Map<String, GetRebateInfoRespVo> rebateInfoMap = rebateInfoResult.getData();
            //获取域名
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(advAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            Map<String, String> sendAdvMap = new HashMap<>();
            Map<String, String> advBrandMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            BigDecimal brandAmount = new BigDecimal(0);
            BigDecimal noBrandAmount = new BigDecimal(0);
            for (Map<String, String> k : result) {
                sendAdvMap.put(k.get("accountId"), k.get("amount"));
                advBrandMap.put(k.get("accountId"), k.get("isBrand"));
                if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_NOBRAND)) {
                    noBrandAmount = noBrandAmount.add(new BigDecimal(k.get("amount")));
                } else if (k.get("isBrand").equals(BaseConstant.CASH_TYPE_BRAND)) {
                    brandAmount = brandAmount.add(new BigDecimal(k.get("amount")));
                }
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }
            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("brandAmount", brandAmount);
            transferMap.put("noBrandAmount", noBrandAmount);
            transferMap.put("authOwner", authOwner);
            transferMap.put("agentId", advAgentId);
            transferMap.put("agentName", agentName);
            transferMap.put("acctTypeName", acctTypeName);
            transferMap.put("acctId", Long.parseLong(acctId));
            transferMap.put("acctTypeClassName", acctTypeClassName);
            transferMap.put("accountIds", accountIds);
            transferMap.put("agentType", agentType);
            transferMap.put("agentGroupId", agentGroupId);
            StringBuilder rechargeMsg = new StringBuilder("\n");
            rechargeMsg.append("交易类型：充值申请 \n");
            rechargeMsg.append("平台名称：巨量引擎-").append(acctTypeClassName).append("\n");
            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            String batchId = String.valueOf(IdWorker.getId());
            Map<String,Object> keyMap = new HashMap<>();
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                Map<String,String> reserveMap =new HashMap<>();
                Long timestamp = System.currentTimeMillis();
                String urlKey = batchId.concat("_").concat(custReserve.getId() + "").concat("_").concat(timestamp + "").concat("_").concat(agentType + "").concat("_").concat(advAgentId + "");
                String redisKey = BaseConstant.WORK_WECHAT_CUST_RECHARGE_KEY.concat(batchId).concat(":").concat(custReserve.getId() + "").concat(":").concat(timestamp + "").concat(":").concat(agentType + "").concat(":").concat(advAgentId + "");
                reserveMap.put("urlKey",urlKey);
                reserveMap.put("redisKey",redisKey);
                keyMap.put(custReserve.getBusinessType(),reserveMap);
            }
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                if (custReserve.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                    rechargeMsg.append("\n");
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    for (Long accountId : accountIds) {
                        Map<String, Object> transferRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        GetAdvertiserInfoRespVo advInfo = advInfoMap.get(String.valueOf(accountId));
                        GetRebateInfoRespVo rebateInfo = rebateInfoMap.get(String.valueOf(accountId));
                        BigDecimal acctCoinDb = new BigDecimal(sendAdvMap.get(String.valueOf(accountId)));
                        rechargeMsg.append("账户ID：").append(accountId).append("\n");
                        rechargeMsg.append("账户名称：").append(advInfo.getAdvertiserName()).append("\n");
                        rechargeMsg.append("充值金额：").append(acctCoinDb).append("\n");
                        rechargeMsg.append("返点比例：" + rebateInfo.getPublicPolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPublicPolicy(), acctCoinDb);
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        rechargeMsg.append("\n");
                        String tranId = String.valueOf(IdWorker.getId());
                        transferRecord.put("id", tranId);
                        transferRecord.put("acctTypeId", advInfo.getAcctTypeId());
                        transferRecord.put("acctTypeName", advInfo.getAcctTypeName());
                        transferRecord.put("acctId", advInfo.getAcctId());
                        transferRecord.put("acctTypeClassName", advInfo.getAcctTypeClassName());
                        transferRecord.put("tranOutAdvName", advInfo.getAcctTypeName());
                        transferRecord.put("tranOutAdvId", Long.parseLong(advInfo.getAcctId()));
                        transferRecord.put("custId", advInfo.getCustId());
                        transferRecord.put("amount", acctCoinDb);
                        transferRecord.put("tranInAdvId", accountId);
                        transferRecord.put("tranInAdvName", advInfo.getAdvertiserName());
                        transferRecord.put("agentId", advInfo.getAgentId());

                        transferRecord.put("rebateAmount", rebateAmount);
                        transferRecord.put("isBrand", advBrandMap.get(String.valueOf(accountId)));
                        transferRecord.put("customerReserveId", custReserve.getId());
                        transferRecord.put("agentDomain", agentDomain);
                        transferRecord.put("rebatePolicy", rebateInfo.getPublicPolicy());
                        transferRecord.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("custId", advInfo.getCustId());
                        transferDetailMap.put("advertiserId", accountId);
                        transferDetailMap.put("advertiserName", advInfo.getAdvertiserName());
                        transferDetailMap.put("systemTagName", advInfo.getSystemTagName());
                        transferDetailMap.put("systemTagId", advInfo.getSystemTagId());
                        transferDetailMap.put("acctTypeName", advInfo.getAcctTypeName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", advInfo.getAgentName());
                        transferDetailMap.put("agentId", advInfo.getAgentId());
                        transferDetailMap.put("platformName", "巨量引擎");
                        transferDetailMap.put("amount", acctCoinDb);
                        transferDetailMap.put("acctTypeId", advInfo.getAcctTypeId());
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("industryClassName", rebateInfo.getIndustryTypeName());
                        transferDetailMap.put("industryClassId", rebateInfo.getIndustryTypeId());
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebatePolicy", rebateInfo.getPublicPolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferDetailMap.put("afterPolicy",rebateInfo.getPublicAfter());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        transferRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transferRecord);
                    }
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    rechargeMsg.append("- 本组应付总额：" + totalRebateAmount + " \n");
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("customerReserveName", custReserve.getName());
                    transferMap.put("businessType", custReserve.getBusinessType());
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap= (Map<String,String>)keyMap.get("BUSINESS_TO_BUSINESS");
                    if(keyMap.containsKey("BUSINESS_TO_CONSUMER")){
                        Map<String,String> consumerMap= (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                        transferMap.put("redisKey",consumerMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/sendRechargeMsg.do?key=" + urlKey;
                    rechargeMsg.append("- 确认链接：" + rechargeUrl + "\n");
                    rechargeMsg.append("若信息有误请重新发送指令").append("\n");
                } else if (custReserve.getBusinessType().equals("BUSINESS_TO_CONSUMER")) {
                    rechargeMsg.append("\n");
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    for (Long accountId : accountIds) {
                        Map<String, Object> transferRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        GetAdvertiserInfoRespVo advInfo = advInfoMap.get(String.valueOf(accountId));
                        GetRebateInfoRespVo rebateInfo = rebateInfoMap.get(String.valueOf(accountId));
                        BigDecimal acctCoinDb = new BigDecimal(sendAdvMap.get(String.valueOf(accountId)));
                        rechargeMsg.append("账户ID：").append(accountId).append("\n");
                        rechargeMsg.append("账户名称：").append(advInfo.getAdvertiserName()).append("\n");
                        rechargeMsg.append("充值金额：").append(acctCoinDb).append("\n");
                        rechargeMsg.append("返点比例：" + rebateInfo.getPrivatePolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPrivatePolicy(), acctCoinDb);
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        rechargeMsg.append("\n");
                        String tranId = String.valueOf(IdWorker.getId());
                        transferRecord.put("id", tranId);
                        transferRecord.put("acctTypeId", advInfo.getAcctTypeId());
                        transferRecord.put("acctTypeName", advInfo.getAcctTypeName());
                        transferRecord.put("acctId", advInfo.getAcctId());
                        transferRecord.put("acctTypeClassName", advInfo.getAcctTypeClassName());
                        transferRecord.put("tranOutAdvName", advInfo.getAcctTypeName());
                        transferRecord.put("tranOutAdvId", Long.parseLong(advInfo.getAcctId()));
                        transferRecord.put("custId", advInfo.getCustId());
                        transferRecord.put("amount", acctCoinDb);
                        transferRecord.put("tranInAdvId", accountId);
                        transferRecord.put("tranInAdvName", advInfo.getAdvertiserName());
                        transferRecord.put("agentId", advInfo.getAgentId());
                        transferRecord.put("rebateAmount", rebateAmount);
                        transferRecord.put("isBrand", advBrandMap.get(String.valueOf(accountId)));
                        transferRecord.put("customerReserveId", custReserve.getId());
                        transferRecord.put("agentDomain", agentDomain);
                        transferRecord.put("rebatePolicy", rebateInfo.getPrivatePolicy());
                        transferRecord.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("custId", advInfo.getCustId());
                        transferDetailMap.put("advertiserId", accountId);
                        transferDetailMap.put("advertiserName", advInfo.getAdvertiserName());
                        transferDetailMap.put("systemTagName", advInfo.getSystemTagName());
                        transferDetailMap.put("systemTagId", advInfo.getSystemTagId());
                        transferDetailMap.put("acctTypeName", advInfo.getAcctTypeName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", advInfo.getAgentName());
                        transferDetailMap.put("agentId", advInfo.getAgentId());
                        transferDetailMap.put("platformName", "巨量引擎");
                        transferDetailMap.put("amount", acctCoinDb);
                        transferDetailMap.put("acctTypeId", advInfo.getAcctTypeId());
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("industryClassName", rebateInfo.getIndustryTypeName());
                        transferDetailMap.put("industryClassId", rebateInfo.getIndustryTypeId());
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebatePolicy", rebateInfo.getPrivatePolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferDetailMap.put("afterPolicy",rebateInfo.getPrivateAfter());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        transferRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transferRecord);
                    }
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    rechargeMsg.append("- 本组应付总额：" + totalRebateAmount + " \n");
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("customerReserveName", custReserve.getName());
                    transferMap.put("businessType", custReserve.getBusinessType());
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap= (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                    if(keyMap.containsKey("BUSINESS_TO_BUSINESS")){
                        Map<String,String> businessMap= (Map<String,String>)keyMap.get("BUSINESS_TO_BUSINESS");
                        transferMap.put("redisKey",businessMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/sendRechargeMsg.do?key=" + urlKey;
                    rechargeMsg.append("- 确认链接：" + rechargeUrl + "\n");
                    rechargeMsg.append("若信息有误请重新发送指令").append("\n");
                }
            }
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, rechargeMsg.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("获取转账客户信息异常！{}", ExceptionUtils.getThrowables(e));
        }
    }

    /***
     * 腾讯充值
     * @param content
     * @param roomConversationId
     * @param senderName
     * @param ip
     */

    private void txRecharge(List<Map<String, String>> result, String content, String roomConversationId, String senderName, String guid, String ip, GetCustByGroupIdRespVo cust) {
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        List<Long> accountIds = result.stream().map(item -> Long.valueOf(item.get("accountId"))).collect(Collectors.toList());
        if (accountIds.stream().distinct().count() < accountIds.size()) {
            log.error("账户Id重复，消息内容：{}", accountIds);
            wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, "广告账户ID重复，请检查格式后重新发送！" ), roomConversationId, atList, ip);
            return;
        }
        if (accountIds.size() > 1) {
            log.error("广告账户Id超过20个限制，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, "腾讯广告暂不支持批量充值，请检查后重新发送！"), roomConversationId, atList, ip);
            return;
        }

        for (Map<String, String> item : result) {
            BigDecimal amt = new BigDecimal(item.get("amount"));
            if (amt.compareTo(new BigDecimal(50)) < 0) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, "充值失败，充值金额不可小于50元！"), roomConversationId, atList, ip);
                return;
            }
        }
        try {
            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();
            //客户绑定的机器人企微账号
            String custWechatUserId = cust.getWechatUserId();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, "充值失败，当前机器人企微账户与客户绑定的机器人企微账户不符！"), roomConversationId, atList, ip);
                return;
            }
            //通过 账户id 广告账户信息
            Result<Map<String, GetAdvertiserInfoRespVo>> getAdvResult = txAdvertiserAcctFeginService.queryByAdvId(accountIds, TransferTypeEnum.RECHARGE.getType(),cust.getCorporateId());
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }
            Map<String, GetAdvertiserInfoRespVo> advInfoMap = getAdvResult.getData();
            if (CollectionUtils.isEmpty(advInfoMap)) {
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, accountIds, TransferTypeEnum.RECHARGE);
                return;
            }
            for (Long accountId : accountIds) {
                if (advInfoMap.get(String.valueOf(accountId)) == null) {
                    wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                    List<Long> acctIdList = new ArrayList<>();
                    acctIdList.add(accountId);
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, acctIdList, TransferTypeEnum.RECHARGE);
                    return;
                }
            }
            //判断钱包id所对应的账户类型是否一致
            GetAdvertiserInfoRespVo advertiserInfoRespVo = advInfoMap.get(String.valueOf(accountIds.get(0)));

            Long advAgentId = advertiserInfoRespVo.getAgentId();
            String agentName = advertiserInfoRespVo.getAgentName();
            Integer agentType = advertiserInfoRespVo.getAgentType();
            String agentResponId  = advertiserInfoRespVo.getAgentResponId();
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType){
                if (accountIds.size()>1){
                    wxSaasService.sendRoomAtMessage(guid, "暂不支持多账户交易", roomConversationId, atList, ip);
                    return;
                }
            }
            List<String> custAndAdvNotMatchList = new ArrayList<>();
            Boolean isAgentIdMath = true;
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                String accountId = entry.getKey();
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                if (!advInfo.getCustId().equals(cust.getId())) {
                    custAndAdvNotMatchList.add(accountId);
                }
                if (advAgentId.longValue() != advInfo.getAgentId().longValue()) {
                    isAgentIdMath = false;
                }
            }
            if (!CollectionUtils.isEmpty(custAndAdvNotMatchList)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                // 发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, custAndAdvNotMatchList, TransferTypeEnum.RECHARGE);
                return;
            }
            //禁用的广告账户发送飞书提醒
            //若存在不同的代理商
            if (!isAgentIdMath) {
                StringBuilder sb = new StringBuilder("\n");
                sb.append("【充值失败】").append("\n");
                sb.append("失败原因：").append("账户代理商不一致").append("\n");
                for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                    sb.append("账户ID：").append(entry.getKey()).append("\n");
                    sb.append("代理商：").append(entry.getValue().getAgentName()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                return;
            }
            String agentGroupId =null;
            if(agentType!=null&&AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result<AgentGroupInfoRespVo> agentGroupInfoResult = agentGroupInfoFeginService.getByAgentId(advAgentId,"WECHAT_MESSAGE");
                if (!agentGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("二代交易获取代理商绑定群失败，code:{},msg:{}", agentGroupInfoResult.getCode(), agentGroupInfoResult.getMsg());
                    return;
                }
                AgentGroupInfoRespVo agentGroupInfo = agentGroupInfoResult.getData();
                if(agentGroupInfo!=null) {
                    agentGroupId = agentGroupInfo.getGroupId();
                }
                if(StringUtils.isBlank(agentGroupId)&&!StringUtils.isBlank(agentResponId)){
                    //发送代理商未绑定群聊提醒
                    feishuMessageTemplateUtil.sendAgentNotBindGroupMsg(cust.getCorporateId(),
                            agentResponId, agentName);
                }
            }
            //广告账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                return;
            }
            if (CollectionUtils.isEmpty(custReserveResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendGetReserveAcctFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.RECHARGE);
                return;
            }

            List<QueryRebateInfoReqVo> queryRebateInfoReqList = new ArrayList<>();
            List<String> industryTypeIdList = new ArrayList<>();
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                //获取广告账户返点
                QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
                queryRebateInfoReqVo.setCustId(advInfo.getCustId());
                queryRebateInfoReqVo.setAgentId(advInfo.getAgentId());
                queryRebateInfoReqVo.setSystemTagId(advInfo.getSystemTagId());
                queryRebateInfoReqVo.setIndustryTypeId(advInfo.getIndustryTypeId());
                industryTypeIdList.add(String.valueOf(advInfo.getIndustryTypeId()));
                queryRebateInfoReqList.add(queryRebateInfoReqVo);
            }
            industryTypeIdList = industryTypeIdList.stream().distinct().collect(Collectors.toList());
            Result<Map<String, QueryTxRebateInfoRespVo>> rebateInfoResult = txRebateInfoFeginService.getRebateInfo(queryRebateInfoReqList);
            if (!rebateInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取广告账户返点失败，code:{},msg:{}", rebateInfoResult.getCode(), rebateInfoResult.getMsg());
                return;
            }

            if (CollectionUtils.isEmpty(rebateInfoResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                //发送飞书消息未获取广告账户返点
                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), accountIds);
                return;
            }
            //验证广告账户返点是否存在
            List<Long> getReturnPointFailList = new ArrayList<>();
            for (Map.Entry<String, GetAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                GetAdvertiserInfoRespVo advInfo = entry.getValue();
                if (rebateInfoResult.getData().get(String.valueOf(advInfo.getIndustryTypeId())) == null) {
                    //发送飞书消息未获取广告账户返点
                    getReturnPointFailList.add(Long.parseLong(advInfo.getAdvertiserId()));
                }
            }
            //查询到多个账户未获取到返点则一起发送飞书消息
            if (!CollectionUtils.isEmpty(getReturnPointFailList)) {
                wxSaasService.sendRoomAtMessage(guid, BuildMsgUtil.buildRechargeFailMsg(accountIds, null), roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), getReturnPointFailList);
                return;
            }
            Map<String, QueryTxRebateInfoRespVo> rebateInfoMap = rebateInfoResult.getData();
            //获取域名
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(advAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            //获取代理商配置信息
            Result<List<AgentConfigInfoRespVo>> agentConfigInfoResult = agentConfigInfoFeignService.findPage(advAgentId, "AGENT_ACCT_INFO");
            if (!agentConfigInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigInfoResult.getCode(), agentConfigInfoResult.getMsg());
                return;
            }

            JSONObject agentInfo = new JSONObject(agentConfigInfoResult.getData().get(0).getConfig());
            String acctName = agentInfo.getString("acctName");
            String acctId = agentInfo.getString("acctId");

            Map<String, String> sendAdvMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            for (Map<String, String> k : result) {
                sendAdvMap.put(k.get("accountId"), k.get("amount"));
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }
            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("agentId", advAgentId);
            transferMap.put("agentName", agentName);
            transferMap.put("agentType", agentType);
            transferMap.put("agentGroupId", agentGroupId);
            transferMap.put("acctId", acctId);
            transferMap.put("accountIds", accountIds);
            StringBuilder rechargeMsg = new StringBuilder("\n");
            rechargeMsg.append("交易类型：充值申请 \n");
            rechargeMsg.append("平台名称：腾讯广告").append("\n");
            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            String batchId = String.valueOf(IdWorker.getId());

            Map<String,Object> keyMap = new HashMap<>();
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                Map<String,String> reserveMap =new HashMap<>();
                Long timestamp = System.currentTimeMillis();
                String urlKey = batchId.concat("_").concat(custReserve.getId() + "").concat("_").concat(timestamp + "").concat("_").concat(advAgentId + "");
                String redisKey = BaseConstant.WORK_WECHAT_CUST_TX_RECHARGE_KEY.concat(batchId).concat(":").concat(custReserve.getId() + "").concat(":").concat(timestamp + "").concat(":").concat(advAgentId + "");
                reserveMap.put("urlKey",urlKey);
                reserveMap.put("redisKey",redisKey);
                keyMap.put(custReserve.getBusinessType(),reserveMap);
            }
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                if (custReserve.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                    rechargeMsg.append("\n");
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    for (Long accountId : accountIds) {
                        Map<String, Object> transferRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        GetAdvertiserInfoRespVo advInfo = advInfoMap.get(String.valueOf(accountId));
                        QueryTxRebateInfoRespVo rebateInfo = rebateInfoMap.get(String.valueOf(advInfo.getIndustryTypeId()));
                        BigDecimal acctCoinDb = new BigDecimal(sendAdvMap.get(String.valueOf(accountId)));
                        rechargeMsg.append("账户ID：").append(accountId).append("\n");
                        rechargeMsg.append("账户名称：").append(advInfo.getAdvertiserName()).append("\n");
                        rechargeMsg.append("充值金额：").append(acctCoinDb).append("\n");
                        rechargeMsg.append("返点比例：" + rebateInfo.getPublicPolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeDesc(), rebateInfo.getPublicPolicy(), acctCoinDb);
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        rechargeMsg.append("\n");
                        String tranId = String.valueOf(IdWorker.getId());
                        transferRecord.put("id", tranId);
                        transferRecord.put("acctId", acctId);
                        transferRecord.put("tranOutAdvName", acctName);
                        transferRecord.put("tranOutAdvId", acctId);
                        transferRecord.put("custId", advInfo.getCustId());
                        transferRecord.put("amount", acctCoinDb);
                        transferRecord.put("tranInAdvId", String.valueOf(accountId));
                        transferRecord.put("tranInAdvName", advInfo.getAdvertiserName());
                        transferRecord.put("agentId", advInfo.getAgentId());

                        transferRecord.put("rebateAmount", rebateAmount);
                        transferRecord.put("customerReserveId", custReserve.getId());
                        transferRecord.put("agentDomain", agentDomain);
                        transferRecord.put("rebatePolicy", rebateInfo.getPublicPolicy());
                        transferRecord.put("rebateTypeName", rebateInfo.getRebateTypeDesc());
                        transferRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("custId", advInfo.getCustId());
                        transferDetailMap.put("advertiserId", accountId);
                        transferDetailMap.put("advertiserName", advInfo.getAdvertiserName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", advInfo.getAgentName());
                        transferDetailMap.put("agentId", advInfo.getAgentId());
                        transferDetailMap.put("platformName", "腾讯广告");
                        transferDetailMap.put("amount", acctCoinDb);
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("industryClassName", rebateInfo.getIndustryClassName());
                        transferDetailMap.put("industryClassId", rebateInfo.getIndustryClassId());
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebatePolicy", rebateInfo.getPublicPolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfo.getRebateTypeDesc());
                        transferDetailMap.put("afterPolicy",rebateInfo.getPublicAfter());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        transferRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transferRecord);
                    }
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    rechargeMsg.append("- 本组应付总额：" + totalRebateAmount + " \n");
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("customerReserveName", custReserve.getName());
                    transferMap.put("businessType", custReserve.getBusinessType());
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap =    (Map<String,String>)keyMap.get("BUSINESS_TO_BUSINESS");
                    if(keyMap.containsKey("BUSINESS_TO_CONSUMER")){
                        Map<String,String> consumerMap =    (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                        transferMap.put("redisKey",consumerMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/sendTxRechargeMsg?key=" + urlKey;
                    rechargeMsg.append("- 确认链接：" + rechargeUrl + "\n");
                    rechargeMsg.append("若信息有误请重新发送指令").append("\n");
                } else if (custReserve.getBusinessType().equals("BUSINESS_TO_CONSUMER")) {
                    rechargeMsg.append("\n");
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    for (Long accountId : accountIds) {
                        Map<String, Object> transferRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        GetAdvertiserInfoRespVo advInfo = advInfoMap.get(String.valueOf(accountId));
                        QueryTxRebateInfoRespVo rebateInfo = rebateInfoMap.get(String.valueOf(advInfo.getIndustryTypeId()));
                        BigDecimal acctCoinDb = new BigDecimal(sendAdvMap.get(String.valueOf(accountId)));
                        rechargeMsg.append("账户ID：").append(accountId).append("\n");
                        rechargeMsg.append("账户名称：").append(advInfo.getAdvertiserName()).append("\n");
                        rechargeMsg.append("充值金额：").append(acctCoinDb).append("\n");
                        rechargeMsg.append("返点比例：" + rebateInfo.getPrivatePolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeDesc(), rebateInfo.getPrivatePolicy(), acctCoinDb);
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        rechargeMsg.append("\n");
                        String tranId = String.valueOf(IdWorker.getId());
                        transferRecord.put("id", tranId);
                        transferRecord.put("acctId", acctId);
                        transferRecord.put("tranOutAdvName", acctName);
                        transferRecord.put("tranOutAdvId", acctId);

                        transferRecord.put("custId", advInfo.getCustId());
                        transferRecord.put("amount", acctCoinDb);
                        transferRecord.put("tranInAdvId", String.valueOf(accountId));
                        transferRecord.put("tranInAdvName", advInfo.getAdvertiserName());
                        transferRecord.put("agentId", advInfo.getAgentId());
                        transferRecord.put("rebateAmount", rebateAmount);
                        transferRecord.put("customerReserveId", custReserve.getId());
                        transferRecord.put("agentDomain", agentDomain);
                        transferRecord.put("rebatePolicy", rebateInfo.getPrivatePolicy());
                        transferRecord.put("rebateTypeName", rebateInfo.getRebateTypeDesc());
                        transferRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("custId", advInfo.getCustId());
                        transferDetailMap.put("advertiserId", accountId);
                        transferDetailMap.put("advertiserName", advInfo.getAdvertiserName());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("agentName", advInfo.getAgentName());
                        transferDetailMap.put("agentId", advInfo.getAgentId());
                        transferDetailMap.put("platformName", "腾讯广告");
                        transferDetailMap.put("amount", acctCoinDb);
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("industryClassName", rebateInfo.getIndustryClassName());
                        transferDetailMap.put("industryClassId", rebateInfo.getIndustryClassId());
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebatePolicy", rebateInfo.getPrivatePolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfo.getRebateTypeDesc());
                        transferDetailMap.put("afterPolicy",rebateInfo.getPrivateAfter());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        transferRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transferRecord);
                    }
                    rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                    rechargeMsg.append("- 本组应付总额：" + totalRebateAmount + " \n");
                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("customerReserveName", custReserve.getName());
                    transferMap.put("businessType", custReserve.getBusinessType());
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap =    (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                    if(keyMap.containsKey("BUSINESS_TO_BUSINESS")) {
                        Map<String, String> businessMap = (Map<String, String>) keyMap.get("BUSINESS_TO_BUSINESS");
                        transferMap.put("redisKey",businessMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 120);
                    String rechargeUrl = agentDomain + "/out/wechat/sendTxRechargeMsg?key=" + urlKey;
                    rechargeMsg.append("- 确认链接：" + rechargeUrl + "\n");
                    rechargeMsg.append("若信息有误请重新发送指令").append("\n");
                }
            }
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, rechargeMsg.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("获取转账客户信息异常！{}", ExceptionUtils.getThrowables(e));
        }
    }

    public void addWechatRoom(String accountId, String roomName, String roomConversationId, String guid, String ip) {
        try {
            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo = new AddCustomerGroupInfoReqVo();
            addCustomerGroupInfoReqVo.setCustId(accountId);
            addCustomerGroupInfoReqVo.setWechatUserId(wechatUserId);
            addCustomerGroupInfoReqVo.setGroupName(roomName);
            addCustomerGroupInfoReqVo.setGuid(guid);
            addCustomerGroupInfoReqVo.setMessagePlatformCode(BaseConstant.MESSAGE_PLATFORM_WECHAT);
            addCustomerGroupInfoReqVo.setGroupId(roomConversationId);
            Result<String> custGroupResult = customerGroupInfoFeignService.insert(addCustomerGroupInfoReqVo);
            if (custGroupResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.info("更新客户关联群成功！");
                String txtContext = "创建客户与企业微信群关联成功！";
                wxSaasService.sendTextMessage(guid, txtContext, roomConversationId, ip);
                // 获取客户信息,当客户标签为小红书时,判断客户绑定群提醒是否开启,如果开启发送推送内容
                Result<GetCustByGroupIdRespVo> getCustByGroupIdRespVoResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
                if (getCustByGroupIdRespVoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    if (!CollectionUtils.isEmpty(getCustByGroupIdRespVoResult.getData().getTags()) && getCustByGroupIdRespVoResult.getData().getTags().contains("2")){
                        Result<QueryXhsGroupMessageRespVo> queryXhsGroupMessageRespVoResult = xhsGroupMessageFeignService.queryXhsGroupMessage(getCustByGroupIdRespVoResult.getData().getCorporateId(), 1,null);
                        if (queryXhsGroupMessageRespVoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && queryXhsGroupMessageRespVoResult.getData() !=null && queryXhsGroupMessageRespVoResult.getData().getIsOpen().equals(1)) {
                            log.debug("更新客户关联群成功！");
                            wxSaasService.sendTextMessage(guid, queryXhsGroupMessageRespVoResult.getData().getContent(), roomConversationId, ip);
                        }
                    }
                } else {
                    log.error("获取客户信息异常！群id{}", roomConversationId);
                }

            }
        } catch (Exception e) {
            log.error("添加企业微信群异常！{}", ExceptionUtils.getThrowables(e));
        }
    }


    public void addAgentWechatRoom(Long agentId, String roomName, String roomConversationId, String guid, String ip) {
        try {
            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            AddAgentGroupInfoReqVo addAgentGroupInfoReqVo = new AddAgentGroupInfoReqVo();
            addAgentGroupInfoReqVo.setAgentId(agentId);
            addAgentGroupInfoReqVo.setWechatUserId(wechatUserId);
            addAgentGroupInfoReqVo.setGroupName(roomName);
            addAgentGroupInfoReqVo.setGuid(guid);
            addAgentGroupInfoReqVo.setMessagePlatformCode(BaseConstant.MESSAGE_PLATFORM_WECHAT);
            addAgentGroupInfoReqVo.setGroupId(roomConversationId);
            Result<String> custGroupResult = agentGroupInfoFeginService.insert(addAgentGroupInfoReqVo);
            if (custGroupResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.info("更新客户关联群成功！");
                String txtContext = "创建代理商与企业微信群关联成功！";
                wxSaasService.sendTextMessage(guid, txtContext, roomConversationId, ip);
            } else {
                String txtContext = "创建代理商与企业微信群关联失败，请重试！";
                wxSaasService.sendTextMessage(guid, txtContext, roomConversationId, ip);
            }
        } catch (Exception e) {
            log.error("添加企业微信群异常！{}", ExceptionUtils.getThrowables(e));
        }
    }

    public void addXhsWechatRoom(String accountId, String roomName, String roomConversationId, String guid, String ip, String wechatUserId) {
        try {
            AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo = new AddCustomerGroupInfoReqVo();
            addCustomerGroupInfoReqVo.setCustId(accountId);
            addCustomerGroupInfoReqVo.setWechatUserId(wechatUserId);
            addCustomerGroupInfoReqVo.setGroupName(roomName);
            addCustomerGroupInfoReqVo.setGuid(guid);
            addCustomerGroupInfoReqVo.setMessagePlatformCode(BaseConstant.MESSAGE_PLATFORM_WECHAT);
            addCustomerGroupInfoReqVo.setGroupId(roomConversationId);
            Result<String> custGroupResult = customerGroupInfoFeignService.insert(addCustomerGroupInfoReqVo);
            if (custGroupResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.info("更新客户关联群成功！");
                String txtContext = "创建客户与企业微信群关联成功！";
                wxSaasService.sendTextMessage(guid, txtContext, roomConversationId, ip);
            } else {
                log.info("更新客户关联群失败！");
                wxSaasService.sendTextMessage(guid, custGroupResult.getMsg(), roomConversationId, ip);
            }
        } catch (Exception e) {
            log.error("添加企业微信群异常！{}", ExceptionUtils.getThrowables(e));
        }
    }


    public boolean sendWxMsg(String textContent, String conversationId, String wechatUserId, String guid, String
            type, List<String> atList) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("conversation_id", conversationId);
        paramJson.put("content", textContent);
        //获取代理商对应的xbot机器人配置信息
        Result<QueryWechatXbotRespVo> wechatXbotConfigResult = wechatXbotFeginService.getWechatXbotConfig(null, wechatUserId, null);
        if (wechatXbotConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
            if (wechatXbotConfigResult.getData() != null) {
                QueryWechatXbotRespVo wechatXbotConfig = wechatXbotConfigResult.getData();
                String ip = wechatXbotConfig.getIp();
                // 修复：透传内层发送结果（原丢弃返回值且末尾恒 return false，调用方永远误判失败）
                return wxSaasService.sendTextMessage(guid, textContent, conversationId, ip);
            } else {
                log.error("授权时获取wechatUserId信息为空！wechatUserId:{}", wechatUserId);
            }
        } else {
            log.error("授权时获取代理商配置信息异常！code:{},msg:{}", wechatXbotConfigResult.getCode(), wechatXbotConfigResult.getMsg());
        }
        return false;
    }

    @Override
    public boolean sendTextMsg(String textContent, String conversationId, String ip, String guid, String senderName) {
        if(StringUtils.isBlank(senderName)){
            return wxSaasService.sendTextMessage(guid,textContent,conversationId,ip);
        }else {
            List<String> atList = new ArrayList<String>();
            atList.add(senderName);
            return wxSaasService.sendRoomAtMessage(guid, textContent, conversationId, atList, ip);
        }
    }

    @Override
    public Map<String,Object> cdnC2cUpload(String guid, String path, String ip) {
        log.info("cdnC2cUpload开始执行！path:{}", path);
        path = StringEscapeUtils.unescapeJava(path);
        JSONObject jsonObject = wxSaasService.cdnC2cUpload(guid, path, ip);
        Map<String,Object> map = new HashMap<String,Object>();
        map.put("fileId",jsonObject.getString("file_id"));
        map.put("file_name",jsonObject.getString("file_name"));
        map.put("file_size",jsonObject.getInt("file_size"));
        map.put("file_md5",jsonObject.getString("file_md5"));
        map.put("image_width",jsonObject.getInt("image_width"));
        map.put("image_height",jsonObject.getInt("image_height"));
        map.put("thumb_image_width",jsonObject.getInt("thumb_image_width"));
        map.put("thumb_image_height",jsonObject.getInt("thumb_image_height"));
        map.put("thumb_file_size",jsonObject.getInt("thumb_file_size"));
        map.put("thumb_file_md5",jsonObject.getString("thumb_file_md5"));
        map.put("file_key",jsonObject.getString("file_key"));
        map.put("file_id",jsonObject.getString("file_id"));
        map.put("aes_key",jsonObject.getString("aes_key"));
        return map;
    }


    @Override
    public Map<String,Object> cloudCdnC2cUpload(String guid, String url, String ip) {
        log.info("cdnC2cUpload开始执行！path:{}", url);
        url = StringEscapeUtils.unescapeJava(url);
        JSONObject jsonObject = wxSaasService.cloudCdnC2cUpload(guid, url, ip);
        Map<String,Object> map = new HashMap<String,Object>();
        map.put("fileId",jsonObject.getString("file_id"));
        map.put("file_name",jsonObject.getString("file_name"));
        map.put("file_size",jsonObject.getInt("file_size"));
        map.put("file_md5",jsonObject.getString("file_md5"));
        map.put("image_width",jsonObject.getInt("image_width"));
        map.put("image_height",jsonObject.getInt("image_height"));
        map.put("thumb_image_width",jsonObject.getInt("thumb_image_width"));
        map.put("thumb_image_height",jsonObject.getInt("thumb_image_height"));
        map.put("thumb_file_size",jsonObject.getInt("thumb_file_size"));
        map.put("thumb_file_md5",jsonObject.getString("thumb_file_md5"));
        map.put("file_key",jsonObject.getString("file_key"));
        map.put("file_id",jsonObject.getString("file_id"));
        map.put("aes_key",jsonObject.getString("aes_key"));
        return map;
    }

    @Override
    public boolean sendImage(String guid, String conversationId, String fileId, Integer size, Integer imageWidth, Integer imageHeight, String aesKey, String md5, String ip, String url) {
        return wxSaasService.sendImage(guid, conversationId, fileId, size, imageWidth, imageHeight, aesKey, md5, ip, url);
    }

    @Override
    public Result sendRechargeMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String batchId = key.split("_")[0];
        String fundAccountID = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String agentType = key.split("_")[3];
        String agentId = key.split("_")[4];
        String lockKey = batchId.concat(":").concat(fundAccountID).concat(":").concat(timestamp).concat(":").concat(agentType).concat(":").concat(agentId);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_RECHARGE_KEY.concat(batchId).concat(":").concat(fundAccountID).concat(":").concat(timestamp).concat(":").concat(agentType).concat(":").concat(agentId);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_RECHAGRE_EXCHANGE, RabbitMqConstant.WECHAT_RECHAGRE_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("充值中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    if(transferMap.containsKey("redisKey")){
                        redisUtils.delete((String) transferMap.get("redisKey"));
                    }
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送充值消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    @Override
    public Result sendTxRechargeMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String batchId = key.split("_")[0];
        String fundAccountID = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String agentId = key.split("_")[3];
        String lockKey = batchId.concat(":").concat(fundAccountID).concat(":").concat(timestamp).concat(":").concat(agentId);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_TX_RECHARGE_KEY.concat(batchId).concat(":").concat(fundAccountID).concat(":").concat(timestamp).concat(":").concat(agentId);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_TX_RECHAGRE_EXCHANGE, RabbitMqConstant.WECHAT_TX_RECHAGRE_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("充值中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    if(transferMap.containsKey("redisKey")){
                        redisUtils.delete((String) transferMap.get("redisKey"));
                    }
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送充值消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    @Override
    public Result walletRecharge(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String batchId = key.split("_")[0];
        String fundAccountID = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String lockKey = batchId.concat(":").concat(fundAccountID).concat(":").concat(timestamp);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_WALLET_RECHARGE_KEY.concat(batchId).concat(":").concat(fundAccountID).concat(":").concat(timestamp);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_WALLET_RECHAGRE_EXCHANGE, RabbitMqConstant.WECHAT_WALLET_RECHAGRE_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("充值中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    if(transferMap.containsKey("redisKey")){
                        redisUtils.delete((String) transferMap.get("redisKey"));
                    }
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送充值消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    @Override
    public Result txWalletRecharge(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String batchId = key.split("_")[0];
        String fundAccountID = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String lockKey = batchId.concat(":").concat(fundAccountID).concat(":").concat(timestamp);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_TX_WALLET_RECHARGE_KEY.concat(batchId).concat(":").concat(fundAccountID).concat(":").concat(timestamp);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_TX_WALLET_RECHAGRE_EXCHANGE, RabbitMqConstant.WECHAT_TX_WALLET_RECHAGRE_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("充值中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    if(transferMap.containsKey("redisKey")){
                        redisUtils.delete((String) transferMap.get("redisKey"));
                    }
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送充值消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }

    @Override
    public Result sendRefundMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String accountId = key.split("_")[0];
        String rfType = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String agentType = key.split("_")[3];
        String agentId = key.split("_")[4];
        String lockKey = accountId.concat(":").concat(rfType).concat(":").concat(timestamp).concat(":").concat(agentType).concat(":").concat(agentId);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 7)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_REFUND_KEY.concat(accountId).concat(":")
                        .concat(rfType).concat(":").concat(timestamp).concat(":").concat(agentType).concat(":").concat(agentId);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    //若是一级代理商则发送一级代理商对应消息队列
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_REFUND_EXCHANGE, RabbitMqConstant.WECHAT_REFUND_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);

                    r.setMsg("退款中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送退款消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    @Override
    public Result sendTxRefundMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String accountId = key.split("_")[0];
        String rfType = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String agentId = key.split("_")[3];
        String lockKey = accountId.concat(":").concat(rfType).concat(":").concat(timestamp).concat(":").concat(agentId);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 7)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_TX_REFUND_KEY.concat(accountId).concat(":")
                        .concat(rfType).concat(":").concat(timestamp).concat(":").concat(agentId);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    //若是一级代理商则发送一级代理商对应消息队列
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_TX_REFUND_EXCHANGE, RabbitMqConstant.WECHAT_TX_REFUND_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("退款中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送退款消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    @Override
    public Result walletRefund(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String batchId = key.split("_")[0];
        String rfType = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String lockKey = batchId.concat(":").concat(rfType).concat(":").concat(timestamp);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 7)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_WALLET_REFUND_KEY.concat(batchId).concat(":").concat(rfType).concat(":").concat(timestamp);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);

                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_WALLET_REFUND_EXCHANGE, RabbitMqConstant.WECHAT_WALLET_REFUND_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("退款中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送退款消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }



    @Override
    public Result txWalletRefund(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String batchId = key.split("_")[0];
        String rfType = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String lockKey = batchId.concat(":").concat(rfType).concat(":").concat(timestamp);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 7)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_TX_WALLET_REFUND_KEY.concat(batchId).concat(":").concat(rfType).concat(":").concat(timestamp);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);

                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_TX_WALLET_REFUND_EXCHANGE, RabbitMqConstant.WECHAT_TX_WALLET_REFUND_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("退款中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送退款消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }

    @Override
    public Result sendCashMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String bankNo = key.split("_")[0];
        String timestamp = key.split("_")[1];
        String lockKey = bankNo.concat(":").concat(timestamp);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_CASH_KEY.concat(bankNo).concat(":").concat(timestamp);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> paramMap = (Map<String, Object>) redisUtils.getObj(rediskey);
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    headers.put("Authorization", "Bearer " + baseConfig.bearerToken);
                    try {
                        String result = HttpClientUtils.doPost(baseConfig.wechatCustCashUrl, JsonUtils.toJson(paramMap), headers);
                        redisUtils.delete(rediskey);
                        r.setMsg(ResponseExceptionEnum.SUCCESS.getMsg());
                        r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                        return r;
                    } catch (Exception e) {
                        r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
                        r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
                        return r;
                    }
                } else {
                    r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送退现金消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    @Override
    public Result sendTransferMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String payaccountId = key.split("_")[0];
        String fundAccountID = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String agentType = key.split("_")[3];
        String agentId = key.split("_")[4];
        String lockKey = payaccountId.concat(":").concat(fundAccountID).concat(":").concat(timestamp).concat(":").concat(agentType).concat(":").concat(agentId);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                String redisKey = BaseConstant.WORK_WECHAT_CUST_TRANSFER_KEY.concat(payaccountId).concat(":").concat(fundAccountID + "").concat(":").concat(timestamp + "").concat(":").concat(agentType + "").concat(":").concat(agentId);
                if (redisUtils.exists(redisKey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(redisKey);
                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_TRANSFER_EXCHANGE, RabbitMqConstant.WECHAT_TRANSFER_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("转账中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(redisKey);
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.TRANSFER_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.TRANSFER_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送转账异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }


    @Override
    public boolean updateXbotUserId(List<String> roomConversationIds, String userId, String guid, String ip, Long id, Long recordId) {
        redisUtils.set(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_TOTAL_NUM_KEY, id, recordId), String.valueOf(roomConversationIds.size()), 86400);
        for (String roomConversationId : roomConversationIds) {
            Map<String, Object> paramJson = new HashMap<String, Object>();
            paramJson.put("guid", guid);
            roomConversationId = roomConversationId.replace("R:", "");
            paramJson.put("room_id", roomConversationId);
            List<String> userList = new ArrayList<>();
            userList.add(userId);
            paramJson.put("user_list", userList);

            Map<String, String> header = new HashMap<>();
            header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
            header.put("Content-Type", "application/json");
            try {
                String wechatSendMsgUrl = "http://" + ip + ":8087/room/invite_room_member";
                String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                JSONObject reultJson = new JSONObject(sendResult);
                int errCode = reultJson.getInt("error_code");
                if (errCode == 0) {
                    Thread.sleep(2000);
                    if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id, recordId))) {
                        redisUtils.lrem(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id, recordId), roomConversationId);
                    }
                    boolean exitResult = wxSaasService.exitRoom(roomConversationId, guid, ip);
                    if (exitResult) {
                        if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id, recordId))) {
                            redisUtils.lrem(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id, recordId), roomConversationId);
                        }
                    } else {
                        redisUtils.lpush(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id, recordId), roomConversationId);
                    }
                } else {
                    Thread.sleep(2000);
                    redisUtils.lpush(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_INVITE_ROOM_KEY, id, recordId), roomConversationId);
                }
            } catch (Exception e) {
                log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
                continue;
            }
            redisUtils.incr(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_INDEX_NUM_KEY, id, recordId));
            redisUtils.expire(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_INDEX_NUM_KEY, id, recordId), 86400);
        }
        return true;
    }


    @Override
    public void quitWechat(String ip, Integer clientId) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("type", "WW_QUIT_WECHAT_MSG");
        paramJson.put("client_id", clientId);
        paramJson.put("is_sync", 1);
        if (baseConfig.wechatSendEnv.equals("pro")) {
            Map<String, String> header = new HashMap<>();
            header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
            header.put("Content-Type", "application/json");
            try {
                String wechatSendMsgUrl = "http://" + ip + ":8086";
                String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                JSONObject reultJson = new JSONObject(sendResult);
                int errCode = reultJson.getInt("error_code");
                if (errCode == 0) {
                    log.info("退出企微成功");
                } else {
                    log.error("退出企微失败");
                }
            } catch (Exception e) {
                log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
            }
        } else {
            webSocket.sendOneMessage("1", JsonUtils.toJson(paramJson));
        }
    }

    /**
     * 小红书退款
     *
     * @param content
     * @param roomConversationId
     * @param senderName
     * @param ip
     */
    private void xhsRefundMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid) {
        content = MsgMatcherUtil.normalizeXhsRefundOrder(content);
        List<Map<String, String>> result = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        content = content.replaceAll("\\p{Z}", "");
        Pattern pattern = Pattern.compile("投放账号ID(\\：|\\:)(\\d+).*?金额(\\：|\\:)([\\d.]+)");
        Matcher matcher = pattern.matcher(content);
        String msgType ="1";
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher.group(2));
            map.put("amount", matcher.group(4));
            msgType ="1";
            result.add(map);
        }
        Pattern pattern2 = Pattern.compile("子账号ID(\\：|\\:)([a-zA-Z0-9]+).*?金额(\\：|\\:)([\\d.]+)");
        Matcher matcher2 = pattern2.matcher(content);
        while (matcher2.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher2.group(2));
            map.put("amount", matcher2.group(4));
            msgType ="2";
            result.add(map);
        }
        log.info("小红书退款-接收到的退款信息：{}", JSONUtil.toJsonStr(result));

        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (CollectionUtils.isEmpty(result)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            if (StringUtils.isBlank(item.get("accountId"))) {
                log.error("账户ID为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
            if (StringUtils.isBlank(item.get("amount"))) {
                log.error("账户退款金额为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
        }
        //投放账户id
        List<String> campaignAccountIds = result.stream().map(item -> item.get("accountId")).collect(Collectors.toList());
        if (campaignAccountIds.stream().distinct().count() < campaignAccountIds.size()) {
            log.error("投放账户Id重复，消息内容：{}", campaignAccountIds);
            wxSaasService.sendRoomAtMessage(guid, "投放账户ID重复，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        if (campaignAccountIds.size() > 20) {
            log.error("投放账户Id超过20个限制，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "投放账户ID超过最大20个限制，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid, "退款失败，获取群绑定的客户失败", roomConversationId, atList, ip);
                log.error("退款获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "退款失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            log.info("小红书退款-群绑定的客户信息：{}", JSONUtil.toJsonStr(getCustResult.getData()));

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //客户名称
            String custName = cust.getCustName();
            //公司id
            Long corporateId = cust.getCorporateId();
            //群名称
            String groupName = cust.getGroupName();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "退款失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }
            //通过 账户id 查询 广告账户信息 key是投放账户id
            Result<Map<String, GetXhsAdvertiserInfoRespVo>> getAdvResult =null;
            if (StringUtils.isBlank(msgType)||msgType.equals("1")) {
                getAdvResult =xhsAdvertiserAcctFeginService.queryByCampaignAccountId(campaignAccountIds);
            }else {
                getAdvResult = xhsAdvertiserAcctFeginService.queryBySubAdvertiserId(campaignAccountIds);
            }
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid, "退款失败，获取广告账户客户失败", roomConversationId, atList, ip);
                log.error("退款获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }
            Map<String, GetXhsAdvertiserInfoRespVo> advInfoMap = getAdvResult.getData();
            if (CollectionUtils.isEmpty(advInfoMap)) {
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsgByXhs(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName,msgType,campaignAccountIds, TransferTypeEnum.REFUND);
                return;
            }
            log.info("小红书退款-广告账户信息：{}", JSONUtil.toJsonStr(getAdvResult.getData()));

            Long xhsAgentId = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentId).findFirst().get();
            String agentName = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentName).findFirst().get();
            Integer agentType = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentType).findFirst().get();
            String agentResponId = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentResponId).findFirst().get();
            if(agentType!=null&&AgentType.FIRST_LEVEL_AGENT.getType() == agentType) {
                if (campaignAccountIds.size() > 1) {
                    wxSaasService.sendRoomAtMessage(guid, "暂不支持多账户交易!", roomConversationId, atList, ip);
                    return;
                }
            }
            //验证广告账户是否存在
            for (String campaignAccountId : campaignAccountIds) {
                if (!advInfoMap.containsKey(String.valueOf(campaignAccountId))) {
                    wxSaasService.sendRoomAtMessage(guid, "退款失败，请联系销售处理！", roomConversationId, atList, ip);
                    List<String> acctIdList = new ArrayList<>();
                    acctIdList.add(campaignAccountId);
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsgByXhs(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName,msgType,acctIdList, TransferTypeEnum.REFUND);
                    return;
                } else {
                    // 判断是否有账户被禁用
                    if (advInfoMap.get(campaignAccountId).getStatus()!=1) {
                        wxSaasService.sendRoomAtMessage(guid, "该账号("+campaignAccountId+")无法通过小助手退款，请联系销售处理", roomConversationId, atList, ip);
                        return;
                    }
                }
            }
            List<Map<String,String>> advList =new ArrayList<>();
            for (Map.Entry<String, GetXhsAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                Map<String,String> aMap = new HashMap<>();
                aMap.put("subAdvertiserId",entry.getValue().getSubAdvertiserId());
                aMap.put("subAdvertiserName",entry.getValue().getSubAdvertiserName());
                advList.add(aMap);
            }
            //存放客户id不一致的信息
            List<String> custAndAdvNotMatchList = new ArrayList<>();
            for (Map.Entry<String, GetXhsAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                String accountId = entry.getKey();
                if (!entry.getValue().getCustId().equals(cust.getId())) {
                    custAndAdvNotMatchList.add(accountId);
                }
            }
            //当前群聊绑定的客户和广告账户所属的客户不一致发送飞书提醒
            if (!CollectionUtils.isEmpty(custAndAdvNotMatchList)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                // 发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendCustAndAdvNotMatchMsgByXhs(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, custAndAdvNotMatchList, TransferTypeEnum.REFUND);
                return;
            }

            //如果是二代则需要判断是否有处理中的交易单
            if (AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                List<String> subAdvIds = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getSubAdvertiserId).distinct().collect(Collectors.toList());
                Result<Map<String,Long>>  tranStatusCountResult =xhsTransRecordNewSecondaryFeignService.getTranStatusCount(subAdvIds);
                if (!tranStatusCountResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取交易中的数量异常：code:{},message:{}", tranStatusCountResult.getCode(), tranStatusCountResult.getMsg());
                    return;
                }
                Map<String,Long>  tranStatusCountMap =tranStatusCountResult.getData();
                if(!CollectionUtils.isEmpty(tranStatusCountMap)) {
                    Boolean isTranningstatus = false;
                    List<String> hasTranningstatusList = new ArrayList<>();
                    for (String accountId : subAdvIds) {
                        if (tranStatusCountMap.get(accountId) > 0L) {
                            isTranningstatus = true;
                            hasTranningstatusList.add(accountId);
                        }
                    }
                    //如果存在交易中的充值单则发送飞书消息
                    if (isTranningstatus) {
                        wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                        feishuMessageTemplateUtil.sendHasTranningStatuRecordMsg(corporateId, responsOpenUserId, custName, groupName, hasTranningstatusList);
                        return;
                    }
                }
            }

            String agentTypeOcean = GlobalConstant.AGENT_TYPE_XHS_SPOTLIGHT;
            String agentGroupId =null;
            String authOwner=null;
            String appid = null;
            if(agentType!=null&&AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                Result<AgentGroupInfoRespVo> agentGroupInfoResult = agentGroupInfoFeginService.getByAgentId(xhsAgentId,"WECHAT_MESSAGE");
                if (!agentGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("二代交易获取代理商绑定群失败，code:{},msg:{}", agentGroupInfoResult.getCode(), agentGroupInfoResult.getMsg());
                    return;
                }
                AgentGroupInfoRespVo agentGroupInfo = agentGroupInfoResult.getData();
                if (agentGroupInfo!=null) {
                    agentGroupId = agentGroupInfo.getGroupId();
                }

                if(StringUtils.isBlank(agentGroupId)&&!StringUtils.isBlank(agentResponId)){
                    //发送代理商未绑定群聊提醒
                    feishuMessageTemplateUtil.sendAgentNotBindGroupMsg(cust.getCorporateId(),
                            agentResponId, agentName);
                }
            }else {
                //通过代理商 +授权类型 获取授权信息
                Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(xhsAgentId, agentTypeOcean);
                if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())||CollectionUtils.isEmpty(adAuthInfoResult.getData())) {
                    //debug
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                    // 发送飞书消息  发送 获取一站式授权信息为空 飞书消息
                    feishuMessageTemplateUtil.sendOneStopAuthNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.REFUND);
                    return;
                }
                List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();

                OneStopAuthInfoRespVo oneStopAuthInfoRespVo = authInfoList.get(0);
                appid = oneStopAuthInfoRespVo.getAppId();
                authOwner = authInfoList.get(0).getAccountOwnerId();
                String accessToken = this.getXhsAccessToken(oneStopAuthInfoRespVo.getAppId());
                if (StringUtils.isBlank(accessToken)) {
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                    //发送飞书消息 小红书token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsgByXhs(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                            cust.getResponsOpenUserId(), TransferTypeEnum.REFUND);
                    return;
                }
            }

            Map<String, BigDecimal> remitterDetailMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            for (Map<String, String> k : result) {
                remitterDetailMap.put(k.get("accountId"), new BigDecimal(k.get("amount")));
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }

            //子账户id列表
            List<String> subAdvertiserIds = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getSubAdvertiserId).distinct().collect(Collectors.toList());
            //子账户id对应的投放账号id <子账户id,投放账号id>
            Map<String, String> campaignAccountIdMap = advInfoMap.values().stream().collect(Collectors.toMap(GetXhsAdvertiserInfoRespVo::getSubAdvertiserId, GetXhsAdvertiserInfoRespVo::getCampaignAccountId));
            //投放账号id对应的子账户id <投放账号id,子账户id>
            Map<String, String> subAdvertiserIdMap = advInfoMap.values().stream().collect(Collectors.toMap(GetXhsAdvertiserInfoRespVo::getCampaignAccountId, GetXhsAdvertiserInfoRespVo::getSubAdvertiserId));

            Result<Map<String, List<GetAdvRechargeRespVo>>> getAdvRechagreListResult=null;
            if(agentType!=null&&AgentType.SECONDARY_LEVEL_AGENT.getType() == agentType) {
                getAdvRechagreListResult = xhsTransRecordNewSecondaryFeignService.queryAdvRechagreList(subAdvertiserIds,xhsAgentId);
            }else{
                getAdvRechagreListResult = xhsTransRecordFeginService.queryAdvRechagreList(subAdvertiserIds);
            }
            //获取广告充值历史记录,key是子账户id
            if (!getAdvRechagreListResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                log.error("获取广告充值记录失败，code:{},msg:{}", getAdvRechagreListResult.getCode(), getAdvRechagreListResult.getMsg());
                return;
            }

            Map<String, List<GetAdvRechargeRespVo>> rechargeMap = getAdvRechagreListResult.getData();

            //充值记录不存在提醒
            for (String campaignAccountId : campaignAccountIds) {
                if (!rechargeMap.containsKey(advInfoMap.get(campaignAccountId).getSubAdvertiserId())) {
                    StringBuilder sb = new StringBuilder("\n");
                    sb.append("【退款失败提醒】 \n");
                    sb.append("投放账户ID：").append(advInfoMap.get(campaignAccountId).getCampaignAccountId()).append("\n");
                    sb.append("子账户名称：").append(advInfoMap.get(campaignAccountId).getSubAdvertiserName()).append("\n");
                    sb.append("子账户ID：").append(advInfoMap.get(campaignAccountId).getSubAdvertiserId()).append("\n");
                    sb.append("失败原因：退款失败，请联系销售处理\n");
                    wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
                    List<String> campaignAccountIdList = new ArrayList<>();
                    campaignAccountIdList.add(campaignAccountId);
                    feishuMessageTemplateUtil.sendRefundQueryPayRecordFailMsgByXhs(cust.getCorporateId(), responsOpenUserId, campaignAccountId, groupName, TransferTypeEnum.REFUND);
                    return;
                }
            }

            log.info("小红书退款-广告充值历史记录：{}", JSONUtil.toJsonStr(rechargeMap));

            //判断打款记录客户和当前广告账户可以是否一致（广告账户更换客户）
            List<String> custIds = rechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustId).distinct().collect(Collectors.toList());
            if (CollectionUtil.isEmpty(custIds) || custIds.size() != 1 || !ObjectUtil.equal(cust.getId(), custIds.get(0))) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "所属客户不一致提醒", "系统查询到历史充值单所属客户和退款账户的所属客户不一致，请确认该账户是否更换过所属客户，且进行手动退款后进行补录");
                return;
            }

            //校验资金账户是否被删
            List<String> customerReserveIds = rechargeMap.values().stream().flatMap(List::stream).map(GetAdvRechargeRespVo::getCustomerReserveId).distinct().collect(Collectors.toList());
            Result<List<String>> effectiveIdResult = customerReserveFeignService.queryEffectiveIds(customerReserveIds);
            if (!effectiveIdResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                log.error("获取有效资金账户失败，code:{},msg:{}", effectiveIdResult.getCode(), effectiveIdResult.getMsg());
                return;
            }
            if (effectiveIdResult.getData().size() != customerReserveIds.size()) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendTempletesg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.REFUND, "退款账户资金账户被删除提醒", "系统未查询到该账户资金账户，请确认该账户资金账户是否删除");
                return;
            }

            //小红色账户类型
            String appTypeName = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAppTypeName).findFirst().get();
            //小红书代理商账户信息
            List<XhsAcctTypeInfoReqVo> typeInfoReqVoList = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getXhsAcctTypeInfoReqVoList).findFirst().get();

            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.REFUND.getType());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("agentId", xhsAgentId);
            transferMap.put("agentType", agentType);
            transferMap.put("agentName", agentName);
            transferMap.put("agentGroupId", agentGroupId);
            transferMap.put("acctId", CollectionUtils.isEmpty(typeInfoReqVoList)?null:typeInfoReqVoList.get(0).getAcctId());
            transferMap.put("accountIds", campaignAccountIds);
            transferMap.put("authOwner", authOwner);
            transferMap.put("appId", appid);
            transferMap.put("acctTypeName", CollectionUtils.isEmpty(typeInfoReqVoList)?null:typeInfoReqVoList.get(0).getAcctTypeName());
            transferMap.put("virtualSellerId", CollectionUtils.isEmpty(typeInfoReqVoList)?null:typeInfoReqVoList.get(0).getVirtualSellerId());
            BigDecimal totalRebateAmount = new BigDecimal(0);
            StringBuilder sb = new StringBuilder("\n");
            sb.append("交易类型：[账户退款] \n");
            sb.append("平台：小红书 -").append(appTypeName).append("\n");
            //sb.append("待退账户组").append("\n");
            List<Map<String, Object>> transRecordList = new ArrayList<>();
            transferMap.put("rechargeList", rechargeMap);
            int i = 0;
            for (Map.Entry<String, List<GetAdvRechargeRespVo>> entry : rechargeMap.entrySet()) {
                //获取子账户id对应的投放账户id
                String accountId;
                GetXhsAdvertiserInfoRespVo advInfo;
                BigDecimal acctCoindb;
                if(StringUtils.isBlank(msgType)||msgType.equals("1")){
                     accountId = campaignAccountIdMap.get(entry.getKey());
                     advInfo = advInfoMap.get(accountId);
                     acctCoindb = remitterDetailMap.get(accountId);
                }else{
                    advInfo = advInfoMap.get(entry.getKey());
                    accountId= entry.getKey();
                    acctCoindb = remitterDetailMap.get(entry.getKey());
                }
                BigDecimal rechargeTotalAmount = new BigDecimal(0);
                List<GetAdvRechargeRespVo> advRechargeList = entry.getValue();
                for (GetAdvRechargeRespVo respVo : advRechargeList) {
                    rechargeTotalAmount = rechargeTotalAmount.add(respVo.getAmount());
                }
                if (acctCoindb.compareTo(rechargeTotalAmount) > 0) {
                    log.error(" 退款金额大于广告账户充值记录总金额，转账总金额：{}，充值记录总金额：{}", acctCoindb, rechargeTotalAmount);
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendRefundQueryPayRecordFailMsgByXhs(cust.getCorporateId(), cust.getResponsOpenUserId(), accountId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                BigDecimal transferOutAmount = acctCoindb;
                List<Map<String, Object>> transferOutRefundDetailList = new ArrayList<>();
                for (GetAdvRechargeRespVo respVo : advRechargeList) {
                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    if (respVo.getAmount().compareTo(respVo.getRefundAmount()) == 0) {
                        continue;
                    } else if (respVo.getAmount().compareTo(respVo.getRefundAmount()) > 0) {
                        //可转金额 = 返点前金额 - 已退总金额
                        BigDecimal canRefundAmount = respVo.getAmount().subtract(respVo.getRefundAmount());
                        if (canRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
                            continue;
                        }
                        // 如果转出金额大于可转金额
                        if (transferOutAmount.compareTo(canRefundAmount) > 0) {
                            transferOutDetailMap.put("amount", canRefundAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("businessType", respVo.getBusinessType());
                            transferOutDetailMap.put("tranTime",respVo.getTranTime());
                            transferOutDetailMap.put("walletType",respVo.getWalletType());
                            transferOutDetailMap.put("agentRebatePolicy",respVo.getAgentRebatePolicy());
                            transferOutDetailMap.put("agentRebateTypeName",respVo.getAgentRebateTypeName());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            continue;
                        } else if (transferOutAmount.compareTo(canRefundAmount) < 0 || transferOutAmount.compareTo(canRefundAmount) == 0) {
                            // 如果转出金额小于等于可转金额
                            transferOutDetailMap.put("amount", transferOutAmount);
                            transferOutDetailMap.put("rebateTypeName", respVo.getRebateTypeName());
                            transferOutDetailMap.put("rebatePolicy", respVo.getRebatePolicy());
                            transferOutDetailMap.put("customerReserveId", respVo.getCustomerReserveId());
                            transferOutDetailMap.put("customerReserveName", respVo.getCustomerReserveName());
                            transferOutDetailMap.put("custId", respVo.getCustId());
                            transferOutDetailMap.put("id", respVo.getId());
                            transferOutDetailMap.put("transNo", respVo.getTransNo());
                            transferOutDetailMap.put("businessType", respVo.getBusinessType());
                            transferOutDetailMap.put("tranTime",respVo.getTranTime());
                            transferOutDetailMap.put("walletType",respVo.getWalletType());
                            transferOutDetailMap.put("agentRebatePolicy",respVo.getAgentRebatePolicy());
                            transferOutDetailMap.put("agentRebateTypeName",respVo.getAgentRebateTypeName());
                            transferOutAmount = transferOutAmount.subtract(canRefundAmount);
                            transferOutRefundDetailList.add(transferOutDetailMap);
                            break;
                        }
                    } else {
                        log.error("转账查询 转账方充值记录出现 充值金额小于 退款总金额的 数据。id:{}！", respVo.getId());
                        continue;
                    }
                }
                if (transferOutAmount.compareTo(BigDecimal.ZERO) > 0 || CollectionUtils.isEmpty(transferOutRefundDetailList)) {
                    log.error(" 退款未找到充值返点，广告账户id:{}", accountId);
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                    feishuMessageTemplateUtil.sendRefundQueryPayRecordFailMsgByXhs(cust.getCorporateId(), cust.getResponsOpenUserId(), accountId, cust.getGroupName(), TransferTypeEnum.REFUND);
                    return;
                }
                if (i > 0) {
                    sb.append("\n");
                }

                //代理商账户信息
                List<XhsAcctTypeInfoReqVo> xhsAcctTypeInfoReqVoList = advInfo.getXhsAcctTypeInfoReqVoList();

                sb.append("投放账户ID：").append(advInfo.getCampaignAccountId()).append("\n");
                sb.append("子账户名称: ").append(advInfo.getSubAdvertiserName()).append("\n");
                sb.append("子账户ID：").append(advInfo.getSubAdvertiserId()).append("\n");
                sb.append("退款金额：").append(acctCoindb).append("\n");
                Map<String, Object> transefRecord = new HashMap<>();
                String tranId = String.valueOf(IdWorker.getId());
                transefRecord.put("id", tranId);

                transefRecord.put("acctTypeName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName():null);
                transefRecord.put("acctTypeId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList)?xhsAcctTypeInfoReqVoList.get(0).getId():null);

                transefRecord.put("acctId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getAcctId():null);
                transefRecord.put("agentId", advInfo.getAgentId());
                transefRecord.put("tranOutAdvName", advInfo.getSubAdvertiserName());
                transefRecord.put("tranOutAdvId", advInfo.getSubAdvertiserId());
                transefRecord.put("custId", advInfo.getCustId());
                transefRecord.put("amount", acctCoindb);
                if(agentType!=null&&AgentType.FIRST_LEVEL_AGENT.getType() == agentType) {
                    transefRecord.put("tranInAdvId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getVirtualSellerId() : null);
                    transefRecord.put("tranInAdvName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName() : null);
                }else{
                    transefRecord.put("tranInAdvId",String.valueOf(xhsAgentId));
                    transefRecord.put("tranInAdvName",agentName);
                }
                transefRecord.put("campaignAccountId",advInfo.getCampaignAccountId());
                transefRecord.put("agentId", advInfo.getAgentId());
                transefRecord.put("tranType", TransferTypeEnum.REFUND.getType());
                transefRecord.put("customerReserveId", (String) transferOutRefundDetailList.get(0).get("customerReserveId"));
                BigDecimal transferOutReturnAmount = new BigDecimal(0);
                List<Map<String, Object>> transferOutDetailList = new ArrayList<>();
                for (int k = 0; k < transferOutRefundDetailList.size(); k++) {
                    Map<String, Object> transferOutRefundDetailMap = transferOutRefundDetailList.get(k);
                    BigDecimal rebatePolicy = (BigDecimal) transferOutRefundDetailMap.get("rebatePolicy");
                    BigDecimal amount = (BigDecimal) transferOutRefundDetailMap.get("amount");
                    String rebateTypeName = (String) transferOutRefundDetailMap.get("rebateTypeName");
                    String tranOutId = (String) transferOutRefundDetailMap.get("id");
                    String transNo = (String) transferOutRefundDetailMap.get("transNo");
                    String customerReserveId = (String) transferOutRefundDetailMap.get("customerReserveId");
                    String customerReserveName = (String) transferOutRefundDetailMap.get("customerReserveName");
                    String custId = (String) transferOutRefundDetailMap.get("custId");
                    Date tranTime = (Date) transferOutRefundDetailMap.get("tranTime");
                    String businessType = transferOutRefundDetailMap.get("businessType") == null?"":(String) transferOutRefundDetailMap.get("businessType");
                    BigDecimal agentRebatePolicy = transferOutRefundDetailMap.get("agentRebatePolicy") == null?null:(BigDecimal) transferOutRefundDetailMap.get("agentRebatePolicy");
                    String agentRebateTypeName = transferOutRefundDetailMap.get("agentRebateTypeName") == null?null:(String) transferOutRefundDetailMap.get("agentRebateTypeName");
                    Integer walletType = (Integer) transferOutRefundDetailMap.get("walletType");

                    Map<String, Object> transferOutDetailMap = new HashMap<>();
                    BigDecimal pointAmount = ReturnPointUtil.getPostReturnAmount(rebateTypeName, rebatePolicy, amount);
                    transferOutDetailMap.put("tranOutId", tranOutId);
                    transferOutDetailMap.put("rebatePolicy", rebatePolicy);
                    transferOutDetailMap.put("rebateTypeName", rebateTypeName);
                    transferOutDetailMap.put("amount", amount);
                    transferOutDetailMap.put("rebateAmount", pointAmount);
                    transferOutDetailMap.put("customerReserveId", customerReserveId);
                    transferMap.put("customerReserveId", customerReserveId);
                    transferMap.put("customerReserveName", customerReserveName);
                    transferMap.put("businessType", businessType);
                    transferOutDetailMap.put("customerReserveName", customerReserveName);
                    transferOutDetailMap.put("custId", custId);
                    transferOutDetailMap.put("advertiserId", advInfo.getSubAdvertiserId());
                    transferOutDetailMap.put("advertiserName", advInfo.getSubAdvertiserName());
                    transferOutDetailMap.put("acctTypeName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName():null);
                    transferOutDetailMap.put("acctTypeId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getId():null);
                    transferOutDetailMap.put("agentName", advInfo.getAgentName());
                    transferOutDetailMap.put("agentId", advInfo.getAgentId());
                    transferOutDetailMap.put("platformName", advInfo.getAppTypeName());
                    transferOutDetailMap.put("tranId", tranId);
                    transferOutDetailMap.put("tranType", TransferTypeEnum.REFUND.getType());
                    transferOutDetailMap.put("agentRebatePolicy",agentRebatePolicy);
                    transferOutDetailMap.put("agentRebateTypeName",agentRebateTypeName);
                    transferOutDetailMap.put("tranTime", DateUtils.dateTimeToStr(tranTime,DateUtils.DATETIME_FORMAT));
                    transferOutDetailMap.put("walletType", walletType);
                    transferOutReturnAmount = transferOutReturnAmount.add(pointAmount);
                    transferOutDetailList.add(transferOutDetailMap);
                }
                sb.append("应退金额：").append(transferOutReturnAmount).append("\n");
                totalRebateAmount = totalRebateAmount.add(transferOutReturnAmount);
                transefRecord.put("rebateAmount", transferOutReturnAmount);
                transefRecord.put("transferDetail", transferOutDetailList);
                transRecordList.add(transefRecord);
                i++;
            }
            //sb.append("\n");
            //sb.append("- 本组应退总额：").append(totalRebateAmount).append("\n");
            transferMap.put("transferRecordList", transRecordList);
            transferMap.put("totalRebateAmount", totalRebateAmount);
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(xhsAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtil.isEmpty(agentConfigResult.getData())) {
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRefundFailMsg(advList,null), roomConversationId, atList, ip);
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                return;
            }
            log.info("小红书退款-代理商域名配置信息：{}", JSONUtil.toJsonStr(agentConfigResult.getData()));

            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();
            transferMap.put("agentDomain", agentDomain);
            int refoundType = 1;
            Long timestamp = System.currentTimeMillis();
            String batchId = String.valueOf(IdWorker.getId());
            String urlKey = batchId + "_" + refoundType + "_" + timestamp;
            String refundUrl = agentDomain + "/out/wechat/sendXhsRefundMsg.do?key=" + urlKey;
            sb.append("- 确认退款请点击链接：" + refundUrl + "\n");
            sb.append("若信息有误请重新发送指令\n");
            String key = BaseConstant.XHS_WORK_WECHAT_CUST_XHS_REFUND_KEY.concat(batchId).concat(":").concat(refoundType + "").concat(":").concat(timestamp + "");
            redisUtils.setObjex(key, transferMap, 1800);
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, sb.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("获取转账客户信息异常！{}", ExceptionUtils.getThrowables(e));
        }
    }


    /**
     * 小红书充值
     *
     * @param content
     * @param roomConversationId
     * @param senderName
     * @param ip
     */
    private void xhsRechargeMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid) {
        content = MsgMatcherUtil.normalizeXhsRechargeOrder(content);
        List<Map<String, String>> result = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        content = content.replaceAll("\\p{Z}", "");
        Pattern pattern = Pattern.compile("投放账号ID(\\：|\\:)(\\d+).*?金额(\\：|\\:)([\\d.]+)");
        Matcher matcher = pattern.matcher(content);
        String msgType="1";
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher.group(2));
            map.put("amount", matcher.group(4));
            msgType ="1";
            result.add(map);
        }
        Pattern pattern2 = Pattern.compile("子账号ID(\\：|\\:)([a-zA-Z0-9]+).*?金额(\\：|\\:)([\\d.]+)");
        Matcher matcher2 = pattern2.matcher(content);
        while (matcher2.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher2.group(2));
            map.put("amount", matcher2.group(4));
            msgType ="2";
            result.add(map);
        }
        log.info("小红书-接收到的充值信息：{}", JSONUtil.toJsonStr(result));

        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (CollectionUtils.isEmpty(result)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
            return;
        }
        for (Map<String, String> item : result) {
            if (StringUtils.isBlank(item.get("accountId"))) {
                log.error("广告账户ID为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
            if (StringUtils.isBlank(item.get("amount"))) {
                log.error("广告账户充值金额为空，消息内容：{}", content);
                wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
                return;
            }
        }
        //投放账户id
        List<String> campaignAccountIds = result.stream().map(item -> item.get("accountId")).collect(Collectors.toList());
        if (campaignAccountIds.stream().distinct().count() < campaignAccountIds.size()) {
            log.error("投放账户Id重复，消息内容：{}", campaignAccountIds);
            wxSaasService.sendRoomAtMessage(guid, msgType.equals("1")?"投放账号ID重复，请检查后重新发送！":"子账号ID重复，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        if (campaignAccountIds.size() > 20) {
            log.error("投放账户Id超过20个限制，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, msgType.equals("1")?"投放账户ID超过最大20个限制，请检查后重新发送！":"子账号ID超过最大20个限制，请检查后重新发送！", roomConversationId, atList, ip);
            return;
        }
        try {
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                //debug
                wxSaasService.sendRoomAtMessage(guid, "充值失败，获取群绑定的客户失败", roomConversationId, atList, ip);
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "充值失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            log.info("小红书充值-群绑定的客户信息：{}", JSONUtil.toJsonStr(getCustResult.getData()));

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //客户媒介的 openUserId
            String mediumOpenUserId = cust.getMediumOpenUserId();
            //群名称
            String groupName = cust.getGroupName();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "充值失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                return;
            }
            //通过 投放账户id 广告账户信息
            Result<Map<String, GetXhsAdvertiserInfoRespVo>> getAdvResult =null;
            if (StringUtils.isBlank(msgType)||msgType.equals("1")) {
                getAdvResult = xhsAdvertiserAcctFeginService.queryByCampaignAccountId(campaignAccountIds);
            } else {
                getAdvResult = xhsAdvertiserAcctFeginService.queryBySubAdvertiserId(campaignAccountIds);
            }
            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                //debug
                wxSaasService.sendRoomAtMessage(guid, "充值失败，获取广告账户客户失败", roomConversationId, atList, ip);
                return;
            }
            Map<String, GetXhsAdvertiserInfoRespVo> advInfoMap = getAdvResult.getData();
            if (CollectionUtils.isEmpty(advInfoMap)) {
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, "充值失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendGetAdvInfoFailMsgByXhs(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName,msgType, campaignAccountIds, TransferTypeEnum.RECHARGE);
                return;
            }
            log.info("小红书充值-广告账户信息：{}", JSONUtil.toJsonStr(getAdvResult.getData()));

            for (String campaignAccountId : campaignAccountIds) {
                if (!advInfoMap.containsKey(campaignAccountId)) {
                    wxSaasService.sendRoomAtMessage(guid, "充值失败，请联系销售处理！", roomConversationId, atList, ip);
                    List<String> campaignAccountIdList = new ArrayList<>();
                    campaignAccountIdList.add(campaignAccountId);
                    feishuMessageTemplateUtil.sendGetAdvInfoFailMsgByXhs(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName,msgType, campaignAccountIdList, TransferTypeEnum.RECHARGE);
                    return;
                } else {
                    // 判断是否有账户被禁用
                    if (advInfoMap.get(campaignAccountId).getStatus()!=1) {
                        wxSaasService.sendRoomAtMessage(guid, "该账号("+campaignAccountId+")无法通过小助手充值，请联系销售处理", roomConversationId, atList, ip);
                        return;
                    }
                }
            }
            Long xhsAgentId = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentId).findFirst().get();
            Integer agentType = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentType).findFirst().get();
            String agentName = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentName).findFirst().get();
            String agentResponId = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentResponId).findFirst().get();
            if(agentType!=null&&AgentType.FIRST_LEVEL_AGENT.getType() == agentType) {
                if (campaignAccountIds.size() > 1) {
                    wxSaasService.sendRoomAtMessage(guid, "暂不支持多账户交易!", roomConversationId, atList, ip);
                    return;
                }
            }
            List<Map<String,String>> advList =new ArrayList<>();
            for (Map.Entry<String, GetXhsAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                Map<String,String> aMap = new HashMap<>();
                aMap.put("subAdvertiserId",entry.getValue().getSubAdvertiserId());
                aMap.put("subAdvertiserName",entry.getValue().getSubAdvertiserName());
                advList.add(aMap);
            }
            //存放客户id不一致的信息
            List<String> custAndAdvNotMatchList = new ArrayList<>();
            for (Map.Entry<String, GetXhsAdvertiserInfoRespVo> entry : advInfoMap.entrySet()) {
                String accountId = entry.getKey();
                if (!entry.getValue().getCustId().equals(cust.getId())) {
                    custAndAdvNotMatchList.add(accountId);
                }
            }
            if (CollectionUtil.isNotEmpty(custAndAdvNotMatchList)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);
                // 发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, custAndAdvNotMatchList, TransferTypeEnum.RECHARGE);
                return;
            }
            String agentGroupId =null;
            String authOwner=null;
            String appId=null;
            if(agentType!=null&&AgentType.FIRST_LEVEL_AGENT.getType() == agentType) {
                String agentTypeOcean = GlobalConstant.AGENT_TYPE_XHS_SPOTLIGHT;
                //通过代理商 +授权类型 获取授权信息
                Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(xhsAgentId, agentTypeOcean);
                if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取授权信息失败，code:{},msg:{}", adAuthInfoResult.getCode(), adAuthInfoResult.getMsg());
                    //debug
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);
                    return;
                }
                List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();
                if (CollectionUtils.isEmpty(authInfoList)) {
                    log.error("获取授权信息为空,agentId:{},agentType:{}", xhsAgentId, agentTypeOcean);
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);
                    // 发送飞书消息  发送 获取一站式授权信息为空 飞书消息
                    feishuMessageTemplateUtil.sendOneStopAuthNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.RECHARGE);
                    return;
                }
                log.info("小红书充值-授权信息：{}", JSONUtil.toJsonStr(adAuthInfoResult.getData()));

                //校验token
                OneStopAuthInfoRespVo oneStopAuthInfoRespVo = authInfoList.get(0);
                authOwner = oneStopAuthInfoRespVo.getAccountOwnerId();
                appId = oneStopAuthInfoRespVo.getAppId();
                String accessToken = this.getXhsAccessToken(oneStopAuthInfoRespVo.getAppId());

                if (StringUtils.isBlank(accessToken)) {
                    wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);
                    //发送飞书消息 小红书token失效提醒
                    feishuMessageTemplateUtil.sendCustResponseGetTokenFailMsgByXhs(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(),
                            cust.getResponsOpenUserId(), TransferTypeEnum.RECHARGE);
                    return;
                }
            }else{
                Result<AgentGroupInfoRespVo> agentGroupInfoResult = agentGroupInfoFeginService.getByAgentId(xhsAgentId,"WECHAT_MESSAGE");
                if (!agentGroupInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("二代交易获取代理商绑定群失败，code:{},msg:{}", agentGroupInfoResult.getCode(), agentGroupInfoResult.getMsg());
                    return;
                }
                AgentGroupInfoRespVo agentGroupInfo = agentGroupInfoResult.getData();
                if(agentGroupInfo!=null) {
                    agentGroupId = agentGroupInfo.getGroupId();
                }
                if(StringUtils.isBlank(agentGroupId)&&!StringUtils.isBlank(agentResponId)){
                    //发送代理商未绑定群聊提醒
                    feishuMessageTemplateUtil.sendAgentNotBindGroupMsg(cust.getCorporateId(),
                            agentResponId, agentName);
                }
            }

            //广告账户获取所属客户的备款账户
            Result<List<GetCustReserveAcctRespVo>> custReserveResult = customerReserveFeignService.getCustReserveAcct(cust.getId());
            if (!custReserveResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())|| CollectionUtils.isEmpty(custReserveResult.getData())) {
                log.error("获取备款账户信息失败，code:{},msg:{}", custReserveResult.getCode(), custReserveResult.getMsg());
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);
                //发送飞书消息未查询到客户备款账户
                feishuMessageTemplateUtil.sendGetReserveAcctFailMsg(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getGroupName(), cust.getCustName(), TransferTypeEnum.RECHARGE);
                return;
            }
            log.info("小红书充值-备款账户信息：{}", JSONUtil.toJsonStr(custReserveResult.getData()));

            //备款账户排序 对公放前面
            Map<String, Integer> priority = new HashMap<>();
            priority.put("BUSINESS_TO_BUSINESS", 1);
            priority.put("BUSINESS_TO_CONSUMER", 2);
            custReserveResult.getData().sort(Comparator.comparing(item -> priority.getOrDefault(item.getBusinessType(), Integer.MAX_VALUE)));


            String advertiserAcctInfoIds = advInfoMap.values().stream().map(x -> String.valueOf(x.getId())).collect(Collectors.joining(","));
            Result<List<QueryXhsRebateInfoRespVo>> rebateInfoResult = xhsRebateInfoFeginService.queryBySubAdvertiserIds(cust.getId(), advertiserAcctInfoIds);
            if (!rebateInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())||CollectionUtils.isEmpty(rebateInfoResult.getData())) {
                log.error("获取广告账户返点失败，code:{},msg:{}", rebateInfoResult.getCode(), rebateInfoResult.getMsg());
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);
                //发送飞书消息未获取广告账户返点
                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsgByXhs(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getCustName(), groupName, campaignAccountIds);
                return;
            }
            log.info("小红书充值-广告账户返点信息：{}", JSONUtil.toJsonStr(rebateInfoResult.getData()));

            Map<String, QueryXhsRebateInfoRespVo> rebateInfoMap = null;

            if (StringUtils.isBlank(msgType)||msgType.equals("1")) {
                rebateInfoMap = rebateInfoResult.getData().stream().collect(Collectors.toMap(QueryXhsRebateInfoRespVo::getCampaignAccountId, Function.identity()));
            }else{
                rebateInfoMap = rebateInfoResult.getData().stream().collect(Collectors.toMap(QueryXhsRebateInfoRespVo::getSubAdvertiserId, Function.identity()));
            }
            //验证广告账户返点是否存在
            List<String> getReturnPointFailList = new ArrayList<>();
            for (String campaignAccountId : campaignAccountIds) {
                if (!rebateInfoMap.containsKey(campaignAccountId)) {
                    //发送飞书消息未获取广告账户返点
                    getReturnPointFailList.add(campaignAccountId);
                }
            }
            //查询到多个账户未获取到返点则一起发送飞书消息
            if (!CollectionUtils.isEmpty(getReturnPointFailList)) {
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);

                feishuMessageTemplateUtil.sendRechargeGetReturnPointFailMsgByXhs(cust.getCorporateId(), cust.getResponsOpenUserId(), cust.getCustName(), groupName, getReturnPointFailList);
                return;
            }
            //获取域名
            Result<List<AgentConfigInfoRespVo>> agentConfigResult = agentConfigInfoFeignService.findPage(xhsAgentId, "DOMAIN");
            if (!agentConfigResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) || CollectionUtil.isEmpty(agentConfigResult.getData())) {
                log.error("获取代理商配置信息失败，code:{},msg:{}", agentConfigResult.getCode(), agentConfigResult.getMsg());
                //debug
                wxSaasService.sendRoomAtMessage(guid,BuildMsgUtil.buildXhsRechargeFailMsg(advList, null), roomConversationId, atList, ip);
                return;
            }
            log.info("小红书充值-代理商域名配置信息：{}", JSONUtil.toJsonStr(agentConfigResult.getData()));

            //代理商域名
            String agentDomain = agentConfigResult.getData().get(0).getConfig();

            Map<String, String> sendAdvMap = new HashMap<>();
            BigDecimal totalTranAmount = new BigDecimal(0);
            for (Map<String, String> k : result) {
                sendAdvMap.put(k.get("accountId"), k.get("amount"));
                totalTranAmount = totalTranAmount.add(new BigDecimal(k.get("amount")));
            }


            //小红色账户类型
            String appTypeName = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getAppTypeName).findFirst().get();

            //小红书代理商账户信息
            List<XhsAcctTypeInfoReqVo> typeInfoReqVoList = advInfoMap.values().stream().map(GetXhsAdvertiserInfoRespVo::getXhsAcctTypeInfoReqVoList).findFirst().get();
            Map<String, Object> transferMap = new HashMap<>();
            transferMap.put("roomConversationId", roomConversationId);
            transferMap.put("guid", guid);
            transferMap.put("ip", ip);
            transferMap.put("senderName", senderName);
            transferMap.put("mediumOpenUserId", mediumOpenUserId);
            transferMap.put("responsOpenUserId", responsOpenUserId);
            transferMap.put("groupName", groupName);
            transferMap.put("custName", cust.getCustName());
            transferMap.put("corporateId", cust.getCorporateId());
            transferMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
            transferMap.put("totalTranAmount", totalTranAmount);
            transferMap.put("authOwner", authOwner);
            transferMap.put("agentId", xhsAgentId);
            transferMap.put("agentType", agentType);
            transferMap.put("agentName", agentName);
            transferMap.put("agentGroupId", agentGroupId);
            transferMap.put("accountIds", campaignAccountIds);
            transferMap.put("appId", appId);
            transferMap.put("agentDomain",agentDomain);
            transferMap.put("acctTypeName",CollectionUtils.isEmpty(typeInfoReqVoList)?null:typeInfoReqVoList.get(0).getAcctTypeName());
            transferMap.put("acctId", CollectionUtils.isEmpty(typeInfoReqVoList)?null:typeInfoReqVoList.get(0).getAcctId());
            transferMap.put("virtualSellerId", CollectionUtils.isEmpty(typeInfoReqVoList)?null:typeInfoReqVoList.get(0).getVirtualSellerId());
            StringBuilder rechargeMsg = new StringBuilder("\n");
            rechargeMsg.append("交易类型：[账户充值] \n");
            rechargeMsg.append("平台：小红书-").append(appTypeName).append("\n");

            String batchId = String.valueOf(IdWorker.getId());

            Map<String,Object> keyMap = new HashMap<>();
            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                Map<String,String> reserveMap =new HashMap<>();
                Long timestamp = System.currentTimeMillis();
                String urlKey =batchId.concat("_").concat(custReserve.getId() + "").concat("_").concat(timestamp + "");
                String redisKey = BaseConstant.WORK_WECHAT_CUST_XHS_RECHARGE_KEY.concat(batchId).concat(":").concat(custReserve.getId() + "").concat(":").concat(timestamp + "");
                reserveMap.put("urlKey",urlKey);
                reserveMap.put("redisKey",redisKey);
                keyMap.put(custReserve.getBusinessType(),reserveMap);
            }

            for (GetCustReserveAcctRespVo custReserve : custReserveResult.getData()) {
                if (custReserve.getBusinessType().equals("BUSINESS_TO_BUSINESS")) {
                    rechargeMsg.append("\n");

                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    for (String campaignAccountId : campaignAccountIds) {
                        Map<String, Object> transferRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        GetXhsAdvertiserInfoRespVo advInfo = advInfoMap.get(campaignAccountId);
                        QueryXhsRebateInfoRespVo rebateInfo = rebateInfoMap.get(campaignAccountId);
                        //代理商账户信息
                        List<XhsAcctTypeInfoReqVo> xhsAcctTypeInfoReqVoList = advInfo.getXhsAcctTypeInfoReqVoList();
                        BigDecimal acctCoinDb = new BigDecimal(sendAdvMap.get(campaignAccountId));
                        rechargeMsg.append("投放账户ID：").append(advInfo.getCampaignAccountId()).append("\n");
                        rechargeMsg.append("子账户名称：").append(advInfo.getSubAdvertiserName()).append("\n");
                        rechargeMsg.append("子账户ID：").append(advInfo.getSubAdvertiserId()).append("\n");
                        rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                        rechargeMsg.append("充值金额：").append(acctCoinDb).append("\n");
                        rechargeMsg.append("返点比例：" + rebateInfo.getPublicPolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPublicPolicy(), acctCoinDb);
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        //rechargeMsg.append("\n");
                        String tranId = String.valueOf(IdWorker.getId());
                        transferRecord.put("id", tranId);
                        if(agentType!=null&&AgentType.FIRST_LEVEL_AGENT.getType() == agentType) {
                            transferRecord.put("tranOutAdvName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName() : null);
                            transferRecord.put("tranOutAdvId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getVirtualSellerId() : null);
                        }else{
                            transferRecord.put("tranOutAdvName", agentName);
                            transferRecord.put("tranOutAdvId", String.valueOf(xhsAgentId));
                        }
                        transferRecord.put("custId", advInfo.getCustId());
                        transferRecord.put("amount", acctCoinDb);
                        transferRecord.put("tranInAdvId", advInfo.getSubAdvertiserId());
                        transferRecord.put("tranInAdvName", advInfo.getSubAdvertiserName());
                        transferRecord.put("campaignAccountId",advInfo.getCampaignAccountId());
                        transferRecord.put("email",advInfo.getEmail());
                        transferRecord.put("agentId", advInfo.getAgentId());
                        transferRecord.put("acctId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getAcctId():null);
                        transferRecord.put("acctTypeName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName():null);
                        transferRecord.put("acctTypeId",  CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getId():null);

                        transferRecord.put("rebateAmount", rebateAmount);
                        transferRecord.put("customerReserveId", custReserve.getId());
                        transferRecord.put("agentDomain", agentDomain);
                        transferRecord.put("rebatePolicy", rebateInfo.getPublicPolicy());
                        transferRecord.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("custId", advInfo.getCustId());
                        transferDetailMap.put("advertiserId", advInfo.getSubAdvertiserId());
                        transferDetailMap.put("advertiserName", advInfo.getSubAdvertiserName());
                        transferDetailMap.put("acctTypeName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName():null);
                        transferDetailMap.put("acctTypeId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getId():null);
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("campaignAccountId",advInfo.getCampaignAccountId());
                        transferDetailMap.put("agentName", advInfo.getAgentName());
                        transferDetailMap.put("agentId", advInfo.getAgentId());
                        transferDetailMap.put("platformName", advInfo.getAppTypeName());
                        transferDetailMap.put("amount", acctCoinDb);
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebatePolicy", rebateInfo.getPublicPolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferDetailMap.put("afterPolicy",rebateInfo.getPublicAfter());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        transferRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transferRecord);
                    }

                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("customerReserveName", custReserve.getName());
                    transferMap.put("businessType", custReserve.getBusinessType());
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap =  (Map<String,String>)keyMap.get("BUSINESS_TO_BUSINESS");
                    if(keyMap.containsKey("BUSINESS_TO_CONSUMER")){
                        Map<String,String> consumerMap =  (Map<String,String>) keyMap.get("BUSINESS_TO_CONSUMER");
                        transferMap.put("redisKey",consumerMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 1800);
                    String rechargeUrl = agentDomain + "/out/wechat/sendXhsRechargeMsg.do?key=" + urlKey;
                    rechargeMsg.append("- 确认充值请点击链接：" + rechargeUrl + "\n");
                } else if (custReserve.getBusinessType().equals("BUSINESS_TO_CONSUMER")) {
                    rechargeMsg.append("\n");
                    List<Map<String, Object>> transferRecordList = new ArrayList<>();
                    BigDecimal totalRebateAmount = new BigDecimal(0);
                    for (String campaignAccountId : campaignAccountIds) {
                        Map<String, Object> transferRecord = new HashMap<>();
                        Map<String, Object> transferDetailMap = new HashMap<>();
                        GetXhsAdvertiserInfoRespVo advInfo = advInfoMap.get(campaignAccountId);
                        QueryXhsRebateInfoRespVo rebateInfo = rebateInfoMap.get(campaignAccountId);
                        //代理商账户信息
                        List<XhsAcctTypeInfoReqVo> xhsAcctTypeInfoReqVoList = advInfo.getXhsAcctTypeInfoReqVoList();
                        BigDecimal acctCoinDb = new BigDecimal(sendAdvMap.get(campaignAccountId));
                        rechargeMsg.append("投放账户ID：").append(advInfo.getCampaignAccountId()).append("\n");
                        rechargeMsg.append("子账户名称：").append(advInfo.getSubAdvertiserName()).append("\n");
                        rechargeMsg.append("子账户ID：").append(advInfo.getSubAdvertiserId()).append("\n");
                        rechargeMsg.append("资金账户：" + custReserve.getName() + " \n");
                        rechargeMsg.append("充值金额：").append(acctCoinDb).append("\n");
                        rechargeMsg.append("返点比例：" + rebateInfo.getPrivatePolicy() + " \n");
                        //返点后金额
                        BigDecimal rebateAmount = ReturnPointUtil.getPostReturnAmount(rebateInfo.getRebateTypeName(), rebateInfo.getPrivatePolicy(), acctCoinDb);
                        rechargeMsg.append("应付金额：" + rebateAmount + " \n");
                        //rechargeMsg.append("\n");
                        String tranId = String.valueOf(IdWorker.getId());
                        transferRecord.put("id", tranId);
                        transferRecord.put("custId", advInfo.getCustId());
                        transferRecord.put("agentId", advInfo.getAgentId());
                        transferRecord.put("acctId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getAcctId():null);

                        transferRecord.put("acctTypeName",CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ? xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName():null);
                        transferRecord.put("acctTypeId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getId():null);
                        transferRecord.put("amount", acctCoinDb);
                        transferRecord.put("rebatePolicy", rebateInfo.getPrivatePolicy());
                        transferRecord.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferRecord.put("rebateAmount", rebateAmount);
                        transferRecord.put("customerReserveId", custReserve.getId());
                        transferRecord.put("tranInAdvId", advInfo.getSubAdvertiserId());
                        transferRecord.put("tranInAdvName", advInfo.getSubAdvertiserName());
                        transferRecord.put("campaignAccountId",advInfo.getCampaignAccountId());
                        transferRecord.put("email",advInfo.getEmail());
                        if(agentType!=null&&AgentType.FIRST_LEVEL_AGENT.getType() == agentType) {
                            transferRecord.put("tranOutAdvName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName():null);
                            transferRecord.put("tranOutAdvId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getVirtualSellerId():null);
                        }else {
                            transferRecord.put("tranOutAdvName", agentName);
                            transferRecord.put("tranOutAdvId", String.valueOf(xhsAgentId));
                        }

                        transferRecord.put("tranType", TransferTypeEnum.RECHARGE.getType());
                        transferRecord.put("agentDomain", agentDomain);

                        transferDetailMap.put("custId", advInfo.getCustId());
                        transferDetailMap.put("advertiserId", advInfo.getSubAdvertiserId());
                        transferDetailMap.put("advertiserName", advInfo.getSubAdvertiserName());
                        transferDetailMap.put("acctTypeName", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList)?xhsAcctTypeInfoReqVoList.get(0).getAcctTypeName():null);
                        transferDetailMap.put("acctTypeId", CollectionUtil.isNotEmpty(xhsAcctTypeInfoReqVoList) ?xhsAcctTypeInfoReqVoList.get(0).getId():null);
                        transferDetailMap.put("customerReserveName", custReserve.getName());
                        transferDetailMap.put("customerReserveId", custReserve.getId());
                        transferDetailMap.put("campaignAccountId",advInfo.getCampaignAccountId());
                        transferDetailMap.put("agentName", advInfo.getAgentName());
                        transferDetailMap.put("agentId", advInfo.getAgentId());
                        transferDetailMap.put("platformName", advInfo.getAppTypeName());
                        transferDetailMap.put("amount", acctCoinDb);
                        transferDetailMap.put("rebateAmount", rebateAmount);
                        transferDetailMap.put("rebatePolicy", rebateInfo.getPrivatePolicy());
                        transferDetailMap.put("rebateTypeName", rebateInfo.getRebateTypeName());
                        transferDetailMap.put("afterPolicy",rebateInfo.getPrivateAfter());
                        transferDetailMap.put("tranId", tranId);
                        transferDetailMap.put("tranType", TransferTypeEnum.RECHARGE.getType());

                        transferRecord.put("transferDetail", transferDetailMap);
                        totalRebateAmount = totalRebateAmount.add(rebateAmount);
                        transferRecordList.add(transferRecord);
                    }

                    transferMap.put("customerReserveId", custReserve.getId());
                    transferMap.put("customerReserveName", custReserve.getName());
                    transferMap.put("businessType", custReserve.getBusinessType());
                    transferMap.put("totalRebateAmount", totalRebateAmount);
                    transferMap.put("transferRecordList", transferRecordList);
                    Map<String,String> kMap =  (Map<String,String>)keyMap.get("BUSINESS_TO_CONSUMER");
                    if(keyMap.containsKey("BUSINESS_TO_BUSINESS")){
                        Map<String,String> businessMap =  (Map<String,String>) keyMap.get("BUSINESS_TO_BUSINESS");
                        transferMap.put("redisKey",businessMap.get("redisKey"));
                    }
                    String urlKey = kMap.get("urlKey");
                    String key = kMap.get("redisKey");
                    redisUtils.setObjex(key, transferMap, 1800);
                    String rechargeUrl = agentDomain + "/out/wechat/sendXhsRechargeMsg.do?key=" + urlKey;
                    rechargeMsg.append("- 确认充值请点击链接：" + rechargeUrl + "\n");

                }
                rechargeMsg.append("若信息有误请重新发送指令").append("\n");
            }
            //发送充值消息
            wxSaasService.sendRoomAtMessage(guid, rechargeMsg.toString(), roomConversationId, atList, ip);
        } catch (Exception e) {
            log.error("获取转账客户信息异常！{}", ExceptionUtils.getThrowables(e));
        }
    }

    public abstract String getXhsAccessToken(String appId);

    @Override
    public Result sendXhsRechargeMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String batchId = key.split("_")[0];
        String fundAccountID = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String lockKey = batchId.concat(":").concat(fundAccountID).concat(":").concat(timestamp);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 5)) {
                String rediskey = BaseConstant.WORK_WECHAT_CUST_XHS_RECHARGE_KEY.concat(batchId).concat(":").concat(fundAccountID).concat(":").concat(timestamp);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
//                    ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
//                    RechargeRunnable rechargeRunnable = new RechargeRunnable(transferMap, redisUtils, platformTransferFeginService, baseConfig
//                            , oceanQianchuanTransferService, oceanTransferService, feishuMessageTemplateUtil, feishuApassService,
//                            this, redissonClientTemplate, apassConfig);
//                    executor.submit(rechargeRunnable);

                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_XHS_RECHAGRE_EXCHANGE, RabbitMqConstant.WECHAT_XHS_RECHAGRE_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("充值中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    if(transferMap.containsKey("redisKey")){
                        redisUtils.delete((String) transferMap.get("redisKey"));
                    }
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.RECHARGE_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送充值消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }

    @Override
    public Result sendXhsRefundMsg(String key) {
        Result r = new Result();
        if (StringUtils.isBlank(key)) {
            r.setMsg(ExceptionEnum.PARAM_ERROR.getMsg());
            r.setCode(ExceptionEnum.PARAM_ERROR.getCode());
            return r;
        }
        String accountId = key.split("_")[0];
        String rfType = key.split("_")[1];
        String timestamp = key.split("_")[2];
        String lockKey = accountId.concat(":").concat(rfType).concat(":").concat(timestamp);
        try {
            if (redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, 7)) {
                String rediskey = BaseConstant.XHS_WORK_WECHAT_CUST_XHS_REFUND_KEY.concat(accountId).concat(":").concat(rfType).concat(":").concat(timestamp);
                if (redisUtils.exists(rediskey)) {
                    Map<String, Object> transferMap = (Map<String, Object>) redisUtils.getObj(rediskey);
//                    ThreadPoolExecutor executor = ThreadPoolUtil.getPool();
//                    RefundRunnable rechargeRunnable = new RefundRunnable(transferMap, redisUtils, platformTransferFeginService, baseConfig
//                            , oceanQianchuanTransferService, oceanTransferService, feishuMessageTemplateUtil, feishuApassService, apassConfig);
//                    executor.submit(rechargeRunnable);

                    CorrelationData correlationData = new CorrelationData();
                    correlationData.setId(key);
                    rabbitTemplate.convertAndSend(RabbitMqConstant.WECHAT_XHS_REFUND_EXCHANGE, RabbitMqConstant.WECHAT_XHS_REFUND_ROUTING_KEY, JsonUtils.toJson(transferMap), correlationData);
                    r.setMsg("退款中");
                    r.setCode(ResponseExceptionEnum.SUCCESS.getCode());
                    redisUtils.delete(rediskey);
                    return r;
                } else {
                    r.setMsg(ExceptionEnum.REFUND_EXPIRE_ERROR.getMsg());
                    r.setCode(ExceptionEnum.REFUND_EXPIRE_ERROR.getCode());
                    return r;
                }
            } else {
                r.setMsg(ExceptionEnum.RECLICKS_ERROR.getMsg());
                r.setCode(ExceptionEnum.RECLICKS_ERROR.getCode());
                return r;
            }
        } catch (Exception e) {
            log.error("点击链接发送退款消息异常！{}", ExceptionUtils.getThrowables(e));
            r.setMsg(ExceptionEnum.SYSTEM_ERROR.getMsg());
            r.setCode(ExceptionEnum.SYSTEM_ERROR.getCode());
            return r;
        } finally {
            //解锁
            redissonClientTemplate.unlock(lockKey);
        }
    }

    private void queryXhsAccountBalanceMsgDeal(String content, String roomConversationId, String senderName, String guid, String ip) {

        List<String> advertiserIds = new ArrayList<>();
        // 使用正则表达式匹配钱包ID和充值金额
        Pattern pattern = Pattern.compile("投放账号ID[：:](\\d+)");
        Matcher matcher = pattern.matcher(content.replaceAll("\\p{Z}", ""));
        String msgType="1";
        while (matcher.find()) {
            // group(1)获取第一个捕获组，即账号ID
            advertiserIds.add(matcher.group(1));
            msgType="1";
        }

        Pattern pattern2 = Pattern.compile("子账号ID(\\：|\\:)([a-zA-Z0-9]+)");
        Matcher matcher2 = pattern2.matcher(content);
        while (matcher2.find()) {
            advertiserIds.add(matcher2.group(2));
            msgType="2";
        }

        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if (CollectionUtil.isEmpty(advertiserIds)) {
            log.error("消息格式不对，解析出错，消息内容：{}", content);
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送!", roomConversationId, atList, ip);
            return;
        }

        log.info("小红书-接收到的查询信息：{}", JSONUtil.toJsonStr(advertiserIds));

        try {

            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("查询广告账户余额，获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                log.error("查询失败，当前群聊未绑定客户");
                return;
            }

            //客户负责人的 openUserId
            String responsOpenUserId = cust.getResponsOpenUserId();
            //群名称
            String groupName = cust.getGroupName();

            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                log.error("查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符");
                return;
            }

            // 2.判断投放账号ID是否存在
            Result<Map<String, GetXhsAdvertiserInfoRespVo>> getAdvResult = null;
            if(msgType==null||msgType.equals("1")){
                getAdvResult = xhsAdvertiserAcctFeginService.queryByCampaignAccountId(advertiserIds);
            }else{
                getAdvResult = xhsAdvertiserAcctFeginService.queryBySubAdvertiserId(advertiserIds);
            }

            if (!getAdvResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("获取广告账户客户失败，code:{},msg:{}", getAdvResult.getCode(), getAdvResult.getMsg());
                return;
            }

            //未查询到的广告账户id
            List<String> notFundAdvertiserIds = advertiserIds;
            //查询到的广告账户id
            List<String> FundAdvertiserIds = getAdvResult.getData().keySet().stream().distinct().collect(Collectors.toList());
            notFundAdvertiserIds.removeAll(FundAdvertiserIds);
            if (CollectionUtil.isNotEmpty(notFundAdvertiserIds)) {
                //如果获取广告账户为空，则说明广告账户未在 管理系统添加，发送未找到广告账户错误
                String errMsg = "查询失败，请联系销售处理！";
                //发送微信消息
                wxSaasService.sendRoomAtMessage(guid, errMsg, roomConversationId, atList, ip);
                //发送飞书消息  发送群绑定的所属客户负责人飞书消息，未找到广告账户id
                feishuMessageTemplateUtil.sendXhsGetAdvInfoFailMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, notFundAdvertiserIds, msgType,TransferTypeEnum.RECHARGE);
                log.error("查询失败，未找到广告账户id");
                return;
            }

            // 3.判断广告账户所属客户和当前群聊绑定客户是否一致
            //与群绑定客户不同的广告账户id
            List<String> advertiserIdsByCustNoEquals =null;
            if(msgType.equals("1")){
                advertiserIdsByCustNoEquals = getAdvResult.getData().values().stream().filter(x -> !cust.getId().equals(x.getCustId())).map(x -> x.getCampaignAccountId()).distinct().collect(Collectors.toList());
            }else{
                advertiserIdsByCustNoEquals = getAdvResult.getData().values().stream().filter(x -> !cust.getId().equals(x.getCustId())).map(x -> x.getSubAdvertiserId()).distinct().collect(Collectors.toList());
            }
            if (CollectionUtil.isNotEmpty(advertiserIdsByCustNoEquals)) {
                //如果当前群聊绑定的客户和广告账户所属的客户不一致，则发送 客户不一致的错误  微信消息
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                //发送飞书消息  发送 广告账户与客户不匹配 飞书消息
                feishuMessageTemplateUtil.sendXhsQueryCustAndAdvNotMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, advertiserIdsByCustNoEquals,msgType,TransferTypeEnum.RECHARGE);
                log.error("查询失败，广告账户与客户不匹配");
                return;
            }

            List<Long> agentIds = getAdvResult.getData().values().stream().map(GetXhsAdvertiserInfoRespVo::getAgentId).distinct().collect(Collectors.toList());
            Map<Long, String> tokenMap = new HashMap<>();
            for (Long xhsAgentId : agentIds) {
                if (tokenMap.containsKey(xhsAgentId)) {
                    continue;
                }
                String agentTypeOcean = GlobalConstant.AGENT_TYPE_XHS_SPOTLIGHT;
                //通过代理商 +授权类型 获取授权信息
                Result<List<OneStopAuthInfoRespVo>> adAuthInfoResult = oneStopAuthInfoFeignService.findAgentIdAndAuthTypeCode(xhsAgentId, agentTypeOcean);
                if (!adAuthInfoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                    log.error("获取授权信息失败，code:{},msg:{}", adAuthInfoResult.getCode(), adAuthInfoResult.getMsg());
                    //debug
                    wxSaasService.sendRoomAtMessage(guid, "查询失败，获取授权信息失败！", roomConversationId, atList, ip);
                    return;
                }
                List<OneStopAuthInfoRespVo> authInfoList = adAuthInfoResult.getData();
                if (CollectionUtils.isEmpty(authInfoList)) {
                    log.error("获取授权信息为空,agentId:{},agentType:{}", xhsAgentId, agentTypeOcean);
                    wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                    // 发送飞书消息  发送 获取一站式授权信息为空 飞书消息
                    feishuMessageTemplateUtil.sendOneStopAuthNotFindMatchMsg(cust.getCorporateId(), responsOpenUserId, cust.getCustName(), groupName, TransferTypeEnum.RECHARGE);
                    return;
                }
                log.info("小红书查询-授权信息：{}", JSONUtil.toJsonStr(adAuthInfoResult.getData()));

                //校验token
                OneStopAuthInfoRespVo oneStopAuthInfoRespVo = authInfoList.get(0);
                String accessToken = this.getXhsAccessToken(oneStopAuthInfoRespVo.getAppId());

                // 4.判断token是否失效
                if (StringUtils.isBlank(accessToken)) {
                    wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                    //发送飞书消息 小红书token失效提醒
                    feishuMessageTemplateUtil.sendGetTokenFailMsgTwoByXhs(cust.getGroupName(), cust.getCustName(), cust.getCorporateId(), cust.getResponsOpenUserId());
                    log.error("查询失败，小红书token失效");
                    return;
                }

                tokenMap.put(xhsAgentId, accessToken);
            }

            //查询余额入参
            List<QueryXhsTransferBalanceReq> queryParam = new ArrayList<>();
            QueryXhsTransferBalanceReq req = null;
            //根据token分组
            Map<String, List<GetXhsAdvertiserInfoRespVo>> advertiserMap = getAdvResult.getData().values().stream().collect(Collectors.groupingBy(x -> tokenMap.get(x.getAgentId())));
            for (Map.Entry<String, List<GetXhsAdvertiserInfoRespVo>> entry : advertiserMap.entrySet()) {
                req = new QueryXhsTransferBalanceReq();
                req.setAgentId(entry.getValue().get(0).getAgentId());
                req.setToken(entry.getKey());
                req.setVirtualSellerId(entry.getValue().get(0).getXhsAcctTypeInfoReqVoList().get(0).getAcctId());
                req.setSubAdvertiserId(entry.getValue().stream().map(GetXhsAdvertiserInfoRespVo::getSubAdvertiserId).distinct().collect(Collectors.toList()));
                queryParam.add(req);
            }

            //调用接口 查询广告账户余额
            Result<List<QueryXhsTransferBalanceResp>> transferBalanceListResult = xhsTransferService.queryXhsTransferBalance(queryParam);
            if (!ResponseExceptionEnum.SUCCESS.getCode().equals(transferBalanceListResult.getCode()) || CollectionUtil.isEmpty(transferBalanceListResult.getData())) {
                wxSaasService.sendRoomAtMessage(guid, "查询账户余额失败：" + transferBalanceListResult.getMsg(), roomConversationId, atList, ip);
                return;
            }

            //子账户id对应投放账户id
            String msg = null;
            if (msgType.equals("1")) {
                Map<String, String> campaignAccountIdMap = getAdvResult.getData().values().stream().collect(Collectors.toMap(GetXhsAdvertiserInfoRespVo::getSubAdvertiserId, GetXhsAdvertiserInfoRespVo::getCampaignAccountId));
                // 拼接消息体
                List<QueryXhsTransferBalanceResp> transferBalanceList = transferBalanceListResult.getData();
                    msg = transferBalanceList.stream().map(x -> {
                    String str = "\n投放账户ID：" + campaignAccountIdMap.get(x.getVsellerId())
                            + "\n现金余额：" + x.getCashAmount().toPlainString()
                            + "\n赔付返货余额：" + x.getCompensationReturnAmount().toPlainString()
                            + "\n授信余额："+x.getCreditGrantingAmount().toPlainString();
                    return str;
                }).collect(Collectors.joining("\n"));
            }else{
                // 拼接消息体
                List<QueryXhsTransferBalanceResp> transferBalanceList = transferBalanceListResult.getData();
                    msg = transferBalanceList.stream().map(x -> {
                    String str = "\n子账户ID：" + x.getVsellerId()
                            + "\n现金余额：" + x.getCashAmount().toPlainString()
                            + "\n赔付返货余额：" + x.getCompensationReturnAmount().toPlainString()
                            + "\n授信余额: "+x.getCreditGrantingAmount().toPlainString();
                    return str;
                }).collect(Collectors.joining("\n"));
            }

            log.info(msg);
            //发送消息
            wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);

        } catch (Exception e) {
            log.error("查询小红书广告账户余额失败，异常信息：{}", ExceptionUtils.getThrowables(e));
        }
    }


    private void querySubjectInvoiceAmountMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid){
        String queryTime = null;
        List<String> subjectNames = new ArrayList<>();
        // 提取查询时间
        Pattern timePattern = Pattern.compile("查询时间[\\:：](.*?)(?=主体名称|$)");
        Matcher timeMatcher = timePattern.matcher(content);
        if (timeMatcher.find()) {
            queryTime = timeMatcher.group(1).trim();
        }
        // 提取所有主体名称
        Pattern namePattern = Pattern.compile("主体名称[\\:：](.*?)(?=主体名称|$)");
        Matcher nameMatcher = namePattern.matcher(content);
        while (nameMatcher.find()) {
            subjectNames.add(nameMatcher.group(1).trim());
        }
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        if(CollectionUtils.isEmpty(subjectNames)){
            wxSaasService.sendRoomAtMessage(guid, "消息识别失败，请检查格式后重新发送！", roomConversationId, atList, ip);
        }
        try {
            if(!StringUtils.isBlank(queryTime)&& !isValidTime(queryTime)){
                String msg = "主体开票余额查询失败\n失败原因：只可查询2025-3及以后月份数据";
                wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                return;
            }
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "充值失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                log.error("查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符");
                return;
            }
            Long corporateId = cust.getCorporateId();
            String openUserId = cust.getResponsOpenUserId();
            //群名称
            String groupName = cust.getGroupName();
            String custId = cust.getId();
            List<String> sname = subjectNames.stream().map(x -> x.replaceAll("（", "(").replaceAll("）", ")")).collect(Collectors.toList());
            QueryBySubjectNamesReqVo reqVo = new QueryBySubjectNamesReqVo();
            reqVo.setCustId(custId);
            reqVo.setList(sname);
            Result<Map<String, GetPayAcctRespVo>> payAcctResult = customerPayAcctFeginService.queryBySubjectNames(reqVo);
            if (!payAcctResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("查询打款账户失败！code:{},msg:{}", payAcctResult.getCode(), payAcctResult.getMsg());
                return;
            }
            Map<String, GetPayAcctRespVo> payAcctMap = payAcctResult.getData();
            List<String> subjectNameNotFindList  =  new ArrayList<>();
            for (String subjectName : subjectNames){
                String sn = subjectName.replaceAll("（", "(").replaceAll("）", ")");
                if(!payAcctMap.containsKey(sn)){
                    subjectNameNotFindList.add(subjectName);
                }
            }
            if(!subjectNameNotFindList.isEmpty()){
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendSubjectNotFindMsg(corporateId, openUserId, groupName, cust.getCustName(), subjectNameNotFindList);
                return;
            }
            List<String> subjectNameCustIdNotMatchList = new ArrayList<>();
            for (Map.Entry<String,GetPayAcctRespVo> entry: payAcctMap.entrySet()){
                if(!custId.equals(entry.getValue().getCustId())){
                    subjectNameCustIdNotMatchList.add(entry.getKey());
                }
            }
            if (!subjectNameCustIdNotMatchList.isEmpty()){
                wxSaasService.sendRoomAtMessage(guid, "查询失败，请联系销售处理！", roomConversationId, atList, ip);
                feishuMessageTemplateUtil.sendSubjectNotMatchCustMsg(corporateId, openUserId, groupName, cust.getCustName(), subjectNameNotFindList);
                return;
            }
            String startDate = null;
            String endDate = null;
            if (!StringUtils.isBlank(queryTime)){

                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-M"); // M 兼容单双位月份
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                // 2. 解析为 YearMonth 对象
                YearMonth yearMonth = YearMonth.parse(queryTime, inputFormatter);

                // 3. 获取当月第一天和最后一天，并格式化为字符串
                startDate = yearMonth.atDay(1).format(outputFormatter);
                endDate = yearMonth.atEndOfMonth().format(outputFormatter);

            }else {
                startDate = "2026-01-01";
                endDate = DateUtils.dateToStr(new Date(), "yyyy-MM-dd");
            }
            Result<List<SubjectInvoiceAmountRespVo>>  result= customerPayRecordFeginService.getSubjectInvoiceAmount(corporateId, subjectNames,custId, startDate, endDate);
            if (!result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("查询主体名称发票金额失败，code:{},msg:{}", result.getCode(), result.getMsg());
                return;
            }
            if (!CollectionUtils.isEmpty(result.getData())){
                StringBuilder sbMsg = new StringBuilder();
                for (SubjectInvoiceAmountRespVo  item : result.getData()){
                    sbMsg.append("主体名称：").append(item.getSubjectName()).append("\n");
                    sbMsg.append("总打款：").append(item.getPayAmount()).append("\n");
                    sbMsg.append("已开票：").append(item.getInvoicedAmount()).append("\n");
                    sbMsg.append("待开票：").append(item.getToBeInvoicedAmount()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sbMsg.toString(), roomConversationId, atList, ip);
            }else{
                wxSaasService.sendRoomAtMessage(guid, "没有查询到所属客户的主体打款记录！", roomConversationId, atList, ip);
            }
        }catch (Exception e){
            log.error("查询主体名称发票金额失败，异常信息：{}",ExceptionUtils.getStackTrace(e));
        }
    }



    private void queryCustSubjectInvoiceAmountMsgDeal(String content, String roomConversationId, String senderName, String ip, String guid){
        String queryTime = null;
        // 提取查询时间
        Pattern timePattern = Pattern.compile("查询时间[\\:：](.*?)(?=主体名称|$)");
        Matcher timeMatcher = timePattern.matcher(content);
        if (timeMatcher.find()) {
            queryTime = timeMatcher.group(1).trim();
        }
        List<String> atList = new ArrayList<>();
        atList.add(senderName);
        try {
            if(!StringUtils.isBlank(queryTime)&& !isValidTime(queryTime)){
                String msg = "主体开票余额查询失败\n失败原因：只可查询2025-3及以后月份数据";
                wxSaasService.sendRoomAtMessage(guid, msg, roomConversationId, atList, ip);
                return;
            }
            //1.通过群id+消息平台code 获取群绑定的客户
            Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
            if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())) {
                log.error("充值获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
                return;
            }
            GetCustByGroupIdRespVo cust = getCustResult.getData();
            if (cust == null) {
                //如果获取客户为空，则说明当前群未绑定客户，发送未绑定客户错误微信消息
                wxSaasService.sendRoomAtMessage(guid, "充值失败，当前群聊未绑定客户，请联系销售处理！", roomConversationId, atList, ip);
                return;
            }
            //获取当前机器人的企微账号
            Map<String, String> profileMap = wxSaasService.getProfile(guid, ip);
            String wechatUserId = profileMap.get("vid");
            if (!StringUtils.isBlank(cust.getWechatUserId()) && !wechatUserId.equals(cust.getWechatUserId())) {
                wxSaasService.sendRoomAtMessage(guid, "查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符！", roomConversationId, atList, ip);
                log.error("查询失败，当前机器人企微账户与客户绑定的机器人企微账户不符");
                return;
            }
            Long corporateId = cust.getCorporateId();
            String openUserId = cust.getResponsOpenUserId();
            //群名称
            String groupName = cust.getGroupName();
            String custId = cust.getId();

            String startDate = null;
            String endDate = null;
            if (!StringUtils.isBlank(queryTime)){

                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-M"); // M 兼容单双位月份
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                // 2. 解析为 YearMonth 对象
                YearMonth yearMonth = YearMonth.parse(queryTime, inputFormatter);

                // 3. 获取当月第一天和最后一天，并格式化为字符串
                startDate = yearMonth.atDay(1).format(outputFormatter);
                endDate = yearMonth.atEndOfMonth().format(outputFormatter);

            }else {
                startDate = "2026-01-01";
                endDate = DateUtils.dateToStr(new Date(), "yyyy-MM-dd");
            }
            Result<List<SubjectInvoiceAmountRespVo>>  result= customerPayRecordFeginService.getCustSubjectPayAmount(corporateId, custId, startDate, endDate);
            if (!result.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())){
                log.error("查询主体名称发票金额失败，code:{},msg:{}", result.getCode(), result.getMsg());
                return;
            }
            if (!CollectionUtils.isEmpty(result.getData())){
                StringBuilder sbMsg = new StringBuilder();
                for (SubjectInvoiceAmountRespVo  item : result.getData()){
                    sbMsg.append("主体名称：").append(item.getSubjectName()).append("\n");
                    sbMsg.append("总打款：").append(item.getPayAmount()).append("\n");
                    sbMsg.append("已开票：").append(item.getInvoicedAmount()).append("\n");
                    sbMsg.append("待开票：").append(item.getToBeInvoicedAmount()).append("\n");
                }
                wxSaasService.sendRoomAtMessage(guid, sbMsg.toString(), roomConversationId, atList, ip);
            }else{
                wxSaasService.sendRoomAtMessage(guid, "没有查询到所属客户的主体打款记录！", roomConversationId, atList, ip);
            }
        }catch (Exception e){
            log.error("查询主体名称发票金额失败，异常信息：{}",ExceptionUtils.getStackTrace(e));
        }
    }


    //  发送小红书群消息模版
    private boolean sendXhsGroupMsgDeal(String content,String roomConversationId,String senderName, String ip, String guid){
        //1.通过群id+消息平台code 获取群绑定的客户
        Result<GetCustByGroupIdRespVo> getCustResult = customerInfoFeginService.queryCustByGroupId(roomConversationId, BaseConstant.MESSAGE_PLATFORM_WECHAT);
        if (!getCustResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode())||getCustResult.getData()==null) {
            log.error("发送小红书kos获取群绑定的客户失败，code:{},msg:{}", getCustResult.getCode(), getCustResult.getMsg());
            return false;
        }
        String key = String.format(RedisKeyConstant.XHS_GROUP_MESSAGE_KEY, getCustResult.getData().getCorporateId());
        if (!redisUtils.exists(key)){
            return false;
        }
        List<String> passphraseList = redisUtils.lrange(key, 0, -1);
        if (CollectionUtils.isEmpty(passphraseList)) {
            return false;
        }
        for (String item : passphraseList) {
            if (content.contains(item)){
                Result<QueryXhsGroupMessageRespVo> queryXhsGroupMessageRespVoResult = xhsGroupMessageFeignService.queryXhsGroupMessage(getCustResult.getData().getCorporateId(), 2, content);
                if (queryXhsGroupMessageRespVoResult.getCode().equals(ResponseExceptionEnum.SUCCESS.getCode()) && queryXhsGroupMessageRespVoResult.getData().getIsOpen().equals(1)) {
                    wxSaasService.sendRoomAtMessage(guid, queryXhsGroupMessageRespVoResult.getData().getContent(), roomConversationId, Collections.singletonList(senderName),ip);
                    log.info("发送小红书群消息模版成功");
                }
                return true;
            }
        }
        return false;
    }

    /**
     * 判断查询时间是否在 2025年3月及以后
     * @param time 格式为 "yyyy-M" 或 "yyyy-MM"，例如 "2026-1"
     * @return true 如果时间 >= 2025年3月
     */
    private  boolean isValidTime(String time) {
        try {
            // 分割年份和月份
            String[] parts = time.split("-");
            int year = Integer.parseInt(parts[0].trim());
            int month = Integer.parseInt(parts[1].trim());

            // 判断年份和月份
            if (year > 2025) {
                return true;
            } else if (year == 2025) {
                return month >= 3;
            } else {
                return false;
            }
        } catch (NumberFormatException e) {
            // 格式解析失败，视为无效
            log.error("时间格式错误：{}", ExceptionUtils.getStackTrace(e));
            return false;
        }
    }
}
