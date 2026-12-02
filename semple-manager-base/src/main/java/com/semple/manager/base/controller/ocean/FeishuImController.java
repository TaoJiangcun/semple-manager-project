package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.FeishuImService;
import com.semple.manager.out.vo.resp.FeiShuGetChatListRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className FeishuImController
 * @date 2024/9/5
 * @description 飞书消息控制器
 */
@RestController
@RequestMapping("/feiShuIm")
public class FeishuImController {

    @Autowired
    private FeishuImService feishuImService;
    @GetMapping("/getUserOrBotGroupList")
    public Result<FeiShuGetChatListRespVo> getUserOrBotGroupList(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageToken", required = false) String pageToken
    ) {
        return Result.success(feishuImService.getUserOrBotGroupList(corporateId, pageToken));
    }


}
