package com.semple.manager.base.vo.req.xhs;

import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/21 9:41
 * @description: 小红书订单补录分页
 */
@Data
public class SupplementPageReqVo {

    private Long corporateId;

    /**
     * 记录id
     */
    private Long transRecordId;

    /**
     * 交易类型 {@link TransferTypeEnum#getType()}
     */
    private Integer tranType;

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
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;

    /**
     * 转入账户名称/ID
     */
    private String tranInInfo;

    /**
     * 转出账户名称/ID
     */
    private String tranOutInfo;

    /**
     * 交易状态 {@link TransferStatusEnum}
     */
    private Integer tranStatus;

    /**
     * 交易单号
     */
    private String transNo;

    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;


    List<Long> agentIds;
}
