package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AgentReserveAcct;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctListRespVo;
import org.apache.ibatis.annotations.Param;

public interface AgentReserveAcctMapper  extends BaseMapper<AgentReserveAcct> {





    Page<QueryAgentReserveAcctListRespVo>  queryList(Page page, @Param("corporateId") Long corporateId,@Param("agentId") Long agentId);

    AgentReserveAcct selectByIdForUpdate(@Param("id") String id);

    /***
     * 统计同公司下指定名称的备款账户数量
     * @param name 账户名称
     * @param corporateId 公司id
     * @return int
     */
    int countByNameAndCorporateId(@Param("name") String name, @Param("corporateId") Long corporateId);

}
