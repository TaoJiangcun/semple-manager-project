package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.ocean.TokenResult;
import com.semple.manager.base.bean.vo.ComTokenVo;
import com.semple.manager.base.service.ocean.RecipientInfoService;
import com.semple.manager.base.vo.req.AddRecipientInfoReqVo;
import com.semple.manager.base.vo.req.RecipientInfoSendFeiShuReqVo;
import com.semple.manager.base.vo.resp.QueryRecipientInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRecipientInfoSelectRespVo;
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
 * @className RecipientInfoContoller
 * @date 2024/8/13
 * @description 收款账户
 */
@RestController
@RequestMapping("/recipientInfo")
public class RecipientInfoContoller {

    @Autowired
    private RecipientInfoService recipientInfoService;

    @PostMapping
    @PreAuthorize(prems = "recipientInfo:insert")
    public Result<String> insert(
            @RequestHeader Long corporateId,
            @RequestHeader String userId,
            @Valid @RequestBody AddRecipientInfoReqVo addRecipientInfo) {
        if (!recipientInfoService.insert(corporateId, userId, addRecipientInfo)) {
            return Result.error("添加收款账户失败");
        }
        return Result.success();
    }

    @PutMapping("/{id}")
    @PreAuthorize(prems = "recipientInfo:update")
    public Result<String> update(@PathVariable("id") Long id,
                                 @RequestHeader String userId,
                                 @Valid @RequestBody AddRecipientInfoReqVo addRecipientInfo) {
        if (!recipientInfoService.update(id, addRecipientInfo, userId)) {
            return Result.error("修改收款账户失败");
        }
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "recipientInfo:find")
    public Result<Page<QueryRecipientInfoRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "accountTypeCode", required = false) String accountTypeCode,
            @RequestParam(value = "receiptName", required = false) String receiptName,
            @RequestParam(value = "bankCardNum", required = false) String bankCardNum,
            @RequestParam("pageIndex") Integer pageIndex,
            @RequestParam("pageSize") Integer pageSize) {
        return Result.success(recipientInfoService.findPage(corporateId,accountTypeCode,receiptName, bankCardNum,pageIndex, pageSize));
    }

    @GetMapping("/find/select")
    @SelectionScope(prems = "recipientInfo:find")
    public Result<List<QueryRecipientInfoSelectRespVo>> findSelect(
            @RequestHeader Long corporateId,
            @RequestParam(required = false) String custId,
            @RequestParam(value = "accountTypeCode", required = false) String accountTypeCode) {
        return Result.success(recipientInfoService.findSelect(corporateId,custId, accountTypeCode));
    }

    @PostMapping("/send/textMessage")
    public Result<Boolean> sendTextMessage(@RequestHeader Long corporateId,
                                           @Valid @RequestBody RecipientInfoSendFeiShuReqVo recipientInfoSendFeiShuReqVo) {
        return Result.success(recipientInfoService.sendTextMessage(corporateId, recipientInfoSendFeiShuReqVo));
    }

    /**
     * 飞书调用
     *
     * @param comTokenVo
     * @return
     */
    @PostMapping("/getRecipComTokens/{id}/{accountType}")
    public TokenResult getRecipComTokens(@PathVariable("id")Long cpId, @PathVariable("accountType")String accountType,@RequestBody ComTokenVo comTokenVo){
        return recipientInfoService.getRecipComTokens(cpId,accountType,comTokenVo);
    }

    /**
     * 公司内部系统调用
     *
     * @param comTokenVo
     * @return
     */
    @PostMapping("/getRecipComTokensForXP/{id}/{accountType}")
    public Result<TokenResult> getRecipComTokensForXP(@PathVariable("id")Long cpId,@PathVariable("accountType")String accountType,@RequestBody ComTokenVo comTokenVo){
        return Result.success(recipientInfoService.getRecipComTokens(cpId,accountType,comTokenVo));
    }

    // 收款账户增加自定义提醒首次上线调用
    @GetMapping("/fixData")
    public Result<Boolean> fixData(){
        return Result.success(recipientInfoService.FixData());
    }

}
