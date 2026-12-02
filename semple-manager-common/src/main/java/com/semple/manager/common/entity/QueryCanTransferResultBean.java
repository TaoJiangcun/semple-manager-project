package com.semple.manager.common.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName QueryCanTransferResultBean
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/14 11:41
 * @Version 1.0
 */
@Data
public class QueryCanTransferResultBean implements Serializable {


    private RemitterCapitalDetail remitterCapitalDetail;


    private List<PayeeTransferAmoutDetail> payeeTransferAmountDetailList;
}
