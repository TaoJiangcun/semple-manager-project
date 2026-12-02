package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.RebateInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateInfoMapper
 * @date 2024/7/2
 * @description 返点信息mapper
 */
public interface RebateInfoMapper extends BaseMapper<RebateInfo> {

    

    /***
     * @author feilong
     * @description //分页获取返点信息
     * @date  2024/9/7 下午1:41
     * @param page
     * @param wrapper
     * @return * @return {@link IPage<RebateInfoRespVo> }
     **/
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    IPage<RebateInfoRespVo> findRebateInfoPage(IPage<RebateInfo> page, @Param("ew")Wrapper<RebateInfo> wrapper);

    List<RebateInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<RebateInfo> wrapper);



    /***
     * @author feilong
     * @description //返点信息分组统计
     * @date  2024/9/7 上午11:51
     * @param queryWrapper
     * @return * @return {@link List<QueryRebateEffectiveStatusCountRespVo> }
     **/
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("ew") Wrapper<RebateInfo> wrapper);


    /***
     * 获取返点
     * @author aofaming
     * @date 2024/8/29 11:14
       * @param map
       * @return GetRebateInfoRespVo
     */
    GetRebateInfoRespVo queryRebateInfo(QueryRebateInfoReqVo queryRebateInfoReqVo);

    RebateInfo getRebateInfoByAdvertiserInfo(@Param("agentId") Long agentId, @Param("custId") Long custId, @Param("advertiserId") Long advertiserId, @Param("acctTypeId") Long acctTypeId, @Param("acctTypeRuleId") Long acctTypeRuleId, @Param("industryClassId") Long industryClassId, @Param("systemTagId") Long systemTagId, @Param("effectiveStatus") String effectiveStatus);


    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<RebateInfoRespVo> getUpdateRebate(@Param(Constants.WRAPPER) Wrapper<RebateInfo> wrapper);

}
