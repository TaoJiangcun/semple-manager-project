package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.AddAgentReserveAcctReqVo;
import com.semple.manager.base.vo.req.QueryAgentReserveAcctTranDetailReqVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctListRespVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctTranDetailRespVo;

/***
 * @author aofaming
 * @description //代理商备款账户service
 * @date  2026/04/28 14:41
 */
public interface AgentReserveAcctService {



    /***
     * 添加备款账户
     * @author aofaming
     * @date 2024/7/26 18:20
     * @param reqVo
     * @return int
     */
    int addCustomerReserveAcct(AddAgentReserveAcctReqVo reqVo);



    /***
     * 删除备款账户
     * @author aofaming
     * @date 2026/4/28 18:21
     * @param id
     * @param corporateId
     * @return boolean
     */
    Boolean remove(String id, Long corporateId);




    /***
     * 查询备款账户列表
     * @author aofaming
     * @date 2026/4/28 18:21
     * @param corporateId
     * @param pageIndex
     * @param pageSize
     * @param agentId
     * @return Page<QueryCustomerReserveAcctListRespVo>
     */

    Page<QueryAgentReserveAcctListRespVo>  queryList(Long corporateId, Integer pageIndex, Integer pageSize, Long agentId);




    /***
     * 查询资金记录详细列表
     * @author aofaming
     * @date 2024/7/29 17:05
     * @return Page<QueryAgentReserveAcctTranDetailRespVo>
     */
    Page<QueryAgentReserveAcctTranDetailRespVo> queryTranDetailList(QueryAgentReserveAcctTranDetailReqVo reqVo);
}
