package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.xhs.XhsGroupMessageService;
import com.semple.manager.base.vo.req.xhs.SaveXhsGroupMessageReqVo;
import com.semple.manager.base.vo.req.xhs.UpdateXhsGroupMessageReqVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @ClassName XhsGroupMessageController
 * @Author feilong
 * @Date 2026/3/31 14:16
 * @Description
 */
@RestController
@RequestMapping("/xhs/groupMessage")
public class XhsGroupMessageController {

    @Autowired
    private XhsGroupMessageService xhsGroupMessageService;

    @PostMapping("/saveXhsGroupMessage")
    @PreAuthorize(prems = "xhs:groupMessage:submit")
    public Result<Boolean> saveXhsGroupMessage(@RequestHeader Long corporateId,
                                               @RequestHeader("userId") String userId,
                                               @Valid @RequestBody SaveXhsGroupMessageReqVo reqVo) {
        return Result.success(xhsGroupMessageService.saveXhsGroupMessage(corporateId,userId, reqVo));
    }

    @PostMapping("/updateXhsGroupMessage")
    @PreAuthorize(prems = "xhs:groupMessage:update")
    public Result<Boolean> updateXhsGroupMessage(@RequestHeader Long corporateId,
                                                 @RequestHeader("userId") String userId,
                                                 @Valid @RequestBody UpdateXhsGroupMessageReqVo reqVo) {
        return Result.success(xhsGroupMessageService.updateXhsGroupMessage(corporateId,userId, reqVo));
    }

    @PostMapping("/deleted")
    @PreAuthorize(prems = "xhs:groupMessage:deleted")
    public Result<Boolean> deleted(@RequestHeader("userId") String userId,@RequestParam(value = "id")Long  id){
        return Result.success(xhsGroupMessageService.deletedById(userId,id));
    }

    @GetMapping("/queryXhsGroupMessageList")
    @PreAuthorize(prems = "xhs:groupMessage")
    public Result<Page<QueryXhsGroupMessageRespVo>> queryXhsGroupMessageList(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize
                                                                             ){
        return Result.success(xhsGroupMessageService.queryXhsGroupMessagePage(corporateId, pageIndex, pageSize));
    }

    @GetMapping("/detail")
    @PreAuthorize(prems = "xhs:groupMessage")
    public Result<QueryXhsGroupMessageRespVo> queryXhsGroupMessageList(@RequestHeader Long corporateId,@RequestParam(value = "id")Long  id){
        return Result.success(xhsGroupMessageService.queryXhsGroupMessageById(corporateId, id));
    }

    @GetMapping("/queryXhsGroupMessage")
    public Result<QueryXhsGroupMessageRespVo> queryXhsGroupMessage(@RequestParam(value = "corporateId", required = false) Long corporateId,
                                                                   @RequestParam(value = "groupMessageType", required = false) Integer groupMessageType,
                                                                   @RequestParam(value = "passphrase", required = false) String passphrase){
        return Result.success(xhsGroupMessageService.queryXhsGroupMessage(corporateId, groupMessageType, passphrase));
    }
}
