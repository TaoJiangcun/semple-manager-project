package com.semple.manager.out.service.feishu.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.out.service.feishu.FeishuDirectorySyncService;
import com.semple.manager.out.vo.resp.FeishuDirectorySyncStatusRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 飞书通讯录全量同步任务管理实现。
 */
@Service
@RequiredArgsConstructor
public class FeishuDirectorySyncServiceImpl implements FeishuDirectorySyncService {

    private static final int LOCK_EXPIRE_SECONDS = 7 * 60 * 60;
    private static final int STATUS_EXPIRE_SECONDS = 24 * 60 * 60;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RedisUtils redisUtils;
    private final FeishuDirectorySyncWorker feishuDirectorySyncWorker;

    @Override
    public FeishuDirectorySyncStatusRespVo start(Long corporateId) {
        String taskId = UUID.randomUUID().toString();
        String lockKey = String.format(RedisKeyConstant.FEISHU_DIRECTORY_SYNC_LOCK_KEY, corporateId);
        if (!redisUtils.lock(lockKey, taskId, LOCK_EXPIRE_SECONDS)) {
            FeishuDirectorySyncStatusRespVo runningStatus = getStatus(corporateId);
            if (runningStatus != null) {
                return runningStatus;
            }
            FeishuDirectorySyncStatusRespVo status = new FeishuDirectorySyncStatusRespVo();
            status.setCorporateId(corporateId);
            status.setStatus("RUNNING");
            status.setMessage("该公司已有通讯录同步任务正在执行");
            return status;
        }

        FeishuDirectorySyncStatusRespVo status = new FeishuDirectorySyncStatusRespVo();
        status.setTaskId(taskId);
        status.setCorporateId(corporateId);
        status.setStatus("RUNNING");
        status.setMessage("飞书通讯录全量同步任务已启动");
        status.setStartTime(LocalDateTime.now().format(TIME_FORMATTER));
        saveStatus(status);
        try {
            feishuDirectorySyncWorker.executeAsync(corporateId, taskId);
        } catch (RuntimeException e) {
            redisUtils.unlock(lockKey, taskId);
            status.setStatus("FAILED");
            status.setMessage("飞书通讯录全量同步任务启动失败");
            status.setFinishTime(LocalDateTime.now().format(TIME_FORMATTER));
            saveStatus(status);
            throw e;
        }
        return status;
    }

    @Override
    public FeishuDirectorySyncStatusRespVo getStatus(Long corporateId) {
        String statusJson = redisUtils.get(String.format(
                RedisKeyConstant.FEISHU_DIRECTORY_SYNC_STATUS_KEY, corporateId));
        return JsonUtils.fromJson(statusJson, FeishuDirectorySyncStatusRespVo.class);
    }

    private void saveStatus(FeishuDirectorySyncStatusRespVo status) {
        redisUtils.set(String.format(RedisKeyConstant.FEISHU_DIRECTORY_SYNC_STATUS_KEY, status.getCorporateId()),
                JsonUtils.toJson(status), STATUS_EXPIRE_SECONDS);
    }
}
