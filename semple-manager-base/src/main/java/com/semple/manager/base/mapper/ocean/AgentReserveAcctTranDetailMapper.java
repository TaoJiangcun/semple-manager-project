package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AgentReserveAcctTranDetail;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctTranDetail;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctTranDetailRespVo;
import com.semple.manager.base.vo.resp.QueryCustReserveAcctTranDetailRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

public interface AgentReserveAcctTranDetailMapper extends BaseMapper<AgentReserveAcctTranDetail> {


    Page<QueryAgentReserveAcctTranDetailRespVo> queryList(Page<?> page, @Param(Constants.WRAPPER) Wrapper<AgentReserveAcctTranDetail> wrapper);
}
