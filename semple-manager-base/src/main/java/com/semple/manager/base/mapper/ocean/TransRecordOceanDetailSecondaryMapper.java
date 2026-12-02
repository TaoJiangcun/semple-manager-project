package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.TransRecordOceanDetailSecondary;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author zengzhewen
 * @date 2025/8/12 09:39
 * @description: 巨量二代订单详情 mapper
 */
@Mapper
public interface TransRecordOceanDetailSecondaryMapper extends BaseMapper<TransRecordOceanDetailSecondary> {

    /**
     * 交易明细分页
     * @param page
     * @param queryTransRecordListReqVo
     * @return
     */
    @DataPermission(alias = "d",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryTransDetailRespVo> queryPage(Page<?> page, @Param("param") SupplementOceanPageReqVo queryTransRecordListReqVo);

}
