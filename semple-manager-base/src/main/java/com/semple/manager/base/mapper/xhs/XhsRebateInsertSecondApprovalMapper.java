package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsRebateInsertSecondApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertApprovalRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertSecondApprovalRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName XhsRebateInsertSecondApprovalMapper
 * @Author feilong
 * @Date 2026/4/28 11:55
 * @Description
 */
public interface XhsRebateInsertSecondApprovalMapper extends BaseMapper<XhsRebateInsertSecondApproval> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryXhsRebateInsertSecondApprovalRespVo> findPage(Page<QueryXhsRebateInsertSecondApprovalRespVo> page,
                                                            @Param("corporateId") Long corporateId,
                                                            @Param("approvalStatusCode") String approvalStatusCode,
                                                            @Param("subAdvertiserId") String subAdvertiserId,
                                                            @Param("agentId") Long agentId);
}
