package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.InvoiceRecord;
import com.semple.manager.base.vo.req.QueryInvoiceRecordReqVo;
import com.semple.manager.base.vo.resp.QueryInvoiceRecordRespVo;

/**
 * @author longfei
 * @classname InvoiceRecordService
 * @date 2024-11-15 16:19
 * @description 开票记录
 */
public interface InvoiceRecordService extends IService<InvoiceRecord> {
    Page<QueryInvoiceRecordRespVo> findInvoiceRecordPage(QueryInvoiceRecordReqVo reqVo);

    String exportInvoiceRecord(Long corporateId, String custId);
}
