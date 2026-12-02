package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.out.vo.req.UpdateMessageReqVo;
import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * packageName com.semple.manager.feign.out.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuImHystrix
 * @date 2024/8/26
 * @description 飞书消息
 */
@Component
public class FeiShuImHystrix implements FeiShuImFeignService {
    @Override
    public Result<FeiShuGetChatListRespVo> getUserOrBotGroupList(String accessToken, String pageToken, Boolean openId) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendMessage(String tenantAccessToken, String receiveIdType, String receiveId, String msgType, String content) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendInteractiveTextMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content,Boolean isGroup) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendInteractiveTextAndPromptMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String prompt,Boolean isGroup) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendInteractiveTextAndButtonMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String buttonName, String buttonUrl,Boolean isGroup) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendInteractiveTextAndButtonMessageAndId(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String buttonName, String buttonUrl, Boolean isGroup, String id) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendInteractiveTextAndTwoButtonMessage(Long corporateId, String tenantAccessToken,
            String receiveId, String title, String content, String buttonName, String buttonUrl,
            String buttonName2, String buttonUrl2, Boolean isGroup, String id, Boolean isPin) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendInteractiveTextAndButtonMessage(Long corporateId, String tenantAccessToken, String receiveId, String title, String content, String buttonName, String buttonUrl, String openUserId, String userName,Boolean isGroup) {
        return Result.error();
    }


    @Override
    public Result<Boolean> updateMessage(UpdateMessageReqVo updateMessageReqVo) {
        return Result.error();
    }

    @Override
    public Result<Boolean> unpinMessage(String tenantAccessToken, String messageId) {
        return Result.error();
    }
}
