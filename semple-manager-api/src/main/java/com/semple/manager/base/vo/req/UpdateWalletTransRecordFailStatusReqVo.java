package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName UpdateTransRecordFailStatusReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/28 13:33
 * @Version 1.0
 */
@Data
public class UpdateWalletTransRecordFailStatusReqVo implements Serializable {


    private String[] ids;

    private int tranStatus;

    private String reason;

    //交易类型
    private Integer transType;

    private String customerReserveId;

    private BigDecimal rebateAmount;


    private String bizRequestNo;


    private List<AddWalletTransRecordCapitalReqVo> capitalList;

}
