package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.FeiShuImHystrix;
import com.semple.manager.out.vo.req.UpdateMessageReqVo;
import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @interface FeiShuImFeignService
 * @date 2024/8/26
 * @description 飞书消息接口
 */
@FeignClient(value = "semple-manager-gateway", contextId = "feiShuImFeignService", fallback = FeiShuImHystrix.class,path = "/api")
public interface FeiShuImFeignService {
    @PostMapping("/out/feiShuIm/getUserOrBotGroupList")
    Result<FeiShuGetChatListRespVo> getUserOrBotGroupList(
            @RequestParam("accessToken") String accessToken,
            @RequestParam(value = "pageToken", required = false) String pageToken,
            @RequestParam("openId") Boolean openId
    );

    @PostMapping("/out/feiShuIm/sendMessage")
    Result<Boolean> sendMessage(
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveIdType") String receiveIdType,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("msgType") String msgType,
            @RequestParam("content") String content
    );

    @PostMapping("/out/feiShuIm/sendInteractiveTextMessage")
    Result<Boolean> sendInteractiveTextMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("isGroup") Boolean isGroup
    );

    @PostMapping("/out/feiShuIm/sendInteractiveTextAndPromptMessage")
    Result<Boolean> sendInteractiveTextAndPromptMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("prompt") String prompt,
            @RequestParam("isGroup") Boolean isGroup
    );

    @PostMapping("/out/feiShuIm/sendInteractiveTextAndButtonMessage")
    Result<Boolean> sendInteractiveTextAndButtonMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("buttonName") String buttonName,
            @RequestParam("buttonUrl") String buttonUrl,
            @RequestParam("isGroup") Boolean isGroup
    );

    /**
     * 飞书单按钮消息，缓存messageId
     * @param corporateId
     * @param tenantAccessToken
     * @param receiveId
     * @param title
     * @param content
     * @param buttonName
     * @param buttonUrl
     * @param isGroup
     * @return
     */
    @PostMapping("/out/feiShuIm/sendInteractiveTextAndButtonMessageAndId")
    Result<Boolean> sendInteractiveTextAndButtonMessageAndId(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("buttonName") String buttonName,
            @RequestParam("buttonUrl") String buttonUrl,
            @RequestParam("isGroup") Boolean isGroup,
            @RequestParam("id") String id
    );

    @PostMapping("/out/feiShuIm/sendInteractiveTextAndTwoButtonMessage")
    Result<Boolean> sendInteractiveTextAndTwoButtonMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("buttonName") String buttonName,
            @RequestParam("buttonUrl") String buttonUrl,
            @RequestParam("buttonName2") String buttonName2,
            @RequestParam("buttonUrl2") String buttonUrl2,
            @RequestParam("isGroup") Boolean isGroup,
            @RequestParam("id") String id,
            @RequestParam(value = "isPin", required = false) Boolean isPin
    );

    @PostMapping("/out/feiShuIm/sendInteractiveTextAndButtonMessageAndUser")
    Result<Boolean> sendInteractiveTextAndButtonMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("buttonName") String buttonName,
            @RequestParam("buttonUrl") String buttonUrl,
            @RequestParam("openUserId")String openUserId,
            @RequestParam("userName") String userName,
            @RequestParam("isGroup") Boolean isGroup
    );


    @PostMapping("/out/feiShuIm/updateMessage")
    public Result<Boolean> updateMessage(@RequestBody UpdateMessageReqVo updateMessageReqVo);

    /**
     * 取消消息Pin
     * @param tenantAccessToken 租户token
     * @param messageId 消息id
     * @return
     */
    @PostMapping("/out/feiShuIm/unpinMessage")
    Result<Boolean> unpinMessage(
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("messageId") String messageId
    );

}
