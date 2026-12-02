package com.semple.manager.base.vo.req.ocean;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.base.vo.req.PageReqVo;
import com.semple.manager.utils.enums.TransferStatusEnum;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/11/4 16:42
 * @description: 腾讯钱包交易明细分页
 */
@Data
public class WalletSecondTransRecordPageReqVo extends PageReqVo {

    /**
     * 代理商ID
     */
    private Long agentId;

    /**
     * 客户IO
     */
    private String custId;

    /**
     * 交易开始时间 yyyy-MM-dd HH:mm
     */
    /**
     * 交易结束时间 yyyy-MM-dd HH:mm
     */

    /**
     * 交易钱包（名称或ID）
     */
    private String tranInfo;

    /**
     * 交易编号
     */
    private Long id;

    /**
     * 公司id
     */
    @JsonIgnore
    private Long corporateId;
}
