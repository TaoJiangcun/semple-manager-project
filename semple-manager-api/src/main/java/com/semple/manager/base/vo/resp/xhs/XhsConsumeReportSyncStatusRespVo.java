package com.semple.manager.base.vo.resp.xhs;

import lombok.Data;

/**
 * @author feilong
 * @date 2026/6/2
 * @description 小红书消耗数据同步状态
 */
@Data
public class XhsConsumeReportSyncStatusRespVo {

    /**
     * 数据更新时间，取同步任务开始时间
     */
    private String syncTime;

    /**
     * 同步状态：RUNNING/SUCCESS/FAILED
     */
    private String syncStatus;

    /**
     * 是否存在进行中的同步任务
     */
    private Boolean syncing;
}
