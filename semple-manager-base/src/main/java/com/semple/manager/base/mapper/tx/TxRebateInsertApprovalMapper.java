package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxRebateInsertApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryTxRebateInsertApprovalRespVo;
import org.apache.ibatis.annotations.Param;

public interface TxRebateInsertApprovalMapper extends BaseMapper<TxRebateInsertApproval> {
    @DataPermission(alias = "ti", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryTxRebateInsertApprovalRespVo> findPage(Page<?>page, @Param("corporateId") Long corporateId,
                                                     @Param("approvalStatusCode") String approvalStatusCode,
                                                     @Param("custId") String custId);
    Integer countRelatedRebateInsetApprovalByIndustryClassIdAndApprovalStatusCode( @Param("industryClassId") Long industryClassId,@Param("approvalStatusCode") String approvalStatusCode);
}
