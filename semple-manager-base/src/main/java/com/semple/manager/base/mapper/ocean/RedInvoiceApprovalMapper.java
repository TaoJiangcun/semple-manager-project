package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RedInvoiceApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalDetailRespVo;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryRelationBlueInvoiceRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

public interface RedInvoiceApprovalMapper extends BaseMapper<RedInvoiceApproval> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryRedInvoiceApprovalRespVo> findRedInvoiceApprovalPage(
            Page<QueryRedInvoiceApprovalRespVo> page,
            @Param("corporateId") Long corporateId,
            @Param("custId") String custId,
            @Param("invoiceTitleId") Long invoiceTitleId,
            @Param("invoiceSubject")String invoiceSubject,
            @Param("approvalStatusCode") String approvalStatusCode,
            @Param("amount") BigDecimal amount,
            @Param("blueInvoiceNumber") String blueInvoiceNumber,
            @Param("redInvoiceNum") String redInvoiceNum,
            @Param("id") Long id,
            @Param("startDay") String startDay,
            @Param("endDay") String endDay);

    QueryRedInvoiceApprovalDetailRespVo findRedInvoiceApprovalDetail(@Param("id") Long id);

    Page<QueryRelationBlueInvoiceRespVo> queryRelationBlueInvoice(IPage<?> page, @Param(Constants.WRAPPER) QueryWrapper<RedInvoiceApproval> wrapper);

    Long queryRelationBlueInvoiceCount(@Param(Constants.WRAPPER) QueryWrapper<RedInvoiceApproval> wrapper);

     /**
       * @author feilong
       * @date 2025/12/18 15:37
       * @description 获取红票关联蓝票为先开后付，且未关联打款单，同时蓝票金额等于红票金额，的蓝票id
       */
    Long queryBlueInvoiceIdByRedInvoiceId(@Param("id") Long id);
}
