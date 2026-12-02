package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
/**
 * @author zengzhewen
 * @date 2025/10/30 13:42
 * @description: 巨量二代分页
 */
@Data
public class SupplementOceanPageReqVo {

    private Long corporateId;

    /**
     * 交易开始时间（格式：yyyy-MM-dd）
     */
    private String startTime;

    /**
     * 交易结束时间（格式：yyyy-MM-dd）
     */
    private String endTime;

    /**
     * 客户id
     */
    private String custId;

    /**
     * 账户名称/ID
     */
    private String info;

    /**
     * id
     */
    private String id;

    /**
     * 代理商
     */
    private Long agentId;

    /**
     * 交易类型 1 充值，2 退款，3 转账
     */
    private Integer tranType;

    /**
     * 交易状态 0 待处理  1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败
     */
    private Integer tranStatus;


    /**
     * 商务ID
     */
    private Integer businessId;

    /**
     * 转入账户信息（名称/ID）
     */
    private String tranInInfo;

    /**
     * 转出账户信息（名称/ID）
     */
    private String tranOutInfo;

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;


}
