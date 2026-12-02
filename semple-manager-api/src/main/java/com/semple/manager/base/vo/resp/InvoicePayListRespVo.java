package com.semple.manager.base.vo.resp;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class InvoicePayListRespVo implements Serializable {


    private Page<InvoicePayRecordRespVo> page;


    private BigDecimal invoiceTotalAmount;

}
