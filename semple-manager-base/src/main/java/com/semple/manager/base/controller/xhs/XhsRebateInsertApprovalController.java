package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.xhs.XhsRebateInsertApprovalService;
import com.semple.manager.base.vo.req.xhs.SubmitXhsRebateInsertApproval;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertApprovalRespVo;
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
@RequestMapping("/xhs/rebateInsertApproval")
public class XhsRebateInsertApprovalController {
    @Autowired
    private XhsRebateInsertApprovalService xhsRebateInsertApprovalService;

    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "xhs:rebateInfo:insert")
    public Result<Map<String, List<String>>> submitApproval(@RequestHeader("corporateId") Long corporateId,
                                                            @RequestHeader("userId") String userId,
                                                            @Valid @RequestBody SubmitXhsRebateInsertApproval submitXhsRebateApproval) {
        return Result.success(xhsRebateInsertApprovalService.submitApproval(corporateId, userId, submitXhsRebateApproval));
    }

    @GetMapping("/findLinkedSubAdvertiserIds")
    public Result<List<String>> findLinkedSubAdvertiserIds(@RequestParam("id") Long id) {
        return Result.success(xhsRebateInsertApprovalService.findLinkedSubAdvertiserIds(id));
    }

    @GetMapping("/findPage")
    @PreAuthorize(prems = "xhsRebateApproval:page")
    public Result<Page<QueryXhsRebateInsertApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                                     @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                     @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                     @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
                                                                     @RequestParam(value = "subAdvertiserId", required = false) String subAdvertiserId,
                                                                     @RequestParam(value = "custId", required = false) String custId
                                                                     ) {
        return Result.success(xhsRebateInsertApprovalService.findPage(corporateId, pageIndex, pageSize, approvalStatusCode, subAdvertiserId, custId));
    }

    @GetMapping("/approval/callback")
    public Result<String> approvalCallback(@RequestParam("approvalCode") String approvalCode,
                                          @RequestParam("approvalStatus") String approvalStatus) {
        if (!xhsRebateInsertApprovalService.updateInsertRebateApproval(approvalCode, approvalStatus)){
            return Result.error("更新返点审批失败");
        }
        return Result.success();
    }
}
