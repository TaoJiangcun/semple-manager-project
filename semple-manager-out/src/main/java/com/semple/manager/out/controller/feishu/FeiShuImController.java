package com.semple.manager.out.controller.feishu;

import com.semple.manager.common.service.feishu.FeiShuImService;
import com.semple.manager.out.vo.req.UpdateMessageReqVo;
import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * packageName com.semple.manager.out.controller.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuImController
 * @date 2024/8/22
 * @description TODO
 */
@RestController
@RequestMapping("/feiShuIm")
public class FeiShuImController {
    @Autowired
    private FeiShuImService feiShuImService;

    @PostMapping("/getUserOrBotGroupList")
    public Result<FeiShuGetChatListRespVo> getUserOrBotGroupList(
            @RequestParam("accessToken") String accessToken,
            @RequestParam(value = "pageToken", required = false) String pageToken,
            @RequestParam("openId") Boolean openId
    ) {
        return Result.success(feiShuImService.getUserOrBotGroupList(accessToken, pageToken, openId));
    }

    @PostMapping("/sendMessage")
    public Result<Boolean> sendMessage(
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveIdType") String receiveIdType,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("msgType") String msgType,
            @RequestParam("content") String content
    ) {
        return Result.success((Boolean) feiShuImService.sendMessage(tenantAccessToken, receiveIdType, receiveId, msgType, content).get("result"));
    }


    @PostMapping ("/updateMessage")
    public Result<Boolean> updateMessage(@RequestBody UpdateMessageReqVo updateMessageReqVo
    ) {
        return Result.success(feiShuImService.updateMessage(updateMessageReqVo.getTenantAccessToken(),
                updateMessageReqVo.getMessageId(),updateMessageReqVo.getContent()));
    }

    @PostMapping("/unpinMessage")
    public Result<Boolean> unpinMessage(
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("messageId") String messageId
    ) {
        return Result.success(feiShuImService.unpinMessage(tenantAccessToken, messageId));
    }

    @PostMapping("/sendInteractiveTextMessage")
    public Result<Boolean> sendInteractiveTextMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("isGroup") Boolean isGroup
    ) {
        return Result.success(feiShuImService.sendInteractiveTextMessage(corporateId, tenantAccessToken, receiveId, title, content, isGroup));
    }

    @PostMapping("/sendInteractiveTextAndPromptMessage")
    public Result<Boolean> sendInteractiveTextAndPromptMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("prompt") String prompt,
            @RequestParam("isGroup") Boolean isGroup
    ) {
        return Result.success(feiShuImService.sendInteractiveTextAndPromptMessage(corporateId, tenantAccessToken, receiveId, title, content, prompt, isGroup));
    }

    @PostMapping("/sendInteractiveTextAndButtonMessage")
    public Result<Boolean> sendInteractiveTextAndButtonMessage(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("buttonName") String buttonName,
            @RequestParam("buttonUrl") String buttonUrl,
            @RequestParam("isGroup") Boolean isGroup
    ) {
        return Result.success(feiShuImService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, receiveId, title, content, buttonName, buttonUrl, isGroup, null));
    }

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
     * @param id
     * @return
     */
    @PostMapping("/sendInteractiveTextAndButtonMessageAndId")
    public Result<Boolean> sendInteractiveTextAndButtonMessageAndId(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("tenantAccessToken") String tenantAccessToken,
            @RequestParam("receiveId") String receiveId,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("buttonName") String buttonName,
            @RequestParam("buttonUrl") String buttonUrl,
            @RequestParam("isGroup") Boolean isGroup,
            @RequestParam("id") String id
    ) {
        return Result.success(feiShuImService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken, receiveId, title, content, buttonName, buttonUrl, isGroup, id));
    }

    @PostMapping("/sendInteractiveTextAndTwoButtonMessage")
    public Result<Boolean> sendInteractiveTextAndTwoButtonMessage(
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
            @RequestParam(value = "isPin", defaultValue = "true") Boolean isPin
    ) {
        return Result.success(feiShuImService.sendInteractiveTextAndTwoButtonMessage(corporateId,
                tenantAccessToken, receiveId, title, content, buttonName, buttonUrl, buttonName2,
                buttonUrl2, isGroup, id, isPin));
    }

    @PostMapping("/sendInteractiveTextAndButtonMessageAndUser")
    public Result<Boolean> sendInteractiveTextAndButtonMessage(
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
    ) {
        return Result.success(feiShuImService.sendInteractiveTextAndButtonMessageAndUser(corporateId, tenantAccessToken, receiveId, title, content, buttonName, buttonUrl, openUserId,userName,isGroup));
    }

}
