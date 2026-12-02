package com.semple.manager.quartz.job.payrecord;

import com.semple.manager.base.vo.req.GetPayMailReqVo;
import com.semple.manager.feign.payrecord.XhsMailFeignService;
import com.semple.manager.quartz.service.SysJobLogService;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.annotation.Resource;
/**
 * @ClassName GetPayMailJob
 * @Description 小红书获取对公打款邮件定时任务
 * @Author aofaming
 * @Date 2024/8/8 14:12
 * @Version 1.0
 */
@Slf4j
public class XhsGetPayMailJob implements Job {


    @Autowired
    private XhsMailFeignService mailFeignService;


    @Resource
    private SysJobLogService sysJobLogService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {


        JobDataMap jobDataMap = jobExecutionContext.getJobDetail().getJobDataMap();
        log.info("对公打款邮件定时参数：{}", JsonUtils.toJson(jobDataMap));
        String mailAcct = jobDataMap.getString("mailAcct");
        String mailPassWord = jobDataMap.getString("mailPassWord");
        String protocol = jobDataMap.getString("protocol");
        String auth = jobDataMap.getString("auth");
        String host = jobDataMap.getString("host");

        GetPayMailReqVo getPayMailReqVo = new GetPayMailReqVo();
        getPayMailReqVo.setMailAcct(mailAcct);
        getPayMailReqVo.setMailPassWord(mailPassWord);
        getPayMailReqVo.setProtocol(protocol);
        getPayMailReqVo.setAuth(auth);
        getPayMailReqVo.setHost(host);

        try {
            Result result = mailFeignService.getPayMail(getPayMailReqVo);
            log.info("对公打款邮件监听返回结果：{}",JsonUtils.toJson(result));
            if (!"000000".equals(result.getCode())) {
                sysJobLogService.add(jobExecutionContext, 4, result.toString(), true);
            } else {
                sysJobLogService.add(jobExecutionContext, 3, "", false);
            }
        }catch (Exception e){
            log.error("对公打款邮件监听异常：{}", ExceptionUtils.getThrowables(e));
        }

    }
}
