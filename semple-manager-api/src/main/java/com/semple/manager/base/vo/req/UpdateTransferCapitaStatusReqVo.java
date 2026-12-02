package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName UpdateTransferCapitaStatusReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 18:27
 * @Version 1.0
 */
@Data
public class UpdateTransferCapitaStatusReqVo implements Serializable {


    /**
     * id
     */
    private Integer id;


    private Integer transId;

    private String capitalType;


    private BigDecimal capitalAmount;

    private String transferStatus;

    private String failReason;
}
