package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.xhs.XhsRebateInsertSecondApprovalService;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateInsertSecondApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertSecondApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年03月24日 13:37
 * @description
 */
@RestController
@RequestMapping("/xhs/rebateInsertSecondApproval")
public class XhsRebateInsertSecondApprovalController {
    @Autowired
    private XhsRebateInsertSecondApprovalService xhsRebateInsertSecondApprovalService;

    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "xhs:rebateSecondApproval:submit")
    public Result<Map<String, List<String>>> submitApproval(@RequestHeader("corporateId") Long corporateId,
                                                            @RequestHeader("userId") String userId,
                                                            @Valid @RequestBody SubmitXhsRebateInsertSecondApproval submitXhsRebateInsertSecondApproval) {
        return Result.success(xhsRebateInsertSecondApprovalService.submitApproval(corporateId, userId, submitXhsRebateInsertSecondApproval));
    }

    @GetMapping("/findLinkedSubAdvertiserIds")
    public Result<List<String>> findLinkedSubAdvertiserIds(@RequestParam("id") Long id) {
        return Result.success(xhsRebateInsertSecondApprovalService.findLinkedSubAdvertiserIds(id));
    }

    @GetMapping("/findPage")
    @PreAuthorize(prems = "xhs:rebateSecondApproval:page")
    public Result<Page<QueryXhsRebateInsertSecondApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                           @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                           @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                           @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                           @RequestParam(value = "subAdvertiserId", required = false) String subAdvertiserId,
                                                                           @RequestParam(value = "agentId", required = false) Long agentId
                                                                     ) {
        return Result.success(xhsRebateInsertSecondApprovalService.findPage(corporateId, pageIndex, pageSize, approvalStatusCode, subAdvertiserId, agentId));
    }

    @GetMapping("/approval/callback")
    public Result<String> approvalCallback(@RequestParam("approvalCode") String approvalCode,
                                          @RequestParam("approvalStatus") String approvalStatus) {
        if (!xhsRebateInsertSecondApprovalService.updateInsertRebateApproval(approvalCode, approvalStatus)){
            return Result.error("更新返点审批失败");
        }
        return Result.success();
    }
}
