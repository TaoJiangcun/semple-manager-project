package com.semple.manager.base.vo.req.tx;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月07日 16:51
 * @description
 */
@Data
public class TxWalletAcctInfoPageReqVo {
    List<Long> associatedWalletIds;
    Long corporateId;
    Integer pageIndex;
    Integer pageSize;
}
