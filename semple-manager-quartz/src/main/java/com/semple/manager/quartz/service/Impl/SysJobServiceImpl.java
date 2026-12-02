package com.semple.manager.quartz.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.quartz.entity.SysJob;
import com.semple.manager.quartz.enums.ExceptionEnum;
import com.semple.manager.quartz.exception.QuartzServiceException;
import com.semple.manager.quartz.mapper.SysJobMapper;
import com.semple.manager.quartz.service.SysJobService;
import com.semple.manager.quartz.utils.JobUtils;
import com.semple.manager.quartz.vo.req.AddSysJobReqVo;
import com.semple.manager.quartz.vo.req.DeleteSysJobReqVo;
import jakarta.annotation.Resource;
import org.quartz.CronExpression;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;

/**
 * packageName com.semple.semple.manager.quartz.service.Impl
 *
 * @author feilong
 * @version JDK 8
 * @className SysJobServiceImpl
 * @date 2024/7/26
 * @description TODO
 */
@Service
public class SysJobServiceImpl extends ServiceImpl<SysJobMapper, SysJob> implements SysJobService {

    @Resource
    private SysJobMapper sysJobMapper;

    @Resource
    private JobUtils jobUtils;

    public void initJob() {
        Calendar nextHour = Calendar.getInstance();
        nextHour.add(Calendar.HOUR_OF_DAY, 1);
        LambdaQueryWrapper<SysJob> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysJob::getStatus, 1).or().eq(SysJob::getStatus, 2);
        sysJobMapper.selectList(queryWrapper).forEach(job -> {
            if (jobUtils.addJob(job)) {
                job.setStatus(2);
                job.setUpdateTime(null);
                sysJobMapper.updateById(job);
            }
        });
    }

    @Override
    public boolean insertJob(AddSysJobReqVo reqVo) {
        // 判断任务是否存在
        LambdaQueryWrapper<SysJob> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysJob::getJobName, reqVo.getJobName())
                .eq(SysJob::getJobGroup, reqVo.getJobGroup())
                .eq(SysJob::getJobId, reqVo.getJobId())
                .eq(SysJob::getStartTime, reqVo.getStartTime())
                .notIn(SysJob::getStatus, 3,4);
        if (sysJobMapper.selectCount(queryWrapper) > 0) {
            throw new QuartzServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "任务已存在，不可新增");
        }
        // 判断任务开始时间是否在当前时间之后
        if (reqVo.getStartTime() != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            if (calendar.getTime().after(reqVo.getStartTime())) {
                throw new QuartzServiceException(ExceptionEnum.START_TIME_EXPRESSION);
            }
        } else {
            // cron表达式是否合法
            if (CronExpression.isValidExpression(reqVo.getCronExpression())) {
                throw new QuartzServiceException(ExceptionEnum.INVALID_CRON_EXPRESSION.getCode(), "cron表达式不合法");
            }
        }
        SysJob job = new SysJob();
        BeanUtils.copyProperties(reqVo, job);
        return sysJobMapper.insert(job) == 1;
    }

    @Override
    public boolean refreshJob() {
        Calendar calendar = Calendar.getInstance();
        Calendar next20SECOND = Calendar.getInstance();
        next20SECOND.add(Calendar.SECOND, 20);
        LambdaQueryWrapper<SysJob> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysJob::getStatus, 1).ge(SysJob::getStartTime, calendar.getTime()).lt(SysJob::getStartTime, next20SECOND.getTime());
        sysJobMapper.selectList(queryWrapper).forEach(job -> {
            if (jobUtils.addJob(job)) {
                job.setStatus(2);
                job.setUpdateTime(null);
                sysJobMapper.updateById(job);
            }
        });
        return true;
    }

    @Override
    public boolean updateJob(AddSysJobReqVo job) {
        // 判断任务是否存在
        LambdaQueryWrapper<SysJob> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysJob::getJobName, job.getJobName())
                .eq(SysJob::getJobGroup, job.getJobGroup())
                .eq(SysJob::getJobId, job.getJobId());
        SysJob sysJob = sysJobMapper.selectOne(queryWrapper);
        if (sysJob == null) {
            throw new QuartzServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        // 判断任务的执行状态,当任务一已在执行中,删除任务
        if (sysJob.getStatus() == 2){
            // 删除任务队列中的任务
            jobUtils.deleteJob(sysJob.getJobName(), sysJob.getJobId(), sysJob.getJobGroup());
        }
        sysJob.setIsImmediate(job.getIsImmediate());
        sysJob.setData(job.getData());
        sysJob.setStatus(1);
        sysJob.setStartTime(job.getStartTime());
        sysJob.setUpdateTime(new Date());
        return sysJobMapper.updateById(sysJob) == 1;
    }

    @Override
    public boolean updateJobStatusByJobIdAndJobGroupAndJobClass(String jobId, String jobGroup, String jobClass, Integer status) {
        LambdaUpdateWrapper<SysJob> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(SysJob::getStatus, status);
            updateWrapper.eq(SysJob::getJobId, jobId);
            updateWrapper.eq(SysJob::getJobGroup, jobGroup);
            updateWrapper.eq(SysJob::getJobClass, jobClass);
            return sysJobMapper.update(null, updateWrapper) == 1;

    }

    @Override
    public boolean deleteJob(DeleteSysJobReqVo reqVO) {
        // 判断任务是通过id删除还是通过任务类+任务组+任务id删除
        SysJob sysJob =null;
        if(reqVO.getId() == null || reqVO.getId() <= 0L){
            LambdaQueryWrapper<SysJob> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysJob::getJobId, reqVO.getJobId())
                    .eq(SysJob::getJobGroup, reqVO.getJobGroup())
                    .eq(SysJob::getJobClass, reqVO.getJobClass());
            sysJob = sysJobMapper.selectOne(queryWrapper);
        } else {
            sysJob = sysJobMapper.selectById(reqVO.getId());
        }
        if(sysJob == null){
            throw new QuartzServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "任务不存在");
        }
        if(sysJob.getStatus() == 3){
            throw new QuartzServiceException(ExceptionEnum.DELETE_JOB_FAIL.getCode(), "任务已执行，删除失败");
        }
        // 判断任务执行的时间，大于当前时间，小于一小时的，需要
        Date currentDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);
        // 向后增加一个小时
        calendar.add(Calendar.HOUR_OF_DAY, 1);
        if(sysJob.getStartTime().before(currentDate)){
            throw new QuartzServiceException(ExceptionEnum.DELETE_JOB_FAIL.getCode(), "任务已执行，删除失败");
        } else if(sysJob.getStartTime().after(currentDate) && sysJob.getStartTime().before(calendar.getTime())){
            // 删除任务队列中的任务
            jobUtils.deleteJob(sysJob.getJobName(), sysJob.getJobId(), sysJob.getJobGroup());
        }
        return sysJobMapper.deleteById(sysJob.getId()) == 1;
    }

    @Override
    public boolean pauseJob(SysJob job) {
        // 判断任务是否存在
        // 判断任务的执行状态，只有正在执行的任务可以暂停
        return false;
    }
}
