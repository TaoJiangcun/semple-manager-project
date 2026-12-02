package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxRebateSecondInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName TxRebateSecondInfoMapper
 * @Author feilong
 * @Date 2026/4/28 13:41
 * @Description
 */
public interface TxRebateSecondInfoMapper extends BaseMapper<TxRebateSecondInfo> {

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryTxRebateSecondInfoRespVo> findPage(Page<?> page, @Param("corporateId") Long corporateId,
                                                 @Param("agentId") Long agentId, @Param("industryClassId") Long industryClassId,
                                                 @Param("effectiveStatus") String effectiveStatus, @Param("rePointId") String rePointId);


    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("corporateId") Long corporateId,
                                                                                @Param("agentId")Long agentId,
                                                                                @Param("effectiveStatus") String effectiveStatus);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryTxRebateSecondInfoRespVo> findUpdateRebate(@Param("corporateId") Long corporateId,
                                                   @Param("id") String id,
                                                   @Param("agentId") Long agentId,
                                                   @Param("industryClassId") Long industryClassId);

    QueryTxRebateSecondInfoRespVo queryRebateInfo(@Param("agentId") Long agentId,
                                            @Param("industryClassId") Long industryClassId);


    int countEffectiveStatus(@Param("agentId") Long agentId, @Param("industryClassId")Long industryClassId,
                             @Param("effectiveStatusCodes")List<String> effectiveStatusCodes);

    List<QueryTxRebateSecondInfoRespVo> findListByIds(@Param("ids") List<Long> ids);
}
