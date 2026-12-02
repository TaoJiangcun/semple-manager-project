package com.semple.manager.data.vo.req;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月14日 11:14
 * @description
 */
@Data
public class QueryWalletInfoListReqVo {
    private String accessToken;
    private String accountId;
    private String accountType;
    private List<Long> walletIdList;
}
