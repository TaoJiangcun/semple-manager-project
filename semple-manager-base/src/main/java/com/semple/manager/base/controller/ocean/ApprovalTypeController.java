package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.bean.ocean.ApprovalType;
import com.semple.manager.base.service.ocean.ApprovalTypeService;
import com.semple.manager.base.vo.resp.QueryApprovalTypeRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className ApprovalTypeController
 * @date 2024/8/6
 * @description 审批类型控制器
 */
@RestController
@RequestMapping("/approvalType")
public class ApprovalTypeController {

    @Autowired
    private ApprovalTypeService approvalTypeService;

    @PostMapping
    public Result<String> insert(@Valid @RequestBody ApprovalType approvalType) {
        if (!approvalTypeService.insert(approvalType)){
            return Result.error("添加失败");
        }
        return Result.success();
    }

    @GetMapping("/find/all")
    public Result<List<QueryApprovalTypeRespVo>> findAll(
            @RequestParam(value = "approvalTypeName", required = false) String approvalTypeName,
            @RequestParam(value = "platformId", required = false) String platformId) {
        return Result.success(approvalTypeService.findAll(approvalTypeName, platformId));
    }
}
