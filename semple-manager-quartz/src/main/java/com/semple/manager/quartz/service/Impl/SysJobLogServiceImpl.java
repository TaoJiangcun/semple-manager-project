package com.semple.manager.quartz.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.quartz.entity.SysJob;
import com.semple.manager.quartz.entity.SysJobLog;
import com.semple.manager.quartz.mapper.SysJobLogMapper;
import com.semple.manager.quartz.mapper.SysJobMapper;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.quartz.utils.JobUtils;
import com.semple.manager.utils.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;

/**
 * packageName com.semple.manager.quartz.service.Impl
 *
 * @author feilong
 * @version JDK 8
 * @className SysJobLogServiceImpl
 * @date 2024/7/30
 * @description 任务日志
 */
@Slf4j
@Service
public class SysJobLogServiceImpl extends ServiceImpl<SysJobLogMapper, SysJobLog> implements SysJobLogService {
    @Resource
    private SysJobLogMapper sysJobLogMapper;

    @Resource
    private SysJobMapper sysJobMapper;

    @Resource
    private JobUtils jobUtils;

    @Override
    public boolean add(JobExecutionContext jobExecutionContext, Integer status, String remark, boolean isRepeat) {
        try {
            SysJobLog sysJobLog = new SysJobLog();
            JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
            sysJobLog.setSysJobId(jobDataMap.getLong("jobId"));
            sysJobLog.setJobName(jobDataMap.getString("jobName"));
            sysJobLog.setJobGroup(jobDataMap.getString("jobGroup"));
            sysJobLog.setNextFireTime(jobExecutionContext.getNextFireTime());
            sysJobLog.setRemark(remark);
            sysJobLog.setStatus(status);
            // 判断失败任务是否需要立即重复执行
            if (isRepeat) {
                Calendar calendar = Calendar.getInstance();
                // 向后增加 20 杪
                calendar.add(Calendar.SECOND, 20);
                sysJobLog.setNextFireTime(calendar.getTime());
                LambdaUpdateWrapper<SysJob> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(SysJob::getId, jobDataMap.getLong("id"))
                        .set(SysJob::getStartTime, calendar.getTime())
                        .set(SysJob::getUpdateTime, new Date())
                        .set(SysJob::getStatus, 1);
                sysJobMapper.update(updateWrapper);
                // 取消任务队列
                jobUtils.deleteJob(jobDataMap.getString("jobName"), jobDataMap.getString("jobId"), jobDataMap.getString("jobGroup"));
            } else {
                // 判断是下次是否执行
                SysJob sysJob = sysJobMapper.selectById(jobDataMap.getLong("id"));
                if (sysJob != null && (sysJob.getHour()!=null || sysJob.getMinute() != null || sysJob.getSecond() != null)){
                    sysJob.setStatus(1);
                    sysJob.setUpdateTime(new Date());
                    LocalDateTime now = LocalDateTime.now();
                    if (sysJob.getHour() != null) {
                        LocalDateTime startTime = now.plusHours(sysJob.getHour());
                        sysJob.setStartTime(DateUtils.localDateTimeToDate(startTime));
                        sysJobLog.setNextFireTime(DateUtils.localDateTimeToDate(startTime));
                    } else if (sysJob.getMinute() != null){
                        LocalDateTime startTime = now.plusMinutes(sysJob.getMinute());
                        sysJob.setStartTime(DateUtils.localDateTimeToDate(startTime));
                        sysJobLog.setNextFireTime(DateUtils.localDateTimeToDate(startTime));
                    } else if (sysJob.getSecond() != null){
                        LocalDateTime startTime = now.plusSeconds(sysJob.getSecond());
                        sysJob.setStartTime(DateUtils.localDateTimeToDate(startTime));
                        sysJobLog.setNextFireTime(DateUtils.localDateTimeToDate(startTime));
                    }
                    sysJobMapper.updateById(sysJob);
                    jobUtils.deleteJob(jobDataMap.getString("jobName"), jobDataMap.getString("jobId"), jobDataMap.getString("jobGroup"));
                } else if (sysJob != null && StringUtils.isEmpty(sysJob.getCronExpression())) {
                    // 不重复执行时,删除
                    sysJobLog.setNextFireTime(null);
                    sysJobMapper.deleteById(jobDataMap.getLong("id"));
                    jobUtils.deleteJob(jobDataMap.getString("jobName"), jobDataMap.getString("jobId"), jobDataMap.getString("jobGroup"));
                }
            }
            return sysJobLogMapper.insert(sysJobLog) == 1;
        } catch (Exception e) {
            log.error("添加任务日志失败", e);
            return false;
        }

    }
}
