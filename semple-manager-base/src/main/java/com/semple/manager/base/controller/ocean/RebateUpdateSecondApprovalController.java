package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.RebateUpdateSecondApprovalService;
import com.semple.manager.base.vo.req.UpdateRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @ClassName RebateUpdateSecondApprovalController
 * @Author feilong
 * @Date 2026/5/6 09:20
 * @Description
 */
@RestController
@RequestMapping("/rebateUpdateSecondApproval")
public class RebateUpdateSecondApprovalController {
    @Autowired
    private RebateUpdateSecondApprovalService rebateUpdateSecondApprovalService;


    @PostMapping
    @PreAuthorize(prems = "rebateSecondApproval:submit")
    public Result<String> updateRebateApproval(@RequestHeader String userId, @RequestHeader Long corporateId, @Valid @RequestBody UpdateRebateApprovalReqVo updateRebateApprovalReqVo) {
        updateRebateApprovalReqVo.setApplicantId(userId);
        if (!rebateUpdateSecondApprovalService.submitApproval(corporateId, updateRebateApprovalReqVo)) {
            return Result.error("更新返点失败");
        }
        return Result.success();
    }

    @GetMapping("/update/approval")
    public Result<String> updateUpdateRebateApproval(@RequestParam("approvalCode") String approvalCode,
                                                     @RequestParam("approvalStatus") String approvalStatus) {
        if (!rebateUpdateSecondApprovalService.updateApprovalStatus(approvalCode, approvalStatus)) {
            return Result.error("更新返点审批失败");
        }
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "rebateSecondApproval:page")
    public Result<Page<QueryUpdateRebateApprovalRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue ="1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
            @RequestParam(value = "applicantId", required = false) Long applicantId) {
        return Result.success(rebateUpdateSecondApprovalService.findPage(corporateId,pageIndex, pageSize, approvalStatusCode,applicantId));
    }

    @GetMapping("/find/updateRebateApprovalRelationHistoryRebateInfo")
    public Result<Page<RebateSecondInfoRespVo>> findUpdateRebateApprovalRelationHistoryRebateInfo(
            @RequestHeader Long corporateId,
            @RequestParam(value = "id") Long id,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(rebateUpdateSecondApprovalService.findUpdateRebateApprovalRelationHistoryRebateInfo(corporateId, id, pageIndex, pageSize));
    }
}
