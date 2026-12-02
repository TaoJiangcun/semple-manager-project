package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.RebateInsertSecondApprovalService;
import com.semple.manager.base.vo.req.AddRebateSecondApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAddRebateSecondApprovalRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.websocket.server.PathParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @ClassName RebateInsertSecondApprovalController
 * @Author feilong
 * @Date 2026/5/6 09:01
 * @Description
 */
@RestController
@RequestMapping("/rebateInsertSecondApproval")
public class RebateInsertSecondApprovalController {
    @Autowired
    private RebateInsertSecondApprovalService rebateInsertSecondApprovalService;

    @PostMapping
    @PreAuthorize(prems = "rebateSecondApproval:submit")
    public Result<String> addRebateApproval(
            @RequestHeader("corporateId") Long corporateId,
            @RequestHeader("userId") String userId,
            @Valid @RequestBody AddRebateSecondApprovalReqVo addRebateSecondApprovalReqVo) {
        addRebateSecondApprovalReqVo.setApplicantId(userId);
        if (!rebateInsertSecondApprovalService.submitApproval(corporateId, addRebateSecondApprovalReqVo)) {
            return Result.error("新增返点审批失败");
        }
        return Result.success();
    }

    @GetMapping("/updateRebateApproval")
    public Result<String> updateRebateApproval(@RequestParam("approvalCode") String approvalCode,
                                               @RequestParam("approvalStatus") String approvalStatus) {
        if (!rebateInsertSecondApprovalService.updateApprovalStatus(approvalCode, approvalStatus)) {
            return Result.error("更新返点审批失败");
        }
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "rebateSecondApproval:page")
    public Result<Page<QueryAddRebateSecondApprovalRespVo>> findAddPage(
            @RequestHeader Long corporateId,
            @PathParam("pageIndex") Integer pageIndex,
            @PathParam("pageSize") Integer pageSize,
            @PathParam("approvalStatusCode") String approvalStatusCode,
            @PathParam("agentId") Long agentId) {
        return Result.success(rebateInsertSecondApprovalService.findAddPage(corporateId, pageIndex, pageSize, approvalStatusCode,agentId));
    }
}
