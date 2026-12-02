package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxRebateInsertSecondApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryTxRebateInsertSecondApprovalRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName TxRebateInsertSecondApproval
 * @Author feilong
 * @Date 2026/4/28 13:39
 * @Description
 */
public interface TxRebateInsertSecondApprovalMapper extends BaseMapper<TxRebateInsertSecondApproval> {
    @DataPermission(alias = "ti", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryTxRebateInsertSecondApprovalRespVo> findPage(Page<?>page, @Param("corporateId") Long corporateId,
                                                           @Param("approvalStatusCode") String approvalStatusCode,
                                                           @Param("agentId") Long agentId);
}
