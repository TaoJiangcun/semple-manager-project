package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.bean.ocean.RebateUpdateApprovalDetail;
import org.apache.ibatis.annotations.Param;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateUpdateApprovalDetailMapper
 * @date 2024/8/19
 * @description 返点更新审关联
 */
public interface RebateUpdateApprovalDetailMapper extends BaseMapper<RebateUpdateApprovalDetail> {
    Long findCount(@Param(Constants.WRAPPER) Wrapper<RebateUpdateApprovalDetail> wrapper);
}
