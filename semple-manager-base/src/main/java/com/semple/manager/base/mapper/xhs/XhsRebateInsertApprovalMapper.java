package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsRebateInsertApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInsertApprovalRespVo;
import org.apache.ibatis.annotations.Param;

public interface XhsRebateInsertApprovalMapper extends BaseMapper<XhsRebateInsertApproval> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryXhsRebateInsertApprovalRespVo> findPage(Page<QueryXhsRebateInsertApprovalRespVo> page,
                                                      @Param("corporateId") Long corporateId,
                                                      @Param("approvalStatusCode") String approvalStatusCode,
                                                      @Param("subAdvertiserId") String subAdvertiserId,
                                                      @Param("custId") String custId);
}
