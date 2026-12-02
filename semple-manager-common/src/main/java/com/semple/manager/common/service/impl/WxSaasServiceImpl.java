package com.semple.manager.common.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.out.vo.resp.WechatMsgRespVo;
import com.semple.manager.utils.constant.RabbitMqConstant;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Base64Utils;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.SerializeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.Transaction;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class WxSaasServiceImpl implements WxSaasService {


    @Autowired
    private RedisUtils redisUtils;



    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Override
    public boolean sendImage(String guid, String conversationId, String fileId, Integer size, Integer imageWidth, Integer imageHeight, String aesKey, String md5, String ip,String url) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("conversation_id", conversationId);
        paramJson.put("file_id", fileId);
        paramJson.put("size", size);
        paramJson.put("image_width", imageWidth);
        paramJson.put("image_height", imageHeight);
        paramJson.put("aes_key", aesKey);
        paramJson.put("md5", md5);
        paramJson.put("is_hd", false);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/msg/send_image";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                if (reultJson.optJSONObject("data") != null) {
                    String msgId = reultJson.getJSONObject("data").optString("msgId");
                    Long sendTime = System.currentTimeMillis() / 1000;
                    if (StringUtils.isNotBlank(msgId)&&StringUtils.isNotBlank(url)) {
                        msgSave(msgId, url, conversationId, guid, sendTime, ip,"2");
                    }
                }
                return Boolean.TRUE;
            } else {
                String sendResult1 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                JSONObject reultJson1 = new JSONObject(sendResult1);
                int errCode1 = reultJson1.getInt("error_code");
                if (errCode1 == 0) {
                    if (reultJson1.optJSONObject("data") != null) {
                        String msgId = reultJson1.getJSONObject("data").optString("msgId");
                        Long sendTime = System.currentTimeMillis() / 1000;
                        if (StringUtils.isNotBlank(msgId)&&StringUtils.isNotBlank(url)) {
                            msgSave(msgId, url, conversationId, guid, sendTime, ip,"2");
                        }
                    }
                    return Boolean.TRUE;
                }else{
                    String sendResult2 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                    JSONObject reultJson2 = new JSONObject(sendResult2);
                    int errCode2 = reultJson2.getInt("error_code");
                    if (errCode2 == 0) {
                        if (reultJson2.optJSONObject("data") != null) {
                            String msgId = reultJson2.getJSONObject("data").optString("msgId");
                            Long sendTime = System.currentTimeMillis() / 1000;
                            if (StringUtils.isNotBlank(msgId)&&StringUtils.isNotBlank(url)) {
                                msgSave(msgId, url, conversationId, guid, sendTime, ip,"2");
                            }
                        }
                        return Boolean.TRUE;
                    }else{
                        return Boolean.FALSE;
                    }
                }
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return Boolean.FALSE;
    }

    @Override
    public JSONObject cdnC2cUpload(String guid, String path, String ip) {
        path = StringEscapeUtils.unescapeJava(path);
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("file_type", 2);
        paramJson.put("file_path", "/usr/local/pic/"+getInternalIp()+"/" + path);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/cdn/c2c_upload";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            String errorMessage = reultJson.getString("error_message");
            if (errCode == 0) {
                JSONObject dataJson = reultJson.getJSONObject("data");
                return dataJson;
            } else {
                if(errorMessage.contains("upload file_path not exists")){
                    String picIp;
                    if(getInternalIp().equals("172.16.0.175")){
                        picIp= "172.16.0.174";
                    }else{
                        picIp= "172.16.0.175";
                    }
                    paramJson.put("file_path", "/usr/local/pic/"+picIp+"/" + path);
                    String sendResult2 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                    JSONObject reultJson2 = new JSONObject(sendResult2);
                    int errCode2 = reultJson2.getInt("error_code");
                    String errorMessage2 = reultJson2.getString("error_message");
                    if(errCode2 == 0){
                        JSONObject dataJson2 = reultJson2.getJSONObject("data");
                        return dataJson2;
                    }else{
                        //更新CDN规则
                        String updateCdnRuleUrl = "http://" + ip + ":8087/cdn/update_cdn_rule";
                        Map<String, Object> updateCdnRuleParam = new HashMap<String, Object>();
                        updateCdnRuleParam.put("guid", guid);
                        String updateCdnRuleResult = HttpClientUtils.doPost(updateCdnRuleUrl, JsonUtils.toJson(updateCdnRuleParam));
                        JSONObject updateCdnRuleJson = new JSONObject(updateCdnRuleResult);
                        int updateRuleCode = updateCdnRuleJson.getInt("error_code");
                        if (updateRuleCode == 0) {
                            String sendResult1 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                            JSONObject reultJson1 = new JSONObject(sendResult1);
                            int errCode1 = reultJson1.getInt("error_code");
                            if (errCode1 == 0) {
                                JSONObject dataJson = reultJson1.getJSONObject("data");
                                return dataJson;
                            } else {
                                String sendResult3 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                                JSONObject reultJson3 = new JSONObject(sendResult3);
                                int errCode3 = reultJson3.getInt("error_code");
                                if (errCode3 == 0) {
                                    JSONObject dataJson = reultJson3.getJSONObject("data");
                                    return dataJson;
                                } else {
                                    return null;
                                }
                            }
                        }
                    }
                }else {
                    //更新CDN规则
                    String updateCdnRuleUrl = "http://" + ip + ":8087/cdn/update_cdn_rule";
                    Map<String, Object> updateCdnRuleParam = new HashMap<String, Object>();
                    updateCdnRuleParam.put("guid", guid);
                    String updateCdnRuleResult = HttpClientUtils.doPost(updateCdnRuleUrl, JsonUtils.toJson(updateCdnRuleParam));
                    JSONObject updateCdnRuleJson = new JSONObject(updateCdnRuleResult);
                    int updateRuleCode = updateCdnRuleJson.getInt("error_code");
                    if (updateRuleCode == 0) {
                        String sendResult1 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                        JSONObject reultJson1 = new JSONObject(sendResult1);
                        int errCode1 = reultJson1.getInt("error_code");
                        if (errCode1 == 0) {
                            JSONObject dataJson = reultJson1.getJSONObject("data");
                            return dataJson;
                        } else {
                            String sendResult2 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                            JSONObject reultJson2 = new JSONObject(sendResult2);
                            int errCode2 = reultJson2.getInt("error_code");
                            if (errCode2 == 0) {
                                JSONObject dataJson = reultJson2.getJSONObject("data");
                                return dataJson;
                            } else {
                                return null;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }


    @Override
    public JSONObject cloudCdnC2cUpload(String guid, String url, String ip) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("file_type", 2);
        paramJson.put("url", url);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/cloud/cdn_c2c_upload";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            String errorMessage = reultJson.getString("error_message");
            if (errCode == 0) {
                JSONObject dataJson = reultJson.getJSONObject("data");
                return dataJson;
            } else {
                    //更新CDN规则
                    String updateCdnRuleUrl = "http://" + ip + ":8087/cdn/update_cdn_rule";
                    Map<String, Object> updateCdnRuleParam = new HashMap<String, Object>();
                    updateCdnRuleParam.put("guid", guid);
                    String updateCdnRuleResult = HttpClientUtils.doPost(updateCdnRuleUrl, JsonUtils.toJson(updateCdnRuleParam));
                    JSONObject updateCdnRuleJson = new JSONObject(updateCdnRuleResult);
                    int updateRuleCode = updateCdnRuleJson.getInt("error_code");
                    if (updateRuleCode == 0) {
                        String sendResult1 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                        JSONObject reultJson1 = new JSONObject(sendResult1);
                        int errCode1 = reultJson1.getInt("error_code");
                        if (errCode1 == 0) {
                            JSONObject dataJson = reultJson1.getJSONObject("data");
                            return dataJson;
                        } else {
                            String sendResult2 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                            JSONObject reultJson2 = new JSONObject(sendResult2);
                            int errCode2 = reultJson2.getInt("error_code");
                            if (errCode2 == 0) {
                                JSONObject dataJson = reultJson2.getJSONObject("data");
                                return dataJson;
                            } else {
                                return null;
                            }
                        }
                    }
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }


    @Override
    public boolean exitRoom(List<String> roomConversationIds, String guid, String ip, Long id, Long recordId) {
        for (String roomConversationId : roomConversationIds) {
            Map<String, Object> paramJson = new HashMap<String, Object>();
            paramJson.put("guid", guid);
            roomConversationId = roomConversationId.replace("R:", "");
            paramJson.put("room_id", roomConversationId);
            Map<String, String> header = new HashMap<>();
            header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
            header.put("Content-Type", "application/json");
            try {
                String wechatSendMsgUrl = "http://" + ip + ":8087/room/quit_room";
                String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                JSONObject reultJson = new JSONObject(sendResult);
                int errCode = reultJson.getInt("error_code");
                if (errCode == 0) {
                    if (redisUtils.exists(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id, recordId))) {
                        redisUtils.lrem(String.format(RedisKeyConstant.WECHAT_XBOT_CHANGE_FAIL_EXIT_ROOM_KEY, id, recordId), roomConversationId);
                    }
                    return true;
                } else {
                    return false;
                }
            } catch (Exception e) {
                log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
            }

        }
        return false;
    }


    @Override
    public boolean exitRoom(String roomConversationId, String guid, String ip) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        roomConversationId = roomConversationId.replace("R:", "");
        paramJson.put("room_id", roomConversationId);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/room/quit_room";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }

        return false;
    }

    @Override
    public String getRoomInfo(String roomConversationId, String guid, String ip) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        roomConversationId = roomConversationId.replace("R:", "");
        List<String> roomList = new ArrayList<>();
        roomList.add(roomConversationId);
        paramJson.put("room_list", roomList);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/room/batch_get_room_detail";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                JSONObject dataJson = reultJson.getJSONObject("data");
                JSONArray roominfos = dataJson.getJSONArray("roominfos");
                JSONObject roominfo = roominfos.getJSONObject(0);
                JSONObject info = roominfo.getJSONObject("info");
                return StringUtils.isEmpty(info.getString("roomname"))? null: new String(Base64Utils.decode(info.getString("roomname")));
            } else {
                return "";
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return "";
    }

    @Override
    public List<String> getRoomMemberRemoteIds(String guid, String roomId, String ip) {
        List<String> remoteIds = new ArrayList<>();
        if (StringUtils.isAnyBlank(guid, roomId, ip)) {
            return remoteIds;
        }

        Map<String, Object> paramJson = new HashMap<>();
        paramJson.put("guid", guid);
        paramJson.put("room_id", roomId.replace("R:", ""));
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String url = "http://" + ip + ":23546/room/batch_get_member_detail";
            String response = HttpClientUtils.doPost(url, JsonUtils.toJson(paramJson), header);
            JSONObject responseJson = new JSONObject(response);
            if (responseJson.optInt("error_code", -1) != 0) {
                return remoteIds;
            }
            JSONObject data = responseJson.optJSONObject("data");
            JSONArray members = data == null ? null : data.optJSONArray("members");
            if (members == null) {
                return remoteIds;
            }
            for (int i = 0; i < members.length(); i++) {
                JSONObject memberEntry = members.optJSONObject(i);
                JSONObject member = memberEntry == null ? null : memberEntry.optJSONObject("member");
                String remoteId = member == null ? null : member.optString("remoteId", null);
                if (StringUtils.isNotBlank(remoteId)) {
                    remoteIds.add(remoteId);
                }
            }
        } catch (Exception e) {
            log.error("获取群成员 remoteId 失败，roomId:{}，ip:{}，异常:{}", roomId, ip, ExceptionUtils.getStackTrace(e));
        }
        return remoteIds;
    }




    @Override
    public Map<String, String> getProfile(String guid, String ip) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/user/get_profile";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                JSONObject dataJson = reultJson.getJSONObject("data");
                if (dataJson != null && !dataJson.isNull("persons")) {
                    Map<String, String> resultMap = new HashMap<>();
                    JSONArray personsArray = dataJson.getJSONArray("persons");
                    JSONObject personJson = personsArray.getJSONObject(0);
                    String vid = personJson.getString("vid");
                    JSONObject infoJson = personJson.getJSONObject("info");
                    String userName = infoJson.getString("name");
                    String iconUrl = infoJson.getString("iconurl");
                    resultMap.put("vid", vid);
                    resultMap.put("userName", userName);
                    resultMap.put("iconUrl", iconUrl);
                    return resultMap;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return null;
    }


    @Override
    public boolean sendTextMessage(String guid, String content, String conversationId, String ip) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("conversation_id", conversationId);
        paramJson.put("content", content);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/msg/send_text";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                if (!reultJson.isNull("data")&& !reultJson.getJSONObject("data").isNull("msg_data")) {
                    String msgId = reultJson.getJSONObject("data").getJSONObject("msg_data").optString("id");
                    Long sendTime = reultJson.getJSONObject("data").getJSONObject("msg_data").optLong("sendtime");
                    if (StringUtils.isNotBlank(msgId)) {
                        msgSave(msgId, content, conversationId, guid, sendTime, ip,"1");
                    }
                }
                return true;
            } else {
                String sendResultOne = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                JSONObject reultJsonOne = new JSONObject(sendResultOne);
                int errCodeOne = reultJsonOne.getInt("error_code");
                if (errCodeOne == 0){
                    if (!reultJsonOne.isNull("data")&& !reultJsonOne.getJSONObject("data").isNull("msg_data")) {
                        String msgId = reultJsonOne.getJSONObject("data").getJSONObject("msg_data").optString("id");
                        Long sendTime = reultJsonOne.getJSONObject("data").getJSONObject("msg_data").optLong("sendtime");
                        if (StringUtils.isNotBlank(msgId)) {
                            msgSave(msgId, content, conversationId, guid, sendTime, ip,"1");
                        }
                    }
                    return true;
                }else{
                    String sendResultTwo = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                    JSONObject reultJsonTwo = new JSONObject(sendResultTwo);
                    int errCodeTwo = reultJsonTwo.getInt("error_code");
                    if (errCodeTwo == 0){
                        if (!reultJsonTwo.isNull("data")&& !reultJsonTwo.optJSONObject("data").isNull("msg_data")) {
                            String msgId = reultJsonTwo.getJSONObject("data").getJSONObject("msg_data").optString("id");
                            Long sendTime = reultJsonTwo.getJSONObject("data").getJSONObject("msg_data").optLong("sendtime");
                            if (StringUtils.isNotBlank(msgId)) {
                                msgSave(msgId, content, conversationId, guid, sendTime, ip,"1");
                            }
                        }
                        return true;
                    }else {
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return false;
    }



    private void msgSave(String msgId,String content, String roomConversationId, String guid,Long timestamp,String ip,String msgType){
        WechatMsgRespVo wechatMsgBean = new WechatMsgRespVo();
        wechatMsgBean.setMsgId(msgId);
        wechatMsgBean.setContent(content);
        String conversationId = roomConversationId.replace("R:", "");
        wechatMsgBean.setConversationId(conversationId);
        wechatMsgBean.setTimestamp(timestamp);
        wechatMsgBean.setSendTime(DateUtils.timestampToDateString(timestamp,DateUtils.DATETIME_FORMAT));
        wechatMsgBean.setStatus("0");
        wechatMsgBean.setIp(ip);
        wechatMsgBean.setMsgType(msgType);
        wechatMsgBean.setGuid(guid);
        byte[] bytes = SerializeUtils.serialize(wechatMsgBean);
        String key = String.format(RedisKeyConstant.WECHAT_MSG_KEY,guid,roomConversationId);
        String contentKey = String.format(RedisKeyConstant.WECHAT_MSG_CONTENT_KEY,msgId);

        try (Jedis jedis = redisUtils.getJedis())
        {
            Transaction transaction =jedis.multi();
            // 1. 存储对象数据
            transaction.setex(contentKey.getBytes(),60 * 60 * 24, bytes);

            // 2. 添加到有序集合，分数为时间戳
            transaction.zadd(key, timestamp, msgId);

            // 3. 保持最近50个元素
            transaction.zremrangeByRank(key, 0, -51);

            transaction.exec();
        }
    }

    @Override
    public boolean sendRoomAtMessage(String guid, String content, String conversationId, List<String> atList, String ip) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("conversation_id", conversationId);
        paramJson.put("content", content);
        paramJson.put("at_list", atList);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/msg/send_room_at";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                if (reultJson.optJSONObject("data") != null) {
                    String msgId = reultJson.getJSONObject("data").optString("msgId");
                    Long sendTime = System.currentTimeMillis() / 1000;
                    if (StringUtils.isNotBlank(msgId)) {
                        msgSave(msgId, content, conversationId, guid,sendTime, ip,"1");
                    }
                }
                return true;
            } else {
                String sendResultOne = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                JSONObject reultJsonOne = new JSONObject(sendResultOne);
                int errCodeOne = reultJsonOne.getInt("error_code");
                if (errCodeOne == 0){
                    if (reultJsonOne.optJSONObject("data") != null) {
                        String msgId = reultJsonOne.getJSONObject("data").optString("msgId");
                        Long sendTime = System.currentTimeMillis() / 1000;
                        if (StringUtils.isNotBlank(msgId)) {
                            msgSave(msgId, content, conversationId, guid,sendTime, ip,"1");
                        }
                    }
                    return true;
                }else{
                    String sendResultTwo = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                    JSONObject reultJsonTwo = new JSONObject(sendResultTwo);
                    int errCodeTwo = reultJsonTwo.getInt("error_code");
                    if (errCodeTwo == 0){
                        if (reultJsonTwo.optJSONObject("data") != null) {
                            String msgId = reultJsonTwo.getJSONObject("data").optString("msgId");
                            Long sendTime = System.currentTimeMillis() / 1000;
                            if (StringUtils.isNotBlank(msgId)) {
                                msgSave(msgId, content, conversationId, guid,sendTime, ip,"1");
                            }
                        }
                        return true;
                    }else {
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return false;
    }

    @Override
    public boolean sendLinkMessage(String guid, String imageUrl, String url, String conversationId, String ip) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("conversation_id", conversationId);
        if (StringUtils.isNotEmpty(url)) {
            paramJson.put("url", url);
        }
        paramJson.put("image_url", imageUrl);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/msg/send_link";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                return true;
            } else {
                String sendResult2 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                JSONObject reultJson2 = new JSONObject(sendResult2);
                int errCode2 = reultJson2.getInt("error_code");
                if (errCode2 == 0) {
                    return true;
                } else {
                    String sendResult3 = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
                    JSONObject reultJson3 = new JSONObject(sendResult3);
                    int errCode3 = reultJson3.getInt("error_code");
                    if (errCode3 == 0) {
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return false;
    }

    public String getInternalIp() {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            return localHost.getHostAddress();
        } catch (UnknownHostException e) {
            throw new RuntimeException("获取内网IP失败", e);
        }
    }


    @Override
    public boolean revokeMsg(String guid, String ip, String messageId, String conversationId) {
        Map<String, Object> paramJson = new HashMap<String, Object>();
        paramJson.put("guid", guid);
        paramJson.put("appinfo", messageId);
        paramJson.put("conv_id", conversationId);
        paramJson.put("conv_type", 1);
        Map<String, String> header = new HashMap<>();
        header.put("User-Agent", "Apifox/1.0.0 (https://apifox.com)");
        header.put("Content-Type", "application/json");
        try {
            String wechatSendMsgUrl = "http://" + ip + ":8087/msg/revoke_msg";
            String sendResult = HttpClientUtils.doPost(wechatSendMsgUrl, JsonUtils.toJson(paramJson), header);
            JSONObject reultJson = new JSONObject(sendResult);
            int errCode = reultJson.getInt("error_code");
            if (errCode == 0) {
                return true;
            }else{
                return false;
            }
        } catch (Exception e) {
            log.error("发送文本消息出错！{}", ExceptionUtils.getThrowables(e));
        }
        return false;
    }
}
