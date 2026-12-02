package com.semple.manager.base.vo.req.tx;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.utils.enums.TransferStatusEnum;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/11/4 16:42
 * @description: 腾讯钱包交易明细分页
 */
@Data
public class TxWalletSupplementOceanPageReqVo {

    /**
     * 交易状态 {@link TransferStatusEnum}
     */
    private Integer tranStatus;

    /**
     * 交易类型 1 充值，2 退款 3 转账'
     */
    private Integer tranType;

    /**
     * 交易开始时间 yyyy-MM-dd HH:mm
     */
    private String startTime;

    /**
     * 交易结束时间 yyyy-MM-dd HH:mm
     */
    private String endTime;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 转入钱包（名称或ID）
     */
    private String tranInInfo;

    /**
     * 转出钱包（名称或ID）
     */
    private String tranOutInfo;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 交易类型  1:自动交易 2:手动补录
     */
    private Integer orderType;

    /**
     * 公司id
     */
    @JsonIgnore
    private Long corporateId;

    /**
     * 分页参数
     */
    private Integer pageIndex;

    /**
     * 分页参数
     */
    private Integer pageSize;
}
