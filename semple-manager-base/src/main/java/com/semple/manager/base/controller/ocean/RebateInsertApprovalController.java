package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.RebateInsertApprovalService;
import com.semple.manager.base.vo.req.AddRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryAddRebateApprovalRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInsertApprovalController
 * @date 2024/8/19
 * @description 返点新增审批
 */
@RestController
@RequestMapping("/rebateInsertApproval")
public class RebateInsertApprovalController {

    @Autowired
    private RebateInsertApprovalService rebateInsertApprovalService;

    @PostMapping
    @PreAuthorize(prems = "rebateInfo:submit")
    public Result<String> addRebateApproval(
            @RequestHeader("corporateId") Long corporateId,
            @RequestHeader("userId") String userId,
            @Valid @RequestBody AddRebateApprovalReqVo addRebateApprovalReqVo) {
        addRebateApprovalReqVo.setApplicantId(userId);
        if (!rebateInsertApprovalService.addRebateApproval(corporateId, addRebateApprovalReqVo)) {
            return Result.error("新增返点审批失败");
        }
        return Result.success();
    }

    @GetMapping("/updateRebateApproval")
    public Result<String> updateRebateApproval(@RequestParam("approvalCode") String approvalCode,
                                               @RequestParam("approvalStatus") String approvalStatus) {
        if (!rebateInsertApprovalService.updateInsertRebateApproval(approvalCode, approvalStatus)) {
            return Result.error("更新返点审批失败");
        }
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "rebateApproval:page")
    public Result<Page<QueryAddRebateApprovalRespVo>> findAddPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
            @RequestParam(value = "custId", required = false) Long custId) {
        return Result.success(rebateInsertApprovalService.findAddPage(corporateId, pageIndex, pageSize, approvalStatusCode,custId));
    }

}
