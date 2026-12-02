package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月04日 14:05
 * @description 巨量钱包信息
 */
@Data
public class OceanWalletInfoRespVo {
    private Long mainWalletId;
    private String subWalletName;
    private String createTime;
    private Long subWalletId;
    private List<String> accountPlatformList;
}
