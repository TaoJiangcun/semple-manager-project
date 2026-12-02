package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.DistributionMode;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryDistributionModeRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface DistributionMode
 * @date 2024/7/24
 * @description 投放形式mapper
 */
public interface DistributionModeMapper extends BaseMapper<DistributionMode> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<QueryDistributionModeRespVo> findPage(Page<DistributionMode> page, @Param(Constants.WRAPPER) Wrapper<DistributionMode> wrapper);


    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryDistributionModeRespVo> findList(@Param(Constants.WRAPPER) Wrapper<DistributionMode> wrapper);
}
