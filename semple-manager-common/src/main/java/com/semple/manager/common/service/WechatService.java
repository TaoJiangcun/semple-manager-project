package com.semple.manager.common.service;

import com.semple.manager.out.vo.req.MessageCallbackReqVo;
import com.semple.manager.utils.util.Result;
import org.json.JSONObject;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @ClassName WeixinService
 * @Description 企业微信接口
 * @Author aofaming
 * @Date 2023/12/26 16:03
 * @Version 1.0
 */
public interface WechatService {


     /***
      * 企业微信消息回调
      * @author aofaming
      * @date 2024/1/2 17:30
      * @param reqVo
      */
     void msgCallback(MessageCallbackReqVo reqVo, HttpServletRequest request);




     /****
      * 发送企业微信消息
      * @author aofaming
      * @date 2024/1/3 10:51
      * @param textContent
      */
     boolean sendWxMsg(String textContent, String conversationId, String wechatUserId, String guid, String type, List<String> atList);


     /***
      * 发送文本消息
      * @author aofaming
      * @date 2024/1/3 10:51
      * @param textContent
      */
     boolean sendTextMsg(String textContent, String conversationId, String ip, String guid, String senderName);


     /***
      *  C2C CDN上传
      * @param guid
      * @param path
      * @param ip
      * @return
      */
     Map<String,Object> cdnC2cUpload(String guid, String path, String ip);


     Map<String,Object> cloudCdnC2cUpload(String guid, String path, String ip);


     /***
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
      * @param url
      * @return
      */
     boolean sendImage(String guid,String conversationId,String fileId,Integer size,Integer imageWidth,Integer imageHeight,String aesKey,String md5,String ip,String url);

     /***
      *  http调用星裴管理系统充值
      * @author aofaming
      * @date 2024/1/6 11:04
        * @param key
      */
     Result sendRechargeMsg(String key);


     Result sendTxRechargeMsg(String key);


     /***
      *
      * @param key
      * @return
      */
     Result walletRecharge(String key);


     /***
      * 腾讯钱包充值
      * @param key
      * @return
      */
     Result txWalletRecharge(String key);



     /***
      * http调用星裴管理系统退款
      * @author aofaming
      * @date 2024/1/6 11:06
        * @param key

      */
     Result sendRefundMsg(String key);



     Result sendTxRefundMsg(String key);


     /***
      * http 钱包退款
      * @param key
      * @return
      */
     Result walletRefund(String key);


     /***
      * http 钱包退款
      * @param key
      * @return
      */
     Result txWalletRefund(String key);


     /***
      * http调用星裴管理系统退现金
      * @author aofaming
      * @date 2024/1/12 16:38
        * @param key

      */
     Result sendCashMsg(String key);



     /***
      * http调用转账申请
      * @author aofaming
      * @date 2024/1/12 16:38
      * @param key

      */
     Result sendTransferMsg(String key);





     boolean updateXbotUserId(List<String> roomConversationIds,String userId, String guid, String ip,Long id,Long recordId);



     void quitWechat(String ip,Integer clientId);

     /**
      * http调用小红书充值
      * @param key
      * @return
      */
     Result sendXhsRechargeMsg(String key);

     /**
      * http调用小红书退款
      * @param key
      * @return
      */
     Result sendXhsRefundMsg(String key);
}
