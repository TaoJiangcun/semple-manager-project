package com.semple.manager.out.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.OceanLogBean;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanQianchuanAdPlanService;
import com.semple.manager.common.service.OceanQianchuanReportService;
import com.semple.manager.common.service.OceanQianchuanToolService;
import com.semple.manager.common.util.ZipUtil;
import com.semple.manager.out.config.OutConfig;
import com.semple.manager.out.service.OceanQianchuanJobService;
import com.semple.manager.out.vo.req.SetPlanScheduleTimeReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.util.*;

/**
 * @ClassName OceanQianchuanJob
 * @Description 巨量千川定时任务
 * @Author aofaming
 * @Date 2024/3/8 14:13
 * @Version 1.0
 */
@Component
@Slf4j
public class OceanQianchuanJobServiceImpl implements OceanQianchuanJobService {

    @Autowired
    private OceanQianchuanToolService oceanQianchuanToolService;

    @Autowired
    private OceanQianchuanAdPlanService oceanQianchuanAdPlanService;

    @Autowired
    private OceanQianchuanReportService oceanQianchuanReportService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private OutConfig outConfig;

    @Autowired
    private BaseConfig baseConfig;


    /***
     * 生成巨量千川广告计划操作日志
     * @author aofaming
     * @date 2024/3/20 14:12


     */
    public void generateAdLog() {
        //从redis中获取 需要统计的千川广告账户列表
        List<String> acctList = redisUtils.lrange(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_AD_LOG_ACCOUNT_LIST, 0, -1);
        String scheduleTime = redisUtils.get(BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_SCHEDULE_TIME);
        String userId = "56678";
        String agentType = BaseConstant.AGENT_TYPE_SEMPLE;
        Map<String,List<OceanLogBean>>  r  = new HashMap<>();
        String startTime =  DateUtils.localDateTimeToStr(new Date(),DateUtils.DATETIME_FORMAT_SHORT);
        String filepath = outConfig.optlogQianchuanpath.concat(startTime);
        if (!CollectionUtils.isEmpty(acctList)) {
            for (String acct : acctList) {

                Long advertiserId = Long.parseLong(acct);
                List<Long> reportList = new ArrayList<>();

                Map<String, Object> filteringMap =  new HashMap<>();
                filteringMap.put("marketing_goal","VIDEO_PROM_GOODS");
                filteringMap.put("marketing_scene","ALL");
                oceanQianchuanAdPlanService.getAdPlanList(advertiserId,userId,agentType,1,reportList,filteringMap);


                filteringMap.put("marketing_goal","LIVE_PROM_GOODS");
                filteringMap.put("marketing_scene","ALL");
                oceanQianchuanAdPlanService.getAdPlanList(advertiserId,userId,agentType,1,reportList,filteringMap);


                filteringMap.put("marketing_goal","VIDEO_PROM_GOODS");
                filteringMap.put("marketing_scene","FEED");
                oceanQianchuanAdPlanService.getCampaignList(advertiserId,userId,agentType,1,reportList,filteringMap);


                filteringMap.put("marketing_goal","VIDEO_PROM_GOODS");
                filteringMap.put("marketing_scene","SEARCH");
                oceanQianchuanAdPlanService.getCampaignList(advertiserId,userId,agentType,1,reportList,filteringMap);

                filteringMap.put("marketing_goal","LIVE_PROM_GOODS");
                filteringMap.put("marketing_scene","FEED");
                oceanQianchuanAdPlanService.getCampaignList(advertiserId,userId,agentType,1,reportList,filteringMap);


                filteringMap.put("marketing_goal","LIVE_PROM_GOODS");
                filteringMap.put("marketing_scene","SEARCH");
                oceanQianchuanAdPlanService.getCampaignList(advertiserId,userId,agentType,1,reportList,filteringMap);


                filteringMap.put("marketing_goal","VIDEO_PROM_GOODS");
                filteringMap.put("marketing_scene","ALL");
                oceanQianchuanAdPlanService.getCreativeList(advertiserId,userId,agentType,1,reportList,filteringMap);

                filteringMap.put("marketing_goal","LIVE_PROM_GOODS");
                filteringMap.put("marketing_scene","ALL");
                oceanQianchuanAdPlanService.getCreativeList(advertiserId,userId,agentType,1,reportList,filteringMap);
                List<OceanLogBean> logList = new ArrayList<>();
                List<Long> objectIds = new ArrayList<>();
                for (int i = 0; i < reportList.size(); i++) {
                    if ((i + 1) % 10 == 0) {
                        int pageNum = 1;
                        oceanQianchuanToolService.logSearch(advertiserId, userId, agentType, pageNum,objectIds, logList);
                        objectIds.clear();
                    } else {
                        objectIds.add(reportList.get(i));
                    }
                }
                if (!CollectionUtils.isEmpty(objectIds)) {
                    int pageNum = 1;
                    oceanQianchuanToolService.logSearch(advertiserId,userId, agentType, pageNum,objectIds, logList);
                    objectIds.clear();
                }
                objectIds = null;
                reportList = null;
                try {
                    File filePath = new File(filepath);
                    if (!filePath.exists()) {
                        filePath.mkdirs();
                    }
                    if (!CollectionUtils.isEmpty(logList)) {
                        String filename = filepath.concat("/").concat(acct);
                        ExcelUtils.writeExcel(logList, filename);
                    }
                    logList = null;
                } catch (Exception e) {
                    log.error("生成巨量千川广告计划操作日志 写入excel 异常,e:{},advertiserid:{}", ExceptionUtils.getThrowables(e), acct);
                    continue;
                }
            }

            String zipPath = filepath.concat(".zip");
            File sourceFile = new File(filepath);
            File targetFile =new File(zipPath);
            try {
                ZipUtil.compress(sourceFile, targetFile);
            }catch (Exception e){
                log.error("文件压缩异常 {}",ExceptionUtils.getThrowables(e));
            }
        } else {
            log.error("生成巨量千川广告计划操作日志获取 ,广告账户列表为空！");
        }
    }


    public void updateScheduleTime() {
        String userId = "56678";
        String agentType = BaseConstant.AGENT_TYPE_SEMPLE;
        List<String> acctList = redisUtils.lrange(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ADPLAN_ACCOUNT_LIST, 0, -1);
        SetPlanScheduleTimeReqVo reqVo = (SetPlanScheduleTimeReqVo)redisUtils.getObj(BaseConstant.OCEAN_QIANCHUAN_SEMPLE_ADPLAN_SCHEDULE_TIME);
        if(reqVo==null||(reqVo!=null&& StringUtils.isEmpty(reqVo.getScheduleTime()))){
            log.error("批量更新广告计划投放时间段，未获取到时间段，时间段为空！");
            return ;
        }
        String scheduleTime = reqVo.getScheduleTime();
        int page = 1;
        List<Long> reportList = new ArrayList<Long>();
        try {
            for (String advertiserId : acctList) {
                oceanQianchuanReportService.getAdReport(Long.parseLong(advertiserId), userId, agentType, page, reportList);
                List<Long> acList = new ArrayList<>();
                for (int i = 0; i < reportList.size(); i++) {
                    if ((i + 1) % 10 == 0) {
                        acList.add(reportList.get(i));
                        oceanQianchuanAdPlanService.updateScheduleTime(Long.parseLong(advertiserId), userId, agentType, acList, scheduleTime);
                        acList.clear();
                    } else {
                        acList.add(reportList.get(i));
                    }
                }
                if (!CollectionUtils.isEmpty(acList)) {
                    oceanQianchuanAdPlanService.updateScheduleTime(Long.parseLong(advertiserId), userId, agentType, acList, scheduleTime);
                    acList.clear();
                }
            }
        } catch (OutServiceException e) {
            log.error("调用批量更新巨量千川 广告投放时间段接口异常：{}", ExceptionUtils.getThrowables(e));
        } catch (Exception e) {
            log.error("调用批量更新巨量千川 广告投放时间段接口异常：{}", ExceptionUtils.getThrowables(e));
        }
    }
}
