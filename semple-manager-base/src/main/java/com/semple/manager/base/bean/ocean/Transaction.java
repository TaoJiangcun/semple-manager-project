package com.semple.manager.base.bean.ocean;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName: Transaction
 * @Description:
 * @Author: qinjing
 * @Date:2024/5/18 11:51
 * @Version: 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    /***
     *广告账户在记录表的Id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long AdAccountId;
    /***
     * 代理商
     */
    private String Agent;
    /***
     * 返点后金额
     */
    private Double AmountAfterRebate;
    /***
     * 返点前金额
     */
    private Double AmountBeforeRebate;
    /***
     * 客户Id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long CustomerId;
    /***
     * 后端数据库的id
     */
    private String Id;
    /***
     * 行业分类
     */
    private String IndustryClassification;
    /***
     * 营销平台
     */
    private String MarketingPlatform;
    /***
     * 媒介Id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long MediumId;
    /***
     * 媒介名称
     */
    private String MediumName;
    /***
     * 返点
     */
    private Double Rebate;
    /***
     * 返点类型
     */
    private String RebateType;
    /***
     * 备款账户id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long ReserveAccountId;
    /***
     * 系统标签
     */
    private String SystemTags;
    /***
     * 转出ID
     */
    private String TransactionID;
    /***
     * 交易状态：
     * 1.交易成功
     * 2..交易失败
     * 3.退款-选择备款账户
     * 4.退款中
     * 5.媒介AdToken失效
     * 6.媒介千川Token失效
     * 7.退款账户余额不足
     * 8.媒介手动退款中
     * 9.媒介拒绝退款
     * 10.客户取消退款
     * 11.充值中
     * 12.媒介手动充值中
     * 13.代理商备款余额不足
     * 14.客户备款余额不足
     * 15.充值失败，人工处理
     * 16.客户负责人取消充值
     * 17.媒介拒绝充值
     */
    private Integer TransactionStatus;

    /***
     * 交易类型 (充值，退款，转入，转出)
     */
    private String TransactionType;
    /***
     * 交易凭证
     */
    private String TransactionVoucher;
    /***
     * 手机号
     */
    private String Phone;

    /***
     * 账户分类
     */
    private String AccountClassification;


    /***
     * 原因
     */
    private String reason;

}
