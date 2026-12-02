package com.semple.manager.out.vo.resp;


import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class TxWalletBasicInfoRespVo {

    private Long walletId;

    private String walletName;

    private BigDecimal balance;

    private Long agencyId;

    private String agencyName;

    private Long mdmId;

    private String mdmName;

    private List<String> tagList;

    private Integer bindAdvertiserCnt;

    private List<Long> bindingAccountList;

    private Integer code;

    private String message;

    private Map<String,BigDecimal> balanceInfoMap;
}
