package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.out.vo.req.SendTextMsgReqVo;
import com.semple.manager.out.vo.req.SendWxMessageVo;
import com.semple.manager.out.vo.req.UpdateXbotUserIdReqVo;
import com.semple.manager.utils.util.Result;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @ClassName WechatHystrix
 * @Description 企业微信fegin接口
 * @Author aofaming
 * @Date 2024/4/29 17:51
 * @Version 1.0
 */
@Component
public class WechatHystrix implements WechatFeignService {

    @Override
    public Result clientOpen(String ip) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendWxMessage(SendWxMessageVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Boolean> exitRoom(String roomConversationId, String guid, String ip) {
        return Result.error();
    }

    @Override
    public Result<Boolean> exitRooms(List<String> roomConversationIds,  String guid, String ip,Long id,Long recordId) {
        return Result.error();
    }

    @Override
    public Result<Boolean> updateXbotUserId(UpdateXbotUserIdReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<String> getRoomInfo(String roomConversationId, String guid, String ip) {
        return Result.error();
    }

    @Override
    public Result quitWechat(String ip, Integer clientId) {
        return Result.error();
    }

    @Override
    public Result<Boolean> revokeMsg(String guid, String ip, String messageId, String conversationId) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendTextMsg(SendTextMsgReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result<Map<String,Object>> cdnC2cUpload(String guid, String path, String ip) {
        return Result.error();
    }

    @Override
    public Result<Map<String, Object>> cloudCdnC2cUpload(String guid, String url, String ip) {
        return Result.error();
    }

    @Override
    public Result<Boolean> sendImage(String guid, String conversationId, String fileId, Integer size, Integer imageWidth, Integer imageHeight, String aesKey, String md5, String ip, String url) {
        return Result.error();
    }
}
