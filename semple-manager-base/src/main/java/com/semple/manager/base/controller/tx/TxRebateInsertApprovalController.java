package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.tx.TxRebateInsertApprovalService;
import com.semple.manager.base.vo.req.tx.AddTxRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInsertApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author feilong
 * @date 2025年08月14日 18:23
 * @description
 */
@RestController
@RequestMapping("/tx/rebateInsertApproval/")
public class TxRebateInsertApprovalController {
    @Autowired
    private TxRebateInsertApprovalService txRebateInsertApprovalService;

    @PostMapping
    @PreAuthorize(prems = "tx:rebateInfo:submit")
    public Result<Boolean> addRebateApproval(
            @RequestHeader("corporateId") Long corporateId,
            @RequestHeader("userId") String userId,
            @Valid @RequestBody AddTxRebateApprovalReqVo addRebateApprovalReqVo) {
        return Result.success(txRebateInsertApprovalService.submitApproval(corporateId,userId, addRebateApprovalReqVo));
    }

    @GetMapping("/updateRebateApproval")
    public Result<Boolean> updateRebateApproval(@RequestParam("approvalCode") String approvalCode,
                                               @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(txRebateInsertApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "tx:rebateApproval:page")
    public Result<Page<QueryTxRebateInsertApprovalRespVo>> findAddPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
            @RequestParam(value = "custId", required = false) String custId) {
        return Result.success(txRebateInsertApprovalService.findPage(corporateId, approvalStatusCode,custId, pageIndex, pageSize));
    }

}
