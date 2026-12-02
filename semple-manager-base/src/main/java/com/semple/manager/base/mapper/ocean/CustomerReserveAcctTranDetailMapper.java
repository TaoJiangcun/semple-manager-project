package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctTranDetail;
import com.semple.manager.base.vo.resp.QueryCustReserveAcctTranDetailRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
 * @ClassName CustomerReserveAcctTranDetailMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/26 11:47
 * @Version 1.0
 */
@Repository
public interface CustomerReserveAcctTranDetailMapper extends BaseMapper<CustomerReserveAcctTranDetail> {




    /***
     * 
     * @author aofaming
     * @date 2024/7/29 16:01
     * @param page
     * @param wrapper
     * @return Page<QueryCustReserveAcctTranDetailRespVo>
     */
    Page<QueryCustReserveAcctTranDetailRespVo> queryList(Page<?> page, @Param(Constants.WRAPPER) Wrapper<CustomerReserveAcctTranDetail> wrapper);

    BigDecimal queryListSum(@Param(Constants.WRAPPER)Wrapper<CustomerReserveAcctTranDetail> queryWrapper);

}
