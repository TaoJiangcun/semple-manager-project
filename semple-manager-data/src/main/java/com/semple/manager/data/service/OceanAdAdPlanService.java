package com.semple.manager.data.service;

import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.out.vo.req.SetPlanScheduleTimeReqVo;
import com.semple.manager.utils.util.ResultPage;

import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanAdPlan
 * @Description 巨量广告投放管理
 * @Author aofaming
 * @Date 2024/3/18 9:54
 * @Version 1.0
 */
public interface OceanAdAdPlanService {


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
    void getAdPlanList(Long advertiserId, String userId, Long agentId, int page, List<Long> reportList);



    /****
     *  获取广告列表
     * @author aofaming
     * @date 2024/4/29 15:59
     * @param advertiserId
    * @param userId
    * @param agentType
    * @param page
    * @param reportList

     */
    void getPromotionList(Long advertiserId, String userId, Long agentId, int page, List<Long> reportList,int retry);




    /****
     * 获取项目列表
     * @author aofaming
     * @date 2024/4/29 16:08
       * @param advertiserId 
     * @param userId
    * @param agentType
    * @param page
    * @param reportList
       
     */
    void getProjectList(Long advertiserId, String userId, Long agentId, int page, List<Long> reportList,int retry);


    /***
     * 批量更新广告投放时段
     * @author aofaming
     * @date 2024/3/27 17:20
     * @param advertiserId
     * @param userId
     * @param agentType
     * @param promotionList

     */
    void batchUpdateScheduleTime(Long advertiserId, String userId, Long agentId, List<Map<String, Object>> promotionList);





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
}
