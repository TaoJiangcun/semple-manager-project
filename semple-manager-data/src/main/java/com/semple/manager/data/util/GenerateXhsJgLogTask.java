package com.semple.manager.data.util;

import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdOptLogTask;
import com.semple.manager.data.config.DataConfig;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.entity.OptLogCountBean;
import com.semple.manager.data.entity.XhsLogBean;
import com.semple.manager.data.entity.XhsOptLogCountBean;
import com.semple.manager.data.mapper.AdOptLogTaskMapper;
import com.semple.manager.data.service.AdOptLogTaskService;
import com.semple.manager.data.service.OceanAdAdPlanService;
import com.semple.manager.data.service.OceanAdToolService;
import com.semple.manager.data.service.XhsJgPlanService;
import com.semple.manager.data.service.XhsJgToolService;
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
public class GenerateXhsJgLogTask implements Runnable {

    private List<String> acctList;

    private String userId;

    private Long agentId;

    private String agentType;


    private String startTime;

    private String endTime;

    private String filepath;

    private Long tid;

    private XhsJgPlanService xhsJgPlanService;

    private XhsJgToolService xhsJgToolService;

    private DataConfig baseConfig;

    private AdOptLogTaskMapper adOptLogTaskMapper;

    public GenerateXhsJgLogTask(List<String> acctList, String userId, Long agentId, String agentType, String startTime, String endTime,
                                String filepath, Long tid, XhsJgPlanService xhsJgPlanService,
                                XhsJgToolService xhsJgToolService, DataConfig baseConfig, AdOptLogTaskMapper adOptLogTaskMapper){
        this.acctList = acctList;
        this.userId=userId;
        this.agentId = agentId;
        this.startTime = startTime;
        this.agentType =agentType;
        this.endTime = endTime;
        this.filepath = filepath;
        this.tid = tid;
        this.xhsJgPlanService = xhsJgPlanService;
        this.xhsJgToolService = xhsJgToolService;
        this.baseConfig = baseConfig;
        this.adOptLogTaskMapper = adOptLogTaskMapper;
    }
    @Override
    public void run() {
        try {
            List<XhsOptLogCountBean>  optCountList = new ArrayList<>();
            for (String acct : acctList) {
                XhsOptLogCountBean optCountBean = new XhsOptLogCountBean();
                acct = acct.replaceAll("\\s|\\r|\\n", "");
                optCountBean.setAcctNo(acct);
                optCountBean.setOptTime(startTime+"-"+endTime);
                optCountBean.setSysOptCount(0);
                optCountBean.setCustOptCount(0);
                xhsJgToolService.getHistoryList(Long.parseLong(acct), 3557L, agentType, 1, startTime, endTime,optCountBean);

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
                log.error("生成小红书聚光操作日志 写入excel 异常,e:{}", ExceptionUtils.getThrowables(e));
            }
            String zipPath = filepath;
            String fPath = zipPath.replace(baseConfig.optlogBaseUrl, "");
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
