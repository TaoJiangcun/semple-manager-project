package com.semple.manager.data.service;


import com.semple.manager.data.bean.PlanOptLog;
import com.semple.manager.data.entity.AdLogMonitorCountBean;
import com.semple.manager.data.entity.AdLogMonitorLogCountBean;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.entity.OptLogCountBean;
import com.semple.manager.out.vo.req.DeleteAccountReqVo;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.utils.util.ResultPage;

import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanAdToolService
 * @Description 巨量广告工具操作service
 * @Author aofaming
 * @Date 2024/3/18 10:40
 * @Version 1.0
 */
public interface OceanBendituiToolService {





    /***
     * 操作日志查询
     * @author aofaming
     * @date 2024/3/14 11:28
     * @param advertiserid
     * @param objectId
     * @param userId
     * @param agentType
     * @param page
     * @param logList

     */
    void logSearch(Long advertiserid, String userId, Long agentId, String agentType, int page,String startTime, String endTime,OptLogCountBean optLogCountBean,int retry) ;



    void logSearch(Long advertiserid, String userId, Long agentId, String agentType, int page, String startTime, String endTime, List<PlanOptLog> planOptLogs, int retry) ;


    void logSearchCount(Long advertiserid, String userId, Long agentId, String agentType, int page, String startTime, String endTime,
                        AdLogMonitorLogCountBean bean, List<String> agentIp, Map<String,Integer> errorIpCount, String countType, String redisKey, int retry) ;

    void logSearch(Long advertiserid, String userId, Long agentId, String agentType, int page, List<Long> objectIds, List<OceanLogBean> logList, String startTime, String endTime,int retry) ;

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
    void  addAdAccount(String acct, String agentType);



    /***
     *  删除广告计划id
     * @author aofaming
     * @date 2024/4/1 18:08
     * @param ad
     * @param agentType

     */
    void deleteAccount(DeleteAccountReqVo reqVo, String agentType);



    /****
     *  设置查询广告计划操作日志起止时间
     * @author aofaming
     * @date 2024/4/1 18:30
     * @param scheduleTime
     * @param agentType

     */
    void setQueryLogTime(String startTime, String endTime, String type, String agentType);





    /****
     * 查询广告计划操作日志起止时间
     * @author aofaming
     * @date 2024/4/12 13:59

       * @return Map<String>
     */
    List<String> getQueryLogTime(String agentType);
}
