package com.semple.manager.data.service.impl;


import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdOptLogTaskMapper;
import com.semple.manager.data.service.*;
import com.semple.manager.data.util.GenerateQianchuanLogTask;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.vo.req.AddTaskReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @ClassName OceanQianchuanJob
 * @Description 巨量千川定时任务
 * @Author aofaming
 * @Date 2024/3/8 14:13
 * @Version 1.0
 */
@Component
@Slf4j
public class OceanQianchuanJobServiceImpl implements OceanQianchuanJobService {

    @Autowired
    private OceanQianchuanToolService oceanQianchuanToolService;

    @Autowired
    private OceanQianchuanAdPlanService oceanQianchuanAdPlanService;

    @Autowired
    private DataConfig dataConfig;

    @Autowired
    private AdvAcctService advAcctService;

    @Autowired
    private AdOptLogTaskMapper adOptLogTaskMapper;


    /***
     * 生成巨量千川广告计划操作日志
     * @author aofaming
     * @date 2024/3/20 14:12


     */
    public void generateAdLog(String agentType, Long taskId, String generateType, List<String> acctList, String startTime, String endTime) {
        //从redis中获取 需要统计的千川广告账户列表
        Long tid = taskId;
        String userId = null;
        Long agentId = null;
        String filepath = null;
        String generateTime = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT_SHORT);
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            agentId = 1L;
            userId = "1774327120593012";
            filepath = dataConfig.optlogSempleQianchuanpath.concat(generateTime);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            agentId = 2L;
            filepath = dataConfig.optlogYoujiazeQianchuanpath.concat(generateTime);
            userId = "1796362709931098";
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            userId = "1802706111305755";
            agentId = 3L;
            filepath = dataConfig.optlogBoxinQianchuanpath.concat(generateTime);
        }

        if (generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isBlank(startTime)&& org.apache.commons.lang3.StringUtils.isBlank(endTime)) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_QIANCHUAN, agentType);
            if (CollectionUtils.isEmpty(acctList)){
                return;
            }
            if(tid!=null){
                AdOptLogTask  adOptLogTask = new AdOptLogTask();
                adOptLogTask.setId(tid);
                adOptLogTask.setTaskStatus(1);
                adOptLogTask.setUpdateTime(new Date());
                adOptLogTaskMapper.updateById(adOptLogTask);
            }else {
                AdOptLogTask adOptLogTask = new AdOptLogTask();
                adOptLogTask.setAccts("固定账户");
                adOptLogTask.setStartTime(yesterDay);
                adOptLogTask.setEndTime(yesterDay);
                adOptLogTask.setTaskStatus(1);
                adOptLogTask.setAcctType(DataConstants.ACCT_TYPE_QIANCHUAN);
                adOptLogTask.setAgentType(agentType);
                adOptLogTaskMapper.insert(adOptLogTask);
                tid = adOptLogTask.getId();
            }
            startTime = yesterDay.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");

        }else if(generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isNotBlank(startTime)&& org.apache.commons.lang3.StringUtils.isNotBlank(endTime)){
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_QIANCHUAN, agentType);
            if(CollectionUtils.isEmpty(acctList)){
                return;
            }
            if (tid!=null){
                AdOptLogTask  adOptLogTask = new AdOptLogTask();
                adOptLogTask.setId(tid);
                adOptLogTask.setTaskStatus(1);
                adOptLogTask.setUpdateTime(new Date());
                adOptLogTaskMapper.updateById(adOptLogTask);
            }else {
                AdOptLogTask adOptLogTask = new AdOptLogTask();
                adOptLogTask.setAccts("固定账户");
                adOptLogTask.setStartTime(startTime);
                adOptLogTask.setEndTime(endTime);
                adOptLogTask.setTaskStatus(1);
                adOptLogTask.setAcctType(DataConstants.ACCT_TYPE_QIANCHUAN);
                adOptLogTask.setAgentType(agentType);
                adOptLogTaskMapper.insert(adOptLogTask);
                tid = adOptLogTask.getId();
            }
            startTime = startTime.concat(" 00:00:00");
            endTime = endTime.concat(" 23:59:59");

        } else {
            startTime = startTime.concat(" 00:00:00");
            endTime = endTime.concat(" 23:59:59");
        }

        Map<String, List<OceanLogBean>> r = new HashMap<>();
        if (!CollectionUtils.isEmpty(acctList)) {
            ThreadPoolExecutor executor = ThreadPoolUtil.getPool(50,50);
            executor.submit(new GenerateQianchuanLogTask(acctList, userId, agentId, agentType, startTime, endTime,
                    filepath, tid, oceanQianchuanAdPlanService, oceanQianchuanToolService, dataConfig, adOptLogTaskMapper));

        } else {
            log.error("生成巨量千川广告计划操作日志获取 ,广告账户列表为空！");
        }
    }


    @Override
    public void addTask(AddTaskReqVo reqVo) {
        if (StringUtils.isEmpty(reqVo.getAccts())) {
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户必填！");
        }
        String accts = reqVo.getAccts().trim().replaceAll("\n", ",");
        reqVo.setAccts(accts);
        AdOptLogTask adOptLogTask = new AdOptLogTask();
        adOptLogTask.setAccts(reqVo.getAccts());
        adOptLogTask.setStartTime(reqVo.getStartTime());
        adOptLogTask.setEndTime(reqVo.getEndTime());
        adOptLogTask.setTaskStatus(1);
        adOptLogTask.setAcctType(reqVo.getAcctType());
        adOptLogTask.setAgentType(reqVo.getAgentType());
        adOptLogTask.setRemark(reqVo.getRemark());
        adOptLogTaskMapper.insert(adOptLogTask);
        Long tid = adOptLogTask.getId();
        List<String> list = new ArrayList<>(Arrays.asList(accts.split(",")));
        generateAdLog(reqVo.getAgentType(), tid, DataConstants.GENERATE_TYPE_MANUAL, list, reqVo.getStartTime(), reqVo.getEndTime());
    }
}
