package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年12月01日 15:04
 * @description 腾旭违规账户处罚
 */
@Data
public class TxGetPunishmentPageRespVo {
   List<TxGetPunishmentRespVo> list;
   private Boolean hasMore;
}
