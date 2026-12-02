package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.QianChuanAccountDataHystrix;
import com.semple.manager.feign.out.hystrix.WechatHystrix;
import com.semple.manager.out.vo.req.SendTextMsgReqVo;
import com.semple.manager.out.vo.req.SendWxMessageVo;
import com.semple.manager.out.vo.req.UpdateXbotUserIdReqVo;
import com.semple.manager.utils.util.Result;
import org.json.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @ClassName WechatFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/4/29 17:50
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "wechatFeignService",fallback = WechatHystrix.class,path = "/api")
public interface WechatFeignService {


    @GetMapping("/out/wechat/clientOpen.do")
    Result clientOpen(@RequestParam("ip") String ip);



    @PostMapping("/out/wechat/sendWxMessage.do")
    Result<Boolean>  sendWxMessage(@RequestBody SendWxMessageVo reqVo);



    @GetMapping("/out/wechat/exitRoom")
    Result<Boolean> exitRoom(@RequestParam("roomConversationId") String roomConversationId,
                                    @RequestParam("guid") String guid,
                                    @RequestParam("ip") String ip);


    @GetMapping("/out/wechat/exitRooms")
    Result<Boolean> exitRooms(@RequestParam("roomConversationIds") List<String> roomConversationIds,
                                    @RequestParam("guid") String guid,
                                    @RequestParam("ip") String ip,
                                    @RequestParam("id") Long id,
                                    @RequestParam("recordId") Long recordId);

    @PostMapping("/out/wechat/updateXbotUserId")
    Result<Boolean> updateXbotUserId (@RequestBody UpdateXbotUserIdReqVo reqVo);

    @GetMapping("/out/wechat/getRoomInfo")
    Result<String> getRoomInfo(@RequestParam("roomConversationId") String roomConversationId,
                                      @RequestParam("guid") String guid,
                                      @RequestParam("ip") String ip);

    @GetMapping("/out/wechat/quitWechat")
    Result quitWechat(@RequestParam("ip") String ip,@RequestParam("clientId") Integer clientId);



    @GetMapping("/out/wechat/revokeMsg")
    Result<Boolean> revokeMsg(@RequestParam("guid") String guid,
                              @RequestParam("ip") String ip,
                              @RequestParam("messageId") String messageId,
                              @RequestParam("conversationId") String conversationId);


    @PostMapping("/out/wechat/sendTextMsg")
    Result<Boolean> sendTextMsg(@RequestBody SendTextMsgReqVo reqVo);


    @GetMapping("/out/wechat/cdnC2cUpload")
    Result<Map<String,Object>> cdnC2cUpload(@RequestParam("guid") String guid,
                                            @RequestParam("path") String path,
                                            @RequestParam("ip") String ip);

    @GetMapping("/out/wechat/cloudCdnC2cUpload")
    Result<Map<String,Object>> cloudCdnC2cUpload(@RequestParam("guid") String guid,
                                            @RequestParam("url") String url,
                                            @RequestParam("ip") String ip);

    @GetMapping("/out/wechat/sendImage")
    Result<Boolean> sendImage(@RequestParam("guid") String guid,
                              @RequestParam("conversationId") String conversationId,
                              @RequestParam("fileId") String fileId,
                              @RequestParam("size") Integer size,
                              @RequestParam("imageWidth") Integer imageWidth,
                              @RequestParam("imageHeight") Integer imageHeight,
                              @RequestParam("aesKey") String aesKey,
                              @RequestParam("md5") String md5,
                              @RequestParam("ip") String ip,
                              @RequestParam("url") String url);
}
