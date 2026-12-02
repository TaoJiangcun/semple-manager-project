package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.FeiShuMessageCardInfoService;
import com.semple.manager.base.vo.req.FeiShuMessageCardInfoReqVo;
import com.semple.manager.base.vo.resp.QueryFeiShuMessageCardInfoRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuMessageCardInfoController
 * @date 2024/9/18
 * @description 飞书消息卡片信息controller
 */
@RequestMapping("/feishuMessageCardInfo")
@RestController
public class FeiShuMessageCardInfoController {
    @Autowired
    private FeiShuMessageCardInfoService feiShuMessageCardInfoService;

    @PostMapping
    @PreAuthorize(prems = "messageGroupInfo:find")
    public Result<String> insert(
            @RequestHeader Long corporateId,
            @RequestHeader String userId,
            @Valid @NotEmpty(message = "参数不可为空") @RequestBody List<FeiShuMessageCardInfoReqVo> feiShuMessageCardInfoList
    ){
        if(!feiShuMessageCardInfoService.insert(corporateId, feiShuMessageCardInfoList, userId)){
            return Result.error();
        }
        return Result.success();
    }

    @GetMapping("/find/all")
    @PreAuthorize(prems = "messageGroupInfo:find")
    public Result<List<QueryFeiShuMessageCardInfoRespVo>> findAll(
            @RequestHeader Long corporateId
    ){
        return Result.success(feiShuMessageCardInfoService.findAll(corporateId));
    }

    @GetMapping("/find/internal/one")
    public Result<QueryFeiShuMessageCardInfoRespVo> findInternalOne(
            @RequestParam(value = "corporateId") Long corporateId,
            @RequestParam(value = "messageCardTypeId") Long messageCardTypeId
    ){
        return Result.success(feiShuMessageCardInfoService.findInternalOne(corporateId,messageCardTypeId));
    }

}
