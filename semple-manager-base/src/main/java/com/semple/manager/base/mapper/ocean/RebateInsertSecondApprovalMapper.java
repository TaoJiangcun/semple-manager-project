package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RebateInsertSecondApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryAddRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryAddRebateSecondApprovalRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName RebateInsertSecondApprovalMapper
 * @Author feilong
 * @Date 2026/4/28 11:10
 * @Description
 */
public interface RebateInsertSecondApprovalMapper extends BaseMapper<RebateInsertSecondApproval> {
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryAddRebateSecondApprovalRespVo> findPage(Page<QueryAddRebateApprovalRespVo> page,
                                                      @Param("corporateId") Long corporateId,
                                                      @Param("approvalStatusCode") String approvalStatusCode,
                                                      @Param("agentId") Long agentId);

}
