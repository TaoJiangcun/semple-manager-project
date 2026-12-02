package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.tx.TxRebateUpdateApprovalDetail;
import com.semple.manager.base.vo.resp.QueryRelatedCount;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TxRebateUpdateApprovalDetailMapper extends BaseMapper<TxRebateUpdateApprovalDetail> {
    int countApprovedStatus(@Param("agentId") Long agentId, @Param("industryClassId")Long industryClassId,
                            @Param("custId") String custId, @Param("approvalStatusCodes") List<String> approvalStatusCodes);

    List<QueryRelatedCount> findRelatedCountByTxRebateUpdateId(@Param("txRebateUpdateIds") List<Long> txRebateUpdateIds);
}
