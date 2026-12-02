package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 导出任务的业务类型及文件标题。
 *
 * @author zengzhewen
 * @date 2024/12/31 17:43
 * @description: 导出类型
 */
@Getter
@AllArgsConstructor
public enum ExportTypeEnum {

    CUSTOMER_LIST(1, "客户列表"),
    ADVERTISING_ACCOUNT_LIST(2, "广告账户"),
    TRANS_RECORD_LIST(3, "交易记录"),
    PAY_RECORD_LIST(4, "对公打款"),
    TRANS_RECORD_DETAIL_LIST(5, "账户交易明细"),
    CUSTOMER_REFUND_LIST(6, "退款记录"),
    INVOICE_RECORD_LIST(7, "开票记录"),
    WALLET_TRANS_RECORD_LIST(8, "钱包交易记录"),
    CLAIM_BY_PRIVATE_RECORD_LIST(9, "对私打款认领记录"),
    CLAIM_RECORD_LIST(10, "对私打款记录"),
    INVOICE_APPROVAL_PAY(11, "开票申请-先付后开"),
    INVOICE_APPROVAL_OPEN(12, "开票申请-先开后付"),
    ADVANCES_APPROVAL_OPEN(13, "垫款记录"),
    CLAIM_BY_PAY_RECORD_LIST(14, "对公打款认领记录"),
    RED_INVOICE_APPROVAL(15, "红票申请"),
    OCEAN_ADVERTISER_INFO_LIST(16, "钱包账户明细"),
    POINTS_ACCOUNT_INFO_LIST(17, "积分风控"),
    OCEAN_CONSUME_REPORT_LIST(18, "巨量消耗列表"),
    OCEAN_CONSUME_REPORT_DETAIL_LIST(19, "巨量消耗明细"),
    HISTORY_REBATE_INFO_LIST(20, "历史返点"),
    WALLET_TRANS_RECORD_DETAIL_LIST(21, "钱包交易明细"),
    TRANS_RECORD_SECONDARY_OCEAN(22, "二代订单记录_巨量"),
    TRANS_RECORD_SECONDARY_REDBOOK(23, "二代订单记录_小红书"),
    TRANS_RECORD_SECONDARY_KWAI(24, "二代订单记录_快手"),
    TRANS_RECORD_SECONDARY_TENCENT(25, "二代订单记录_腾讯"),
    PAY_RECORD_SECONDARY_LIST(26, "二代对公打款"),
    ACCOUNT_PENALTY_LIST(27, "账户扣罚记录"),
    SETTLE_ADV_INFO_LIST(28, "代运营结算账户"),
    SERVICE_SETTLE_LIST(29, "代运营结算"),
    SERVICE_SETTLE_DRAFT_LIST(30, "代运营结算草稿箱"),
    AFTER_POINT_APPLICATION_LIST(31, "后返申请"),
    XHS_CONSUME_REPORT_LIST(32, "小红书消耗列表"),
    XHS_CONSUME_REPORT_DETAIL_LIST(33, "小红书消耗明细"),
    XHS_AVERAGE_POINT_LIST(34, "小红书平均点列表"),
    XHS_CONSUMPTION_LIST(35, "小红书累计消耗列表"),
    XHS_HAS_CONSUMPTION_SUBJECT_LIST(36, "小红书有消耗的主体列表"),
    XHS_3k_CONSUMPTION_SUBJECT_LIST(37, "小红书日销3k以上主体列表"),
    CUST_FOLLOW_UP_LIST(38, "商机列表"),
    TRANS_RECORD_SECONDARY_DETAIL(39, "二代订单记录明细"),
    REBATE_INFO_LIST(40, "返点列表记录"),
    WALLET_REBATE_INFO_LIST(41, "钱包返点列表记录"),

    XHS_REBATE_INFO_LIST(42, "小红书返点列表记录"),

    TX_REBATE_INFO_LIST(43, "腾讯返点列表记录"),
    TX_WALLET_ACCOUNT_LIST(44, "钱包账户明细"),
    CUSTOMER_Bill_LIST(45, "对账单列表记录"),

    CUSTOMER_RESERVE_ACCT_LIST(46, "资金账户列表记录"),

    WALLET_SECOND_ACCT_INFO_LIST(47, "二代钱包账户"),
    WALLET_SECOND_TRANS_RECORD_LIST(48, "二代钱包交易记录"),
    WALLET_SECOND_TRANS_RECORD_DETAIL_LIST(49, "二代钱包交易记录明细"),
    WALLET_SECOND_REBATE_INFO_LIST(50, "二代钱包返点列表记录"),

    ACCT_BALANCE_LIST(51, "广告账户结余列表"),
    AGNET_BALANCE_LIST(52, "代理商账户结余列表"),
    CONTRACT_LIST(53, "合同列表"),
    CONTRACT_APPROVAL_LIST(54, "合同审批列表"),
    PAY_CLAIM_RECORD_LIST(55, "对公认领打款"),
    CUSTOMER_APPROVAL_REFUND_LIST(56, "退款申请记录"),
    PERFORMANCE_ACCT_COST_RANK_LIST(57, "业绩报表—账户消耗排行"),
    PERFORMANCE_FIRST_SUBJECT_RANK_LIST(58, "业绩报表—首充客户排行"),
    PERFORMANCE_NEW_SUBJECT_RANK_LIST(59, "业绩报表—新开主体排行"),
    PERFORMANCE_NEW_ACCT_RANK_LIST(60, "业绩报表—新开账户排行"),

    CONTRACT_ASSOCIATION_APPROVAL(61,"其他合同"),
    ADV_SUBJECT_CONSUME(62,"主体消耗"),
    INVOICE_INFORMATION_LIST(63, "发票信息列表"),
    PAYMENT_APPLICATION_LIST(64, "付款申请列表"),
    DARK_SPOT_LIST(65, "暗点考核列表"),
    INVOICE_STATS_LIST(66, "开票统计"),
    PAYMENT_DETAIL_LIST(67, "打款明细"),
    INVOICE_DETAIL_LIST(68, "开票明细"),
    CUST_FOLLOW_UP_CLAIM_LIST(69, "公海池列表"),
    XHS_FAIL_REMINDER_DETAIL_LIST(70,"不达标明细"),

    ADVANCES_DATA_DETAIL_LIST(71, "垫款数据明细"),
    REBATE_SECOND_INFO_LIST(72, "二代返点列表记录"),
    XHS_REBATE_SECOND_INFO_LIST(73, "小红书二代返点列表记录"),
    TX_REBATE_SECOND_INFO_LIST(74, "腾讯返点列表记录"),
    AGENT_RESERVE_ACCT_TRAN_DETAIL_LIST(75, "代理商资金记录明细"),
    /**
     * 红黄牌扣罚记录列表。
     */
    RED_YELLOW_PENALTY_LIST(76, "红黄牌扣罚记录");

    /**
     * 导出业务类型编码。
     */
    private final Integer type;
    /**
     * 导出任务与文件使用的标题。
     */
    private final String msg;

    /**
     * 按业务编码查找导出类型。
     *
     * @param type 导出业务类型编码
     * @return 匹配的导出类型；不存在时返回 null
     */
    public static ExportTypeEnum getByType(Integer type) {
        for (ExportTypeEnum value : ExportTypeEnum.values()) {
            if (ObjectUtil.equal(value.getType(), type)) {
                return value;
            }
        }
        return null;
    }
}
