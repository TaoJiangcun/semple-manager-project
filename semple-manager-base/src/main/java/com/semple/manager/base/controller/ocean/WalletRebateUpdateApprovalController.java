package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.WalletRebateUpdateApprovalService;
import com.semple.manager.base.vo.req.UpdateWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateWalletRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.ocean.UpdateWalletRebateDetailPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author feilong
 * @date 2025年03月10日 9:22
 * @description 更新钱包返点审批
 */
@RestController
@RequestMapping("/wallet/rebateUpdate/approval")
public class WalletRebateUpdateApprovalController {
    @Autowired
    private WalletRebateUpdateApprovalService walletRebateUpdateApprovalService;

    @PostMapping("/submit")
    @PreAuthorize(prems = "walletRebateApproval:submit")
    public Result<Boolean> submit(@RequestHeader("corporateId") Long corporateId,@RequestHeader("userId")String userId, @Valid @RequestBody UpdateWalletRebateApprovalReqVo updateWalletRebateApproval) {
        updateWalletRebateApproval.setApplicantId(userId);
        return Result.success(walletRebateUpdateApprovalService.updateRebateApproval(corporateId, updateWalletRebateApproval));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode,
                                               @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(walletRebateUpdateApprovalService.updateUpdateRebateApproval(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "walletRebateApproval:page")
    public Result<Page<QueryUpdateWalletRebateApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                        @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                        @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                        @RequestParam(value = "applicantId", required = false) Long applicantId) {
        return Result.success(walletRebateUpdateApprovalService.findPage(corporateId, pageIndex, pageSize, approvalStatusCode, applicantId));
    }

    @GetMapping("/find/detailPage")
    public Result<Page<UpdateWalletRebateDetailPageRespVo>> findDetailPage(@RequestHeader("corporateId") Long corporateId,
                                                                           @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                           @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                           @RequestParam Long id) {
        return Result.success(walletRebateUpdateApprovalService.findDetailPage(corporateId, pageIndex, pageSize, id));
    }
}
