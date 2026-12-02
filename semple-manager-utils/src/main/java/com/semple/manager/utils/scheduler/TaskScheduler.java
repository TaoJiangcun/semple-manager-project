package com.semple.manager.utils.scheduler;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2026/3/26 11:43
 * @description:
 */
public class TaskScheduler {
    private ScheduledThreadPoolExecutor scheduler;
    private final Map<String, ScheduledFuture<?>> taskMap = new ConcurrentHashMap<>();

    public TaskScheduler(int corePoolSize) {
        this.scheduler = new ScheduledThreadPoolExecutor(corePoolSize);
    }

    // 在指定时间执行任务
    public void scheduleAtTime(String taskId, Runnable task, LocalDateTime executeTime) {
        long delay = calculateDelay(executeTime);
        ScheduledFuture<?> future = scheduler.schedule(() -> {
            try {
                task.run();
            } finally {
                taskMap.remove(taskId);
            }
        }, delay, TimeUnit.MILLISECONDS);

        taskMap.put(taskId, future);
    }

    // 在多个指定时间执行同一任务
    public void scheduleAtTimes(String taskId, Runnable task, List<LocalDateTime> executeTimes) {
        for (int i = 0; i < executeTimes.size(); i++) {
            String subTaskId = taskId + "_sub_" + i;
            scheduleAtTime(subTaskId, task, executeTimes.get(i));
        }
    }

    // 取消指定任务
    public void cancelTask(String taskId) {
        ScheduledFuture<?> future = taskMap.remove(taskId);
        if (future != null) {
            future.cancel(false);
        }
    }

    /**
     * 取消任务（前模糊匹配）
     * @param key
     */
    public void cancelTaskByKey(String key) {
        List<String> keys = taskMap.keySet().stream().filter(x -> x.startsWith(key)).collect(Collectors.toList());
        keys.forEach(x -> cancelTask(x));

        decreasePoolSize(taskMap.size());
    }

    // 终止所有任务
    public void shutdown() {
        scheduler.shutdown();
    }

    // 动态增加线程池大小
    public void increasePoolSize(int newSize) {
        if (newSize > scheduler.getCorePoolSize()) {
            scheduler.setCorePoolSize(newSize);
        }
    }

    // 动态减少线程池大小
    public void decreasePoolSize(int newSize) {
        if (newSize < scheduler.getCorePoolSize()) {
            scheduler.setCorePoolSize(newSize);
        }
    }

    // 获取当前线程池大小
    public int getPoolSize() {
        return scheduler.getPoolSize();
    }

    // 获取活跃线程数
    public int getActiveCount() {
        return scheduler.getActiveCount();
    }

    /**
     * 获取有效线程数量
     * @return
     */
    public int getEffectiveSize(){
        return taskMap.size();
    }

    // 下次任务执行等待毫秒
    private long calculateDelay(LocalDateTime executeTime) {
        return System.currentTimeMillis() - LocalDateTime.now().atZone(ZoneId.systemDefault())
                .toInstant().toEpochMilli() +
                Duration.between(LocalDateTime.now(), executeTime).toMillis();
    }
}
