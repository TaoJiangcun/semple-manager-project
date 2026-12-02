package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxRebateUpdateSecondApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxUpdateRebateApprovalRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName TxRebateUpdateSecondApprovalMapper
 * @Author feilong
 * @Date 2026/4/28 13:41
 * @Description
 */
public interface TxRebateUpdateSecondApprovalMapper extends BaseMapper<TxRebateUpdateSecondApproval> {
    @DataPermission(alias = "tra",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryTxUpdateRebateApprovalRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId,
                                                     @Param("approvalStatusCode") String approvalStatusCode, @Param("createBy") Long createBy);

    Page<QueryTxRebateSecondInfoRespVo> findUpdateRebateInfoById(Page<?> page, @Param("id") Long id);

}
