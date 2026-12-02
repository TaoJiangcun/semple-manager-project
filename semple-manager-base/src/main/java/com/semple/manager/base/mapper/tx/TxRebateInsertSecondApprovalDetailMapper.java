package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.tx.TxRebateInsertSecondApprovalDetail;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName TxRebateInsertSecondApprovalDetailMapper
 * @Author feilong
 * @Date 2026/4/28 13:40
 * @Description
 */
public interface TxRebateInsertSecondApprovalDetailMapper extends BaseMapper<TxRebateInsertSecondApprovalDetail> {
    int countApprovedAndPendingApprovals(@Param("agentId") Long agentId, @Param("industryClassId")Long industryClassId);

}
