package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年03月20日 14:45
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsRebateUpdateSecondApprovalDetail extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 小红书新增返点关联id
    private Long xhsRebateUpdateApprovalId;

    // 小红书返点信息id
    private Long rebateInfoId;
}
