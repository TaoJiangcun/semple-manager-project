package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月03日 17:23
 * @description teng
 */
@Data
public class TxGetAdvApiRespVo {
    /**
     * 账户ID
     */
    private List<Long> accountIds;

    /**
     * 是否有更多数据
     */
    private Boolean hasMore;

    /**
     * 游标,翻页
     */
    private Long cursor;

}
