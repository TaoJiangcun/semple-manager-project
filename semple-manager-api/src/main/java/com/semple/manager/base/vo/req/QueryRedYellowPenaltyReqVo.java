package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 红黄牌扣罚分页查询及导出的筛选条件。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
public class QueryRedYellowPenaltyReqVo {

    /**
     * 企业 ID，由控制器使用请求头覆盖。
     */
    private Long corporateId;

    /**
     * 审批状态：1-审批中，2-已拒绝，3-已同意；不传时查询全部状态。
     */
    private Integer approvalStatus;

    /**
     * 红黄牌类型：1-红牌，2-黄牌，3-0.75张黄牌。
     */
    private Integer cardType;

    /**
     * 所属客户 ID。
     */
    private String custId;

    /**
     * 广告账户信息，按账户 ID 精确匹配或账户名称模糊匹配。
     */
    private String advertiserName;

    /**
     * 关联的原账户扣罚记录 ID，用于查看该笔记录关联的红黄牌扣罚。
     */
    private Long accountPenaltyId;

    /**
     * 页码，从 1 开始。
     */
    @Min(value = 1, message = "页码必须大于0")
    @NotNull(message = "页码不能为空")
    private Integer pageIndex = 1;

    /**
     * 每页记录数；导出时由导出框架设置。
     */
    @Min(value = 1, message = "每页记录数必须大于0")
    @NotNull(message = "每页记录数不能为空")
    private Integer pageSize = 10;
}
