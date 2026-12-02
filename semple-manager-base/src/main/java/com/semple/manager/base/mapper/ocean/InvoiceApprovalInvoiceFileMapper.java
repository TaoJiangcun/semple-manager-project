package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.InvoiceApprovalInvoiceFile;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface InvoiceApprovalInvoiceFileMapper extends BaseMapper<InvoiceApprovalInvoiceFile> {
    @Select("select file_url from invoice_approval_invoice_file where invoice_id = #{invoiceId}")
    List<String> queryFileUrlsByInvoiceId(@Param("invoiceId") Long invoiceId);
}
