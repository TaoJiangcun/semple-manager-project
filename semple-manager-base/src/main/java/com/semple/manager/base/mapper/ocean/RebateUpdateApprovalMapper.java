package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RebateUpdateApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryUpdateRebateApprovalRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateUpdateApprovalMapper
 * @date 2024/8/19
 * @description 返点审批更新
 */
public interface RebateUpdateApprovalMapper extends BaseMapper<RebateUpdateApproval> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<QueryUpdateRebateApprovalRespVo> findPage(Page<QueryUpdateRebateApprovalRespVo> page, @Param(Constants.WRAPPER)Wrapper<RebateUpdateApproval> wrapper);

    Page<RebateInfoRespVo>findUpdateRebateApprovalRelationHistoryRebateInfo(Page<?> page, @Param("corporateId") Long corporateId, @Param("id") Long id);
}
