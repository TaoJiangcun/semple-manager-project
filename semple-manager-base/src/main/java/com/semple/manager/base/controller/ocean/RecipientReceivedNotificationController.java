package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.RecipientReceivedNotificationService;
import com.semple.manager.base.vo.req.AddRecipientReceivedNotificationReqVo;
import com.semple.manager.base.vo.resp.xhs.RecipientReceivedNotificationRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @ClassName RecipientReceivedNotificationController
 * @Author feilong
 * @Date 2026/5/13 13:48
 * @Description 收款账户自定义提醒
 */
@RestController
@RequestMapping("/recipientReceivedNotification")
public class RecipientReceivedNotificationController {

    @Autowired
    private RecipientReceivedNotificationService recipientReceivedNotificationService;

    @GetMapping("/list")
    public Result<List<RecipientReceivedNotificationRespVo>> list(@RequestParam Long recipientInfoId) {
        return Result.success(recipientReceivedNotificationService.list(recipientInfoId));
    }


    @PostMapping("/delete")
    public Result<Boolean> delete(@RequestBody List<Long> id,@RequestHeader("userId") String userId) {
        return Result.success(recipientReceivedNotificationService.delete(id, userId));
    }
}
