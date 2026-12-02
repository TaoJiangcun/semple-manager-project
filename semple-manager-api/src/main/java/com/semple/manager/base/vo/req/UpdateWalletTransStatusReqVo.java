package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class UpdateWalletTransStatusReqVo  implements Serializable {



    List<UpdateWalletTransStatusSuccessReqVo> list;



    List<CustBillReqVo> billList;


    private String  customerReserveId;


    private BigDecimal totalRebateAmount;


}
