package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsRebateInfo;
import com.semple.manager.base.bean.xhs.XhsRebateSecondInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName XhsRebateSecondInfoMapper
 * @Author feilong
 * @Date 2026/4/28 11:56
 * @Description
 */
public interface XhsRebateSecondInfoMapper extends BaseMapper<XhsRebateSecondInfo> {

    List<String> findsubAdvertiserIdByPendingEefectiveAndInEefective(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);


    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("corporateId") Long corporateId,
                                                                                @Param("agentId") Long agentId,
                                                                                @Param("rePointId") String rePointId);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryXhsRebateSecondInfoRespVo> findPage(Page<QueryXhsRebateInfoRespVo> page,
                                                  @Param("corporateId") Long corporateId,
                                                  @Param("agentId") Long agentId,
                                                  @Param("id") Long id,
                                                  @Param("subAdvertiser") String subAdvertiser,
                                                  @Param("effectiveStatus") String effectiveStatus);


    List<QueryXhsRebateSecondInfoRespVo> findList(@Param("corporateId") Long corporateId,
                                            @Param("agentId") Long agentId,
                                            @Param("subAdvertiserIds") List<String> subAdvertiserIds);

    List<QueryXhsRebateSecondInfoRespVo> findInList(@Param("rebateInfoIds") List<Long> rebateInfoIds);

    List<String> findsubAdvertiserIdByPendingEefective(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);

    List<String> findNotInRebateInfoByAdvertiserAcctInfoIds(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);



}
