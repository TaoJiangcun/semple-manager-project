package com.semple.manager.base.service.ocean;

import com.semple.manager.base.vo.req.FeishuDepartmentBatchSyncReqVo;
import com.semple.manager.base.vo.req.FeishuUserBatchSyncReqVo;
import com.semple.manager.base.vo.resp.FeishuDirectoryBatchSyncRespVo;

/**
 * 飞书通讯录全量同步落库服务。
 */
public interface FeishuDirectorySyncService {

    FeishuDirectoryBatchSyncRespVo syncDepartments(FeishuDepartmentBatchSyncReqVo reqVo);

    FeishuDirectoryBatchSyncRespVo syncUsers(FeishuUserBatchSyncReqVo reqVo);

    FeishuDirectoryBatchSyncRespVo syncDepartmentLeaders(FeishuDepartmentBatchSyncReqVo reqVo);
}
