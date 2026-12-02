package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.tx.TxRebateInsertApprovalDetail;
import org.apache.ibatis.annotations.Param;

/**
 * @author feilong
 * @date 2025年08月11日 16:05
 * @description
 */
public interface TxRebateInsertApprovalDetailMapper extends BaseMapper<TxRebateInsertApprovalDetail> {
    int countApprovedAndPendingApprovals(@Param("agentId") Long agentId, @Param("industryClassId")Long industryClassId,@Param("custId")String custId);
}
