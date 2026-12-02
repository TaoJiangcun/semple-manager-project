package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.MessageTypeService;
import com.semple.manager.base.vo.resp.QueryMessageTypeRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className MessageTypeController
 * @date 2024/8/27
 * @description 消息类型
 */
@RestController
@RequestMapping("/messageType")
public class MessageTypeController {

    @Autowired
    private MessageTypeService messageTypeService;

    @GetMapping("/find/all")
    public Result<List<QueryMessageTypeRespVo>> findAll() {
        return Result.success(messageTypeService.findAll());
    }

}
