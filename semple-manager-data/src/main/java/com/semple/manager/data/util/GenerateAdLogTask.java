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
import com.semple.manager.data.service.OceanAdAdPlanService;
import com.semple.manager.data.service.OceanAdToolService;
import com.semple.manager.utils.util.ExcelUtils;
import com.semple.manager.utils.util.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName GenerateQianchuanLogTask
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 16:25
 * @Version 1.0
 */
@Slf4j
public class GenerateAdLogTask implements Runnable {

    private List<String> acctList;

    private String userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentType;


    private String startTime;

    private String endTime;

    private String filepath;

    private Long tid;

    private OceanAdAdPlanService oceanAdAdPlanService;

    private OceanAdToolService oceanAdToolService;

    private DataConfig baseConfig;

    private AdOptLogTaskMapper adOptLogTaskMapper;

    public GenerateAdLogTask(List<String> acctList, String userId, Long agentId, String agentType, String startTime, String endTime,
                             String filepath, Long tid,OceanAdAdPlanService oceanAdAdPlanService,
                             OceanAdToolService oceanAdToolService,DataConfig baseConfig,AdOptLogTaskMapper adOptLogTaskMapper){
        this.acctList = acctList;
        this.userId=userId;
        this.agentId = agentId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.filepath = filepath;
        this.tid = tid;
        this.agentType = agentType;
        this.oceanAdAdPlanService = oceanAdAdPlanService;
        this.oceanAdToolService = oceanAdToolService;
        this.baseConfig = baseConfig;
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
                List<Long> reportList = new ArrayList<>();
                //获取广告列表下的广告id
                oceanAdAdPlanService.getPromotionList(advertiserId, userId, agentId, 1, reportList,1);
                //获取广告列表下的广告项目id
                oceanAdAdPlanService.getProjectList(advertiserId, userId, agentId, 1, reportList,1);
                List<OceanLogBean> logList = new ArrayList<>();
                List<Long> objectIds = new ArrayList<>();
                optCountBean.setSysOptCount(0);
                optCountBean.setCustOptCount(0);
                optCountBean.setUniSysOptCount(0);
                optCountBean.setUniCustOptCount(0);
                for (int i = 0; i < reportList.size(); i++) {
                    if ((i + 1) % 10 == 0) {
                        objectIds.add(reportList.get(i));
                        oceanAdToolService.logSearch(Long.parseLong(acct), userId, agentId, agentType, 1, objectIds, startTime, endTime,optCountBean,1);
                        objectIds.clear();
                    } else {
                        objectIds.add(reportList.get(i));
                    }
                }
                if (!CollectionUtils.isEmpty(objectIds)) {
                    oceanAdToolService.logSearch(Long.parseLong(acct), userId, agentId, agentType, 1, objectIds, startTime, endTime,optCountBean,1);
                    objectIds.clear();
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
                e.printStackTrace();
                log.error("生成巨量广告广告计划操作日志 写入excel 异常,e:{}", ExceptionUtils.getThrowables(e));
            }
            String fPath = filepath.replace(baseConfig.optlogBaseUrl, "");
            String downloadUrl = baseConfig.optlogDomain.concat(File.separator).concat(fPath).concat(".xlsx");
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
