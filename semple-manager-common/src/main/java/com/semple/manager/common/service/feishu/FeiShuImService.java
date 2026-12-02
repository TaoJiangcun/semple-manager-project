package com.semple.manager.common.service.feishu;

import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;

import java.util.Map;

/**
 * packageName com.semple.manager.out.service.feishu
 *
 * @author feilong
 * @version JDK 8
 * @interface FeiShuImService
 * @date 2024/8/22
 * @description 飞书群组
 */
public interface FeiShuImService {
    /** 群消息发送成功后可选Pin，原有方法默认不Pin。 */
    Boolean sendInteractiveTextAndTwoButtonMessage(Long corporateId, String tenantAccessToken, String receiveId,
            String title, String content, String buttonName, String buttonUrl, String buttonName2,
            String buttonUrl2, Boolean isGroup, String id, boolean pin);
    /***
     * @author feilong
     * @description // 获取用户或机器人所在的群列表
     * @date 2024/8/22 下午5:02
     * @param accessToken // tenant_access_token 或者 user_access_token
     * @param openId // 是否获取响应体中的owner_id, 如果是获取机器人所在群列表该值可以不填
     * @return * @return {@link FeiShuGetChatListRespVo}
     **/
    FeiShuGetChatListRespVo getUserOrBotGroupList(String accessToken,String pageToken, Boolean openId);

    /***
     * @author feilong
     * @description //发送飞书消息
     * @date 2024/8/23 下午1:49
     * @param tenantAccessToken 租户token
     * @param receiveIdType 飞书接受者类型open_id
     * @param receiveId 接受者id
     * @param msgType 消息类型 interactive
     * @param content 消息内容
     * @return * @return {@link Boolean }
     **/
    Map<String,Object> sendMessage(String tenantAccessToken, String receiveIdType, String receiveId, String msgType, String content);



    /***
     * @author aofaming
     * @description //更新飞书消息
     * @date 2024/8/23 下午2:05
     * @param tenantAccessToken 租户token
     * @param messageId 消息id
     * @param content 消息内容
     * @return * @return {@link Boolean }
     **/
    Boolean updateMessage(String tenantAccessToken, String messageId, String content);

    /***
     * 取消消息Pin
     * @param tenantAccessToken 租户token
     * @param messageId 消息id
     * @return Boolean
     **/
    Boolean unpinMessage(String tenantAccessToken, String messageId);

    /***
     * @author feilong
     * @description //纯文本卡片消息
     * @date  2024/8/26 下午6:44
     * @param tenantAccessToken  租户token
     * @param receiveId  接受人id
     * @param title  卡片标题
     * @param content  消息内容
     * @return * @return {@link Boolean }
     **/
    Boolean sendInteractiveTextMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content,Boolean isGroup);

    /**
     * @author feilong
     * @description // 发送文本加提示消息
     * @date  2024/8/26 下午6:45
     * @param tenantAccessToken  租户token
     * @param receiveId  接收人
     * @param title  卡片标题
     * @param content  消息内容
     * @param prompt  红色消息内容
     * @return * @return {@link Boolean }
     **/
    Boolean sendInteractiveTextAndPromptMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String prompt,Boolean isGroup);

    /**
     * @author feilong
     * @description //发送单文本单按钮消息
     * @date  2024/8/26 下午6:50
     * @param tenantAccessToken  租户token
     * @param receiveId  接收人
     * @param title  卡片标题
     * @param content  消息内容
     * @param buttonName  按钮名称
     * @param buttonUrl  按钮跳转链接
     * @return * @return {@link Boolean }
     **/
    Boolean sendInteractiveTextAndButtonMessage(
            Long corporateId, String tenantAccessToken, String receiveId, String title, String content,
            String buttonName, String buttonUrl, Boolean isGroup, String id);




    /**
     * @author feilong
     * @description //发送单文本单双按钮消息
     * @date  2024/8/26 下午6:50
     * @param tenantAccessToken  租户token
     * @param receiveId  接收人
     * @param title  卡片标题
     * @param content  消息内容
     * @param buttonName  按钮名称
     * @param buttonUrl  按钮跳转链接
     * @param buttonName2  按钮名称
     * @param buttonUrl2  按钮跳转链接
     * @return * @return {@link Boolean }
     **/
    Boolean sendInteractiveTextAndTwoButtonMessage(
            Long corporateId, String tenantAccessToken, String receiveId, String title, String content,
            String buttonName, String buttonUrl,String buttonName2, String buttonUrl2, Boolean isGroup,String id);

    /**
     * @author feilong
     * @description //发送单文本单按钮消息
     * @date  2024/8/26 下午6:50
     * @param tenantAccessToken  租户token
     * @param receiveId  接收人
     * @param title  卡片标题
     * @param content  消息内容
     * @param buttonName  按钮名称
     * @param openUserId  要@的人
     * @param buttonUrl  按钮跳转链接
     * @return * @return {@link Boolean }
     **/
    Boolean sendInteractiveTextAndButtonMessageAndUser(Long corporateId, String tenantAccessToken, String receiveId,
                                                       String title, String content, String buttonName, String buttonUrl,
                                                       String openUserId, String userName,Boolean isGroup);

}
