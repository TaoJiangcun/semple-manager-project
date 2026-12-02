package com.semple.manager.data.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogMonitorTask;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.enums.ExceptionEnum;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdOptLogMonitorTaskMapper;
import com.semple.manager.data.mapper.AdvAcctMonitorMapper;
import com.semple.manager.data.mapper.OneStopAuthAcctMapper;
import com.semple.manager.data.mapper.PlanOptLogMapper;
import com.semple.manager.data.mapper.TxOptLogMapper;
import com.semple.manager.data.service.AdOptLogMonitorTaskService;
import com.semple.manager.data.service.OceanAdAdPlanService;
import com.semple.manager.data.service.OceanAdToolService;
import com.semple.manager.data.service.OceanBendituiToolService;
import com.semple.manager.data.service.OceanQianchuanAdPlanService;
import com.semple.manager.data.service.OceanQianchuanToolService;
import com.semple.manager.data.service.OptLogMonitorJobService;
import com.semple.manager.data.service.XhsJgToolService;
import com.semple.manager.data.util.AdLogMonitorAddAccountTask;
import com.semple.manager.data.util.AdLogMonitorFixAccountTask;
import com.semple.manager.data.vo.req.AddMonitorTaskReqVo;
import com.semple.manager.data.vo.req.AdvAcctMonitorReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ThreadPoolUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OptLogMonitorJobServiceImpl implements OptLogMonitorJobService {

    @Autowired
    private DataConfig dataConfig;


    @Autowired
    private AdvAcctMonitorMapper advAcctMonitorMapper;

    @Autowired
    private AdOptLogMonitorTaskMapper adOptLogMonitorTaskMapper;

    @Autowired
    private OceanQianchuanAdPlanService oceanQianchuanAdPlanService;

    @Autowired
    private OceanQianchuanToolService oceanQianchuanToolService;


    @Autowired
    private OceanAdAdPlanService oceanAdAdPlanService;

    @Autowired
    private OceanAdToolService oceanAdToolService;


    @Autowired
    private PlanOptLogMapper planOptLogMapper;


    @Autowired
    private TxOptLogMapper txOptLogMapper;


    @Autowired
    private OceanBendituiToolService oceanBendituiToolService;


    @Autowired
    private TxToolServiceImpl txToolService;


    @Autowired
    private XhsJgToolService xhsJgToolService;


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private OneStopAuthAcctMapper oneStopAuthAcctMapper;


    @Override
    public void generateAdLog(String platform,String agentType, Long taskId, String generateType, List<AdvAcctMonitor> acctList,String startTime, String endTime) {
        //从redis中获取 需要统计的千川广告账户列表
        Long tid = taskId;
        if (generateType.equals(DataConstants.GENERATE_TYPE_AUTO)) {
            acctList = advAcctMonitorMapper.queryAll(agentType,platform);
            if (!CollectionUtils.isEmpty(acctList)) {
                if (tid != null) {
                    AdOptLogMonitorTask adOptLogTask = new AdOptLogMonitorTask();
                    adOptLogTask.setId(tid);
                    adOptLogTask.setTaskStatus(1);
                    adOptLogTask.setUpdateTime(new Date());
                    adOptLogMonitorTaskMapper.updateById(adOptLogTask);
                } else {
                    AdOptLogMonitorTask adOptLogTask = new AdOptLogMonitorTask();
                    adOptLogTask.setAccts("固定账户");
                    adOptLogTask.setTaskStatus(1);
                    adOptLogTask.setAgentType(agentType);
                    adOptLogTask.setCountTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_FORMAT));
                    adOptLogTask.setDeleted(1);
                    adOptLogTask.setCreateTime(new Date());
                    adOptLogTask.setPlatform(platform);
                    adOptLogMonitorTaskMapper.insert(adOptLogTask);
                    tid = adOptLogTask.getId();
                }
                ThreadPoolExecutor executor = ThreadPoolUtil.getPool(50,50);
                executor.submit(new AdLogMonitorFixAccountTask(acctList, agentType,
                        tid,startTime,endTime,oceanQianchuanAdPlanService, oceanQianchuanToolService, oceanAdAdPlanService, oceanAdToolService,
                        dataConfig,adOptLogMonitorTaskMapper,planOptLogMapper, oceanBendituiToolService,xhsJgToolService,txToolService,platform,txOptLogMapper,oneStopAuthAcctMapper));
            }
        } else {
            if (!CollectionUtils.isEmpty(acctList)) {
                ThreadPoolExecutor executor = ThreadPoolUtil.getPool(50,50);
                executor.submit(new AdLogMonitorAddAccountTask(acctList, agentType,
                        tid,startTime,endTime, oceanQianchuanAdPlanService, oceanQianchuanToolService, oceanAdAdPlanService, oceanAdToolService,
                        oceanBendituiToolService,dataConfig,adOptLogMonitorTaskMapper,xhsJgToolService,txToolService,platform,redisUtils,oneStopAuthAcctMapper));
            }
        }

    }

    @Override
    public void addTask(AddMonitorTaskReqVo reqVo) {
        String accts = reqVo.getAccts().trim().replaceAll("\n", ",");
        reqVo.setAccts(accts);
        List<String> list = new ArrayList<>(Arrays.asList(accts.split(",")));
        List<AdvAcctMonitor> advAcctList = advAcctMonitorMapper.selectList(new LambdaQueryWrapper<AdvAcctMonitor>().in(AdvAcctMonitor::getAdvId, list).orderByDesc(AdvAcctMonitor::getAddTime));
        Map<String, AdvAcctMonitor> advAcctMap = CollectionUtils.isEmpty(advAcctList)
                ? Collections.emptyMap()
                : advAcctList.stream()
                .collect(Collectors.toMap(
                        AdvAcctMonitor::getAdvId,
                        advAcct -> advAcct,
                        (existing, replacement) -> existing // 保留第一个对象
                ));
        List<AdvAcctMonitor> acctMonitorList = new ArrayList<>();
        for (String advId : list){
            if (advAcctMap.containsKey(advId)){
                AdvAcctMonitor advAcctMonitor = advAcctMap.get(advId);
                acctMonitorList.add(advAcctMonitor);
            }else{
                AdvAcctMonitor advAcctMonitor = new AdvAcctMonitor();
                advAcctMonitor.setAdvId(advId);
                advAcctMonitor.setPlatform(reqVo.getPlatform());
                advAcctMonitor.setAcctType(reqVo.getAcctType());
                advAcctMonitor.setAgentType(reqVo.getAgentType());
                acctMonitorList.add(advAcctMonitor);
            }
        }
        AdOptLogMonitorTask adOptLogTask = new AdOptLogMonitorTask();
        adOptLogTask.setAccts(reqVo.getAccts());
        adOptLogTask.setStartTime(reqVo.getStartTime());
        adOptLogTask.setEndTime(reqVo.getEndTime());
        adOptLogTask.setTaskStatus(1);
        adOptLogTask.setAgentType(reqVo.getAgentType());
        adOptLogTask.setRemark(reqVo.getRemark());
        adOptLogTask.setCountTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATE_FORMAT));
        adOptLogTask.setDeleted(1);
        adOptLogTask.setAcctType(reqVo.getAcctType());
        adOptLogTask.setCreateTime(new Date());
        adOptLogTask.setPlatform(reqVo.getPlatform());
        adOptLogMonitorTaskMapper.insert(adOptLogTask);
        Long tid = adOptLogTask.getId();
        generateAdLog(reqVo.getPlatform(),reqVo.getAgentType(), tid, DataConstants.GENERATE_TYPE_MANUAL, acctMonitorList, reqVo.getStartTime(), reqVo.getEndTime());
    }
}
