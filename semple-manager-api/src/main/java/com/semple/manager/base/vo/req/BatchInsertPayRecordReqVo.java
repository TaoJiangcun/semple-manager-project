package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName BatchInsertPayRecordReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/12 10:32
 * @Version 1.0
 */
@Data
public class BatchInsertPayRecordReqVo implements Serializable {


    private String transactionAmount;

    private String serialNumber;

    private String accountName;

    private String counterpartyAccount;

    private String trading_hours;

    private String receivablesAccount;

    private String collectionAccount;
}
