package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class AgencyWalletInfoRespVo implements Serializable {

    //代理商 id
    private Long ownerId;

    //代理商名称
    private String ownerName;

    //钱包 id
    private Long walletId;

    //钱包名称
    private String walletName;

    //主体 id
    private Long mdmId;

    //主体名称
    private String mdmName;

    //余额
    private BigDecimal totalBalance;

    //关联账户数
    private Long bindAdvertiserCnt;

    //共享钱包标签
    private List<String> tagList;

    //资金信息
    private Map<String, BigDecimal> balanceInfoMap;
}
