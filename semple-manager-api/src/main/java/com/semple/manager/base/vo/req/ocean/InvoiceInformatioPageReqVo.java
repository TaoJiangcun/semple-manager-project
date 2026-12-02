package com.semple.manager.base.vo.req.ocean;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/2/10 14:34
 * @description:
 */
@Data
public class InvoiceInformatioPageReqVo extends PageReqVo {

    private Long corporateId;

    private String custId;
}
