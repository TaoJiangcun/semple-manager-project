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
import com.semple.manager.data.service.OceanBendituiAdPlanService;
import com.semple.manager.data.service.OceanBendituiToolService;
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
public class GenerateBendituiLogTask implements Runnable {

    private List<String> acctList;

    private String userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentType;


    private String startTime;

    private String endTime;

    private String filepath;

    private Long tid;

    private OceanBendituiAdPlanService oceanBendituiAdPlanService;

    private OceanBendituiToolService oceanBendituiToolService;

    private DataConfig baseConfig;

    private AdOptLogTaskMapper adOptLogTaskMapper;

    public GenerateBendituiLogTask(List<String> acctList, String userId, Long agentId, String agentType, String startTime, String endTime,
                                   String filepath, Long tid, OceanBendituiAdPlanService oceanBendituiAdPlanService,
                                   OceanBendituiToolService oceanBendituiToolService, DataConfig baseConfig, AdOptLogTaskMapper adOptLogTaskMapper){
        this.acctList = acctList;
        this.userId=userId;
        this.agentId = agentId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.filepath = filepath;
        this.tid = tid;
        this.agentType = agentType;
        this.oceanBendituiAdPlanService = oceanBendituiAdPlanService;
        this.oceanBendituiToolService = oceanBendituiToolService;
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
                //获取广告列表下的广告id
                //oceanBendituiAdPlanService.getPromotionList(advertiserId, userId, agentId, 1, reportList);
                //获取广告列表下的广告项目id
                //oceanBendituiAdPlanService.getProjectList(advertiserId, userId, agentId, 1, reportList);
                optCountBean.setSysOptCount(0);
                optCountBean.setCustOptCount(0);
                optCountBean.setUniSysOptCount(0);
                optCountBean.setUniCustOptCount(0);
                oceanBendituiToolService.logSearch(advertiserId, userId, agentId, agentType, 1, startTime, endTime,optCountBean,1);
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
