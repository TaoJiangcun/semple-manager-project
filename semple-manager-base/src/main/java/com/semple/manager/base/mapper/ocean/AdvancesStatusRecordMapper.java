package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AdvancesStatusRecord;
import com.semple.manager.base.vo.resp.QueryAdvancesStatusRecordRespVo;
import com.semple.manager.base.vo.resp.ocean.QueryAdvancesStatusCount;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author longfei
 * @classname AdvancesStatusRecordMapper
 * @date 2024-10-15 11:02
 * @description 垫款状态变更记录mapper
 */
public interface AdvancesStatusRecordMapper extends BaseMapper<AdvancesStatusRecord> {
    Page<QueryAdvancesStatusRecordRespVo> findPage(Page<?> page, @Param(Constants.WRAPPER)Wrapper<AdvancesStatusRecord> queryWrapper);

    List<QueryAdvancesStatusCount> countNewAdvanceStatusByAdvancesIds(@Param("advancesIds") List<Long> advancesIds, @Param("newAdvanceStatus")Integer newAdvanceStatus);
}
