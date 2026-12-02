package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.FeishuDepartmentBatchSyncReqVo;
import com.semple.manager.base.vo.req.FeishuUserBatchSyncReqVo;
import com.semple.manager.base.vo.resp.FeishuDirectoryBatchSyncRespVo;
import com.semple.manager.feign.base.hystrix.FeishuDirectorySyncHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 飞书通讯录全量同步落库调用接口。
 */
@FeignClient(value = "semple-manager-gateway", contextId = "feishuDirectorySyncFeignService",
        fallback = FeishuDirectorySyncHystrix.class, path = "/api")
public interface FeishuDirectorySyncFeignService {

    @PostMapping("/base/feishu/directory/sync/departments")
    Result<FeishuDirectoryBatchSyncRespVo> syncDepartments(
            @RequestBody FeishuDepartmentBatchSyncReqVo reqVo);

    @PostMapping("/base/feishu/directory/sync/users")
    Result<FeishuDirectoryBatchSyncRespVo> syncUsers(
            @RequestBody FeishuUserBatchSyncReqVo reqVo);

    @PostMapping("/base/feishu/directory/sync/department-leaders")
    Result<FeishuDirectoryBatchSyncRespVo> syncDepartmentLeaders(
            @RequestBody FeishuDepartmentBatchSyncReqVo reqVo);
}
