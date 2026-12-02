package com.semple.manager.common.service;

import org.json.JSONObject;

import java.util.List;
import java.util.Map;

/***
 *  微信 xbot  saas接口
 */
public interface WxSaasService {


    /****
     * 发送图片消息
     * @param guid
     * @param conversationId
     * @param fileId
     * @param size
     * @param imageWidth
     * @param imageHeight
     * @param aesKey
     * @param md5
     * @param ip
     */
    boolean sendImage(String guid,String conversationId,String fileId,Integer size,Integer imageWidth,Integer imageHeight,String aesKey,String md5,String ip,String url);


    /***
     * C2C CDN上传
     * @param guid
     * @param fileType
     * @param filePath
     * @param ip
     */
    JSONObject cdnC2cUpload(String guid, String path, String ip);

    JSONObject cloudCdnC2cUpload(String guid, String url, String ip);






    /***
     * 退出群聊
     * @return
     */
    boolean exitRoom(List<String> roomConversationIds, String guid, String ip, Long id, Long recordId);




    /***
     * 退出群聊
     * @param roomConversationId
     * @param clientId
     * @param ip
     * @return
     */
    boolean exitRoom(String roomConversationId, String guid, String ip);


    /****
     * 获取群信息
     * @param roomConversationId
     * @param guid
     * @param ip
     * @return
     */
    String getRoomInfo(String roomConversationId,  String guid, String ip);

    /**
     * 获取群成员的远端用户 ID 列表。
     * @param guid 设备 guid
     * @param roomId 群 ID
     * @param ip 微信服务 IP
     * @return 群成员 remoteId 列表；无成员或请求失败时返回空列表
     */
    List<String> getRoomMemberRemoteIds(String guid, String roomId, String ip);



    /***
     * 获取当前帐号信息
     * @param guid
     * @param ip
     * @return
     */
    Map<String,String> getProfile(String guid, String ip);



    /****
     * 发送企业微信消息
     * @author aofaming
     * @date 2024/1/3 10:51
     * @param textContent

     */
    boolean sendTextMessage(String guid,String content, String conversationId,String ip);


    /****
     *  发送at 文本消息
     * @param guid
     * @param content
     * @param conversationId
     * @param atList
     * @return
     */
    boolean sendRoomAtMessage(String guid,String content,String conversationId,List<String> atList,String ip);



    /****
     *  发送 链接消息
     * @param guid
     * @param content
     * @param conversationId
     * @param atList
     * @return
     */
    boolean sendLinkMessage(String guid,String imageUrl,String url,String conversationId,String ip);




    /***
     * 撤回消息
     * @param guid
     * @param ip
     * @param messageId
     * @param conversationId
     */
    boolean revokeMsg(String guid,String ip,String messageId,String conversationId);

}
