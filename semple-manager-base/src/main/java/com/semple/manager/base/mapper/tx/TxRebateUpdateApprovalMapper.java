package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxRebateUpdateApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxUpdateRebateApprovalRespVo;
import org.apache.ibatis.annotations.Param;

public interface TxRebateUpdateApprovalMapper extends BaseMapper<TxRebateUpdateApproval> {
    @DataPermission(alias = "tra",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryTxUpdateRebateApprovalRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId,
                                                     @Param("approvalStatusCode") String approvalStatusCode,@Param("createBy") Long createBy);
    Page<QueryTxRebateInfoRespVo> findUpdateRebateInfoById(Page<?> page, @Param("id") Long id);
    Integer countRelatedRebateUpdateApprovalByIndustryClassIdAndApprovalStatusCode( @Param("industryClassId") Long industryClassId,@Param("approvalStatusCode") String approvalStatusCode);
}
