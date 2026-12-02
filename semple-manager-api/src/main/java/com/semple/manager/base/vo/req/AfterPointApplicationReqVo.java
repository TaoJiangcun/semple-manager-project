package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/5 14:12
 * @description:
 */
@Data
public class AfterPointApplicationReqVo {

    /**
     * 平台ID
     */
    @NotBlank(message = "平台ID不能为空")
    private String platformId;

    /**
     * 结算开始日期
     */
    @NotBlank(message = "结算开始日期不能为空")
    private String settlementStartDay;

    /**
     * 结算结束日期
     */
    @NotBlank(message = "结算结束日期不能为空")
    private String settlementEndDay;

    /**
     * 客户id列表
     */
    @NotBlank(message = "客户id不能为空")
    private String custIds;

    /**
     * 合计消耗
     */
    @NotNull(message = "合计消耗不能为空")
    private BigDecimal totalConsume;

    /**
     * 后返政策
     */
    @NotNull(message = "后返政策不能为空")
    private BigDecimal afterPolicy;

    /**
     * 后返金额
     */
    @NotNull(message = "后返金额不能为空")
    private BigDecimal afterAmount;


     /**
       * 打款账号id
       */
     @NotNull(message = "打款账号不能为空")
    private Long payAccountId;

    /**
     * 凭证
     */
    @NotNull(message = "凭证不能为空")
    private AddApprovalFilesReqVo file;

    /**
     * 备注
     */
    private String remark;

    /**
     * 结算方式（1：直接打款  2：存入备款）
     */
    @NotNull(message = "结算方式不能为空")
    private Integer paymentMethod;

    /**
     * 资金账户id
     */
    private String reserveAcctId;

    /**
     * 税点
     */
    private BigDecimal point;

    /**
     * 收款信息
     */
    List<AfterPointApplicationReceiveInfoReqVo> receiveInfoList;

    @JsonIgnore
    private Long corporateId;

    @JsonIgnore
    private String userId;
}
