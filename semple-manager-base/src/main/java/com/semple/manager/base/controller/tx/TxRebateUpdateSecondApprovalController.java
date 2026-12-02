package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.tx.TxRebateUpdateSecondApprovalService;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateSecondApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxUpdateRebateApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author feilong
 * @date 2025年08月14日 18:24
 * @description
 */
@RestController
@RequestMapping("/tx/rebateUpdateSecondApproval")
public class TxRebateUpdateSecondApprovalController {
    @Autowired
    private TxRebateUpdateSecondApprovalService txRebateUpdateSecondApprovalService;
    @PostMapping("/submit")
    @PreAuthorize(prems = "tx:rebateSecondApprova:submit")
    public Result<Boolean> updateRebateApproval(@RequestHeader String userId, @RequestHeader Long corporateId, @Valid @RequestBody UpdateTxRebateSecondApprovalReqVo updateTxRebateSecondApprovalReqVo) {
        return Result.success(txRebateUpdateSecondApprovalService.submitApproval(corporateId, userId, updateTxRebateSecondApprovalReqVo));
    }

    @GetMapping("/update/approval")
    public Result<Boolean> updateUpdateRebateApproval(@RequestParam("approvalCode") String approvalCode,
                                                     @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(txRebateUpdateSecondApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "tx:rebateSecondApprova:page")
    public Result<Page<QueryTxUpdateRebateApprovalRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize,
            @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
            @RequestParam(value = "applicantId", required = false) Long applicantId) {
        return Result.success(txRebateUpdateSecondApprovalService.findPage(corporateId, approvalStatusCode,applicantId, pageIndex, pageSize));
    }

    @GetMapping("/find/updateRebateInfoById")
    public Result<Page<QueryTxRebateSecondInfoRespVo>> findUpdateRebateInfoById(
            @RequestParam("id") Long id,
            @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize) {
        return Result.success(txRebateUpdateSecondApprovalService.findUpdateRebateInfoById(id, pageIndex, pageSize));
    }
}
