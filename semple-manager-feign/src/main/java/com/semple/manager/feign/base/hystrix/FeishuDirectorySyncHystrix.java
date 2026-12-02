package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.FeishuDepartmentBatchSyncReqVo;
import com.semple.manager.base.vo.req.FeishuUserBatchSyncReqVo;
import com.semple.manager.base.vo.resp.FeishuDirectoryBatchSyncRespVo;
import com.semple.manager.feign.base.FeishuDirectorySyncFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * 飞书通讯录全量同步降级处理。
 */
@Component
public class FeishuDirectorySyncHystrix implements FeishuDirectorySyncFeignService {

    @Override
    public Result<FeishuDirectoryBatchSyncRespVo> syncDepartments(FeishuDepartmentBatchSyncReqVo reqVo) {
        return Result.error("部门批量同步服务调用失败");
    }

    @Override
    public Result<FeishuDirectoryBatchSyncRespVo> syncUsers(FeishuUserBatchSyncReqVo reqVo) {
        return Result.error("用户批量同步服务调用失败");
    }

    @Override
    public Result<FeishuDirectoryBatchSyncRespVo> syncDepartmentLeaders(FeishuDepartmentBatchSyncReqVo reqVo) {
        return Result.error("部门负责人同步服务调用失败");
    }
}
