package com.semple.manager.out.service.feishu;

import com.semple.manager.out.vo.resp.FeishuDirectorySyncStatusRespVo;

/**
 * 飞书通讯录全量同步任务服务。
 */
public interface FeishuDirectorySyncService {

    FeishuDirectorySyncStatusRespVo start(Long corporateId);

    FeishuDirectorySyncStatusRespVo getStatus(Long corporateId);
}
