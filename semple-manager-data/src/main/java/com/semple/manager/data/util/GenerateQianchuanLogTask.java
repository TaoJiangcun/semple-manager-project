package com.semple.manager.data.util;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.entity.OptLogCountBean;
import com.semple.manager.data.mapper.AdOptLogTaskMapper;
import com.semple.manager.data.service.AdOptLogTaskService;
import com.semple.manager.data.service.OceanQianchuanAdPlanService;
import com.semple.manager.data.service.OceanQianchuanToolService;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.util.ArrayList;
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
public class GenerateQianchuanLogTask implements Runnable {

    private List<String> acctList;

    private String userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentType;


    private String startTime;

    private String endTime;

    private String filepath;

    private Long tid;

    private OceanQianchuanAdPlanService oceanQianchuanAdPlanService;

    private OceanQianchuanToolService oceanQianchuanToolService;

    private DataConfig dataConfig;

    private AdOptLogTaskMapper adOptLogTaskMapper;

    public GenerateQianchuanLogTask(List<String> acctList, String userId, Long agentId, String agentType, String startTime, String endTime,
                                    String filepath, Long tid,
                                    OceanQianchuanAdPlanService oceanQianchuanAdPlanService,
                                    OceanQianchuanToolService oceanQianchuanToolService, DataConfig dataConfig, AdOptLogTaskMapper adOptLogTaskMapper){
        this.acctList = acctList;
        this.userId=userId;
        this.agentId = agentId;
        this.startTime = startTime;
        this.agentType = agentType;
        this.endTime = endTime;
        this.filepath = filepath;
        this.tid = tid;
        this.oceanQianchuanAdPlanService = oceanQianchuanAdPlanService;
        this.oceanQianchuanToolService = oceanQianchuanToolService;
        this.dataConfig = dataConfig;
        this.adOptLogTaskMapper = adOptLogTaskMapper;
    }

    @Override
    public void run() {
        try {
            List<OptLogCountBean>  optCountList = new ArrayList<>();
            for (String acct : acctList) {
                OptLogCountBean optCountBean = new OptLogCountBean();
                acct = acct.replaceAll("\\s|\\r|\\n", "");
                optCountBean.setAcctNo(acct);
                optCountBean.setOptTime(startTime+"-"+endTime);
                Long advertiserId = Long.parseLong(acct);
                List<Map<String,String>> reportList = new ArrayList<>();

                Map<String, Object> filteringMap = new HashMap<>();
                filteringMap.put("marketing_goal", "VIDEO_PROM_GOODS");
                filteringMap.put("marketing_scene", "ALL");
                oceanQianchuanAdPlanService.getAdPlanList(advertiserId, userId, agentId, 1, reportList, filteringMap,1);


                filteringMap.put("marketing_goal", "LIVE_PROM_GOODS");
                filteringMap.put("marketing_scene", "ALL");
                oceanQianchuanAdPlanService.getAdPlanList(advertiserId, userId, agentId, 1, reportList, filteringMap,1);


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

                optCountBean.setSysOptCount(0);
                optCountBean.setCustOptCount(0);
                optCountBean.setUniSysOptCount(0);
                optCountBean.setUniCustOptCount(0);
                for (int i = 0; i < reportList.size(); i++) {
                    try {
                        oceanQianchuanToolService.logSearch(advertiserId, userId, agentId, agentType, 1, reportList.get(i), startTime, endTime, optCountBean, 1);
                    }catch (Exception e){
                        log.error("生成巨量千川广告计划操作日志 获取日志异常,e:{}", ExceptionUtils.getThrowables(e));
                        continue;
                    }
                }
                optCountBean.setCustTotalOptCount(optCountBean.getCustOptCount()+optCountBean.getUniCustOptCount());
                optCountBean.setSysTotalOptCount(optCountBean.getSysOptCount()+optCountBean.getUniSysOptCount());
                optCountList.add(optCountBean);
            }
            try {
                File filePath = new File(filepath);
                if (!filePath.exists()) {
                    filePath.mkdirs();
                }
                if (!CollectionUtils.isEmpty(optCountList)) {
                    String filename = filepath;
                    ExcelUtils.writeExcel(optCountList, filename);
                }
            } catch (Exception e) {
                log.error("生成巨量千川广告计划操作日志 写入excel 异常,e:{}", ExceptionUtils.getThrowables(e));
            }
            String fPath = filepath.replace(dataConfig.optlogBaseUrl, "");
            String downloadUrl = dataConfig.optlogDomain.concat(File.separator).concat(fPath).concat(".xlsx");
            AdOptLogTask task = new AdOptLogTask();
            task.setId(tid);
            task.setDownloadUrl(downloadUrl);
            task.setTaskStatus(DataConstants.GENERATE_TASK_DONE);
            adOptLogTaskMapper.updateById(task);
        } catch (Exception e) {
            log.error("生产广告账户操作日志异常 {}", ExceptionUtils.getThrowables(e));
            AdOptLogTask task = new AdOptLogTask();
            task.setId(tid);
            task.setTaskStatus(DataConstants.GENERATE_TASK_FAIL);
            adOptLogTaskMapper.updateById(task);
        }
    }
}
