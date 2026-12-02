package com.semple.manager.common.service.feishu;

/**
 * @ClassName FeishuMessageService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/30 19:50
 * @Version 1.0
 */
public interface FeishuMessageService  {





    /***
     * 通过手机号发送飞书卡片消息
     * @author aofaming
     * @date 2024/5/30 19:55
       * @param iphone
 * @param headline
 * @param content
 * @param colorText
 * @param buttonText
 * @param buttonLink
       * @return boolean
     */
    boolean sendCardMsgByPhone(String robotType,String iphone, String headline, String content, String colorText, String buttonText, String buttonLink);



    /***
     * 通过邮箱发送飞书卡片消息
     * @author aofaming
     * @date 2024/5/30 19:55
       * @param email
 * @param headline
 * @param content
 * @param colorText
 * @param buttonText
 * @param buttonLink
       * @return boolean
     */
    boolean sendCardMsgByEmail(String robotType,String email, String headline, String content, String colorText, String buttonText, String buttonLink);



}
