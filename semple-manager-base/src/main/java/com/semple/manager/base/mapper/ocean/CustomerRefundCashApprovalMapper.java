package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustomerRefundCashApproval;
import com.semple.manager.base.bean.vo.ExportCustomerRefundCashRecordVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.ApprovalPageReqVo;
import com.semple.manager.base.vo.req.QueryCustomerRefundCashReqVo;
import com.semple.manager.base.vo.resp.InvoicePayRecordRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author longfei
 * @classname CustomerRefundCashApprovalMapper
 * @date 2024-11-06 18:10
 * @description 退现金mapper
 */
public interface CustomerRefundCashApprovalMapper extends BaseMapper<CustomerRefundCashApproval> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustomerRefundCashApprovalRespVo> queryAprovalPage(Page<?> page, @Param(Constants.WRAPPER) Wrapper<CustomerRefundCashApproval> queryWrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustomerRefundCashRespVo> queryPage(Page<?> page, @Param(Constants.WRAPPER) Wrapper<CustomerRefundCashApproval> queryWrapper);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal sumAmount(@Param("param") ApprovalPageReqVo param);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<ExportCustomerRefundCashRecordVo> exportRecord(@Param(Constants.WRAPPER) Wrapper<CustomerRefundCashApproval> queryWrapper);


    /**
     * 根据打款记录id列表，查询对应的退现金记录
     * @param payRecordIds
     * @param invoiceTime
     * @return
     */
    List<InvoicePayRecordRespVo> queryInvoiceRefundList(@Param("payRecordIds") List<String> payRecordIds, @Param("invoiceTime") Date invoiceTime);
}
