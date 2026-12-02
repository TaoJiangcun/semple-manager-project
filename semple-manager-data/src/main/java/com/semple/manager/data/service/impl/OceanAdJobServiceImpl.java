package com.semple.manager.data.service.impl;


import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdOptLogTaskMapper;
import com.semple.manager.data.service.*;
import com.semple.manager.data.util.GenerateAdLogTask;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.vo.req.AddTaskReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import com.semple.manager.utils.util.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @ClassName OceanAdJob
 * @Description 巨量广告定时任务
 * @Author aofaming
 * @Date 2024/3/8 14:17
 * @Version 1.0
 */
@Component
@Slf4j
public class OceanAdJobServiceImpl implements OceanAdJobService {


    @Autowired
    private OceanAdToolService oceanAdToolService;


    @Autowired
    private OceanAdAdPlanService oceanAdAdPlanService;

    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private DataConfig dataConfig;

    @Autowired
    private DataConfig baseConfig;


    @Autowired
    private AdvAcctService advAcctService;

    @Autowired
    private AdOptLogTaskMapper adOptLogTaskMapper;


    /***
     * 生成巨量广告广告计划操作日志
     * @author aofaming
     * @date 2024/3/20 14:12
     */
    public void generateAdLog(String agentType, Long taskId, String generateType, List<String> acctList, String startTime, String endTime) {
        String userId = null;
        Long agentId = 1L;
        String filepath = null;
        Long tid = taskId;
        String generateTime = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT_SHORT);
        if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
            //从redis中获取 需要统计的千川广告账户列表
            agentId = 1L;
            userId = "5677";
            filepath = dataConfig.optlogSempleAdPath.concat(generateTime);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            agentId = 2L;
            userId = "5677";
            filepath = dataConfig.optlogYoujiazeAdPath.concat(generateTime);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            agentId = 3L;
            userId = "5677";
            filepath = dataConfig.optlogBoxinAdPath.concat(generateTime);
        }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)) {
            agentId = 18L;
            userId = "5677";
            filepath = dataConfig.optlogYunyouAdPath.concat(generateTime);
        }
        if (generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isBlank(startTime)&& org.apache.commons.lang3.StringUtils.isBlank(endTime)) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_AD, agentType);
            if (CollectionUtils.isEmpty(acctList)){
                return;
            }
            if(tid!=null) {
                AdOptLogTask adOptLogTask = new AdOptLogTask();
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
                adOptLogTask.setAcctType(DataConstants.ACCT_TYPE_AD);
                adOptLogTask.setAgentType(agentType);
                adOptLogTaskMapper.insert(adOptLogTask);
                tid = adOptLogTask.getId();
            }
            startTime = yesterDay.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");
        } else if(generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isNotBlank(startTime)&& org.apache.commons.lang3.StringUtils.isNotBlank(endTime)){
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_AD, agentType);
            if (CollectionUtils.isEmpty(acctList)){
                return;
            }
            if(tid!=null) {
                AdOptLogTask adOptLogTask = new AdOptLogTask();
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
                adOptLogTask.setAcctType(DataConstants.ACCT_TYPE_AD);
                adOptLogTask.setAgentType(agentType);
                adOptLogTaskMapper.insert(adOptLogTask);
                tid = adOptLogTask.getId();
            }
            startTime = startTime.concat(" 00:00:00");
            endTime = endTime.concat(" 23:59:59");
        }else {
            startTime = startTime.concat(" 00:00:00");
            endTime = endTime.concat(" 23:59:59");
        }
        if (!CollectionUtils.isEmpty(acctList)) {
            ThreadPoolExecutor executor = ThreadPoolUtil.getPool(50,50);
            executor.execute(new GenerateAdLogTask(acctList,userId,agentId,agentType,startTime,endTime,
                    filepath,tid,oceanAdAdPlanService,oceanAdToolService,baseConfig,adOptLogTaskMapper));
        } else {
            log.error("生成巨量广告广告计划操作日志获取 ,广告账户列表为空！");
        }
    }

    @Override
    public void addTask(AddTaskReqVo reqVo) {
        if (StringUtils.isEmpty(reqVo.getAccts())) {
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户必填！");
        }
        String accts = reqVo.getAccts().trim().replaceAll("\n",",");
        AdOptLogTask adOptLogTask = new AdOptLogTask();
        adOptLogTask.setAccts("固定账户");
        adOptLogTask.setStartTime(reqVo.getStartTime());
        adOptLogTask.setEndTime(reqVo.getEndTime());
        adOptLogTask.setTaskStatus(1);
        adOptLogTask.setAcctType(reqVo.getAcctType());
        adOptLogTask.setAgentType(reqVo.getAgentType());
        adOptLogTaskMapper.insert(adOptLogTask);
        Long tid = adOptLogTask.getId();
        List<String> list = new ArrayList<>(Arrays.asList(accts.split(",")));
        generateAdLog(reqVo.getAgentType(),tid,DataConstants.GENERATE_TYPE_MANUAL,list,reqVo.getStartTime(),reqVo.getEndTime());
    }
}
