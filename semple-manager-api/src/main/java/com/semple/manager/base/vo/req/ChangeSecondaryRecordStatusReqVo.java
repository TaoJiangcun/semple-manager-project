package com.semple.manager.base.vo.req;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * @author zengzhewen
 * @date 2026/4/9 14:50
 * @description: 更新二代交易单状态
 */
@Data
public class ChangeSecondaryRecordStatusReqVo {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 交易状态 1.交易成功 2.交易失败
     */
    @NotNull(message = "交易状态不能为空")
    private Integer tranStatus;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 交易凭证
     */
    private String tranVoucher;


    private Long corporateId;


    private String userId;
}
