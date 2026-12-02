package com.semple.manager.data.service;

import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.out.vo.req.SetPlanScheduleTimeReqVo;
import com.semple.manager.utils.util.ResultPage;

import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanQianchuanAdService
 * @Description 巨量千川投放管理service
 * @Author aofaming
 * @Date 2024/3/15 10:14
 * @Version 1.0
 */
public interface OceanQianchuanAdPlanService {








    /****
     * 获取账户下计划列表（不含创意）
     * @author aofaming
     * @date 2024/3/15 10:49
     * @param advertiserId
     * @param userId
     * @param agentType
     * @param page
     * @param reportList
     * @param marketingGoal

     */
    void  getAdPlanList(Long advertiserId, String userId, Long agentId, int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap,int retry);




    /***
     * 更新计划投放时段
     * @author aofaming
     * @date 2024/3/27 19:00
       * @param advertiserId 
 * @param userId 
 * @param agentType 
 * @param adIds 
 * @param scheduleTime 
       
     */
    void updateScheduleTime(Long advertiserId, String userId, Long agentId, List<Long> adIds, String scheduleTime);


    /***
     * 分页获取广告计划操作日志的账户列表
     * @author aofaming
     * @date 2024/4/1 17:05
     * @param reqVo
     * @return ResultPage<String>
     */
    ResultPage<String> getAdAccountList(GetAccountReqVo reqVo, String agentType);


    /***
     * 批量添加广告计划操作日志的账户列表
     * @author aofaming
     * @date 2024/4/1 17:09
     * @param acctList

     */
    void  addAdAccount(List<String> acctList, String agentType);



    /***
     *  删除广告计划id
     * @author aofaming
     * @date 2024/4/1 18:08
     * @param ad
     * @param agentType

     */
    void deleteAccount(String ad, String agentType);



    /****
     *  设置广告计划投放时段
     * @author aofaming
     * @date 2024/4/1 18:30
     * @param scheduleTime
     * @param agentType

     */
    void setScheduleTime(SetPlanScheduleTimeReqVo reqVo, String agentType);




    /***
     *  查询广告计划投放时段
     * @author aofaming
     * @date 2024/4/10 15:39
       * @param agentType
       * @return SetPlanScheduleTimeReqVo
     */
    SetPlanScheduleTimeReqVo queryScheduleTime(String agentType);




    /****
     *  广告组列表获取
     * @author aofaming
     * @date 2024/4/23 17:14
     * @param advertiserId
     * @param userId
     * @param agentType
     * @param page
     * @param reportList
     * @param filteringMap
     * @param marketingGoal

     */
    void getCampaignList(Long advertiserId, String userId, Long agentId, int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap);





    /***
     * 获取账户下创意列表
     * @author aofaming
     * @date 2024/4/23 17:16
     * @param advertiserId
     * @param userId
     * @param agentType
     * @param page
     * @param reportList
     * @param filteringMap
     * @param marketingGoal

     */
    void getCreativeList(Long advertiserId, String userId, Long agentId,String startDate,String endDate,int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap);




    void getUniPromotionList(Long advertiserId, String userId, Long agentId,String startTime,String endTime,String marketingGoal , int page, List<Map<String,String>> reportList, Map<String, Object> filteringMap,int retry);

}
