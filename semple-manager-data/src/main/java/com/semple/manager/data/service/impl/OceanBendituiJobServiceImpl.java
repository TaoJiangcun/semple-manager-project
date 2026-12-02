package com.semple.manager.data.service.impl;


import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdOptLogTaskMapper;
import com.semple.manager.data.service.AdOptLogTaskService;
import com.semple.manager.data.service.AdvAcctService;
import com.semple.manager.data.service.OceanBendituiAdPlanService;
import com.semple.manager.data.service.OceanBendituiJobService;
import com.semple.manager.data.service.OceanBendituiToolService;
import com.semple.manager.data.util.GenerateBendituiLogTask;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.vo.req.AddTaskReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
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
public class OceanBendituiJobServiceImpl implements OceanBendituiJobService {


    @Autowired
    private OceanBendituiToolService oceanBendituiToolService;


    @Autowired
    private OceanBendituiAdPlanService oceanBendituiAdPlanService;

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
            filepath = dataConfig.optlogSempleBendituiPath.concat(generateTime);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
            agentId = 2L;
            userId = "5677";
            filepath = dataConfig.optlogYoujiazeBendituiPath.concat(generateTime);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
            agentId = 3L;
            userId = "5677";
            filepath = dataConfig.optlogBoxinBendituiPath.concat(generateTime);
        }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)) {
            agentId = 18L;
            userId = "5677";
            filepath = dataConfig.optlogYunyouBendituiPath.concat(generateTime);
        }
        if (generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isBlank(startTime)&& org.apache.commons.lang3.StringUtils.isBlank(endTime)) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_BENDITUI, agentType);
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
                AddTaskReqVo addTaskReqVo = new AddTaskReqVo();
                addTaskReqVo.setAcctType(DataConstants.ACCT_TYPE_BENDITUI);
                addTaskReqVo.setAgentType(agentType);
                addTaskReqVo.setAccts("固定账户");
                addTaskReqVo.setStartTime(yesterDay);
                addTaskReqVo.setEndTime(yesterDay);

                AdOptLogTask adOptLogTask = new AdOptLogTask();
                adOptLogTask.setAccts(addTaskReqVo.getAccts());
                adOptLogTask.setStartTime(addTaskReqVo.getStartTime());
                adOptLogTask.setEndTime(addTaskReqVo.getEndTime());
                adOptLogTask.setTaskStatus(1);
                adOptLogTask.setAcctType(addTaskReqVo.getAcctType());
                adOptLogTask.setAgentType(addTaskReqVo.getAgentType());
                adOptLogTask.setRemark(addTaskReqVo.getRemark());
                adOptLogTaskMapper.insert(adOptLogTask);
                tid = adOptLogTask.getId();
            }
            startTime = yesterDay.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");
        } else if(generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isNotBlank(startTime)&& org.apache.commons.lang3.StringUtils.isNotBlank(endTime)){
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_BENDITUI, agentType);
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
                AddTaskReqVo addTaskReqVo = new AddTaskReqVo();
                addTaskReqVo.setAcctType(DataConstants.ACCT_TYPE_BENDITUI);
                addTaskReqVo.setAgentType(agentType);
                addTaskReqVo.setAccts("固定账户");
                addTaskReqVo.setStartTime(startTime);
                addTaskReqVo.setEndTime(endTime);

                AdOptLogTask adOptLogTask = new AdOptLogTask();
                adOptLogTask.setAccts(addTaskReqVo.getAccts());
                adOptLogTask.setStartTime(addTaskReqVo.getStartTime());
                adOptLogTask.setEndTime(addTaskReqVo.getEndTime());
                adOptLogTask.setTaskStatus(1);
                adOptLogTask.setAcctType(addTaskReqVo.getAcctType());
                adOptLogTask.setAgentType(addTaskReqVo.getAgentType());
                adOptLogTask.setRemark(addTaskReqVo.getRemark());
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
            executor.execute(new GenerateBendituiLogTask(acctList, userId, agentId, agentType, startTime, endTime,
                    filepath, tid, oceanBendituiAdPlanService, oceanBendituiToolService, baseConfig, adOptLogTaskMapper));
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
        adOptLogTask.setAccts(reqVo.getAccts());
        adOptLogTask.setStartTime(reqVo.getStartTime());
        adOptLogTask.setEndTime(reqVo.getEndTime());
        adOptLogTask.setTaskStatus(1);
        adOptLogTask.setAcctType(reqVo.getAcctType());
        adOptLogTask.setAgentType(reqVo.getAgentType());
        adOptLogTask.setRemark(reqVo.getRemark());
        adOptLogTaskMapper.insert(adOptLogTask);
        Long tid = adOptLogTask.getId();
        log.info("添加本地推任务成功！id:{}",tid);
        List<String> list = new ArrayList<>(Arrays.asList(accts.split(",")));
        generateAdLog(reqVo.getAgentType(),tid,DataConstants.GENERATE_TYPE_MANUAL,list,reqVo.getStartTime(),reqVo.getEndTime());
        log.info("添加本地推任务成功！");
    }
}
