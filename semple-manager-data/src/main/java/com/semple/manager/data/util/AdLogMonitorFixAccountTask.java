package com.semple.manager.data.util;

import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogMonitorTask;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.bean.PlanOptLog;
import com.semple.manager.data.bean.TxOptLog;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.AdLogMonitorCountBean;
import com.semple.manager.data.entity.AdvAccountCountBean;
import com.semple.manager.data.entity.ErrorIpCountBean;
import com.semple.manager.data.entity.TxLogMonitorCountBean;
import com.semple.manager.data.entity.XhsAccountCountBean;
import com.semple.manager.data.entity.XhsAdLogMonitorCountBean;
import com.semple.manager.data.mapper.AdOptLogMonitorTaskMapper;
import com.semple.manager.data.mapper.OneStopAuthAcctMapper;
import com.semple.manager.data.mapper.PlanOptLogMapper;
import com.semple.manager.data.mapper.TxOptLogMapper;
import com.semple.manager.data.service.AdOptLogMonitorTaskService;
import com.semple.manager.data.service.OceanAdAdPlanService;
import com.semple.manager.data.service.OceanAdToolService;
import com.semple.manager.data.service.OceanBendituiToolService;
import com.semple.manager.data.service.OceanQianchuanAdPlanService;
import com.semple.manager.data.service.OceanQianchuanToolService;
import com.semple.manager.data.service.TxToolService;
import com.semple.manager.data.service.XhsJgToolService;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.JsonUtils;
import com.semple.manager.utils.util.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName GenerateAdLogTask
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 16:15
 * @Version 1.0
 */
@Slf4j
public class AdLogMonitorFixAccountTask implements Runnable {

    private List<AdvAcctMonitor> acctList;

    private String agentType;

    private Long tid;

    private OceanQianchuanAdPlanService oceanQianchuanAdPlanService;

    private OceanQianchuanToolService oceanQianchuanToolService;


    private OceanAdAdPlanService oceanAdAdPlanService;


    private OceanAdToolService oceanAdToolService;

    private DataConfig dataConfig;


    private AdOptLogMonitorTaskMapper adOptLogMonitorTaskMapper;


    private PlanOptLogMapper planOptLogMapper;


    private OceanBendituiToolService oceanBendituiToolService;

    private XhsJgToolService xhsJgToolService;


    private String platform;


    private String startTime;


    private String endTime;

    private TxToolService txToolService;

    private TxOptLogMapper txOptLogMapper;

    private OneStopAuthAcctMapper oneStopAuthAcctMapper;


    public AdLogMonitorFixAccountTask(List<AdvAcctMonitor> acctList, String agentType, Long tid,
                                      String startTime,String endTime,
                                      OceanQianchuanAdPlanService oceanQianchuanAdPlanService,
                                      OceanQianchuanToolService oceanQianchuanToolService, OceanAdAdPlanService oceanAdAdPlanService, OceanAdToolService oceanAdToolService,
                                      DataConfig dataConfig,AdOptLogMonitorTaskMapper adOptLogMonitorTaskMapper,
                                      PlanOptLogMapper planOptLogMapper, OceanBendituiToolService oceanBendituiToolService, XhsJgToolService xhsJgToolService,
                                      TxToolService txToolService, String platform, TxOptLogMapper txOptLogMapper,OneStopAuthAcctMapper oneStopAuthAcctMapper) {
        this.acctList = acctList;
        this.agentType = agentType;
        this.tid = tid;
        this.startTime = startTime;
        this.endTime = endTime;
        this.oceanQianchuanAdPlanService = oceanQianchuanAdPlanService;
        this.oceanQianchuanToolService = oceanQianchuanToolService;
        this.oceanAdAdPlanService = oceanAdAdPlanService;
        this.oceanAdToolService = oceanAdToolService;
        this.dataConfig = dataConfig;
        this.adOptLogMonitorTaskMapper = adOptLogMonitorTaskMapper;
        this.planOptLogMapper = planOptLogMapper;
        this.oceanBendituiToolService = oceanBendituiToolService;
        this.xhsJgToolService = xhsJgToolService;
        this.txToolService = txToolService;
        this.platform = platform;
        this.txOptLogMapper = txOptLogMapper;
        this.oneStopAuthAcctMapper = oneStopAuthAcctMapper;
    }

    @Override
    public void run() {
        try {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            if(StringUtils.isEmpty(startTime)){
                startTime = yesterDay.concat(" 00:00:00");
            }else {
                LocalDate date = DateUtils.strToLocalDate(startTime, DateUtils.DATE_FORMAT);
                LocalDate yesterday = date.minusDays(1);
                String result = DateUtils.localDateToStr(yesterday, DateUtils.DATE_FORMAT);
                startTime = result.concat(" 00:00:00");
            }
            if (StringUtils.isEmpty(endTime)){
                endTime = yesterDay.concat(" 23:59:59");
            }else {
                LocalDate date = DateUtils.strToLocalDate(endTime, DateUtils.DATE_FORMAT);
                LocalDate yesterday = date.minusDays(1);
                String result = DateUtils.localDateToStr(yesterday, DateUtils.DATE_FORMAT);
                endTime = result.concat(" 23:59:59");
            }
            String generateTime = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT_SHORT);
            //删除掉今天参数的日志
            List<String> advIds = acctList.stream().map(AdvAcctMonitor::getAdvId).distinct()
                    .collect(Collectors.toList());
            if(platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                txOptLogMapper.batchDelete(advIds);
            }else {
                planOptLogMapper.batchDelete(advIds);
            }
            for (AdvAcctMonitor acct : acctList) {
                Long advertiserId = Long.parseLong(acct.getAdvId());
                String addTime = DateUtils.strDateFormat(acct.getAddTime(), DateUtils.DATETIME_FORMAT, DateUtils.DATE_FORMAT);
                String firstdayOfMonth = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
                if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                    startTime = firstdayOfMonth.concat(" 00:00:00");
                }
                List<PlanOptLog> planOptLogs = new ArrayList<>();
                List<PlanOptLog> optLogs = new ArrayList<>();
                List<TxOptLog> txPlanOptLogs = new ArrayList<>();
                List<TxOptLog> txOptLogs = new ArrayList<>();
                if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_OCEAN) && !StringUtils.isEmpty(acct.getAcctType())&&acct.getAcctType().equals(DataConstants.ACCT_TYPE_QIANCHUAN)) {
                    Long agentId = 1L;
                    String userId = "1774327120593012";
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
                        agentId = 1L;
                        userId = "1774327120593012";
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                        userId = "1802706111305755";
                        agentId = 3L;
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
                        userId = "1796362709931098";
                        agentId = 2L;
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)) {
                        agentId = 18L;
                        userId = "1796362709931098";
                    }

                    List<Map<String, String>> reportList = new ArrayList<>();
                    Map<String, Object> filteringMap = new HashMap<>();
                    filteringMap.put("marketing_goal", "VIDEO_PROM_GOODS");
                    filteringMap.put("marketing_scene", "ALL");
                    oceanQianchuanAdPlanService.getAdPlanList(advertiserId, userId, agentId, 1, reportList, filteringMap, 1);

                    filteringMap.put("marketing_goal", "LIVE_PROM_GOODS");
                    filteringMap.put("marketing_scene", "ALL");
                    oceanQianchuanAdPlanService.getAdPlanList(advertiserId, userId, agentId, 1, reportList, filteringMap, 1);

                    Map<String, Object> uniFilteringMap = new HashMap<>();
                    uniFilteringMap.put("smart_bid_type", "SMART_BID_CONSERVATIVE");
                    oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime, endTime, "LIVE_PROM_GOODS", 1, reportList, uniFilteringMap, 1);

                    uniFilteringMap.put("smart_bid_type", "SMART_BID_CUSTOM");
                    oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime, endTime, "LIVE_PROM_GOODS", 1, reportList, uniFilteringMap, 1);

                    uniFilteringMap.clear();
                    uniFilteringMap.put("smart_bid_type", "SMART_BID_CONSERVATIVE");
                    uniFilteringMap.put("status", "ALL");
                    oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime, endTime, "VIDEO_PROM_GOODS", 1, reportList, uniFilteringMap, 1);

                    uniFilteringMap.put("smart_bid_type", "SMART_BID_CUSTOM");
                    uniFilteringMap.put("status", "ALL");
                    oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime, endTime, "VIDEO_PROM_GOODS", 1, reportList, uniFilteringMap, 1);

                    for (int i = 0; i < reportList.size(); i++) {
                        try {
                            oceanQianchuanToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, reportList.get(i), startTime, endTime, planOptLogs, 1);
                        } catch (Exception e) {
                            log.error("生成巨量千川广告计划操作日志 获取日志异常,e:{}", ExceptionUtils.getThrowables(e));
                            continue;
                        }
                    }
                    if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                        //生成昨日日志详细
                        for (int i = 0; i < reportList.size(); i++) {
                            try {
                                oceanQianchuanToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, reportList.get(i), yesterDay.concat(" 00:00:00"), endTime, optLogs, 1);
                            } catch (Exception e) {
                                log.error("生成巨量千川广告计划操作日志 获取日志异常,e:{}", ExceptionUtils.getThrowables(e));
                                continue;
                            }
                        }
                    }

                    //更新操作数
                    if (!CollectionUtils.isEmpty(planOptLogs)) {
                        List<PlanOptLog> insertList = new ArrayList<>();
                        for (int i = 0; i < planOptLogs.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                insertList.add(planOptLogs.get(i));
                                planOptLogMapper.batchInsert(insertList);
                                insertList.clear();
                            } else {
                                insertList.add(planOptLogs.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(insertList)) {
                            planOptLogMapper.batchInsert(insertList);
                            insertList.clear();
                        }
                    }

                } else if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_OCEAN) &&!StringUtils.isEmpty(acct.getAcctType())&& acct.getAcctType().equals(DataConstants.ACCT_TYPE_AD)) {
                    Long agentId = 1L;
                    String userId = "5677";
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
                        //从redis中获取 需要统计的千川广告账户列表
                        agentId = 1L;
                        userId = "5677";
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                        agentId = 3L;
                        userId = "5677";
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
                        agentId = 2L;
                        userId = "5677";
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)) {
                        agentId = 18L;
                        userId = "5677";
                    }

                    List<Long> reportList = new ArrayList<>();
                    //获取广告列表下的广告id
                    oceanAdAdPlanService.getPromotionList(advertiserId, userId, agentId, 1, reportList, 1);
                    //获取广告列表下的广告项目id
                    oceanAdAdPlanService.getProjectList(advertiserId, userId, agentId, 1, reportList, 1);

                    List<Long> objectIds = new ArrayList<>();
                    for (int i = 0; i < reportList.size(); i++) {
                        if ((i + 1) % 10 == 0) {
                            objectIds.add(reportList.get(i));
                            oceanAdToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, objectIds, startTime, endTime, planOptLogs, 1);
                            objectIds.clear();
                        } else {
                            objectIds.add(reportList.get(i));
                        }
                    }
                    if (!CollectionUtils.isEmpty(objectIds)) {
                        oceanAdToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, objectIds, startTime, endTime, planOptLogs, 1);
                        objectIds.clear();
                    }

                    if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                        for (int i = 0; i < reportList.size(); i++) {
                            if ((i + 1) % 10 == 0) {
                                objectIds.add(reportList.get(i));
                                oceanAdToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, objectIds, yesterDay.concat(" 00:00:00"), endTime, optLogs, 1);
                                objectIds.clear();
                            } else {
                                objectIds.add(reportList.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(objectIds)) {
                            oceanAdToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, objectIds, yesterDay.concat(" 00:00:00"), endTime, optLogs, 1);
                            objectIds.clear();
                        }
                    }

                    //更新操作数
                    if (!CollectionUtils.isEmpty(planOptLogs)) {
                        List<PlanOptLog> insertList = new ArrayList<>();
                        for (int i = 0; i < planOptLogs.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                insertList.add(planOptLogs.get(i));
                                planOptLogMapper.batchInsert(insertList);
                                insertList.clear();
                            } else {
                                insertList.add(planOptLogs.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(insertList)) {
                            planOptLogMapper.batchInsert(insertList);
                            insertList.clear();
                        }
                    }
                } else if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_OCEAN) && !StringUtils.isEmpty(acct.getAcctType())&& acct.getAcctType().equals(DataConstants.ACCT_TYPE_BENDITUI)) {
                    Long agentId = 1L;
                    String userId = "5677";
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
                        //从redis中获取 需要统计的千川广告账户列表
                        agentId = 1L;
                        userId = "5677";
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
                        agentId = 2L;
                        userId = "5677";
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                        agentId = 3L;
                        userId = "5677";
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)) {
                        agentId = 18L;
                        userId = "5677";
                    }
                    oceanBendituiToolService.logSearch(advertiserId, userId, agentId, agentType, 1, startTime, endTime, planOptLogs, 1);

                    if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                        oceanBendituiToolService.logSearch(advertiserId, userId, agentId, agentType, 1, yesterDay.concat(" 00:00:00"), endTime, optLogs, 1);
                    }
                    //更新操作数
                    if (!CollectionUtils.isEmpty(planOptLogs)) {
                        List<PlanOptLog> insertList = new ArrayList<>();
                        for (int i = 0; i < planOptLogs.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                insertList.add(planOptLogs.get(i));
                                planOptLogMapper.batchInsert(insertList);
                                insertList.clear();
                            } else {
                                insertList.add(planOptLogs.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(insertList)) {
                            planOptLogMapper.batchInsert(insertList);
                            insertList.clear();
                        }
                    }
                } else if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_XHS)) {

                    if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                        xhsJgToolService.getHistoryList(advertiserId, 3557L, agentType, 1, DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT), DateUtils.getYesterDay(DateUtils.DATE_FORMAT), planOptLogs, 1);
                        xhsJgToolService.getHistoryList(advertiserId, 3557L, agentType, 1, yesterDay, DateUtils.getYesterDay(DateUtils.DATE_FORMAT), optLogs, 1);
                    }else{
                        xhsJgToolService.getHistoryList(advertiserId, 3557L, agentType, 1, DateUtils.strDateFormat(startTime,DateUtils.DATETIME_FORMAT,DateUtils.DATE_FORMAT), DateUtils.strDateFormat(endTime,DateUtils.DATETIME_FORMAT,DateUtils.DATE_FORMAT), planOptLogs, 1);
                    }
                    //更新操作数
                    if (!CollectionUtils.isEmpty(planOptLogs)) {
                        List<PlanOptLog> insertList = new ArrayList<>();
                        for (int i = 0; i < planOptLogs.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                insertList.add(planOptLogs.get(i));
                                planOptLogMapper.batchInsert(insertList);
                                insertList.clear();
                            } else {
                                insertList.add(planOptLogs.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(insertList)) {
                            planOptLogMapper.batchInsert(insertList);
                            insertList.clear();
                        }
                    }
                }if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_TX)){
                    Long agentId = 16L;
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
                        //从redis中获取 需要统计的千川广告账户列表
                        agentId = 16L;
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)) {
                        agentId = 2L;
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                        agentId = 3L;
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)) {
                        agentId = 18L;
                    }
                    if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                        txToolService.getOperationLog(advertiserId, agentId, DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT), DateUtils.getYesterDay(DateUtils.DATE_FORMAT), 1,txPlanOptLogs,1);
                        txToolService.getOperationLog(advertiserId, agentId, yesterDay, DateUtils.getYesterDay(DateUtils.DATE_FORMAT), 1,txOptLogs,1);
                    }else{
                        txToolService.getOperationLog(advertiserId, agentId, DateUtils.getYesterDay(DateUtils.DATE_FORMAT), DateUtils.getYesterDay(DateUtils.DATE_FORMAT), 1,txPlanOptLogs,1);
                    }
                    //更新操作数
                    if (!CollectionUtils.isEmpty(txPlanOptLogs)) {
                        List<TxOptLog> insertList = new ArrayList<>();
                        for (int i = 0; i < txPlanOptLogs.size(); i++) {
                            if ((i + 1) % 100 == 0) {
                                insertList.add(txPlanOptLogs.get(i));
                                txOptLogMapper.batchInsert(insertList);
                                insertList.clear();
                            } else {
                                insertList.add(txPlanOptLogs.get(i));
                            }
                        }
                        if (!CollectionUtils.isEmpty(insertList)) {
                            txOptLogMapper.batchInsert(insertList);
                            insertList.clear();
                        }
                    }
                }
                try {
                    String filepath = dataConfig.optlogBoxinMonitorpath.concat(generateTime);
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                        filepath = dataConfig.optlogSempleMonitorpath.concat(generateTime);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                        filepath = dataConfig.optlogBoxinMonitorpath.concat(generateTime);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                        filepath = dataConfig.optlogYoujiazeMonitorpath.concat(generateTime);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU) && platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                        filepath = dataConfig.optlogYunyouMonitorpath.concat(generateTime);
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_XHS)) {
                        filepath = dataConfig.optlogXhsMonitorpath.concat(generateTime);
                    }else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                        filepath = dataConfig.optlogTxMonitorpath.concat(generateTime);
                    }
                    File filePath = new File(filepath);
                    if (!filePath.exists()) {
                        filePath.mkdirs();
                    }
                    String filename = filepath.concat("/").concat(acct.getAdvId());
                    if(platform.equals(DataConstants.PLATFORM_TYPE_TX)) {
                        if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                            if (!CollectionUtils.isEmpty(txOptLogs)) {
                                ExcelUtils.writeExcel(txOptLogs, filename);
                                txOptLogs.clear();
                            }
                        } else {
                            if (!CollectionUtils.isEmpty(txPlanOptLogs)) {
                                ExcelUtils.writeExcel(txPlanOptLogs, filename);
                                txPlanOptLogs.clear();
                            }
                        }
                    }else{
                        if (addTime.equals(yesterDay) && !yesterDay.equals(firstdayOfMonth)) {
                            if (!CollectionUtils.isEmpty(optLogs)) {
                                ExcelUtils.writeExcel(optLogs, filename);
                            }
                        } else {
                            if (!CollectionUtils.isEmpty(planOptLogs)) {
                                ExcelUtils.writeExcel(planOptLogs, filename);
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("生成巨量千川广告计划操作日志 写入excel 异常,e:{},advertiserid:{}", ExceptionUtils.getStackTrace(e), acct);
                    continue;
                }
            }

            List<String> agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
            String filepath = dataConfig.optlogBoxinMonitorpath.concat(generateTime);
            if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
                filepath = dataConfig.optlogSempleMonitorpath.concat(generateTime);
            } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                agentIp = new ArrayList<>(Arrays.asList(dataConfig.boxinOptIp.split(",")));
                filepath = dataConfig.optlogBoxinMonitorpath.concat(generateTime);
            } else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                agentIp = new ArrayList<>(Arrays.asList(dataConfig.youjiazeOptIp.split(",")));
                filepath = dataConfig.optlogYoujiazeMonitorpath.concat(generateTime);
            }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU) && platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                agentIp = new ArrayList<>(Arrays.asList(dataConfig.yunyouOptIp.split(",")));
                filepath = dataConfig.optlogYunyouMonitorpath.concat(generateTime);
            } else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_XHS)) {
                agentIp = new ArrayList<>(Arrays.asList(dataConfig.xhsJgIp.split(",")));
                filepath = dataConfig.optlogXhsMonitorpath.concat(generateTime);
            }else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                filepath = dataConfig.optlogTxMonitorpath.concat(generateTime);
            }


            List<AdLogMonitorCountBean> optCountList = new ArrayList<AdLogMonitorCountBean>();
            List<AdLogMonitorCountBean> errorCountList = new ArrayList<AdLogMonitorCountBean>();
            List<XhsAdLogMonitorCountBean> xhsAdLogMonitorCountList = new ArrayList<>();
            List<XhsAdLogMonitorCountBean> xhsErrorCountList = new ArrayList<>();
            List<XhsAccountCountBean> xhsAccountCountList = new ArrayList<>();
            List<TxLogMonitorCountBean> txLogMonitorCountList = new ArrayList<>();

            if (platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                List<String>  oneStopAuthAccts = oneStopAuthAcctMapper.queryAll(DataConstants.PLATFORM_TYPE_TX);
                List<Map<String, Object>> yesterdayCompanyCountList =  txOptLogMapper.getCompanyCount(oneStopAuthAccts,"yesterday");
                Map<Long, Long> yesterdayCompanyCountMap = CollectionUtils.isEmpty(yesterdayCompanyCountList) ? Collections.EMPTY_MAP :
                        yesterdayCompanyCountList.stream().collect(Collectors.toMap(item -> (Long)item.get("advId"), item ->(Long)item.get("cnt")));


                List<Map<String, Object>> yesterdayCustCountList =  txOptLogMapper.getCustCount(oneStopAuthAccts,"yesterday");
                Map<Long, Long> yesterdayCustCountMap = CollectionUtils.isEmpty(yesterdayCustCountList) ? Collections.EMPTY_MAP :
                        yesterdayCustCountList.stream().collect(Collectors.toMap(item -> (Long)item.get("advId"), item ->(Long)item.get("cnt")));

                List<Map<String, Object>> yesterdayApiCountList =  txOptLogMapper.getApiCount("yesterday");
                Map<Long, Long> yesterdayApiCountMap = CollectionUtils.isEmpty(yesterdayApiCountList) ? Collections.EMPTY_MAP :
                        yesterdayApiCountList.stream().collect(Collectors.toMap(item -> (Long)item.get("advId"), item ->(Long)item.get("cnt")));


                List<Map<String, Object>> monthCompanyCountList =  txOptLogMapper.getCompanyCount(oneStopAuthAccts,"month");
                Map<Long, Long> monthCompanyCountMap = CollectionUtils.isEmpty(monthCompanyCountList) ? Collections.EMPTY_MAP :
                        monthCompanyCountList.stream().collect(Collectors.toMap(item -> (Long)item.get("advId"), item ->(Long)item.get("cnt")));


                List<Map<String, Object>> monthCustCountList =  txOptLogMapper.getCustCount(oneStopAuthAccts,"month");
                Map<Long, Long> monthCustCountMap = CollectionUtils.isEmpty(monthCustCountList) ? Collections.EMPTY_MAP :
                        monthCustCountList.stream().collect(Collectors.toMap(item -> (Long)item.get("advId"), item ->(Long)item.get("cnt")));


                List<Map<String, Object>> monthApiCountList =  txOptLogMapper.getApiCount("month");
                Map<Long, Long> monthApiCountMap = CollectionUtils.isEmpty(monthApiCountList) ? Collections.EMPTY_MAP :
                        monthApiCountList.stream().collect(Collectors.toMap(item -> (Long)item.get("advId"), item ->(Long)item.get("cnt")));

                for (AdvAcctMonitor acct : acctList) {
                    TxLogMonitorCountBean txLogMonitorCountBean = new TxLogMonitorCountBean();
                    txLogMonitorCountBean.setAdvId(acct.getAdvId());
                    Long yesterdayCompanyCount = yesterdayCompanyCountMap.getOrDefault(Long.parseLong(acct.getAdvId()), 0L);
                    Long yesterdayCustCount = yesterdayCustCountMap.getOrDefault(Long.parseLong(acct.getAdvId()), 0L);
                    Long yesterdayApiCount = yesterdayApiCountMap.getOrDefault(Long.parseLong(acct.getAdvId()), 0L);
                    txLogMonitorCountBean.setYesterdayCompanyCount(yesterdayCompanyCount);
                    txLogMonitorCountBean.setYesterdayCustCount(yesterdayCustCount);
                    txLogMonitorCountBean.setYesterdayApiCount(yesterdayApiCount);
                    txLogMonitorCountBean.setYesterdayTotalCount(yesterdayCompanyCount+yesterdayCustCount+yesterdayApiCount);
                    Long monthCompanyCount = monthCompanyCountMap.getOrDefault(Long.parseLong(acct.getAdvId()), 0L);
                    Long monthCustCount = monthCustCountMap.getOrDefault(Long.parseLong(acct.getAdvId()), 0L);
                    Long monthApiCount = monthApiCountMap.getOrDefault(Long.parseLong(acct.getAdvId()), 0L);
                    txLogMonitorCountBean.setMonthCompanyCount(monthCompanyCount);
                    txLogMonitorCountBean.setMonthCustCount(monthCustCount);
                    txLogMonitorCountBean.setMonthApiCount(monthApiCount);
                    txLogMonitorCountBean.setMonthTotalCount(monthCompanyCount+monthCustCount+monthApiCount);
                    txLogMonitorCountList.add(txLogMonitorCountBean);
                }
            }else {
                List<Long> advertiserIds = acctList.stream()
                        .map(AdvAcctMonitor::getAdvId)
                        .filter(id -> {
                            try {
                                Long.parseLong(id);
                                return true;
                            } catch (NumberFormatException e) {
                                log.warn("Invalid advId format: {}", id);
                                return false;
                            }
                        })
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
                List<Map<String, Object>> yesterdaySysIpCountList = planOptLogMapper.getYesterSysIpCount(advertiserIds, agentIp, agentType, platform);
                log.info("yesterdaySysIpCountMap: {}", JsonUtils.toJson(yesterdaySysIpCountList));
                Map<Long, Long> yesterdaySysIpCountMap = CollectionUtils.isEmpty(yesterdaySysIpCountList) ? Collections.EMPTY_MAP : yesterdaySysIpCountList.stream()
                        .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));

                log.info("yesterdaySysIpCountMap: {}", JsonUtils.toJson(yesterdaySysIpCountMap));
                List<Map<String, Object>> yesterdayCustIpCountList = planOptLogMapper.getYesterdayCustIpCount(advertiserIds, agentIp, agentType, platform);
                log.info("yesterdayCustIpCountList: {}", JsonUtils.toJson(yesterdayCustIpCountList));
                Map<Long, Long> yesterdayCustIpCountMap = CollectionUtils.isEmpty(yesterdayCustIpCountList) ? Collections.EMPTY_MAP : yesterdayCustIpCountList.stream()
                        .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));
                ;
                log.info("yesterdayCustIpCountMap: {}", JsonUtils.toJson(yesterdayCustIpCountMap));
                List<Map<String, Object>> monthSysIpCountList = planOptLogMapper.getMonthSysIpCount(advertiserIds, agentIp, agentType, platform);
                Map<Long, Long> monthSysIpCountMap = CollectionUtils.isEmpty(monthSysIpCountList) ? Collections.EMPTY_MAP : monthSysIpCountList.stream()
                        .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));
                List<Map<String, Object>> monthCustIpCountList = planOptLogMapper.getMonthCustIpCount(advertiserIds, agentIp, agentType, platform);
                Map<Long, Long> monthCustIpCountMap = CollectionUtils.isEmpty(monthCustIpCountList) ? Collections.EMPTY_MAP : monthCustIpCountList.stream()
                        .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));
                List<ErrorIpCountBean> errorIpCountList = planOptLogMapper.getYesterdayErrorIpAndCount(advertiserIds, agentIp, agentType, platform);
                Map<Long, List<ErrorIpCountBean>> errorIpCountMap = CollectionUtils.isEmpty(errorIpCountList) ? Collections.EMPTY_MAP :
                        errorIpCountList.stream().collect(Collectors.groupingBy(ErrorIpCountBean::getAdvId));
                if (platform.equals(DataConstants.PLATFORM_TYPE_XHS)) {
                    List<String>  oneStopAuthAccts = oneStopAuthAcctMapper.queryAll(DataConstants.PLATFORM_TYPE_XHS);
                    List<Map<String, Object>> yesterdayOurCompanyCountList = planOptLogMapper.getYesterdayOurCompanyCount(advertiserIds, oneStopAuthAccts, platform);
                    Map<Long, Long> yesterdayOurCompanyCountMap = CollectionUtils.isEmpty(yesterdayOurCompanyCountList) ? Collections.EMPTY_MAP : yesterdayOurCompanyCountList.stream()
                            .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));

                    List<Map<String, Object>> yesterdayNotOurCompanyCountList = planOptLogMapper.getYesterdayNotOurCompanyCount(advertiserIds, oneStopAuthAccts, platform);
                    Map<Long, Long> yesterdayNotOurCompanyCountMap = CollectionUtils.isEmpty(yesterdayNotOurCompanyCountList) ? Collections.EMPTY_MAP : yesterdayNotOurCompanyCountList.stream()
                            .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));

                    List<Map<String, Object>> monthOurCompanyCountList = planOptLogMapper.getMonthOurCompanyCount(advertiserIds, oneStopAuthAccts, platform);
                    Map<Long, Long> monthOurCompanyCountMap = CollectionUtils.isEmpty(monthOurCompanyCountList) ? Collections.EMPTY_MAP : monthOurCompanyCountList.stream()
                            .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));

                    List<Map<String, Object>> monthNotOurCompanyCountList = planOptLogMapper.getMonthNotOurCompanyCount(advertiserIds, oneStopAuthAccts, platform);
                    Map<Long, Long> monthNotOurCompanyCountMap = CollectionUtils.isEmpty(monthNotOurCompanyCountList) ? Collections.EMPTY_MAP : monthNotOurCompanyCountList.stream()
                            .collect(Collectors.toMap(item -> (Long) item.get("advId"), item -> (Long) item.get("cnt")));
                    List<AdvAccountCountBean> accountCountList = planOptLogMapper.getAccountCount(advertiserIds);
                    Map<Long, List<AdvAccountCountBean>> accountCountMap = CollectionUtils.isEmpty(accountCountList) ? Collections.EMPTY_MAP :
                            accountCountList.stream().collect(Collectors.groupingBy(AdvAccountCountBean::getAdvId));
                    for (AdvAcctMonitor acct : acctList) {
                        XhsAdLogMonitorCountBean bean = new XhsAdLogMonitorCountBean();
                        bean.setAdvId(acct.getAdvId());
                        bean.setAdvertiserSubject(acct.getAdvertiserSubject());
                        bean.setAdvChannel(acct.getAdvChannel());
                        bean.setAdvBusiness(acct.getAdvBusiness());
                        bean.setAdvMedium(acct.getAdvMedium());
                        bean.setAdvSupport(acct.getAdvSupport());
                        bean.setYesterdaySysIpCount(yesterdaySysIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : yesterdaySysIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setYesterdayCustIpCount(yesterdayCustIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : yesterdayCustIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setMonthSysIpCount(monthSysIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : monthSysIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setMonthCustIpCount(monthCustIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : monthCustIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setYesterdayOurCompanyCount(yesterdayOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : yesterdayOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setYesterdayNotOurCompanyCount(yesterdayNotOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : yesterdayNotOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setMonthOurCompanyCount(monthOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : monthOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setMonthNotOurCompanyCount(monthNotOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : monthNotOurCompanyCountMap.get(Long.parseLong(acct.getAdvId())));
                        StringBuilder yesterdayErrorIpAndCount = new StringBuilder();
                        List<ErrorIpCountBean> yesterdayErrorIpAndCountList = errorIpCountMap.get(Long.parseLong(acct.getAdvId()));
                        boolean isError = false;
                        if (!CollectionUtils.isEmpty(yesterdayErrorIpAndCountList)) {
                            for (ErrorIpCountBean map : yesterdayErrorIpAndCountList) {
                                yesterdayErrorIpAndCount = yesterdayErrorIpAndCount.append("ip: ").append(map.getIp()).append("(").append(map.getCnt()).append(")").append(",");
                            }
                            isError = true;
                        }
                        if (!StringUtils.isEmpty(yesterdayErrorIpAndCount.toString())) {
                            yesterdayErrorIpAndCount.deleteCharAt(yesterdayErrorIpAndCount.lastIndexOf(","));
                            bean.setYesterdayErrorIpAndCount(yesterdayErrorIpAndCount.toString());
                        }
                        if (isError) {
                            xhsErrorCountList.add(bean);
                        }
                        List<AdvAccountCountBean> accountCntList = accountCountMap.get(Long.parseLong(acct.getAdvId()));
                        if (!CollectionUtils.isEmpty(accountCntList)) {
                            StringBuilder accountDetailSb = new StringBuilder();
                            for (AdvAccountCountBean accountCountBean : accountCntList) {
                                accountDetailSb.append(accountCountBean.getOperator()).append("(").append(accountCountBean.getCnt()).append(")").append(",");
                            }
                            accountDetailSb.deleteCharAt(accountDetailSb.lastIndexOf(","));
                            XhsAccountCountBean accountBean = new XhsAccountCountBean();
                            accountBean.setAdvId(acct.getAdvId());
                            accountBean.setAccountDetail(accountDetailSb.toString());
                            xhsAccountCountList.add(accountBean);
                        }
                        xhsAdLogMonitorCountList.add(bean);
                    }

                } else {
                    for (AdvAcctMonitor acct : acctList) {
                        AdLogMonitorCountBean bean = new AdLogMonitorCountBean();
                        bean.setAdvId(acct.getAdvId());
                        bean.setAdvertiserSubject(acct.getAdvertiserSubject());
                        bean.setAdvChannel(acct.getAdvChannel());
                        bean.setAdvBusiness(acct.getAdvBusiness());
                        bean.setAdvMedium(acct.getAdvMedium());
                        bean.setAdvSupport(acct.getAdvSupport());
                        bean.setYesterdaySysIpCount(yesterdaySysIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : yesterdaySysIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setYesterdayCustIpCount(yesterdayCustIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : yesterdayCustIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setMonthSysIpCount(monthSysIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : monthSysIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        bean.setMonthCustIpCount(monthCustIpCountMap.get(Long.parseLong(acct.getAdvId())) == null ? 0 : monthCustIpCountMap.get(Long.parseLong(acct.getAdvId())));
                        StringBuilder yesterdayErrorIpAndCount = new StringBuilder();
                        List<ErrorIpCountBean> yesterdayErrorIpAndCountList = errorIpCountMap.get(Long.parseLong(acct.getAdvId()));
                        boolean isError = false;
                        if (!CollectionUtils.isEmpty(yesterdayErrorIpAndCountList)) {
                            for (ErrorIpCountBean map : yesterdayErrorIpAndCountList) {
                                yesterdayErrorIpAndCount = yesterdayErrorIpAndCount.append("ip: ").append(map.getIp()).append("(").append(map.getCnt()).append(")").append(",");
                            }
                            isError = true;
                        }
                        if (!StringUtils.isEmpty(yesterdayErrorIpAndCount.toString())) {
                            yesterdayErrorIpAndCount.deleteCharAt(yesterdayErrorIpAndCount.lastIndexOf(","));
                            bean.setYesterdayErrorIpAndCount(yesterdayErrorIpAndCount.toString());
                        }
                        if (isError) {
                            errorCountList.add(bean);
                        }
                        optCountList.add(bean);
                    }
                }
            }
            try {
                File filePath = new File(filepath);
                if (!filePath.exists()) {
                    filePath.mkdirs();
                }
                AdOptLogMonitorTask task = new AdOptLogMonitorTask();
                task.setId(tid);
                if (!CollectionUtils.isEmpty(optCountList)) {
                    String filename = filepath;
                    ExcelUtils.writeExcel(optCountList, filename);
                }
                if (!CollectionUtils.isEmpty(xhsAdLogMonitorCountList)) {
                    String filename = filepath;
                    ExcelUtils.writeExcel(xhsAdLogMonitorCountList, filename);
                }
                if (!CollectionUtils.isEmpty(txLogMonitorCountList)) {
                    String filename = filepath;
                    ExcelUtils.writeExcel(txLogMonitorCountList, filename);
                }
                String fPath = filepath.replace(dataConfig.optlogBaseUrl, "");
                String downloadUrl = dataConfig.optlogDomain.concat(File.separator).concat(fPath).concat(".xlsx");
                task.setDownloadUrl(downloadUrl);
                String zipPath = filepath.concat(".zip");
                File sourceFile = new File(filepath);
                File targetFile = new File(zipPath);
                ZipUtil.compress(sourceFile, targetFile);
                log.info("sourceFile:{},targetFile：{}", sourceFile, targetFile);
                String detailPath = zipPath.replace(dataConfig.optlogBaseUrl, "");
                String downloadDetailUrl = dataConfig.optlogDomain.concat(File.separator).concat(detailPath);
                task.setDownloadDetailUrl(downloadDetailUrl);
                task.setTaskStatus(DataConstants.GENERATE_TASK_DONE);
                if (!CollectionUtils.isEmpty(errorCountList)) {
                    String filename = filepath.concat("_").concat("error");
                    ExcelUtils.writeExcel(errorCountList, filename);
                    String failPath = filename.replace(dataConfig.optlogBaseUrl, "");
                    String downloadfailUrl = dataConfig.optlogDomain.concat(File.separator).concat(failPath).concat(".xlsx");
                    task.setDownloadFailUrl(downloadfailUrl);
                }
                if (!CollectionUtils.isEmpty(xhsErrorCountList)) {
                    String filename = filepath.concat("_").concat("error");
                    ExcelUtils.writeExcel(xhsErrorCountList, filename);
                    String failPath = filename.replace(dataConfig.optlogBaseUrl, "");
                    String downloadfailUrl = dataConfig.optlogDomain.concat(File.separator).concat(failPath).concat(".xlsx");
                    task.setDownloadFailUrl(downloadfailUrl);
                }

                if (!CollectionUtils.isEmpty(xhsAccountCountList)) {
                    String filename = filepath.concat("_").concat("account");
                    ExcelUtils.writeExcel(xhsAccountCountList, filename);
                    String accountPath = filename.replace(dataConfig.optlogBaseUrl, "");
                    String downloadAccountUrl = dataConfig.optlogDomain.concat(File.separator).concat(accountPath).concat(".xlsx");
                    task.setDownloadAccountUrl(downloadAccountUrl);
                }
                adOptLogMonitorTaskMapper.updateById(task);
            } catch (Exception e) {
                log.error("生成巨量千川广告计划操作日志 写入excel 异常,e:{}", ExceptionUtils.getStackTrace(e));
            }
        } catch (Exception e) {
            log.error("生产广告账户操作日志异常 {}", ExceptionUtils.getStackTrace(e));
            AdOptLogMonitorTask task = new AdOptLogMonitorTask();
            task.setId(tid);
            task.setTaskStatus(DataConstants.GENERATE_TASK_FAIL);
            adOptLogMonitorTaskMapper.updateById(task);
        }
    }
}
