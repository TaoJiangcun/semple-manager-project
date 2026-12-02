package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RebateUpdateSecondApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryUpdateRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName RebateUpdateSecondApproval
 * @Author feilong
 * @Date 2026/4/28 11:28
 * @Description
 */
public interface RebateUpdateSecondApprovalMapper extends BaseMapper<RebateUpdateSecondApproval> {

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryUpdateRebateApprovalRespVo> findPage(Page<QueryUpdateRebateApprovalRespVo> page,  @Param("corporateId") Long corporateId,
                                                    @Param("approvalStatusCode") String approvalStatusCode, @Param("applicantId") Long applicantId);

    Page<RebateSecondInfoRespVo>findUpdateRebateApprovalRelationHistoryRebateInfo(Page<?> page, @Param("corporateId") Long corporateId, @Param("id") Long id);

}
