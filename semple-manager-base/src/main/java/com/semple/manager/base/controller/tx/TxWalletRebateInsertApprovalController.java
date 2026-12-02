package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.tx.TxWalletRebateInsertApprovalService;
import com.semple.manager.base.vo.req.tx.AddTxWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateInsertApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author feilong
 * @date 2025年11月07日 14:29
 * @description
 */
@RestController
@RequestMapping("/tx/walletRebateInsertApproval")
public class TxWalletRebateInsertApprovalController {
    @Autowired
    private TxWalletRebateInsertApprovalService txWalletRebateInsertApprovalService;

    @PostMapping("/submit")
    @PreAuthorize(prems = "tx:walletRebateApproval:submit")
    public Result<Boolean> submit(@RequestHeader("corporateId") Long corporateId, @RequestHeader("userId") String userId, @Valid @RequestBody AddTxWalletRebateApprovalReqVo addWalletRebateApproval) {
        addWalletRebateApproval.setApplicantId(userId);
        return Result.success(txWalletRebateInsertApprovalService.submit(corporateId,addWalletRebateApproval));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode,
                                                @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(txWalletRebateInsertApprovalService.updateInsertRebateApproval(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "tx:walletRebateApproval:page")
    public Result<Page<QueryTxWalletRebateInsertApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                          @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                          @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                          @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                          @RequestParam(value = "custId", required = false) String custId) {
        return Result.success(txWalletRebateInsertApprovalService.findAddPage(corporateId, pageIndex, pageSize, approvalStatusCode, custId));
    }
}
