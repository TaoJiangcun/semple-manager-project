package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxRebateInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author feilong
 * @date 2025年08月11日 16:00
 * @description
 */
public interface TxRebateInfoMapper extends BaseMapper<TxRebateInfo> {
    int countEffectiveStatus(@Param("agentId") Long agentId, @Param("industryClassId")Long industryClassId,
                             @Param("custId")String custId, @Param("effectiveStatusCodes")List<String> effectiveStatusCodes);

    List<QueryTxRebateInfoRespVo> findListByIds(@Param("ids") List<Long> ids);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<QueryTxRebateInfoRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId,  @Param("custId")String custId,
                                           @Param("agentId") Long agentId, @Param("industryClassId") Long industryClassId,
                                           @Param("effectiveStatus") String effectiveStatus, @Param("rePointId") String rePointId);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("corporateId") Long corporateId,
                                                                                @Param("custId")String custId,
                                                                                @Param("effectiveStatus") String effectiveStatus);
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<QueryTxRebateInfoRespVo> findUpdateRebate(@Param("corporateId") Long corporateId,
                                                   @Param("id") String id,
                                                   @Param("agentId") Long agentId,
                                                   @Param("custId")String custId,
                                                   @Param("industryClassId") Long industryClassId);

    QueryTxRebateInfoRespVo queryRebateInfo( @Param("agentId") Long agentId,
                                             @Param("custId")String custId,
                                             @Param("industryClassId") Long industryClassId);
    Integer countRelativeRebateByIndustryClassIdAndEffectiveStatus(@Param("industryClassId") Long industryClassId,@Param("effectiveStatus") List<String> effectiveStatus);
}
