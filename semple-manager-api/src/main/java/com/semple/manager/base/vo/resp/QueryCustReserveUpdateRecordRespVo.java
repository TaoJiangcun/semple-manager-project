package com.semple.manager.base.vo.resp;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class QueryCustReserveUpdateRecordRespVo implements Serializable {


    //总加款金额
    private BigDecimal totalIncreAmount;


    //总减款金额
    private BigDecimal totalReduceAmount;


    //分页
    private Page<CustomerReserveUpdateRecordRespVo> page;

}
