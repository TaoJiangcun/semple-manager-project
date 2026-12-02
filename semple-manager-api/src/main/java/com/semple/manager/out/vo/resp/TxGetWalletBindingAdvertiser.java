package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年11月04日 10:10
 * @description
 */
@Data
public class TxGetWalletBindingAdvertiser {
    private Long walletId;
    private Long uid;
    private String uname;
    private Long industryId;
    private String industryName;
}
