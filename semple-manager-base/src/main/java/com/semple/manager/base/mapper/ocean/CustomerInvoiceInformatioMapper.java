package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustomerInvoiceInformatio;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryCustomerInvoiceInformatioRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author longfei
 * @classname CustomerInvoiceInformatioMapper
 * @date 2024-11-14 10:33
 * @description 开票信息
 */
public interface CustomerInvoiceInformatioMapper extends BaseMapper<CustomerInvoiceInformatio> {
    QueryCustomerInvoiceInformatioRespVo findDetail(@Param("id") Long id);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustomerInvoiceInformatioRespVo> findPage(Page<?> page, @Param(Constants.WRAPPER) QueryWrapper<CustomerInvoiceInformatio> wrapper);

    List<QueryCustomerInvoiceInformatioRespVo> findSelect(@Param(Constants.WRAPPER) QueryWrapper<CustomerInvoiceInformatio> wrapper);

    List<CustomerInvoiceInformatio> findByCustIdAndInvoiceTitle(@Param("custId") String custId, @Param("invoiceTitle") String invoiceTitle);
}
