package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.AdvancesDelayApprovalService;
import com.semple.manager.base.vo.req.AddAdvancesDelayApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAdvancesDelayApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author longfei
 * @classname AdvancesDelayApprovalController
 * @date 2024-10-17 09:49
 * @description 垫款延期申请
 */
@RestController
@RequestMapping("/advancesDelayApproval")
public class AdvancesDelayApprovalController {
    @Autowired
    private AdvancesDelayApprovalService advancesDelayApprovalService;

    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "advances:submit")
    public Result<Boolean> submitApproval(
            @Valid @RequestBody AddAdvancesDelayApprovalReqVo addAdvancesDelayApprovalReqVo,
            @RequestHeader Long corporateId,
            @RequestHeader String userId) {
        return Result.success(advancesDelayApprovalService.submitApproval(addAdvancesDelayApprovalReqVo, corporateId, userId));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam(value = "approvalCode") String approvalCode, @RequestParam(value = "approvalStatus") String approvalStatus) {
        return Result.success(advancesDelayApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/internal/scheduledTaskCheck")
    public Result<Boolean> scheduledTaskCheck(@RequestParam(value = "id") Long id) {
        return Result.success(advancesDelayApprovalService.ScheduledTaskCheck(id));
    }


    @GetMapping("/find/page/advancesDelayApproval")
    @PreAuthorize(prems = "advances:find")
    public Result<Page<QueryAdvancesDelayApprovalRespVo>> findAdvancesDelayApproval(
            @RequestHeader("corporateId") Long corporateId,
            @RequestParam(required = false, value = "approvalStatusCode") String approvalStatusCode,
            @RequestParam(value = "pageIndex") Integer pageIndex,
            @RequestParam(value = "pageSize") Integer pageSize,
            @RequestParam(value = "advanceCustId", required = false) Long advanceCustId) {
        return Result.success(advancesDelayApprovalService.queryAdvancesDelayApprovalPage(corporateId,approvalStatusCode, advanceCustId, pageIndex, pageSize));
    }
}
