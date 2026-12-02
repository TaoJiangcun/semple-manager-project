//package com.semple.manager.common.service;
//
//import com.semple.manager.out.vo.req.MessageCallbackReqVo;
//import com.semple.manager.utils.util.Result;
//
//import java.util.List;
//
///**
// * @ClassName: FeishuService
// * @Description: 飞书发送消息和进行充值、退款等业务
// * @Author: qinjing
// * @Date:2024/5/22 9:48
// * @Version: 1.0
// */
//public interface FeishuService {
//
//
//
//    /***
//     * 企业微信消息回调
//     * @author aofaming
//     * @date 2024/1/2 17:30
//     * @param reqVo
//
//     */
//    void msgCallback(MessageCallbackReqVo reqVo);
//
//    /****
//     * 发送企业微信消息
//     * @author aofaming
//     * @date 2024/1/3 10:51
//     * @param textContent
//
//     */
//    boolean sendWxMessage(String textContent, String conversationId, String clientId, String type, List<String> atList);
//
//
//    /****
//     * 发送企业微信消息
//     * @author aofaming
//     * @date 2024/1/3 10:51
//     * @param textContent
//
//     */
//    boolean sendWxMsg(String textContent, String conversationId, String clientId, String type, List<String> atList);
//
//
//
//    /***
//     *
//     * @author aofaming
//     * @date 2024/1/4 11:42
//
//
//     */
//    void clientOpen();
//
//
//
//
//    /***
//     *  http调用星裴管理系统充值
//     * @author aofaming
//     * @date 2024/1/6 11:04
//     * @param key
//
//     */
//    Result sendRechargeMsg(String key);
//
//
//
//    /***
//     * http调用星裴管理系统退款
//     * @author aofaming
//     * @date 2024/1/6 11:06
//     * @param key
//
//     */
//    Result sendRefundMsg(String key);
//
//
//    /***
//     * http调用星裴管理系统退现金
//     * @author aofaming
//     * @date 2024/1/12 16:38
//     * @param key
//
//     */
//    Result sendCashMsg(String key);
//
//
//
//    /***
//     * http调用转账申请
//     * @author aofaming
//     * @date 2024/1/12 16:38
//     * @param key
//
//     */
//    Result sendTransferMsg(String key);
//
//
//    /***
//     *
//     * @author aofaming
//     * @date 2024/1/22 11:07
//
//
//     */
//    boolean openWorkWechat();
//
//    /***
//     * @description 发送飞书卡片消息
//     * @author qinjing
//     * @date 2024/5/22 16:19
//     * @param
//     * @return
//     */
//    boolean createMessage(String iphone, String headline, String content, String colorText, String buttonText, String buttonLink);
//}
