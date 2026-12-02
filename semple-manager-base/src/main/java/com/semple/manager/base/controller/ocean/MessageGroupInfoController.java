package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.MessageGroupInfoService;
import com.semple.manager.base.vo.req.AddMessageGroupInfoReqVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryMessageGroupInfoRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className MessageGroupInfoController
 * @date 2024/8/27
 * @description 消息群信息
 */
@RestController
@RequestMapping("/messageGroupInfo")
public class MessageGroupInfoController {
    @Autowired
    private MessageGroupInfoService messageGroupInfoService;

    /**
     * 查询消息群信息
     *
     * @param id
     * @param messageTypeId
     * @return
     */
    @GetMapping("/find/all")
    @PreAuthorize(prems = "messageGroupInfo:find")
    public Result<List<QueryMessageGroupInfoRespVo>> findAll(
            @RequestHeader Long corporateId,
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "messageTypeId", required = false) Long messageTypeId) {
        return Result.success(messageGroupInfoService.findAll(corporateId, id, messageTypeId));
    }

    @PostMapping
    @PreAuthorize(prems = "messageGroupInfo:find")
    public Result<String> insert(@RequestHeader("userId") String createBy,
                                 @RequestHeader("corporateId") Long corporateId,
                                 @RequestBody @Valid List<AddMessageGroupInfoReqVo> addMessageGroupInfoReqVos) {
        if (!messageGroupInfoService.insert(createBy, corporateId, addMessageGroupInfoReqVos)) {
            return Result.error();
        }
        return Result.success();
    }


    @GetMapping("/getMsgGroupInfo")
    public Result<List<MessageGroupInfoRespVo>> getMsgGroupInfo(@RequestParam("corporateId") Long corporateId,
                                                                @RequestParam("messageTypeName") String messageTypeName) {
        return Result.success(messageGroupInfoService.getByMsgType(corporateId, messageTypeName));
    }


}
