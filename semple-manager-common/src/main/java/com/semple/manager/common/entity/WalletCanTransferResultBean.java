package com.semple.manager.common.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName QueryCanTransferResultBean
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/14 11:41
 * @Version 1.0
 */
@Data
public class WalletCanTransferResultBean implements Serializable {


    //减款钱包非品牌资金最大可转出金额
    private BigDecimal nonBrandMaxTransferBalance;

    private Map<String, RemitterCapitalDetail> remitterCapitalDetailMap;


    private List<Map<String, PayeeTransferAmoutDetail>> payeeTransferAmountDetailList;
}
