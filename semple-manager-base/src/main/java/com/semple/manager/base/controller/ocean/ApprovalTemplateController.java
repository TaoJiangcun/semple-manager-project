package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.ocean.ApprovalTemplate;
import com.semple.manager.base.service.ocean.ApprovalTemplateService;
import com.semple.manager.base.vo.resp.QueryApprovalTemplateRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalTemplateController
 * @date 2024/8/5
 * @description 审批模版控制器
 */
@RestController
@RequestMapping("/approvalTemplate")
public class ApprovalTemplateController {

    @Autowired
    private ApprovalTemplateService approvalTemplateService;

    @PostMapping
    @PreAuthorize(prems = "approvalTemplate:add")
    public Result<String> insert(
            @RequestHeader Long corporateId,
            @RequestHeader String userId,
            @Valid @RequestBody ApprovalTemplate approvalTemplate) {
        return approvalTemplateService.insert(corporateId, userId, approvalTemplate) ? Result.success() : Result.error();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "approvalTemplate:delete")
    public Result<String> delete(
            @RequestHeader Long corporateId,
            @RequestHeader String userId,
            @PathVariable("id") Long id) {
        return approvalTemplateService.deleteById(corporateId, userId, id) ? Result.success() : Result.error();
    }

    @GetMapping("/page/find")
    @PreAuthorize(prems = "approvalTemplate:page")
    public Result<Page<QueryApprovalTemplateRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "templateName", required = false) String templateName,
            @RequestParam(value = "platformId", required = false) String platformId) {
        return Result.success(approvalTemplateService.findPage(corporateId, pageIndex, pageSize, templateName, platformId));
    }

    @GetMapping("/page/list")
    @PreAuthorize(prems = "approvalTemplate:page")
    public Result<List<QueryApprovalTemplateRespVo>> findList(
            @RequestHeader Long corporateId,
            @RequestParam("templateCode") String templateCode) {
        return Result.success(approvalTemplateService.findList(corporateId, templateCode, ""));
    }

    @GetMapping("/find/list")
    public Result<List<QueryApprovalTemplateRespVo>> findInList(
            @RequestParam("corporateId") Long corporateId,
            @RequestParam("templateCode") String templateCode) {
        return Result.success(approvalTemplateService.findInList(corporateId, templateCode));
    }

    @GetMapping("/find/select")
    @SelectionScope(prems = "approvalTemplate:page")
    public Result<List<QueryApprovalTemplateRespVo>> findSelect(@RequestHeader Long corporateId,
                                                                @RequestParam(value = "templateCode", required = false) String templateCode,
                                                                @RequestParam(value = "orderBy", required = false) String orderBy) {
        return Result.success(approvalTemplateService.findList(corporateId,templateCode, orderBy));
    }
}
