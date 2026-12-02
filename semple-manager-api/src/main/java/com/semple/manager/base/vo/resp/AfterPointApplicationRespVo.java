package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/5 15:35
 * @description:
 */
@Data
public class AfterPointApplicationRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 平台ID
     */
    private String platformId;
    private String platformName;

    /**
     * 公司id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /**
     * 结算开始日期
     */
    private String settlementStartDay;

    /**
     * 结算结束日期
     */
    private String settlementEndDay;

    private String settlementDay;

    /**
     * 客户id列表
     */
    private String custIds;
    private String customerNames;

    /**
     * 打款账号
     */
    private String payBankNo;

    /**
     * 打款银行名称
     */
    private String payBankName;

    /**
     * 合计消耗
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal totalConsume;

    /**
     * 后返政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal afterPolicy;

    /**
     * 后返金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal afterAmount;

    /**
     * 凭证
     */
    private String voucher;

    /**
     * 备注
     */
    private String remark;

    /**
     * 结算方式（1：直接打款  2：存入备款）
     */
    private Integer paymentMethod;
    private String paymentMethodStr;

    /**
     * 资金账户id
     */
    private String reserveAcctId;

    /**
     * 税点
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal point;

    /**
     * 审核编码
     */
    private String approvalCode;

    /**
     * 审核状态编码 {link ApprovalStatusEnum}
     */
    private String approvalStatusCode;
    private String approvalStatusStr;

    /**
     * 审核时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;
    private String createTimeStr;

    /**
     * 创建人
     */
    private String createBy;
    private String createName;

    /**
     * 收款信息结算
     */
    private List<PaymentByReception> paymentByReceptionList;

    /**
     * 资金账户结算
     */
    private PaymentByReserve paymentByReserve;


    /**
     * 收款信息结算
     */
    @Data
    public static class PaymentByReception{
        /**
         * ID
         */
        @JsonSerialize(using = ToStringSerializer.class)
        private Long id;

        /**
         * 收款人
         */
        private String receiptName;

        /**
         * 收款账号
         */
        private String bankCardNum;

        /**
         * 开户银行
         */
        private String openingBank;

        /**
         * 收款金额
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal amount;

        /**
         * 税点
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal point;

        /**
         * 实际应收
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal actualAmount;

        /**
         * 发票
         */
        private String invoiceUrl;
    }

    /**
     * 资金账户结算
     */
    @Data
    public static class PaymentByReserve{

        /**
         * 资金账户名称
         */
        private String reserveAcctName;

        /**
         * 存入金额
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal payAmount;

        /**
         * 税点
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal point;

        /**
         * 实际应收
         */
        @JsonSerialize(using = BigDecimalToStringSerializer.class)
        private BigDecimal actualAmount;
    }
}
