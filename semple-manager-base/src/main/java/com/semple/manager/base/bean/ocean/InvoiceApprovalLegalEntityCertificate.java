package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2026年01月13日 11:38
 * @description 蓝票法人凭证
 */
@EqualsAndHashCode(callSuper =true)
@Data
public class InvoiceApprovalLegalEntityCertificate extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long invoiceApprovalId;

    private String certificateUrl;
}
