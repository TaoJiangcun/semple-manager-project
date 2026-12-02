package com.semple.manager.data.service.impl;

import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdOptLogTaskMapper;
import com.semple.manager.data.service.AdOptLogTaskService;
import com.semple.manager.data.service.AdvAcctService;
import com.semple.manager.data.service.XhsJgJobService;
import com.semple.manager.data.service.XhsJgPlanService;
import com.semple.manager.data.service.XhsJgToolService;
import com.semple.manager.data.util.GenerateQianchuanLogTask;
import com.semple.manager.data.util.GenerateXhsJgLogTask;
import com.semple.manager.data.vo.req.AddTaskReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

@Service
@Slf4j
public class XhsJgServiceImpl implements XhsJgJobService {


    @Autowired
    private DataConfig dataConfig;


    @Autowired
    private AdOptLogTaskMapper adOptLogTaskMapper;

    @Autowired
    private AdvAcctService advAcctService;

    @Autowired
    private XhsJgPlanService xhsJgPlanService;


    @Autowired
    private XhsJgToolService xhsJgToolService;

    @Override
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
            filepath = dataConfig.xhsSempleJgPath.concat(generateTime);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
//            agentId = 2L;
//            userId = "5677";
//            filepath = dataConfig.optlogYoujiazeAdPath.concat(generateTime);
        } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
//            agentId = 3L;
//            userId = "1802706111305755";
//            filepath = dataConfig.optlogBoxinAdPath.concat(generateTime);
        }

        if (generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isBlank(startTime)&& org.apache.commons.lang3.StringUtils.isBlank(endTime)) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_JG, agentType);
            if (CollectionUtils.isEmpty(acctList)){
                return;
            }
            if(tid!=null){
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
                adOptLogTask.setAcctType(DataConstants.ACCT_TYPE_JG);
                adOptLogTask.setAgentType(agentType);
                adOptLogTaskMapper.insert(adOptLogTask);
                tid = adOptLogTask.getId();
            }
            startTime = yesterDay;
            endTime = yesterDay;
        }else if(generateType.equals(DataConstants.GENERATE_TYPE_AUTO)&& org.apache.commons.lang3.StringUtils.isNotBlank(startTime)&& org.apache.commons.lang3.StringUtils.isNotBlank(endTime)){
            acctList = advAcctService.queryAll(DataConstants.ACCT_TYPE_JG, agentType);
            if (CollectionUtils.isEmpty(acctList)){
                return;
            }
            AdOptLogTask adOptLogTask = new AdOptLogTask();
            adOptLogTask.setAccts("固定账户");
            adOptLogTask.setStartTime(startTime);
            adOptLogTask.setEndTime(endTime);
            adOptLogTask.setTaskStatus(1);
            adOptLogTask.setAcctType(DataConstants.ACCT_TYPE_JG);
            adOptLogTask.setAgentType(agentType);
            adOptLogTaskMapper.insert(adOptLogTask);
            tid = adOptLogTask.getId();
            startTime = startTime;
            endTime = endTime;
        } else {
            startTime = startTime;
            endTime = endTime;
        }

        Map<String, List<OceanLogBean>> r = new HashMap<>();
        if (!CollectionUtils.isEmpty(acctList)) {
            ThreadPoolExecutor executor = ThreadPoolUtil.getPool(50,50);
            executor.submit(new GenerateXhsJgLogTask(acctList, userId, agentId, agentType, startTime, endTime,
                    filepath, tid, xhsJgPlanService, xhsJgToolService, dataConfig, adOptLogTaskMapper));

        } else {
            log.error("生成小红书操作日志获取 ,广告账户列表为空！");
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
