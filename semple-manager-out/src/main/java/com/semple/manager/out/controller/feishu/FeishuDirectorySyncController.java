package com.semple.manager.out.controller.feishu;

import com.semple.manager.out.service.feishu.FeishuDirectorySyncService;
import com.semple.manager.out.vo.resp.FeishuDirectorySyncStatusRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 飞书通讯录全量同步接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("feishu/directory")
public class FeishuDirectorySyncController {

    private final FeishuDirectorySyncService feishuDirectorySyncService;

    /****
     * 同步用户和部门
     * @param corporateId
     * @param accessToken
     * @return
     */
    @PostMapping("/full-sync")
    public Result<FeishuDirectorySyncStatusRespVo> fullSync(
            @RequestHeader("corporateId") Long corporateId) {
        return Result.success(feishuDirectorySyncService.start(corporateId));
    }


    /***
     * 查看同步是否完成
     * @param corporateId
     * @return
     */
    @GetMapping("/full-sync/status")
    public Result<FeishuDirectorySyncStatusRespVo> getStatus(@RequestHeader Long corporateId) {
        return Result.success(feishuDirectorySyncService.getStatus(corporateId));
    }
}
