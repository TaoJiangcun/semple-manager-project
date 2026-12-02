package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.RebateUpdateApprovalService;
import com.semple.manager.base.vo.req.UpdateRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryUpdateRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className RebateUpdateApprovalController
 * @date 2024/8/19
 * @description 更新返点审批
 */
@RestController
@RequestMapping("/rebateUpdateApproval")
public class RebateUpdateApprovalController {

    @Autowired
    private RebateUpdateApprovalService rebateUpdateApprovalService;

    @PostMapping
    @PreAuthorize(prems = "rebateInfo:submit")
    public Result<String> updateRebateApproval(@RequestHeader String userId, @RequestHeader Long corporateId, @Valid @RequestBody UpdateRebateApprovalReqVo updateRebateApprovalReqVo) {
        updateRebateApprovalReqVo.setApplicantId(userId);
        if (!rebateUpdateApprovalService.updateRebateApproval(corporateId, updateRebateApprovalReqVo)) {
            return Result.error("更新返点失败");
        }
        return Result.success();
    }

    @GetMapping("/update/approval")
    public Result<String> updateUpdateRebateApproval(@RequestParam("approvalCode") String approvalCode,
                                                     @RequestParam("approvalStatus") String approvalStatus) {
        if (!rebateUpdateApprovalService.updateUpdateRebateApproval(approvalCode, approvalStatus)) {
            return Result.error("更新返点审批失败");
        }
        return Result.success();
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "rebateApproval:page")
    public Result<Page<QueryUpdateRebateApprovalRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue ="1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
            @RequestParam(value = "applicantId", required = false) Long applicantId) {
        return Result.success(rebateUpdateApprovalService.findPage(corporateId,pageIndex, pageSize, approvalStatusCode,applicantId));
    }

    @GetMapping("/find/updateRebateApprovalRelationHistoryRebateInfo")
    public Result<Page<RebateInfoRespVo>> findUpdateRebateApprovalRelationHistoryRebateInfo(
            @RequestHeader Long corporateId,
            @RequestParam(value = "id") Long id,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(rebateUpdateApprovalService.findUpdateRebateApprovalRelationHistoryRebateInfo(corporateId, id, pageIndex, pageSize));
    }
}
