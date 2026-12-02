package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年11月03日 18:15
 * @description
 */
@Data
public class TxGetWalletInfo {
    private Long walletId;
    private String walletName;
    /**
     * 代理商id
     */
    private Long agencyId;
    /**
     * 代理商名称
     */
    private String agencyName;
    /**
     * 主体名称
     */
    private String mdmName;
    /**
     * 关联账户数
     */
    private Integer bindAdvertiserCnt;
}
