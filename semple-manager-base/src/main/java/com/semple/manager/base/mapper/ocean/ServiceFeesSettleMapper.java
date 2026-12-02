package com.semple.manager.base.mapper.ocean;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.ServiceFeesSettle;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QuerySettleListReqVo;
import com.semple.manager.base.vo.resp.SettleListRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

@Mapper
public interface ServiceFeesSettleMapper extends BaseMapper<ServiceFeesSettle> {





    @DataPermission(alias="s",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<SettleListRespVo> queryList(Page page,@Param("querySettleListReqVo") QuerySettleListReqVo reqVo);

    @DataPermission(alias="s",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal sumAmount(@Param("param") QuerySettleListReqVo param);

    Integer deleteById(String id);



    SettleListRespVo queryById(String  id);
}
