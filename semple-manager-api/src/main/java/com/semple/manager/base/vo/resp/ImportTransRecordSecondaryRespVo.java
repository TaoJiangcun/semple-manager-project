package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/7/21 10:36
 * @description: 二代订单导入
 */
@Data
public class ImportTransRecordSecondaryRespVo {

    /**
     * 交易时间（yyyy-MM-dd HH:mm:ss）
     */
    private String tranTime;

    /**
     * 交易类型（1：充值  2：退款）
     */
    private String tranType;

    /**
     * 所属代理商
     */
    private String agentName;

    /**
     * 所属客户ID
     */
    private String custId;

    /**
     * 资金账户ID
     */
    private String customerReserveId;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 交易金额（正数）
     */
    private String tranAmount;

    /**
     * 返点类型
     */
    private String rebateTypeName;

    /**
     * 返点政策
     */
    private String rebatePolicy;

    /**
     * 是否增减资金账户余额（是/否）（1：是  0：否）
     */
    private String changeReserve;

    /**
     * 备注
     */
    private String remark;

    /**
     * 账户分类名称（巨量、快手）
     */
    private String acctTypeName;

    /**
     * 行业分类名称（巨量、腾讯）
     */
    private String industryClassName;

    /**
     * 行业平台名称（腾讯）
     */
    private String industryPlatformName;

    /**
     * 系统标签名称（巨量）
     */
    private String systemTagName;
}
