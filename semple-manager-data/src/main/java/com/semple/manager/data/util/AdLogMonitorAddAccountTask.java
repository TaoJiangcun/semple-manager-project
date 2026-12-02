package com.semple.manager.data.util;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogMonitorTask;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.bean.PlanOptLog;
import com.semple.manager.data.bean.TxOptLog;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.AdLogMonitorCountBean;
import com.semple.manager.data.entity.AdLogMonitorLogCountBean;
import com.semple.manager.data.entity.TxLogMonitorLogCountBean;
import com.semple.manager.data.entity.XhsAccountCountBean;
import com.semple.manager.data.entity.XhsAdLogMonitorCountBean;
import com.semple.manager.data.entity.XhsAdLogMonitorLogCountBean;
import com.semple.manager.data.mapper.AdOptLogMonitorTaskMapper;
import com.semple.manager.data.mapper.OneStopAuthAcctMapper;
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
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName GenerateAdLogTask
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 16:15
 * @Version 1.0
 */
@Slf4j
public class AdLogMonitorAddAccountTask implements Runnable {

    private List<AdvAcctMonitor> acctList;

    private String agentType;

    private Long tid;

    private String startTime;

    private String endTime;

    private OceanQianchuanAdPlanService oceanQianchuanAdPlanService;

    private OceanQianchuanToolService oceanQianchuanToolService;


    private OceanBendituiToolService oceanBendituiToolService;



    private OceanAdAdPlanService oceanAdAdPlanService;


    private OceanAdToolService oceanAdToolService;

    private DataConfig dataConfig;

    private AdOptLogMonitorTaskMapper adOptLogMonitorTaskMapper;


    private XhsJgToolService xhsJgToolService;


    private String platform;


    private RedisUtils redisUtils;


    private TxToolService txToolService;


    private OneStopAuthAcctMapper oneStopAuthAcctMapper;

    public AdLogMonitorAddAccountTask(List<AdvAcctMonitor> acctList, String agentType, Long tid,String startTime,String endTime,
                                      OceanQianchuanAdPlanService oceanQianchuanAdPlanService,
                                      OceanQianchuanToolService oceanQianchuanToolService, OceanAdAdPlanService oceanAdAdPlanService, OceanAdToolService oceanAdToolService,
                                      OceanBendituiToolService oceanBendituiToolService,DataConfig dataConfig,AdOptLogMonitorTaskMapper adOptLogMonitorTaskMapper,
                                      XhsJgToolService xhsJgToolService,TxToolService txToolService,String platform,RedisUtils redisUtils,OneStopAuthAcctMapper oneStopAuthAcctMapper){
        this.acctList = acctList;
        this.agentType = agentType;
        this.tid = tid;
        this.startTime = startTime;
        this.endTime = endTime;
        this.oceanQianchuanAdPlanService = oceanQianchuanAdPlanService;
        this.oceanQianchuanToolService = oceanQianchuanToolService;
        this.oceanAdAdPlanService = oceanAdAdPlanService;
        this.oceanAdToolService = oceanAdToolService;
        this.oceanBendituiToolService = oceanBendituiToolService;
        this.dataConfig = dataConfig;
        this.adOptLogMonitorTaskMapper = adOptLogMonitorTaskMapper;
        this.xhsJgToolService = xhsJgToolService;
        this.txToolService = txToolService;
        this.platform = platform;
        this.redisUtils = redisUtils;
        this.oneStopAuthAcctMapper = oneStopAuthAcctMapper;
    }

    @Override
    public void run() {
        try {
            String generateTime = DateUtils.localDateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT_SHORT);
            List<AdLogMonitorLogCountBean> optCountList = new ArrayList<>();
            List<AdLogMonitorLogCountBean> errorCountList = new ArrayList<>();
            List<XhsAdLogMonitorLogCountBean> xhsOptCountList = new ArrayList<>();
            List<XhsAdLogMonitorLogCountBean> xhsErrorCountList = new ArrayList<>();
            List<XhsAccountCountBean> xhsAccountCountList = new ArrayList<>();
            List<TxLogMonitorLogCountBean> txOptCountList = new ArrayList<>();
            for (AdvAcctMonitor  acct : acctList) {
                String redisKey = String.format("data:adv:acct:log:%d:%s",tid, acct.getAdvId());
                String txRedisKey = String.format("data:tx:adv:acct:log:%d:%s",tid, acct.getAdvId());
                Long advertiserId = Long.parseLong(acct.getAdvId());
                AdLogMonitorLogCountBean bean=null;
                XhsAdLogMonitorLogCountBean xhsBean=null;
                TxLogMonitorLogCountBean txBean=null;
                if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_XHS)){
                    xhsBean = new XhsAdLogMonitorLogCountBean();
                    xhsBean.setAdvId(acct.getAdvId());
                    xhsBean.setAdvertiserSubject(acct.getAdvertiserSubject());
                    xhsBean.setStartTime(startTime.concat(" 00:00:00"));
                    xhsBean.setEndTime(endTime.concat(" 23:59:59"));
                    xhsBean.setAdvChannel(acct.getAdvChannel());
                    xhsBean.setAdvBusiness(acct.getAdvBusiness());
                    xhsBean.setAdvMedium(acct.getAdvMedium());
                    xhsBean.setAdvSupport(acct.getAdvSupport());
                    xhsBean.setYesterdaySysIpCount(0);
                    xhsBean.setYesterdayCustIpCount(0);
                    xhsBean.setMonthSysIpCount(0);
                    xhsBean.setMonthCustIpCount(0);
                    xhsBean.setYesterdayOurCompanyCount(0);
                    xhsBean.setYesterdayNotOurCompanyCount(0);
                    xhsBean.setMonthOurCompanyCount(0);
                    xhsBean.setMonthNotOurCompanyCount(0);
                }else if(acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_OCEAN)) {
                    bean = new AdLogMonitorLogCountBean();
                    bean.setAdvId(acct.getAdvId());
                    bean.setAdvertiserSubject(acct.getAdvertiserSubject());
                    bean.setStartTime(startTime.concat(" 00:00:00"));
                    bean.setEndTime(endTime.concat(" 23:59:59"));
                    bean.setAdvChannel(acct.getAdvChannel());
                    bean.setAdvBusiness(acct.getAdvBusiness());
                    bean.setAdvMedium(acct.getAdvMedium());
                    bean.setAdvSupport(acct.getAdvSupport());
                    bean.setYesterdaySysIpCount(0);
                    bean.setYesterdayCustIpCount(0);
                    bean.setMonthSysIpCount(0);
                    bean.setMonthCustIpCount(0);
                }else if(acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_TX)){
                    txBean = new TxLogMonitorLogCountBean();
                    txBean.setAdvId(acct.getAdvId());
                    txBean.setStartTime(startTime.concat(" 00:00:00"));
                    txBean.setEndTime(endTime.concat(" 23:59:59"));
                    txBean.setCompanyCount(0);
                    txBean.setCustCount(0);
                    txBean.setApiCount(0);
                    txBean.setTotalCount(0);
                    txBean.setMonthCompanyCount(0);
                    txBean.setMonthCustCount(0);
                    txBean.setMonthApiCount(0);
                    txBean.setMonthTotalCount(0);
                }
                if(acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_OCEAN)&&acct.getAcctType().equals(DataConstants.ACCT_TYPE_QIANCHUAN)){
                    Long agentId =1L;
                    String userId = "1774327120593012";
                    List<String> agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
                        agentId = 1L;
                        userId = "1774327120593012";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
                    }  else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                        userId = "1802706111305755";
                        agentId = 3L;
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.boxinOptIp.split(",")));
                    }else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)){
                        userId = "1796362709931098";
                        agentId = 2L;
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.youjiazeOptIp.split(",")));
                    }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)){
                        agentId = 18L;
                        userId = "1796362709931098";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.yunyouOptIp.split(",")));
                    }
                    List<Map<String,String>> reportList = new ArrayList<>();
                    List<Map<String,String>> yesterReportList = new ArrayList<>();
                    List<Map<String,String>> monthReportList = new ArrayList<>();


                    Map<String, Object> filteringMap = new HashMap<>();
                    filteringMap.put("marketing_goal", "VIDEO_PROM_GOODS");
                    filteringMap.put("marketing_scene", "ALL");
                    oceanQianchuanAdPlanService.getAdPlanList(advertiserId, userId, agentId, 1, reportList, filteringMap,1);

                    filteringMap.put("marketing_goal", "LIVE_PROM_GOODS");
                    filteringMap.put("marketing_scene", "ALL");
                    oceanQianchuanAdPlanService.getAdPlanList(advertiserId, userId, agentId, 1, reportList, filteringMap,1);
                    yesterReportList.addAll(reportList);
                    monthReportList.addAll(reportList);
                    //统计本月的
                    countQianchuan(advertiserId, userId, agentId, bean, agentIp, yesterReportList,errorCountList, "month",null, null,null);
                    //统计昨日的
                    countQianchuan(advertiserId, userId, agentId, bean, agentIp, monthReportList,errorCountList, "yesterday",startTime,endTime,redisKey);

                    optCountList.add( bean);
                }else if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_OCEAN)&&acct.getAcctType().equals(DataConstants.ACCT_TYPE_AD)){
                    Long agentId =1L;
                    String userId = "5677";
                    List<String> agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
                        //从redis中获取 需要统计的千川广告账户列表
                        agentId = 1L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                        agentId = 3L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.boxinOptIp.split(",")));
                    }else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)){
                        agentId = 2L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.youjiazeOptIp.split(",")));
                    }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)){
                        agentId = 18L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.yunyouOptIp.split(",")));
                    }

                    List<Long> reportList = new ArrayList<>();

                    List<Long> yesterReportList = new ArrayList<>();
                    List<Long> monthReportList = new ArrayList<>();
                    //获取广告列表下的广告id
                    oceanAdAdPlanService.getPromotionList(advertiserId, userId, agentId, 1, reportList,1);
                    //获取广告列表下的广告项目id
                    oceanAdAdPlanService.getProjectList(advertiserId, userId, agentId, 1, reportList,1);

                    yesterReportList.addAll(reportList);
                    monthReportList.addAll(reportList);
                    //统计本月的
                    countAd(advertiserId, userId, agentId, bean, agentIp, yesterReportList,errorCountList, "month",null,null,null);
                    //统计昨日的
                    countAd(advertiserId, userId, agentId, bean, agentIp, yesterReportList,errorCountList, "yesterday",startTime,endTime,redisKey);
                    optCountList.add( bean);
                }else if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_OCEAN)&&acct.getAcctType().equals(DataConstants.ACCT_TYPE_BENDITUI)){
                    Long agentId = 1L;
                    String userId = "5677";
                    List<String> agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
                    if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)) {
                        //从redis中获取 需要统计的千川广告账户列表
                        agentId = 1L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.sempelOptIp.split(",")));
                    } else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)) {
                        agentId = 3L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.boxinOptIp.split(",")));
                    }else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)){
                        agentId = 2L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.youjiazeOptIp.split(",")));
                    }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)){
                        agentId = 18L;
                        userId = "5677";
                        agentIp = new ArrayList<>(Arrays.asList(dataConfig.yunyouOptIp.split(",")));
                    }
                    //统计本月的
                    countBenditui(advertiserId, userId, agentId, bean, agentIp,errorCountList, "month",null,null,null);
                    //统计昨日的
                    countBenditui(advertiserId, userId, agentId, bean, agentIp,errorCountList, "yesterday",startTime,endTime,redisKey);
                    optCountList.add( bean);
                }else if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_XHS)){
                    List<String> agentIp = new ArrayList<>(Arrays.asList(dataConfig.xhsJgIp.split(",")));


                    List<String> oneStopAuthAccts = oneStopAuthAcctMapper.queryAll(DataConstants.PLATFORM_TYPE_XHS);

                    //统计本月的
                    countJg(advertiserId, xhsBean, agentIp,xhsErrorCountList, xhsAccountCountList,"month",null,null,null,oneStopAuthAccts);
                    //统计昨日的
                    countJg(advertiserId, xhsBean, agentIp,xhsErrorCountList,xhsAccountCountList, "yesterday",startTime,endTime,redisKey,oneStopAuthAccts);
                    xhsOptCountList.add(xhsBean);
                }else if (acct.getPlatform().equals(DataConstants.PLATFORM_TYPE_TX)){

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
                    List<String> oneStopAuthAccts = oneStopAuthAcctMapper.queryAll(DataConstants.PLATFORM_TYPE_TX);
                    //统计本月的
                    countTx(advertiserId,agentId, txBean, oneStopAuthAccts,"month",null,null,null);
                    //统计昨日的
                    countTx(advertiserId,agentId, txBean, oneStopAuthAccts,"yesterday",startTime,endTime,txRedisKey);

                    txBean.setTotalCount(txBean.getCompanyCount()+txBean.getCustCount()+txBean.getApiCount());
                    txBean.setMonthTotalCount(txBean.getMonthCompanyCount()+txBean.getMonthCustCount()+txBean.getMonthApiCount());
                    log.info("腾讯统计：{}",JsonUtils.toJson(txBean));
                    txOptCountList.add(txBean);
                }
                String filepath = dataConfig.optlogBoxinMonitorpath.concat(generateTime);
                if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                    filepath = dataConfig.optlogSempleMonitorpath.concat(generateTime);
                }else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                    filepath = dataConfig.optlogBoxinMonitorpath.concat(generateTime);
                }else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                    filepath = dataConfig.optlogYoujiazeMonitorpath.concat(generateTime);
                }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                    filepath = dataConfig.optlogYunyouMonitorpath.concat(generateTime);
                }else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_XHS)){
                    filepath = dataConfig.optlogXhsMonitorpath.concat(generateTime);
                }else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                    filepath = dataConfig.optlogTxMonitorpath.concat(generateTime);
                }
                File filePath = new File(filepath);
                if (!filePath.exists()) {
                    filePath.mkdirs();
                }
                String filename = filepath.concat("/").concat(acct.getAdvId());

                if (platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                    if(redisUtils.exists(txRedisKey)){
                        List<TxOptLog> planOptLogs = (List<TxOptLog>) redisUtils.getObj(txRedisKey);
                        if (!CollectionUtils.isEmpty(planOptLogs)) {
                            ExcelUtils.writeExcel(planOptLogs, filename);
                        }
                        redisUtils.delete(txRedisKey);
                    }
                }else {
                    if (redisUtils.exists(redisKey)) {
                        List<PlanOptLog> planOptLogs = (List<PlanOptLog>) redisUtils.getObj(redisKey);
                        if (!CollectionUtils.isEmpty(planOptLogs)) {
                            try{
                                ExcelUtils.writeExcel(planOptLogs, filename);
                            }catch (Throwable t){
                                log.error("写入excel异常：{}",t.getMessage());
                            }

                        }
                        redisUtils.delete(redisKey);
                    }
                }
            }

            String filepath = dataConfig.optlogSempleMonitorpath.concat(generateTime);
            if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                filepath = dataConfig.optlogSempleMonitorpath.concat(generateTime);
            }else if (agentType.equals(DataConstants.AGENT_TYPE_BOXIN)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                filepath = dataConfig.optlogBoxinMonitorpath.concat(generateTime);
            }else if (agentType.equals(DataConstants.AGENT_TYPE_YOUJIAZE)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                filepath = dataConfig.optlogYoujiazeMonitorpath.concat(generateTime);
            }else if (agentType.equals(DataConstants.AGENT_TYPE_YUNYOU)&& platform.equals(DataConstants.PLATFORM_TYPE_OCEAN)){
                filepath = dataConfig.optlogYunyouMonitorpath.concat(generateTime);
            }else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_XHS)){
                filepath = dataConfig.optlogXhsMonitorpath.concat(generateTime);
            }else if (agentType.equals(DataConstants.AGENT_TYPE_SEMPLE)&& platform.equals(DataConstants.PLATFORM_TYPE_TX)){
                filepath = dataConfig.optlogTxMonitorpath.concat(generateTime);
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
                if (!CollectionUtils.isEmpty(xhsOptCountList)) {
                    String filename = filepath;
                    ExcelUtils.writeExcel(xhsOptCountList, filename);
                }
                if (!CollectionUtils.isEmpty(txOptCountList)){
                    String filename = filepath;
                    ExcelUtils.writeExcel(txOptCountList, filename);
                }
                String fPath = filepath.replace(dataConfig.optlogBaseUrl, "");
                String downloadUrl = dataConfig.optlogDomain.concat(File.separator).concat(fPath).concat(".xlsx");
                task.setDownloadUrl(downloadUrl);
                String zipPath = filepath.concat(".zip");
                File sourceFile = new File(filepath);
                File targetFile = new File(zipPath);
                ZipUtil.compress(sourceFile, targetFile);
                log.info("sourceFile:{},targetFile：{}",sourceFile,targetFile);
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
                log.error("生成巨量千川广告计划操作日志 写入excel 异常,e:{}", ExceptionUtils.getThrowables(e));
            }
        } catch (Exception e) {
            log.error("生产广告账户操作日志异常 {}", ExceptionUtils.getThrowables(e));
            AdOptLogMonitorTask task = new AdOptLogMonitorTask();
            task.setId(tid);
            task.setTaskStatus(DataConstants.GENERATE_TASK_FAIL);
            adOptLogMonitorTaskMapper.updateById(task);
        }
    }




    public void countQianchuan(Long advertiserId, String userId, Long agentId,AdLogMonitorLogCountBean bean,List<String> agentIp,List<Map<String,String>> reportList,
                                        List<AdLogMonitorLogCountBean> errorCountList,String countType,String startTime,String endTime,String redisKey){
        if(countType.equals("yesterday")){
            startTime = startTime.concat(" 00:00:00");
            endTime = endTime.concat(" 23:59:59");
        }else if(countType.equals("month")) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            String firstdayOfMonth = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
            startTime = firstdayOfMonth.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");
        }
        Map<String,Object> uniFilteringMap = new HashMap<>();
        uniFilteringMap.put("smart_bid_type", "SMART_BID_CONSERVATIVE");
        oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime ,endTime,"LIVE_PROM_GOODS", 1, reportList, uniFilteringMap,1);

        uniFilteringMap.put("smart_bid_type", "SMART_BID_CUSTOM");
        oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime,endTime,"LIVE_PROM_GOODS", 1, reportList, uniFilteringMap,1);

        uniFilteringMap.clear();
        uniFilteringMap.put("smart_bid_type", "SMART_BID_CONSERVATIVE");
        uniFilteringMap.put("status", "ALL");
        oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime ,endTime,"VIDEO_PROM_GOODS", 1, reportList, uniFilteringMap,1);

        uniFilteringMap.put("smart_bid_type", "SMART_BID_CUSTOM");
        uniFilteringMap.put("status", "ALL");
        oceanQianchuanAdPlanService.getUniPromotionList(advertiserId, userId, agentId, startTime,endTime,"VIDEO_PROM_GOODS", 1, reportList, uniFilteringMap,1);

        Map<String,Integer> errorIpCount = new HashMap<>();
        for (int i = 0; i < reportList.size(); i++) {
            try {
                oceanQianchuanToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, reportList.get(i), startTime, endTime, bean,agentIp, errorIpCount,countType,redisKey,1);
            }catch (Exception e){
                log.error("生成巨量千川广告计划操作日志 获取日志异常,e:{}", ExceptionUtils.getThrowables(e));
                continue;
            }
        }
        if (countType.equals("yesterday")&&!CollectionUtils.isEmpty(errorIpCount)) {
            StringBuilder yesterdayErrorIpAndCount = new StringBuilder();
            for(Map.Entry<String, Integer> entry : errorIpCount.entrySet()){
                yesterdayErrorIpAndCount = yesterdayErrorIpAndCount.append("ip: ").append(entry.getKey()).append("(").append(entry.getValue()).append(")").append(",");
            }
            yesterdayErrorIpAndCount.deleteCharAt(yesterdayErrorIpAndCount.lastIndexOf(","));
            bean.setYesterdayErrorIpAndCount(yesterdayErrorIpAndCount.toString());
            errorCountList.add(bean);
        }
    }



    public void countAd(Long advertiserId, String userId, Long agentId,AdLogMonitorLogCountBean bean,List<String> agentIp,List<Long> reportList,
                               List<AdLogMonitorLogCountBean> errorCountList,String countType,String startTime,String endTime, String redisKey){

        if(countType.equals("yesterday")){
            startTime = startTime.concat(" 00:00:00");
            endTime = endTime.concat(" 23:59:59");
        }else if(countType.equals("month")) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            String firstdayOfMonth = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
            startTime = firstdayOfMonth.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");
        }

        Map<String,Integer> errorIpCount = new HashMap<>();
        List<Long> objectIds = new ArrayList<>();
        for (int i = 0; i < reportList.size(); i++) {
            if ((i + 1) % 10 == 0) {
                objectIds.add(reportList.get(i));
                oceanAdToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, objectIds, startTime, endTime,bean,agentIp,errorIpCount,countType,redisKey,1);
                objectIds.clear();
            } else {
                objectIds.add(reportList.get(i));
            }
        }
        if (!CollectionUtils.isEmpty(objectIds)) {
            oceanAdToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, objectIds, startTime, endTime,bean,agentIp,errorIpCount,countType,redisKey,1);
            objectIds.clear();
        }
        if (countType.equals("yesterday")&&!CollectionUtils.isEmpty(errorIpCount)) {
            StringBuilder yesterdayErrorIpAndCount = new StringBuilder();
            for(Map.Entry<String, Integer> entry : errorIpCount.entrySet()){
                yesterdayErrorIpAndCount = yesterdayErrorIpAndCount.append("ip: ").append(entry.getKey()).append("(").append(entry.getValue()).append(")").append(",");
            }
            yesterdayErrorIpAndCount.deleteCharAt(yesterdayErrorIpAndCount.lastIndexOf(","));
            bean.setYesterdayErrorIpAndCount(yesterdayErrorIpAndCount.toString());
            errorCountList.add(bean);
        }
    }



    public void countBenditui(Long advertiserId, String userId, Long agentId,AdLogMonitorLogCountBean bean,List<String> agentIp,
                        List<AdLogMonitorLogCountBean> errorCountList,String countType,String startTime,String endTime, String redisKey){
        if(countType.equals("yesterday")){
            startTime = startTime.concat(" 00:00:00");
            endTime = endTime.concat(" 23:59:59");
        }else if(countType.equals("month")) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            String firstdayOfMonth = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
            startTime = firstdayOfMonth.concat(" 00:00:00");
            endTime = yesterDay.concat(" 23:59:59");
        }
        Map<String,Integer> errorIpCount = new HashMap<>();
        oceanBendituiToolService.logSearchCount(advertiserId, userId, agentId, agentType, 1, startTime, endTime,bean,agentIp,errorIpCount,countType,redisKey,1);
        if (countType.equals("yesterday")&&!CollectionUtils.isEmpty(errorIpCount)) {
            StringBuilder yesterdayErrorIpAndCount = new StringBuilder();
            for(Map.Entry<String, Integer> entry : errorIpCount.entrySet()){
                yesterdayErrorIpAndCount = yesterdayErrorIpAndCount.append("ip: ").append(entry.getKey()).append("(").append(entry.getValue()).append(")").append(",");
            }
            yesterdayErrorIpAndCount.deleteCharAt(yesterdayErrorIpAndCount.lastIndexOf(","));
            bean.setYesterdayErrorIpAndCount(yesterdayErrorIpAndCount.toString());
            errorCountList.add(bean);
        }
    }


    public void countJg(Long advertiserId,XhsAdLogMonitorLogCountBean bean,List<String> agentIp,
                              List<XhsAdLogMonitorLogCountBean> errorCountList,List<XhsAccountCountBean> accountList,String countType,String startTime,
                        String endTime, String redisKey,List<String> oneStopAuthAccts){
        if(countType.equals("month")) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            String firstdayOfMonth = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
            startTime = firstdayOfMonth;
            endTime = yesterDay;
        }
        Map<String,Integer> errorIpCount = new HashMap<>();
        Map<String,Integer> accountCount = new HashMap<>();
        xhsJgToolService.getHistoryCount(advertiserId, 3557L, agentType,1, startTime, endTime,bean,agentIp,countType,errorIpCount,accountCount,redisKey,1,oneStopAuthAccts);
        if (countType.equals("yesterday")&&!CollectionUtils.isEmpty(errorIpCount)) {
            StringBuilder yesterdayErrorIpAndCount = new StringBuilder();
            for(Map.Entry<String, Integer> entry : errorIpCount.entrySet()){
                yesterdayErrorIpAndCount = yesterdayErrorIpAndCount.append("ip: ").append(entry.getKey()).append("(").append(entry.getValue()).append(")").append(",");
            }
            yesterdayErrorIpAndCount.deleteCharAt(yesterdayErrorIpAndCount.lastIndexOf(","));
            bean.setYesterdayErrorIpAndCount(yesterdayErrorIpAndCount.toString());
            errorCountList.add(bean);
        }
        if (countType.equals("yesterday")&&!CollectionUtils.isEmpty(accountCount)) {
            StringBuilder accountDetail = new StringBuilder();
            for(Map.Entry<String, Integer> entry : accountCount.entrySet()){
                accountDetail = accountDetail.append(entry.getKey()).append("(").append(entry.getValue()).append(")").append(",");
            }
            accountDetail.deleteCharAt(accountDetail.lastIndexOf(","));
            XhsAccountCountBean accountBean = new XhsAccountCountBean();
            accountBean.setAdvId(advertiserId.toString());
            accountBean.setAccountDetail(accountDetail.toString());
            accountList.add(accountBean);
        }
    }


    public void countTx(Long advertiserId,Long agentId,TxLogMonitorLogCountBean txBean,List<String> authAccounts,
                        String countType,String startTime,String endTime, String redisKey){
        if(countType.equals("month")) {
            String yesterDay = DateUtils.getYesterDay(DateUtils.DATE_FORMAT);
            String firstdayOfMonth = DateUtils.getFirstDayDateOfMonth(new Date(), DateUtils.DATE_FORMAT);
            startTime = firstdayOfMonth;
            endTime = yesterDay;
        }
        txToolService.getOperationCount(advertiserId, agentId, startTime, endTime,1,txBean,countType,authAccounts,redisKey,1);
    }
}
