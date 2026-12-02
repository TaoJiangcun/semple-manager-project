package com.semple.manager.out.controller;

import com.semple.manager.common.mq.DynamicQueueManager;
import com.semple.manager.common.service.WechatService;
import com.semple.manager.common.service.WxSaasService;
import com.semple.manager.out.vo.req.MessageCallbackReqVo;
import com.semple.manager.out.vo.req.SendTextMsgReqVo;
import com.semple.manager.out.vo.req.SendWxMessageVo;
import com.semple.manager.out.vo.req.UpdateXbotUserIdReqVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @ClassName WeixinController
 * @Description 企业微信接口
 * @Author aofaming
 * @Date 2023/12/26 11:03
 * @Version 1.0
 */

@RestController
@RequestMapping("/wechat/")
@Slf4j
public class WechatController {


    @Autowired
    private WechatService wechatServiceImpl;

    @Autowired
    private DynamicQueueManager dynamicQueueManager;

    @Autowired
    private WxSaasService wxSaasService;


    @PostMapping("/messageCallback.do")
    public Result sempleMsgCallback(@RequestBody MessageCallbackReqVo reqVo, HttpServletRequest request){
        wechatServiceImpl.msgCallback(reqVo,request);
        return Result.success();
    }


    @PostMapping("/ugaze/messageCallback")
    public Result ugazeMsgCallback(@RequestBody MessageCallbackReqVo reqVo, HttpServletRequest request){
        wechatServiceImpl.msgCallback(reqVo,request);
        return Result.success();
    }


    @PostMapping("/boxin/messageCallback")
    public Result boxinMsgCallback(@RequestBody MessageCallbackReqVo reqVo, HttpServletRequest request){
        wechatServiceImpl.msgCallback(reqVo,request);
        return Result.success();
    }
    @PostMapping("sendWxMessage.do")
    public Result<Boolean>  sendWxMessage(@RequestBody SendWxMessageVo reqVo){
        return Result.success(wechatServiceImpl.sendWxMsg(reqVo.getTextContent(),reqVo.getConversationId(),reqVo.getWechatUserId(),reqVo.getGuid(),reqVo.getType(),null));
    }

    @PostMapping("sendTextMsg")
    Result<Boolean> sendTextMsg(@RequestBody SendTextMsgReqVo reqVo){
        return Result.success(wechatServiceImpl.sendTextMsg(reqVo.getTextContent(), reqVo.getConversationId(),
                reqVo.getIp(), reqVo.getGuid(), reqVo.getSenderName()));
    }


    @GetMapping("cdnC2cUpload")
    Result<Map<String,Object>> cdnC2cUpload(@RequestParam("guid") String guid,
                                            @RequestParam("path") String path,
                                            @RequestParam("ip") String ip){
        return Result.success(wechatServiceImpl.cdnC2cUpload(guid, path, ip));
    }


    @GetMapping("cloudCdnC2cUpload")
    Result<Map<String,Object>> cloudCdnC2cUpload(@RequestParam("guid") String guid,
                                            @RequestParam("url") String url,
                                            @RequestParam("ip") String ip){
        return Result.success(wechatServiceImpl.cloudCdnC2cUpload(guid, url, ip));
    }
    @GetMapping("sendImage")
    Result<Boolean> sendImage(@RequestParam("guid") String guid,
                              @RequestParam("conversationId") String conversationId,
                              @RequestParam("fileId") String fileId,
                              @RequestParam("size") Integer size,
                              @RequestParam("imageWidth") Integer imageWidth,
                              @RequestParam("imageHeight") Integer imageHeight,
                              @RequestParam("aesKey") String aesKey,
                              @RequestParam("md5") String md5,
                              @RequestParam("ip") String ip,
                              @RequestParam("url") String url){
        return Result.success(wechatServiceImpl.sendImage(guid, conversationId, fileId, size, imageWidth, imageHeight, aesKey, md5, ip, url));
    }

    @GetMapping("sendRechargeMsg.do")
    public ModelAndView sendRechargeMsg(@RequestParam("key") String key){
        Result result =wechatServiceImpl.sendRechargeMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }


    @GetMapping("sendTxRechargeMsg")
    public ModelAndView sendTxRechargeMsg(@RequestParam("key") String key){
        Result result =wechatServiceImpl.sendTxRechargeMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }

    /***
     * 发送企微微信钱包充值消息
     * @param key
     * @return
     */
    @GetMapping("wallet/recharge")
    public ModelAndView walletRecharge(@RequestParam("key") String key){
        Result result =wechatServiceImpl.walletRecharge(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }



    /***
     * 发送企微微信腾讯钱包充值消息
     * @param key
     * @return
     */
    @GetMapping("tx/wallet/recharge")
    public ModelAndView txWalletRecharge(@RequestParam("key") String key){
        Result result =wechatServiceImpl.txWalletRecharge(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }


    @GetMapping("wallet/refund")
    public ModelAndView walletRefund(@RequestParam("key") String key){
        Result result = wechatServiceImpl.walletRefund(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }


    @GetMapping("tx/wallet/refund")
    public ModelAndView txWalletRefund(@RequestParam("key") String key){
        Result result = wechatServiceImpl.txWalletRefund(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }

    @GetMapping("sendRefundMsg.do")
    public ModelAndView sendRefundMsg(@RequestParam("key") String key){
        Result result = wechatServiceImpl.sendRefundMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }



    @GetMapping("sendTxRefundMsg")
    public ModelAndView sendTxRefundMsg(@RequestParam("key") String key){
        Result result = wechatServiceImpl.sendTxRefundMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }

    @GetMapping("sendCashMsg.do")
    public ModelAndView  sendCashMsg(@RequestParam("key") String key){
        Result result = wechatServiceImpl.sendCashMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }


    @GetMapping("sendTransferMsg.do")
    public ModelAndView  sendTransferMsg(@RequestParam("key") String key){
        Result result = wechatServiceImpl.sendTransferMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }


    /***
     * 退出群聊
     * @param roomConversationId
     * @param clientId
     * @param ip
     * @return
     */
    @GetMapping("exitRoom")
    public Result<Boolean> exitRoom(@RequestParam("roomConversationId") String roomConversationId,
                                    @RequestParam("guid") String guid,
                                    @RequestParam("ip") String ip){
        return Result.success(wxSaasService.exitRoom(roomConversationId,guid,ip));
    }


    @GetMapping("exitRooms")
    public Result<Boolean> exitRooms(@RequestParam("roomConversationIds") List<String> roomConversationIds,
                                    @RequestParam("guid") String guid,
                                    @RequestParam("ip") String ip,
                                     @RequestParam("id") Long id,
                                     @RequestParam("recordId") Long recordId){
        return Result.success(wxSaasService.exitRoom(roomConversationIds,guid,ip,id,recordId));
    }


    /****
     * 获取群名称
     * @param roomConversationId
     * @param clientId
     * @param ip
     * @return
     */
    @GetMapping("getRoomInfo")
    public Result<String> getRoomInfo(@RequestParam("roomConversationId") String roomConversationId,
                                      @RequestParam("guid") String guid,
                                      @RequestParam("ip") String ip){
        return Result.success(wxSaasService.getRoomInfo(roomConversationId,guid,ip));
    }

    @PostMapping("updateXbotUserId")
    public Result<Boolean> updateXbotUserId(@RequestBody UpdateXbotUserIdReqVo reqVo){
        return Result.success(wechatServiceImpl.updateXbotUserId(reqVo.getRoomConversationIds(),reqVo.getUserId(),reqVo.getGuid(),reqVo.getIp(),reqVo.getId(),reqVo.getRecordId()));
    }



    @GetMapping("quitWechat")
    public Result  quitWechat(@RequestParam("ip") String ip,@RequestParam("clientId") Integer clientId){
         wechatServiceImpl.quitWechat(ip,clientId);
         return Result.success();
    }

    @GetMapping("sendXhsRechargeMsg.do")
    public ModelAndView sendXhsRechargeMsg(@RequestParam("key") String key){
        Result result =wechatServiceImpl.sendXhsRechargeMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }

    @GetMapping("sendXhsRefundMsg.do")
    public ModelAndView sendXhsRefundMsg(@RequestParam("key") String key){
        Result result = wechatServiceImpl.sendXhsRefundMsg(key);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("result",result);
        modelAndView.setViewName("result");
        return modelAndView;
    }


    @GetMapping("removeLister")
    public Result removeLister(@RequestParam("queueName") String queueName){
            SimpleMessageListenerContainer container = dynamicQueueManager.containers.get(queueName);
            if (container != null) {
                container.stop();
                dynamicQueueManager.containers.remove(queueName);
            }
            return Result.success();
    }


    @GetMapping("revokeMsg")
    public Result<Boolean> revokeMsg(@RequestParam("guid") String guid,
                                     @RequestParam("ip") String ip,
                                     @RequestParam("messageId") String messageId,
                                     @RequestParam("conversationId") String conversationId){
        return Result.success(wxSaasService.revokeMsg(guid,ip,messageId,conversationId));
    }
}
