package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RebateInsertApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryAddRebateApprovalRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateApprovalMapper
 * @date 2024/8/16
 * @description 返点审批
 */
public interface RebateInsertApprovalMapper extends BaseMapper<RebateInsertApproval> {
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<QueryAddRebateApprovalRespVo> findPage(IPage<QueryAddRebateApprovalRespVo> page, @Param(Constants.WRAPPER)Wrapper<RebateInsertApproval> wrapper);

}
