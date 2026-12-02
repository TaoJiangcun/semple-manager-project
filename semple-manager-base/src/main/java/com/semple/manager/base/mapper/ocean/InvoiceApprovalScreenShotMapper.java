package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.InvoiceApprovalScreenshot;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface InvoiceApprovalScreenShotMapper extends BaseMapper<InvoiceApprovalScreenshot> {
    @Select("select feishu_file_code from invoice_approval_screenshot where invoice_approval_id = #{invoiceApprovalId}")
    List<String> findFeishuFileCodeByApprovalCode(@Param("invoiceApprovalId") Long invoiceApprovalId);

    @Select("select screenshot_url from invoice_approval_screenshot where invoice_approval_id = #{invoiceApprovalId}")
    List<String> findScreenshotUrlByInvoiceApprovalId(@Param("invoiceApprovalId") Long invoiceApprovalId);
}
