package com.semple.manager.common.service.feishu.impl;

import com.lark.oapi.service.contact.v3.model.*;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.config.FeishuConfig;
import com.semple.manager.common.service.feishu.FeishuAuthService;
import com.semple.manager.common.service.feishu.FeishuMessageService;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName FeishuMessageServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/30 19:50
 * @Version 1.0
 */
@Service
@Slf4j
public class FeishuMessageServiceImpl implements FeishuMessageService {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private FeishuAuthService feishuAuthService;

    @Autowired
    private FeishuConfig feishuConfig;

    @Override
    public boolean sendCardMsgByPhone(String robotType,String iphone, String headline, String content, String colorText, String buttonName, String buttonLink) {
//        try {
//            log.info("通过手机号发送飞书消息： phone:{},robotType:{}",iphone,robotType);
//            String accessToken =null;
//            String appid =null;
//            String appSecret =null;
//
//            String style = "";
//            String txt = "";
//            if(robotType.equals(BaseConstant.FEISHU_ROBOT_TYPE_SEMPLE)){
//                if (!redisUtils.exists(BaseConstant.FEISHU_SEMPLE_ACCESSTOKEN)) {
//                    accessToken = feishuAuthService.getTenantAccessToken(appid, appSecret);
//                }else{
//                    accessToken = redisUtils.get(BaseConstant.FEISHU_SEMPLE_ACCESSTOKEN);
//                }
//                appid = feishuConfig.feishuRobotSempleAppId;
//                appSecret = feishuConfig.feishuRobotSempleAppSecret;
//
//                //标题+普通文本+红色文本+按钮
//                String style1 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+按钮
//                String style2 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+红色文本
//                String style3 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\"}}}";
//
//                //标题+普通文本
//                String style4 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\"}}}";
//                if (!StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style1;
//                    txt = "ctp_AAk5O6xzqdHO";
//                } else if (StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style2;
//                    txt = "ctp_AAk5q0NDtXcF";
//                } else if (!StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style3;
//                    txt = "ctp_AAkoQX3FYI5L";
//                } else if (StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style4;
//                    txt = "ctp_AAk5OHoQjcvL";
//                }
//
//
//            }else if(robotType.equals(BaseConstant.FEISHU_ROBOT_TYPE_BOXIN)){
//                if (!redisUtils.exists(BaseConstant.FEISHU_BOXIN_ACCESSTOKEN)) {
//                    accessToken =feishuAuthService.getTenantAccessToken(appid, appSecret);
//                }else{
//                    accessToken =redisUtils.get(BaseConstant.FEISHU_BOXIN_ACCESSTOKEN);
//                }
//                appid=feishuConfig.feishuRobotBoxinAppId;
//                appSecret = feishuConfig.feishuRobotBoxinAppSecret;
//
//                //标题+普通文本+红色文本+按钮
//                String style1 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+按钮
//                String style2 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+红色文本
//                String style3 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\"}}}";
//
//                //标题+普通文本
//                String style4 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\"}}}";
//                if (!StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style1;
//                    txt = "AAqHj67maYSW4";
//                } else if (StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style2;
//                    txt = "AAqHj6RfJXu8K";
//                } else if (!StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style3;
//                    txt = "AAqHj64TtfFhf";
//                } else if (StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style4;
//                    txt = "AAqHj6FUuCymm";
//                }
//            }
//
//
//            String msgType = "interactive";
//            List<String> iphones = new ArrayList<>();
//            iphones.add(iphone);
//
//
//
//
//            // 构建client
//            com.lark.oapi.Client client = com.lark.oapi.Client.newBuilder(appid, appSecret).build();
//
//            UUID uuid = UUID.randomUUID();
//            List<String> userIds = getUserIdByPhone(iphones,appid,appSecret);
//            for (int i = 0; i < userIds.size(); i++) {
//
//                // 创建请求对象
//                CreateMessageReq req = CreateMessageReq.newBuilder().receiveIdType("user_id").createMessageReqBody(CreateMessageReqBody.newBuilder().receiveId(userIds.get(i)).msgType(msgType).content("{\"type\": \"template\", \"data\": { \"template_id\":\"" + txt + "\", " + style).uuid(uuid.toString()).build()).build();
//
//                // 发起请求
//                CreateMessageResp resp = client.im().message().create(req);
//
//                // 处理服务端错误
//                if (!resp.success()) {
//                    log.error(String.format("code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
//                    return false;
//                }else{
//                    log.info("发送飞书消息成功！ phone:{}",iphone);
//                }
//            }
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
        return false;
    }

    @Override
    public boolean sendCardMsgByEmail(String robotType,String email, String headline, String content, String colorText, String buttonName, String buttonLink) {
//        try {
//            log.info("通过邮件发送飞书消息： email:{},robotType:{}",email,robotType);
//            String accessToken =null;
//            String appid =null;
//            String appSecret =null;
//            String style = "";
//            String txt = "";
//            if(robotType.equals(BaseConstant.FEISHU_ROBOT_TYPE_SEMPLE)){
//                if (!redisUtils.exists(BaseConstant.FEISHU_SEMPLE_ACCESSTOKEN)) {
//                    accessToken = feishuAuthService.getTenantAccessToken(appid, appSecret);
//                }else{
//                    accessToken = redisUtils.get(BaseConstant.FEISHU_SEMPLE_ACCESSTOKEN);
//                }
//                appid = feishuConfig.feishuRobotSempleAppId;
//                appSecret = feishuConfig.feishuRobotSempleAppSecret;
//                //标题+普通文本+红色文本+按钮
//                String style1 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+按钮
//                String style2 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+红色文本
//                String style3 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\"}}}";
//
//                //标题+普通文本
//                String style4 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\"}}}";
//                if (!StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style1;
//                    txt = "ctp_AAk5O6xzqdHO";
//                } else if (StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style2;
//                    txt = "ctp_AAk5q0NDtXcF";
//                } else if (!StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style3;
//                    txt = "ctp_AAkoQX3FYI5L";
//                } else if (StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style4;
//                    txt = "ctp_AAk5OHoQjcvL";
//                }
//            }else if(robotType.equals(BaseConstant.FEISHU_ROBOT_TYPE_BOXIN)){
//                if (!redisUtils.exists(BaseConstant.FEISHU_BOXIN_ACCESSTOKEN)) {
//                    accessToken =feishuAuthService.getTenantAccessToken(appid, appSecret);
//                }else{
//                    accessToken =redisUtils.get(BaseConstant.FEISHU_BOXIN_ACCESSTOKEN);
//                }
//                appid=feishuConfig.feishuRobotBoxinAppId;
//                appSecret = feishuConfig.feishuRobotBoxinAppSecret;
//                //标题+普通文本+红色文本+按钮
//                String style1 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+按钮
//                String style2 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\", \"buttonName\":\"" + buttonName + "\", \"link\":\"" + buttonLink + "\"}}}";
//
//                //标题+普通文本+红色文本
//                String style3 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\",\"colorText\":\"" + colorText + "\"}}}";
//
//                //标题+普通文本
//                String style4 = "\"template_variable\":{\"headline\":\"" + headline + "\",\"content\":\"" + content + "\"}}}";
//                if (!StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style1;
//                    txt = "AAqHj67maYSW4";
//                } else if (StringUtils.isEmpty(colorText) && !StringUtils.isEmpty(buttonLink)) {
//                    style = style2;
//                    txt = "AAqHj6RfJXu8K";
//                } else if (!StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style3;
//                    txt = "AAqHj64TtfFhf";
//                } else if (StringUtils.isEmpty(colorText) && StringUtils.isEmpty(buttonLink)) {
//                    style = style4;
//                    txt = "AAqHj6FUuCymm";
//                }
//            }
//
//
//            String msgType = "interactive";
//            List<String> emails = new ArrayList<>();
//            emails.add(email);
//
//
//
//
//            // 构建client
//            com.lark.oapi.Client client = com.lark.oapi.Client.newBuilder(appid, appSecret).build();
//
//            UUID uuid = UUID.randomUUID();
//            List<String> userIds = getUserIdByEmail(emails,appid,appSecret);
//            for (int i = 0; i < userIds.size(); i++) {
//                // 创建请求对象
//                CreateMessageReq req = CreateMessageReq.newBuilder().receiveIdType("user_id").createMessageReqBody(CreateMessageReqBody.newBuilder().receiveId(userIds.get(i)).msgType(msgType).content("{\"type\": \"template\", \"data\": { \"template_id\":\"" + txt + "\", " + style).uuid(uuid.toString()).build()).build();
//                // 发起请求
//                CreateMessageResp resp = client.im().message().create(req);
//                log.info("发送飞书消息返回结果：{}", JsonUtils.toJson(resp));
//                // 处理服务端错误
//                if (!resp.success()) {
//                    log.error(String.format("code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
//                    return false;
//                }
//            }
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
        return false;
    }


    public List<String> getUserIdByPhone(List<String> iphone,String appid,String appSecret) throws Exception {
        // 构建client
        com.lark.oapi.Client client = com.lark.oapi.Client.newBuilder(appid, appSecret).build();


        String[] iphoneStr = iphone.toArray(new String[iphone.size()]);;

        // 创建请求对象
        BatchGetIdUserReq req = BatchGetIdUserReq.newBuilder().userIdType("user_id").batchGetIdUserReqBody(BatchGetIdUserReqBody.newBuilder().mobiles(iphoneStr).includeResigned(true).build()).build();
        List<String> userList = new ArrayList<>();

        // 发起请求
        BatchGetIdUserResp resp = client.contact().user().batchGetId(req);
        log.info("发送飞书消息返回结果：{}", JsonUtils.toJson(resp));
        if (resp.success()) {
            BatchGetIdUserRespBody data = resp.getData();
            for (UserContactInfo userContactInfo : data.getUserList()) {
                String userId = userContactInfo.getUserId();
                userList.add(userId);
            }
        }else{
            log.error(String.format("发送飞书卡片消息失败 code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
        }
        return userList;
    }

    public List<String> getUserIdByEmail(List<String> email,String appid,String appSecret) throws Exception {
        // 构建client
        com.lark.oapi.Client client = com.lark.oapi.Client.newBuilder(appid, appSecret).build();


        String[] iphoneStr = email.toArray(new String[email.size()]);

        // 创建请求对象
        BatchGetIdUserReq req = BatchGetIdUserReq.newBuilder().userIdType("user_id").batchGetIdUserReqBody(BatchGetIdUserReqBody.newBuilder().emails(iphoneStr).includeResigned(true).build()).build();
        List<String> userList = new ArrayList<>();

        // 发起请求
        BatchGetIdUserResp resp = client.contact().user().batchGetId(req);
        log.error("获取用户返回结果，result:{}, email:{}",JsonUtils.toJson(resp),email);
        if(resp.success()){
            BatchGetIdUserRespBody data = resp.getData();
            for (UserContactInfo userContactInfo : data.getUserList()) {
                String userId = userContactInfo.getUserId();
                userList.add(userId);
            }
        }else{
            log.error("获取用户信息失败，code:{}, email:{}",resp.getCode(),iphoneStr);
            log.error(String.format("发送飞书卡片消息失败 code:%s,msg:%s,reqId:%s", resp.getCode(), resp.getMsg(), resp.getRequestId()));
        }
        return userList;
    }
}
