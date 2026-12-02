package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.bean.ocean.RebateInsertApprovalDetail;
import org.apache.ibatis.annotations.Param;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateApprovalInfoMapper
 * @date 2024/8/16
 * @description 返点审批信息
 */
public interface RebateInsertApprovalDetailMapper extends BaseMapper<RebateInsertApprovalDetail> {
    Long findCount(@Param(Constants.WRAPPER)Wrapper<RebateInsertApprovalDetail> wrapper);
}
