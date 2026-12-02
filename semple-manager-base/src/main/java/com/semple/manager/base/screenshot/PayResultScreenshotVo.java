package com.semple.manager.base.screenshot;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/8/28 18:29
 * @description: 支付截图参数
 */
@Data
public class PayResultScreenshotVo {

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易类型 1:充值 2:退款 3:转账
     */
    private Integer tranType;

    /**
     * 转出账户名称
     */
    private String tranOutAdvName;

    /**
     * 转出账户ID
     */
    private String tranOutAdvId;

    /**
     * 转入账户名称
     */
    private String tranInAdvName;

    /**
     * 转入账户ID
     */
    private String tranInAdvId;

    /**
     * 交易金额
     */
    private BigDecimal amount;
}
