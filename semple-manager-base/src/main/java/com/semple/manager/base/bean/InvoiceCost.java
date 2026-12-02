package com.semple.manager.base.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年11月26日 11:05
 * @description 开票费用性质
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class InvoiceCost extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String remark;
}
