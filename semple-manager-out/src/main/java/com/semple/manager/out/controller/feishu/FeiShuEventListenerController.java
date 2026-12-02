package com.semple.manager.out.controller.feishu;

import com.semple.manager.out.service.feishu.FeiShuEventListenerService;
import com.semple.manager.utils.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * packageName com.semple.manager.out.controller.feishu
 *
 * @author feilong
 * @version JDK 8
 * @className EventController
 * @date 2024/7/9
 * @description TODO
 */
@RestController
@RequestMapping("feishu/event")
public class FeiShuEventListenerController {
    @Autowired
    private HttpServletRequest request;

    @Autowired
    private FeiShuEventListenerService feiShuEventListenerService;


    /***
     * @author feilong
     * @description //监听飞书推送事件
     * @date 2024/7/19 下午3:12
     * @param timestamp
     * @param nonce
     * @param signature
     * @param body
     * @return * @return {@link Result<String> }
     **/
    @PostMapping("/{corporateId}")
    public String listenEvent(
            @PathVariable Long corporateId,
            @RequestHeader(value = "X-Lark-Request-Timestamp", defaultValue = "") String timestamp,
            @RequestHeader(value = "X-Lark-Request-Nonce", defaultValue = "") String nonce,
            @RequestHeader(value = "X-Lark-Signature", defaultValue = "") String signature,
            @RequestBody String body) {
        return feiShuEventListenerService.event(timestamp, nonce, signature, body, corporateId);
    }
}

