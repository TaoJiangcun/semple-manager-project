package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class UpdateTransStatusReqVo implements Serializable {



    List<UpdateTransStatusSuccessReqVo> list;


    List<CustBillReqVo>  billList;

    private String  customerReserveId;

    /**
     * 总交易金额
     */
    private BigDecimal totalRebateAmount;
}
