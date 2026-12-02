package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.xhs.XhsRebateUpdateApprovalService;
import com.semple.manager.base.vo.req.xhs.CheckXhsRebateUpdateApproval;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateUpdateApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateUpdateApprovalRespVo;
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
@RequestMapping("/xhs/rebateUpdateApproval")
public class XhsRebateUpdateApprovalController {
    @Autowired
    private XhsRebateUpdateApprovalService xhsRebateUpdateApprovalService;

    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "xhs:rebateUpdateApproval:update")
    public Result<Map<String, List<String>>> submitApproval(@RequestHeader("corporateId") Long corporateId,
                                                            @RequestHeader("userId") String userId,
                                                            @Valid @RequestBody SubmitXhsRebateUpdateApproval submitXhsRebateUpdateApproval) {
        return Result.success(xhsRebateUpdateApprovalService.submitApproval(corporateId, userId, submitXhsRebateUpdateApproval));
    }

    @GetMapping("/findLinkedSubAdvertiserIds")
    public Result<List<String>> findLinkedSubAdvertiserIds(@RequestParam("id") Long id) {
        return Result.success(xhsRebateUpdateApprovalService.findLinkedSubAdvertiserIds(id));
    }

    @GetMapping("/findPage")
    @PreAuthorize(prems = "xhsRebateApproval:page")
    public Result<Page<QueryXhsRebateUpdateApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                     @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                     @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                     @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                     @RequestParam(value = "subAdvertiserId", required = false) String subAdvertiserId,
                                                                     @RequestParam(value = "custId", required = false) String custId
                                                                     ) {
        return Result.success(xhsRebateUpdateApprovalService.findPage(corporateId, pageIndex, pageSize, approvalStatusCode, subAdvertiserId, custId));
    }

    @PostMapping("/checkApproval")
    public Result<Map<String, List<String>>> checkApproval(@RequestHeader("corporateId") Long corporateId,
                                        @RequestHeader("userId") String userId,
                                        @RequestBody CheckXhsRebateUpdateApproval checkXhsRebateUpdateApproval) {
        return Result.success(xhsRebateUpdateApprovalService.checkApproval(corporateId, userId, checkXhsRebateUpdateApproval));
    }

    @GetMapping("/approvalCallback")
    public Result<Boolean> approvalCallback(@RequestParam("approvalCode") String approvalCode,
                                                @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(xhsRebateUpdateApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }
}
