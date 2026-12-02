package com.semple.manager.common.service;


import com.semple.manager.common.entity.OceanLogBean;
import com.semple.manager.out.vo.req.DeleteAccountReqVo;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.utils.util.ResultPage;

import java.util.List;
import java.util.Map;

/**
 * @ClassName OceanQianchuanLogService
 * @Description 千川工具查询service
 * @Author aofaming
 * @Date 2024/3/14 9:43
 * @Version 1.0
 */
public interface OceanQianchuanToolService {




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
    void logSearch(Long advertiserid, String userId, String agentType, int page,List<Long> objectIds, List<OceanLogBean> logList) ;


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
    void  addAdAccount(List<String> acctList,String  agentType);



    /***
     *  删除广告计划id
     * @author aofaming
     * @date 2024/4/1 18:08
     * @param ad
     * @param agentType

     */
    void deleteAccount(DeleteAccountReqVo reqVo, String  agentType);



    /****
     *  设置查询广告计划操作日志起止时间
     * @author aofaming
     * @date 2024/4/1 18:30
     * @param scheduleTime
     * @param agentType

     */
    void setQueryLogTime(String startTime,String endTime,String type,String agentType);


    /****
     * 查询广告计划操作日志起止时间
     * @author aofaming
     * @date 2024/4/12 13:59

     * @return Map<String>
     */
    List<String> getQueryLogTime(String agentType);
}
