package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年05月13日 9:40
 * @description 小红书红票凭证
 */
@Data
public class XhsRedInvoiceVoucher {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 红票id
    private Long redInvoiceId;

    // 凭证url
    private String voucherUrl;


    //记录状态 0 不可用，1 可用
    @TableLogic
    private Integer deleted;

}
