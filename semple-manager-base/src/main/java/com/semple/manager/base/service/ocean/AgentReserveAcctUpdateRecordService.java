package com.semple.manager.base.service.ocean;

import com.semple.manager.base.vo.req.AddAgentReservUpdateRecordReqVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveUpdateRecordRespVo;
import com.semple.manager.base.vo.resp.QueryCustReserveUpdateRecordRespVo;

public interface AgentReserveAcctUpdateRecordService {




    Integer add(AddAgentReservUpdateRecordReqVo reqVo);




    /***
     *
     * 分页查询资金账户更新记录
     * @param pageIndex
     * @param pageSize
     * @param custId
     * @param optType
     * @return
     */
    QueryAgentReserveUpdateRecordRespVo queryList(Integer pageIndex, Integer pageSize, Long agentId, Integer optType,String id,Long corporateId);
}
