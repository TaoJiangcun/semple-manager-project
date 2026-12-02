package com.semple.manager.common.service.feishu.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.resp.QueryFeiShuMessageCardInfoRespVo;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.enums.ExceptionEnum;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.feishu.FeiShuImService;
import com.semple.manager.common.util.ApacheHttpClientUtil;
import com.semple.manager.feign.base.FeiShuMessageCardInfoFeignService;
import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;
import com.semple.manager.out.vo.resp.FeiShuGetChatRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.out.service.feishu.impl
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuImServiceImpl
 * @date 2024/8/22
 * @description 飞书群组实现
 */
@Slf4j
@Service
public class FeiShuImServiceImpl implements FeiShuImService {
    /** Pin失败只影响提醒效果，不改变已发送成功的消息及交易状态。 */
    protected boolean pinMessage(String tenantAccessToken, String messageId) {
        if (!StringUtils.hasText(tenantAccessToken) || !StringUtils.hasText(messageId)) {
            log.warn("飞书Pin消息失败：token或messageId为空，messageId:{}", messageId);
            return false;
        }
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + tenantAccessToken);
            headers.put("Content-Type", "application/json; charset=utf-8");
            String response = HttpClientUtils.doPost("https://open.feishu.cn/open-apis/im/v1/pins",
                    new JSONObject().put("message_id", messageId).toString(), headers);
            JSONObject result = new JSONObject(response);
            if (result.optInt("code", -1) == 0) {
                log.info("飞书消息Pin成功，messageId:{}", messageId);
                return true;
            }
            log.warn("飞书消息Pin失败，messageId:{},code:{},msg:{}", messageId,
                    result.optInt("code", -1), result.optString("msg"));
        } catch (Exception e) {
            log.warn("飞书消息Pin异常，messageId:{}，异常类型:{}", messageId, e.getClass().getSimpleName());
        }
        return false;
    }

    /** 取消Pin失败不影响主流程：卡片已更新、交易状态已变更，置顶仅影响提醒效果。 */
    @Override
    public Boolean unpinMessage(String tenantAccessToken, String messageId) {
        if (!StringUtils.hasText(tenantAccessToken) || !StringUtils.hasText(messageId)) {
            log.warn("飞书取消Pin消息失败：token或messageId为空，messageId:{}", messageId);
            return false;
        }
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + tenantAccessToken);
            headers.put("Content-Type", "application/json; charset=utf-8");
            String response = HttpClientUtils.doDelete(
                    "https://open.feishu.cn/open-apis/im/v1/pins/" + messageId, headers);
            JSONObject result = new JSONObject(response);
            if (result.optInt("code", -1) == 0) {
                log.info("飞书消息取消Pin成功，messageId:{}", messageId);
                return true;
            }
            log.warn("飞书消息取消Pin失败，messageId:{},code:{},msg:{}", messageId,
                    result.optInt("code", -1), result.optString("msg"));
        } catch (Exception e) {
            log.warn("飞书消息取消Pin异常，messageId:{}，异常类型:{}", messageId, e.getClass().getSimpleName());
        }
        return false;
    }


    @Autowired
    private BaseConfig baseConfig;

    @Autowired
    private FeiShuMessageCardInfoFeignService feiShuMessageCardInfoFeignService;



    @Autowired
    private ApacheHttpClientUtil apacheHttpClientUtil;


    @Autowired
    private RedisUtils redisUtils;


    @Override
    public FeiShuGetChatListRespVo getUserOrBotGroupList(String accessToken,String pageToken, Boolean openId) {
        List<FeiShuGetChatRespVo> feiShuGetChatRespVos = new ArrayList<>();
        String url = baseConfig.getUserOrBotGroupListUrl;
        if (openId){
            url = url + "&user_id_type=open_id";
        }
        if (StringUtils.hasLength(pageToken)){
            url = url + "&page_token="+pageToken;
        }
        Map<String, String> headers =new HashMap<>();
        headers.put("Authorization","Bearer "+accessToken);
        try {
            String resultStr = HttpClientUtils.doGet(url,headers);
            JSONObject resultJson = new JSONObject(resultStr);
            if (resultJson.has("code") && resultJson.getInt("code") == 0){
                JSONArray chats = resultJson.getJSONObject("data").getJSONArray("items");
                chats.forEach(
                        item -> {
                            JSONObject chat = (JSONObject) item;
                            if(!chat.getString("chat_status").equals("normal")){
                                return;
                            }
                            FeiShuGetChatRespVo feiShuGetChatRespVo = new FeiShuGetChatRespVo();
                            feiShuGetChatRespVo.setChatId(chat.getString("chat_id"));
                            feiShuGetChatRespVo.setExternal(chat.getBoolean("external"));
                            feiShuGetChatRespVo.setName(chat.getString("name"));
                            feiShuGetChatRespVos.add(feiShuGetChatRespVo);
                        }
                );
                FeiShuGetChatListRespVo feiShuGetChatListRespVo = new FeiShuGetChatListRespVo();
                feiShuGetChatListRespVo.setChats(feiShuGetChatRespVos);
                feiShuGetChatListRespVo.setPageToken(resultJson.getJSONObject("data").getString("page_token"));
                return feiShuGetChatListRespVo;
            }
            log.error("获取用户或机器人所在的群失败，result="+resultStr);
            return null;
        } catch (Exception e) {
            log.error("获取用户或机器人所在的群失败，{}",e.toString());
            return null;
        }
    }

    @Override
    public Map<String,Object> sendMessage(String tenantAccessToken, String receiveIdType, String receiveId, String msgType, String content) {
        Map<String, String> headers =new HashMap<>();
        headers.put("Authorization","Bearer "+tenantAccessToken);
        JSONObject data = new JSONObject();
        data.put("receive_id", receiveId);
        data.put("msg_type", msgType);
        data.put("content", content);
        Map<String,Object> resultMap = new HashMap<>();
        try {
            String resultStr = HttpClientUtils.doPost(String.format(baseConfig.getSendFeishuMessageUrl, receiveIdType), data.toString(), headers);
            JSONObject resultJson = new JSONObject(resultStr);
            if (!resultJson.has("code") || resultJson.getInt("code") != 0){
                log.error("发送飞书消息失败，result="+resultStr);
                resultMap.put("result", false);
                return resultMap;
            }
            JSONObject dataJson  = resultJson.getJSONObject("data");
            String messageId = dataJson.getString("message_id");
            resultMap.put("result", true);
            resultMap.put("messageId", messageId);
            return resultMap;
        } catch (IOException e) {
            log.error("发送飞书消息失败，{}",e.toString());
            resultMap.put("result", false);
            return resultMap;
        }
    }

    @Override
    public Boolean updateMessage(String tenantAccessToken, String messageId, String content) {
        Map<String, String> headers =new HashMap<>();
        headers.put("Authorization","Bearer "+tenantAccessToken);
        Map<String,Object> data = new HashMap<>();
        data.put("content", content);
        try {
            String resultStr = apacheHttpClientUtil.doPatch(String.format(baseConfig.getFeishuMessageUrl, messageId), JsonUtils.toJson(data), headers);
            log.info("更新飞书消息，result="+resultStr);
            JSONObject resultJson = new JSONObject(resultStr);
            if (!resultJson.has("code") || resultJson.getInt("code") != 0){
                log.error("更新飞书消息失败，result="+resultStr);
                return false;
            }
            return true;
        } catch (IOException e) {
            log.error("更新飞书消息失败，{}",e.toString());
            return false;
        }
    }

    @Override
    public Boolean sendInteractiveTextMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content,Boolean isGroup) {
        JSONObject contentJson = new JSONObject();
        Result<QueryFeiShuMessageCardInfoRespVo> feiShuMessageCardInfoRespVoResult = feiShuMessageCardInfoFeignService.findInternalOne(corporateId, 1L);
        if (!feiShuMessageCardInfoRespVoResult.getCode().equals("000000")){
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"获取飞书消息模版id失败");
        }
        if (feiShuMessageCardInfoRespVoResult.getData() == null){
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"飞书消息模版未配置");
        }
        contentJson.put("type", "template");
        JSONObject data = new JSONObject();
        data.put("template_id", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
        JSONObject templateVariable = new JSONObject();
        templateVariable.put("title", title);
        templateVariable.put("content", content);
        data.put("template_variable", templateVariable);
        contentJson.put("data", data);
        if (isGroup){
            return (Boolean) this.sendMessage(tenantAccessToken, "chat_id", receiveId, "interactive", contentJson.toString()).get("result");
        } else {
            return (Boolean)this.sendMessage(tenantAccessToken, "open_id", receiveId, "interactive", contentJson.toString()).get("result");
        }
    }

    @Override
    public Boolean sendInteractiveTextAndPromptMessage(Long corporateId, String tenantAccessToken, String receiveId,String title, String content, String prompt,Boolean isGroup) {
        Result<QueryFeiShuMessageCardInfoRespVo> feiShuMessageCardInfoRespVoResult = feiShuMessageCardInfoFeignService.findInternalOne(corporateId, 2L);
        if (!feiShuMessageCardInfoRespVoResult.getCode().equals("000000")){
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"获取飞书消息模版id失败");
        }
        if (feiShuMessageCardInfoRespVoResult.getData() == null){
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"飞书消息模版未配置");
        }
        JSONObject contentJson = new JSONObject();
        contentJson.put("type", "template");
        JSONObject data = new JSONObject();
        data.put("template_id", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
        JSONObject templateVariable = new JSONObject();
        templateVariable.put("title", title);
        templateVariable.put("content", content);
        templateVariable.put("content_r", prompt);
        data.put("template_variable", templateVariable);
        contentJson.put("data", data);
        if (isGroup){
            return (Boolean) this.sendMessage(tenantAccessToken, "chat_id", receiveId, "interactive", contentJson.toString()).get("result");
        } else {
            return (Boolean) this.sendMessage(tenantAccessToken, "open_id", receiveId, "interactive", contentJson.toString()).get("result");
        }
    }

    @Override
    public Boolean sendInteractiveTextAndButtonMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String buttonName, String buttonUrl, Boolean isGroup, String id) {
        Result<QueryFeiShuMessageCardInfoRespVo> feiShuMessageCardInfoRespVoResult = feiShuMessageCardInfoFeignService.findInternalOne(corporateId, 3L);
        if (!feiShuMessageCardInfoRespVoResult.getCode().equals("000000")) {
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取飞书消息模版id失败");
        }
        if (feiShuMessageCardInfoRespVoResult.getData() == null) {
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "飞书消息模版未配置");
        }
        JSONObject contentJson = new JSONObject();
        contentJson.put("type", "template");
        JSONObject data = new JSONObject();
        data.put("template_id", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
        JSONObject templateVariable = new JSONObject();
        templateVariable.put("title", title);
        templateVariable.put("content", content);
        templateVariable.put("buttonName", buttonName);
        templateVariable.put("url", buttonUrl);
        data.put("template_variable", templateVariable);
        contentJson.put("data", data);

        Map<String, Object> resultMap = null;
        if (isGroup) {
            resultMap = this.sendMessage(tenantAccessToken, "chat_id", receiveId, "interactive", contentJson.toString());
        } else {
            resultMap = this.sendMessage(tenantAccessToken, "open_id", receiveId, "interactive", contentJson.toString());
        }

        if ((Boolean) resultMap.get("result")) {
            if (org.apache.commons.lang3.StringUtils.isNotBlank(id)) {
                String messageId = (String) resultMap.get("messageId");
                Map<String, Object> msgMap = new HashMap<>();
                msgMap.put("messageId", messageId);
                msgMap.put("templateVariable", templateVariable.toString());
                msgMap.put("templateId", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
                redisUtils.setObj(String.format(RedisKeyConstant.FEISHU_MESSAGE_CORPORATEID_CONTENT_KEY, id, String.valueOf(corporateId)), msgMap);
            }
            return true;
        } else {
            return false;
        }
    }


    @Override
    public Boolean sendInteractiveTextAndTwoButtonMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String buttonName, String buttonUrl, String buttonName2, String buttonUrl2, Boolean isGroup,String id) {
        return sendInteractiveTextAndTwoButtonMessage(corporateId, tenantAccessToken, receiveId, title, content,
                buttonName, buttonUrl, buttonName2, buttonUrl2, isGroup, id, false);
    }

    @Override
    public Boolean sendInteractiveTextAndTwoButtonMessage(Long corporateId, String tenantAccessToken, String receiveId,
            String title, String content, String buttonName, String buttonUrl, String buttonName2,
            String buttonUrl2, Boolean isGroup, String id, boolean pin) {
        Result<QueryFeiShuMessageCardInfoRespVo> feiShuMessageCardInfoRespVoResult = feiShuMessageCardInfoFeignService.findInternalOne(corporateId, 4L);
        if (!feiShuMessageCardInfoRespVoResult.getCode().equals("000000")){
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"获取飞书消息模版id失败");
        }
        if (feiShuMessageCardInfoRespVoResult.getData() == null) {
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "飞书消息模版未配置");
        }
        JSONObject contentJson = new JSONObject();
        contentJson.put("type", "template");
        JSONObject data = new JSONObject();
        data.put("template_id", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
        JSONObject templateVariable = new JSONObject();
        templateVariable.put("title", title);
        templateVariable.put("content", content);
        templateVariable.put("buttonName", buttonName);
        templateVariable.put("url", buttonUrl);
        templateVariable.put("buttonName2", buttonName2);
        templateVariable.put("url2", buttonUrl2);
        data.put("template_variable", templateVariable);
        contentJson.put("data", data);
        if (isGroup){
            Map<String,Object> resultMap =this.sendMessage(tenantAccessToken, "chat_id", receiveId, "interactive", contentJson.toString());
            if((Boolean) resultMap.get("result")){
                String messageId = (String) resultMap.get("messageId");
                Map<String,Object> msgMap =new HashMap<>();
                msgMap.put("messageId", messageId);
                msgMap.put("templateVariable",templateVariable.toString());
                msgMap.put("templateId", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
                redisUtils.setObj(String.format(RedisKeyConstant.FEISHU_MESSAGE_CONTENT_KEY, id), msgMap);
                if (pin) {
                    pinMessage(tenantAccessToken, messageId);
                }
                return true;
            }else {
                return false;
            }
        } else {
            Map<String,Object> resultMap = this.sendMessage(tenantAccessToken, "open_id", receiveId, "interactive", contentJson.toString());
            if((Boolean) resultMap.get("result")){
                String messageId = (String) resultMap.get("messageId");
                Map<String,Object> msgMap =new HashMap<>();
                msgMap.put("messageId", messageId);
                msgMap.put("templateVariable",templateVariable.toString());
                msgMap.put("templateId", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
                redisUtils.setObj(String.format(RedisKeyConstant.FEISHU_MESSAGE_CONTENT_KEY, id), msgMap);
                return true;
            }else {
                return false;
            }
        }
    }
    @Override
    public Boolean sendInteractiveTextAndButtonMessageAndUser(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String buttonName, String buttonUrl, String openUserId, String userName, Boolean isGroup) {
        Result<QueryFeiShuMessageCardInfoRespVo> feiShuMessageCardInfoRespVoResult = feiShuMessageCardInfoFeignService.findInternalOne(corporateId, 3L);
        if (!feiShuMessageCardInfoRespVoResult.getCode().equals("000000")){
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"获取飞书消息模版id失败");
        }
        if (feiShuMessageCardInfoRespVoResult.getData() == null){
            throw new OutServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(),"飞书消息模版未配置");
        }
        JSONObject contentJson = new JSONObject();
        contentJson.put("type", "template");
        JSONObject data = new JSONObject();
        data.put("template_id", feiShuMessageCardInfoRespVoResult.getData().getTemplateId());
        JSONObject templateVariable = new JSONObject();
        templateVariable.put("title", title);
        templateVariable.put("content", content);
        templateVariable.put("buttonName", buttonName);
        templateVariable.put("url", buttonUrl);
        templateVariable.put("user_id", openUserId);
        templateVariable.put("user_name", userName);
        data.put("template_variable", templateVariable);
        contentJson.put("data", data);
        if (isGroup){
            return (Boolean) this.sendMessage(tenantAccessToken, "chat_id", receiveId, "interactive", contentJson.toString()).get("result");
        } else {
            return (Boolean) this.sendMessage(tenantAccessToken, "open_id", receiveId, "interactive", contentJson.toString()).get("result");
        }
    }
}
