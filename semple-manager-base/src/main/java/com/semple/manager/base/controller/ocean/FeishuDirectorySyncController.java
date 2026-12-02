package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.FeishuDirectorySyncService;
import com.semple.manager.base.vo.req.FeishuDepartmentBatchSyncReqVo;
import com.semple.manager.base.vo.req.FeishuUserBatchSyncReqVo;
import com.semple.manager.base.vo.resp.FeishuDirectoryBatchSyncRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 飞书通讯录全量同步内部落库接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("feishu/directory/sync")
public class FeishuDirectorySyncController {

    private final FeishuDirectorySyncService feishuDirectorySyncService;

    @PostMapping("/departments")
    public Result<FeishuDirectoryBatchSyncRespVo> syncDepartments(
            @RequestBody FeishuDepartmentBatchSyncReqVo reqVo) {
        return Result.success(feishuDirectorySyncService.syncDepartments(reqVo));
    }

    @PostMapping("/users")
    public Result<FeishuDirectoryBatchSyncRespVo> syncUsers(@RequestBody FeishuUserBatchSyncReqVo reqVo) {
        return Result.success(feishuDirectorySyncService.syncUsers(reqVo));
    }

    @PostMapping("/department-leaders")
    public Result<FeishuDirectoryBatchSyncRespVo> syncDepartmentLeaders(
            @RequestBody FeishuDepartmentBatchSyncReqVo reqVo) {
        return Result.success(feishuDirectorySyncService.syncDepartmentLeaders(reqVo));
    }
}
