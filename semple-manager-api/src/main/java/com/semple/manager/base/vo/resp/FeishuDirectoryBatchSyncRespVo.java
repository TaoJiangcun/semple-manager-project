package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * 飞书通讯录批量落库结果。
 */
@Data
public class FeishuDirectoryBatchSyncRespVo implements Serializable {

    private Integer createdCount = 0;
    private Integer updatedCount = 0;
    private Integer failedCount = 0;

    public void addCreated() {
        createdCount++;
    }

    public void addUpdated() {
        updatedCount++;
    }

    public void addFailed() {
        failedCount++;
    }
}
