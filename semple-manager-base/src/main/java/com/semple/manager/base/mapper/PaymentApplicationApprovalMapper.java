package com.semple.manager.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.PaymentApplicationApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.ocean.PaymentApplicationPageReqVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

public interface PaymentApplicationApprovalMapper extends BaseMapper<PaymentApplicationApproval> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryPaymentApplicationApprovalRespVo> findPage(Page<?> page, @Param("param") PaymentApplicationPageReqVo param);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal sumAmount(@Param("param") PaymentApplicationPageReqVo param);
}
