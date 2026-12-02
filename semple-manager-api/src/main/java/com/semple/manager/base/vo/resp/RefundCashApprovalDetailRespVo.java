package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/2/20 10:26
 * @description: 退款明细单
 */
@Data
public class RefundCashApprovalDetailRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    public Long id;

    /**
     * 父id 做树结构
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    /**
     * 时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 类型 1：打款 2：红票
     */
    private Integer type;

    /**
     * 金额（打款单总金额或红票总金额）
     */
    private String amount;

    /**
     * 客户账户
     */
    private String recipientName;
    /**
     * 客户账号
     */
    private String recipientBankNo;

    /**
     * 我司账户
     */
    private String payBankName;
    /**
     * 我司账号
     */
    private String payBankNo;

    /**
     * 实际金额
     */
    private String actualAmount;

    /**
     * 关联id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long relationId;

    /**
     * 子列表
     */
    private List<RefundCashApprovalDetailRespVo> children;
}
