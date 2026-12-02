package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.xhs.XhsRebateUpdateSecondApprovalService;
import com.semple.manager.base.vo.req.xhs.CheckXhsRebateSecondUpdateApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateSecondUpdateApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondUpdateApprovalRespVo;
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
@RequestMapping("/xhs/rebateUpdateSecondApproval")
public class XhsRebateUpdateSecondApprovalController {
    @Autowired
    private XhsRebateUpdateSecondApprovalService xhsRebateUpdateSecondApprovalService;

    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "xhs:rebateSecondApproval:submit")
    public Result<Map<String, List<String>>> submitApproval(@RequestHeader("corporateId") Long corporateId,
                                                            @RequestHeader("userId") String userId,
                                                            @Valid @RequestBody SubmitXhsRebateSecondUpdateApproval submitXhsRebateSecondUpdateApproval) {
        return Result.success(xhsRebateUpdateSecondApprovalService.submitApproval(corporateId, userId, submitXhsRebateSecondUpdateApproval));
    }

    @GetMapping("/findLinkedSubAdvertiserIds")
    public Result<List<String>> findLinkedSubAdvertiserIds(@RequestParam("id") Long id) {
        return Result.success(xhsRebateUpdateSecondApprovalService.findLinkedSubAdvertiserIds(id));
    }

    @GetMapping("/findPage")
    @PreAuthorize(prems = "xhs:rebateSecondApproval:page")
    public Result<Page<QueryXhsRebateSecondUpdateApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                           @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                           @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                           @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                           @RequestParam(value = "subAdvertiserId", required = false) String subAdvertiserId,
                                                                           @RequestParam(value = "agentId", required = false) Long agentId
                                                                     ) {
        return Result.success(xhsRebateUpdateSecondApprovalService.findPage(corporateId, pageIndex, pageSize, approvalStatusCode, subAdvertiserId, agentId));
    }

    @PostMapping("/checkApproval")
    public Result<Map<String, List<String>>> checkApproval(@RequestHeader("corporateId") Long corporateId,
                                        @RequestHeader("userId") String userId,
                                        @RequestBody CheckXhsRebateSecondUpdateApproval checkXhsRebateSecondUpdateApproval) {
        return Result.success(xhsRebateUpdateSecondApprovalService.checkApproval(corporateId, userId, checkXhsRebateSecondUpdateApproval));
    }

    @GetMapping("/approvalCallback")
    public Result<Boolean> approvalCallback(@RequestParam("approvalCode") String approvalCode,
                                                @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(xhsRebateUpdateSecondApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }
}
