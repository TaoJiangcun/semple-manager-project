package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.tx.TxRebateUpdateSecondApprovalDetail;
import com.semple.manager.base.vo.resp.QueryRelatedCount;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName TxRebateUpdateSecondApprovalDetailMapper
 * @Author feilong
 * @Date 2026/4/28 13:42
 * @Description
 */
public interface TxRebateUpdateSecondApprovalDetailMapper extends BaseMapper<TxRebateUpdateSecondApprovalDetail> {
    int countApprovedStatus(@Param("agentId") Long agentId, @Param("industryClassId")Long industryClassId,
                            @Param("approvalStatusCodes") List<String> approvalStatusCodes);

    List<QueryRelatedCount> findRelatedCountByTxRebateUpdateId(@Param("txRebateSecondUpdateIds") List<Long> txRebateSecondUpdateIds);
}
