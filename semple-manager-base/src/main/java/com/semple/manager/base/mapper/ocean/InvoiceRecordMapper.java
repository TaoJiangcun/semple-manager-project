package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.InvoiceRecord;
import com.semple.manager.base.bean.vo.ExportInvoiceRecordVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryInvoiceRecordRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.util.List;

/**
 * @author longfei
 * @classname InvoiceRecordMapper
 * @date 2024-11-15 16:18
 * @description 开票记录mapper
 */
@MapperScan
public interface InvoiceRecordMapper extends BaseMapper<InvoiceRecord> {
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryInvoiceRecordRespVo> findInvoiceRecordPage(Page<?> page, @Param(Constants.WRAPPER)QueryWrapper<InvoiceRecord> wrapper);
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<ExportInvoiceRecordVo> exportInvoiceRecord(@Param(Constants.WRAPPER) QueryWrapper<InvoiceRecord> wrapper);
}
