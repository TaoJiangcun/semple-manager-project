package com.semple.manager.quartz.utils;

import com.semple.manager.quartz.entity.SysJob;
import com.semple.manager.quartz.exception.QuartzServiceException;
import com.semple.manager.quartz.enums.ExceptionEnum;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.quartz.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.Set;

/**
 * packageName com.semple.semple.manager.quartz.service.Impl
 *
 * @author feilong
 * @version JDK 8
 * @className JobServiceImpl
 * @date 2024/7/26
 * @description TODO
 */
@Slf4j
@Component
public class JobUtils {


    @Resource
    private Scheduler scheduler;

    public boolean addJob(SysJob job) {
        String jobName = job.getJobName() + "_" + job.getJobId();
        try {
            if (scheduler.checkExists(JobKey.jobKey(jobName, job.getJobGroup()))) {
                log.debug("任务已存在,{}", jobName);
                return true;
            }
            Class<? extends Job> jobClass = (Class<? extends Job>) Class.forName(job.getJobClass());
            JobBuilder jobBuilder = JobBuilder.newJob(jobClass)
                    .withIdentity(jobName, job.getJobGroup())
                    .usingJobData("id", job.getId())
                    .usingJobData("jobId", job.getJobId())
                    .usingJobData("jobName", job.getJobName())
                    .usingJobData("jobGroup", job.getJobGroup())
                    .storeDurably();
            if (StringUtils.hasLength(job.getData())){
                JSONObject data = new JSONObject(job.getData());
                Set<String> strings = data.keySet();
                for (String key : strings) {
                    jobBuilder.usingJobData(key, data.getString(key));
                }
            }
            JobDetail jobDetail = jobBuilder.build();
            // 创建调度器
            TriggerBuilder<Trigger> trigger = TriggerBuilder.newTrigger().withIdentity(jobName, job.getJobGroup());
            // 判断是cron表达式，还是时间执行
            if(StringUtils.hasLength(job.getCronExpression()) ){
                // cron表达式
                trigger.withSchedule(CronScheduleBuilder.cronSchedule(job.getCronExpression()));
            } else {
                // 时间表达式, 判断是否超过开始执行时间
                if (job.getStartTime().after(new Date())){
                    // 未超过
                    trigger.startAt(job.getStartTime());
                }else {
                    // 超过，盘是否超时立即生效生效
                    if(job.getIsImmediate() != 1){
                        return false;
                    }
                    trigger = trigger.startNow();
                }
                SimpleScheduleBuilder simpleScheduleBuilder = SimpleScheduleBuilder.simpleSchedule();
                if (job.getSecond() != null){
                    simpleScheduleBuilder.repeatForever().withIntervalInSeconds(job.getSecond());
                } else if (job.getMinute() != null){
                    simpleScheduleBuilder.repeatForever().withIntervalInMinutes(job.getMinute());
                } else if (job.getHour() != null){
                    simpleScheduleBuilder.repeatForever().withIntervalInHours(job.getHour());
                }
                trigger.withSchedule(simpleScheduleBuilder);
            }

            scheduler.scheduleJob(jobDetail, trigger.build());
            log.info("任务添加成功,{}",jobName);
        } catch (ClassNotFoundException e) {
            log.error("任务类不存在,{}", job.getJobClass());
            return false;
        } catch (
                SchedulerException e) {
            log.error("添加任务失败,{}", e.getMessage());
            return false;
        }
        return true;
    }

    public boolean deleteJob(String name, String jobId, String jobGroup) {
        String jobName = name + "_" + jobId;
        try {
            if (!scheduler.checkExists(JobKey.jobKey(jobName, jobGroup))) {
                return true;
            }
            scheduler.deleteJob(JobKey.jobKey(jobName, jobGroup));
            log.info("删除任务成功", jobName);
        } catch (SchedulerException e) {
            log.info("删除任务失败,{}",jobName);
            throw new RuntimeException(e);
        }
        return false;
    }

    public boolean updateCronJob(SysJob job) {
        TriggerKey triggerKey = TriggerKey.triggerKey(job.getJobName() + "_" + job.getJobId(), job.getJobGroup());
        try {
            if (!scheduler.checkExists(triggerKey)) {
                throw new QuartzServiceException(ExceptionEnum.JOB_NOT_EXIST.getCode(), "任务不存在，修改失败");
            }
            Trigger oldTriggerKey = scheduler.getTrigger(triggerKey);
            if (oldTriggerKey instanceof CronTrigger) {
                CronTrigger cronTrigger = (CronTrigger) oldTriggerKey;
                String cronExpression = cronTrigger.getCronExpression();
                if (!cronExpression.equals(job.getCronExpression())) {
                    cronTrigger = cronTrigger.getTriggerBuilder().withIdentity(triggerKey)
                            .withSchedule(CronScheduleBuilder.cronSchedule(job.getCronExpression())).build();
                    scheduler.rescheduleJob(triggerKey, cronTrigger);
                }
            }
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }

        return false;
    }
}
