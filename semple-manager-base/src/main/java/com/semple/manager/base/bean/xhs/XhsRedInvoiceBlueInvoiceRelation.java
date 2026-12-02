package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年05月13日 9:43
 * @description 小红书红票蓝票关联关系
 */
@Data
public class XhsRedInvoiceBlueInvoiceRelation {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long redInvoiceId;

    private Long blueInvoiceId;
    private BigDecimal remainingRedInvoiceAmount;


    //记录状态 0 不可用，1 可用
    @TableLogic
    private Integer deleted;

}
