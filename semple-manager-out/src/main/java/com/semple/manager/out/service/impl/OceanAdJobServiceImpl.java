package com.semple.manager.out.service.impl;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.common.config.BaseConfig;
import com.semple.manager.common.constants.BaseConstant;
import com.semple.manager.common.entity.OceanLogBean;
import com.semple.manager.common.exception.OutServiceException;
import com.semple.manager.common.service.OceanAdAdPlanService;
import com.semple.manager.common.service.OceanAdApiService;
import com.semple.manager.common.service.OceanAdReportService;
import com.semple.manager.common.service.OceanAdToolService;
import com.semple.manager.common.util.ZipUtil;
import com.semple.manager.feign.base.TransferTotalFeginService;
import com.semple.manager.out.config.OutConfig;
import com.semple.manager.out.constants.OutBaseConstant;
import com.semple.manager.out.service.OceanAdJobService;
import com.semple.manager.out.vo.req.SetPlanScheduleTimeReqVo;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.ExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.util.*;

/**
 * @ClassName OceanAdJob
 * @Description 巨量广告定时任务
 * @Author aofaming
 * @Date 2024/3/8 14:17
 * @Version 1.0
 */
@Component
@Slf4j
public class OceanAdJobServiceImpl implements OceanAdJobService {


    @Autowired
    private OceanAdToolService oceanAdToolService;


    @Autowired
    private OceanAdAdPlanService oceanAdAdPlanService;


    @Autowired
    private OceanAdReportService oceanAdReportService;

    @Autowired
    private RedisUtils redisUtils;


    @Autowired
    private OutConfig outConfig;

    @Autowired
    private BaseConfig baseConfig;


    /***
     * 生成巨量广告广告计划操作日志
     * @author aofaming
     * @date 2024/3/20 14:12


     */
    public void generateAdLog() {
        //从redis中获取 需要统计的千川广告账户列表
        List<String> acctList = redisUtils.lrange(BaseConstant.OCEAN_AD_SEMPLE_AD_LOG_ACCOUNT_LIST, 0, -1);
        String userId = "56677";
        String agentType =BaseConstant.AGENT_TYPE_SEMPLE;
        String startTime = DateUtils.localDateTimeToStr(new Date(),DateUtils.DATETIME_FORMAT_SHORT);
        String filepath = outConfig.optlogAdPath.concat(startTime);
        if (!CollectionUtils.isEmpty(acctList)) {
            for (String acct : acctList) {
                Long advertiserId = Long.parseLong(acct);
                List<Long> reportList = new ArrayList<>();
                //获取广告列表下的广告id
                oceanAdAdPlanService.getPromotionList(advertiserId,userId,agentType,1,reportList);
                //获取广告列表下的广告项目id
                oceanAdAdPlanService.getProjectList(advertiserId,userId,agentType,1,reportList);
                List<OceanLogBean> logList = new ArrayList<>();
                List<Long> objectIds = new ArrayList<>();
                for (int i = 0; i < reportList.size(); i++) {
                    if ((i + 1) % 10 == 0) {
                        oceanAdToolService.logSearch(Long.parseLong(acct), userId, agentType, 1, logList,objectIds);
                        objectIds.clear();
                    } else {
                        objectIds.add(reportList.get(i));
                    }
                }
                if (!CollectionUtils.isEmpty(objectIds)) {
                    oceanAdToolService.logSearch(Long.parseLong(acct), userId, agentType, 1, logList,objectIds);
                    objectIds.clear();
                }
                try {

                    File filePath = new File(filepath);
                    if (!filePath.exists()) {
                        filePath.mkdirs();
                    }
                    if (!CollectionUtils.isEmpty(logList)) {
                        String filename = filepath.concat("/").concat(acct);
                        ExcelUtils.writeExcel(logList, filename);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    log.error("生成巨量广告广告计划操作日志 写入excel 异常,e:{},advertiserid:{}", ExceptionUtils.getThrowables(e), acct);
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
            log.error("生成巨量广告广告计划操作日志获取 ,广告账户列表为空！");
        }
    }

    public void updateScheduleTime() {
        String userId = "56677";
        String agentType = BaseConstant.AGENT_TYPE_SEMPLE;
        int page = 1;
        List<Long> reportList = new ArrayList<Long>();
        List<String> acctList = redisUtils.lrange(BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_ACCOUNT_LIST, 0, -1);
        //从redis 中获取更新时间段
        SetPlanScheduleTimeReqVo reqVo = (SetPlanScheduleTimeReqVo)redisUtils.getObj(BaseConstant.OCEAN_AD_SEMPLE_ADPLAN_SCHEDULE_TIME);
        if(reqVo==null||(reqVo!=null&& StringUtils.isEmpty(reqVo.getScheduleTime()))){
            log.error("批量更新广告计划投放时间段，未获取到时间段，时间段为空！");
            return ;
        }
        String scheduleTime = reqVo.getScheduleTime();
        try {
            for (String advertiserId : acctList) {
                oceanAdReportService.getAdReport(Long.parseLong(advertiserId), userId, agentType, page, reportList);

                List<Map<String, Object>> acList = new ArrayList<>();
                for (int i = 0; i < reportList.size(); i++) {
                    if ((i + 1) % 10 == 0) {
                        Map<String, Object> promotionData = new HashMap<>();
                        promotionData.put("promotion_id", reportList.get(i));
                        promotionData.put("schedule_time", scheduleTime);
                        acList.add(promotionData);
                        oceanAdAdPlanService.batchUpdateScheduleTime(Long.parseLong(advertiserId), userId, agentType, acList);
                        acList.clear();
                    } else {
                        Map<String, Object> promotionData = new HashMap<>();
                        promotionData.put("promotion_id", reportList.get(i));
                        promotionData.put("schedule_time", scheduleTime);
                        acList.add(promotionData);
                    }
                }
                if (!CollectionUtils.isEmpty(acList)) {
                    oceanAdAdPlanService.batchUpdateScheduleTime(Long.parseLong(advertiserId), userId, agentType, acList);
                    acList.clear();
                }
            }
        } catch (OutServiceException e) {
            log.error("调用批量更新巨量广告 广告投放时间段接口异常：{}", ExceptionUtils.getThrowables(e));
        } catch (Exception e) {
            log.error("调用批量更新巨量广告 广告投放时间段接口异常：{}", ExceptionUtils.getThrowables(e));
        }
    }
}
