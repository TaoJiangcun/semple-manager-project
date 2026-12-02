package com.semple.manager.base.mapper.ocean;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AdvancesDelayApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryAdvancesDelayApprovalRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * @author longfei
 * @classname AdvancesDelayApprovalMapper
 * @date 2024-10-15 11:51
 * @description 垫款延期申请mapper
 */
public interface AdvancesDelayApprovalMapper extends BaseMapper<AdvancesDelayApproval> {
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryAdvancesDelayApprovalRespVo> findAdvancesDelayApprovalPage(Page<?> page, @Param(Constants.WRAPPER) Wrapper<AdvancesDelayApproval> queryWrapper);
}
