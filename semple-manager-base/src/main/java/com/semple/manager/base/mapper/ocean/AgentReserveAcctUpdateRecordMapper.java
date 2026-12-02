package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AgentReserveAcctUpdateRecord;
import com.semple.manager.base.vo.resp.AgentReserveUpdateRecordRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

public interface AgentReserveAcctUpdateRecordMapper extends BaseMapper<AgentReserveAcctUpdateRecord> {



    Page<AgentReserveUpdateRecordRespVo>  queryList(Page page, @Param("agentId") Long agentId,@Param("optType") Integer optType,@Param("id")String id,@Param("corporateId") Long corporateId);



    BigDecimal getIncrTotalAmount(@Param("agentId") Long agentId,@Param("optType") Integer optType,@Param("corporateId") Long corporateId);



    BigDecimal getReduceTotalAmount(@Param("agentId") Long agentId,@Param("optType") Integer optType,@Param("corporateId") Long corporateId);
}
