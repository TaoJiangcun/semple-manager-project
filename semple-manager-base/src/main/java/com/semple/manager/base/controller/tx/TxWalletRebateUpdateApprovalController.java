package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.tx.TxWalletRebateUpdateApprovalService;
import com.semple.manager.base.vo.req.UpdateWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateWalletRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateUpdateApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author feilong
 * @date 2025年11月07日 14:32
 * @description
 */
@RestController
@RequestMapping("/tx/walletRebateUpdateApproval")
public class TxWalletRebateUpdateApprovalController {
    @Autowired
    private TxWalletRebateUpdateApprovalService txWalletRebateUpdateApprovalService;


    @PostMapping("/submit")
    @PreAuthorize(prems = "tx:walletRebateApproval:submit")
    public Result<Boolean> submit(@RequestHeader("corporateId") Long corporateId, @RequestHeader("userId")String userId, @Valid @RequestBody UpdateWalletRebateApprovalReqVo updateWalletRebateApproval) {
        updateWalletRebateApproval.setApplicantId(userId);
        return Result.success(txWalletRebateUpdateApprovalService.submit(corporateId, updateWalletRebateApproval));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode,
                                                @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(txWalletRebateUpdateApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "tx:walletRebateApproval:page")
    public Result<Page<QueryTxWalletRebateUpdateApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                          @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                          @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                          @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                          @RequestParam(value = "applicantId", required = false) Long applicantId) {
        return Result.success(txWalletRebateUpdateApprovalService.findPage(corporateId, pageIndex, pageSize, approvalStatusCode, applicantId));
    }
}
