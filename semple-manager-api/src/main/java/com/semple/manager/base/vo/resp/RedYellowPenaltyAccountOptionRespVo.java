package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * 新增红黄牌扣罚时可关联的原账户扣罚记录。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
public class RedYellowPenaltyAccountOptionRespVo {

    /**
     * 原账户扣罚记录 ID，提交新增请求时作为 accountPenaltyId 使用。
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属客户 ID。
     */
    private String custId;

    /**
     * 所属客户名称。
     */
    private String custName;

    /**
     * 客户负责人名称。
     */
    private String responsName;

    /**
     * 巨量广告账户 ID。
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    /**
     * 广告账户名称。
     */
    private String advertiserName;
}
