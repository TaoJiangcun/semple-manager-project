package com.semple.manager.data.service;

import com.semple.manager.data.bean.PlanOptLog;
import com.semple.manager.data.entity.AdLogMonitorLogCountBean;
import com.semple.manager.data.entity.OceanLogBean;
import com.semple.manager.data.entity.OptLogCountBean;
import com.semple.manager.data.entity.XhsAdLogMonitorLogCountBean;
import com.semple.manager.data.entity.XhsLogBean;
import com.semple.manager.data.entity.XhsOptLogCountBean;
import com.semple.manager.out.vo.req.DeleteAccountReqVo;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.utils.util.ResultPage;

import java.util.List;
import java.util.Map;

public interface XhsJgToolService {




    void getHistoryList(Long advertiserid, Long appId, String agentType, int page, String startTime, String endTime, XhsOptLogCountBean optCountBean);




    void getHistoryList(Long advertiserid, Long appId, String agentType, int page, String startTime, String endTime, List<PlanOptLog> planOptLogs,int retry);

    void getHistoryCount(Long advertiserid, Long appId, String agentType, int page, String startTime, String endTime, XhsAdLogMonitorLogCountBean bean, List<String> agentIp, String countType,
                         Map<String,Integer> errorIpCount,Map<String,Integer> accountCount, String redisKey, int retry,List<String> oneStopAuthAccts);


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
}
