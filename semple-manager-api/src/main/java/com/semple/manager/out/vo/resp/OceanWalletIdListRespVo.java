package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月04日 10:28
 * @description
 */
@Data
public class OceanWalletIdListRespVo {
    // 主钱包id
    private Long mainWalletId;
    // 子钱包ids
    private List<Long> subWalletIds;
}
