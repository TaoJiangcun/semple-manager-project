package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.WalletRebateInsertApprovalService;
import com.semple.manager.base.vo.req.AddWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAddWalletRebateApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author feilong
 * @date 2025年03月10日 9:20
 * @description 钱包返点审批控制器
 */
@RestController
@RequestMapping("/wallet/rebateInsert/approval")
public class WalletRebateInsertApprovalController {

    @Autowired
    private WalletRebateInsertApprovalService walletRebateInsertApprovalService;

    @PostMapping("/submit")
    @PreAuthorize(prems = "walletRebateApproval:submit")
    public Result<Boolean> submit(@RequestHeader("corporateId") Long corporateId,@RequestHeader("userId") String userId, @Valid @RequestBody AddWalletRebateApprovalReqVo addWalletRebateApproval) {
        addWalletRebateApproval.setApplicantId(userId);
        return Result.success(walletRebateInsertApprovalService.addWalletRebateApproval(corporateId,addWalletRebateApproval));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode,
                                               @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(walletRebateInsertApprovalService.updateInsertRebateApproval(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "walletRebateApproval:page")
    public Result<Page<QueryAddWalletRebateApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                     @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                     @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                     @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                     @RequestParam(value = "custId", required = false) Long custId) {
        return Result.success(walletRebateInsertApprovalService.findAddPage(corporateId, pageIndex, pageSize, approvalStatusCode, custId));
    }

}
