package com.semple.manager.base.mapper.xhs;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsRebateInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhsRebateInfoMapper extends BaseMapper<XhsRebateInfo> {

    // 获取传入的广告账户id集合中, 待生效和生效中的子账户id集合
    List<String> findsubAdvertiserIdByPendingEefectiveAndInEefective(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);

    List<String> findsubAdvertiserIdByPendingEefective(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);

    List<String> findNotInRebateInfoByAdvertiserAcctInfoIds(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds);

    List<QueryXhsRebateInfoRespVo> findInList(@Param(Constants.WRAPPER) QueryWrapper<XhsRebateInfo> queryWrapper);

    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("corporateId") Long corporateId,
                                                                                @Param("custId") Long custId,
                                                                                @Param("rePointId") String rePointId);

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryXhsRebateInfoRespVo> findPage(Page<QueryXhsRebateInfoRespVo> page,
                                            @Param("corporateId") Long corporateId,
                                            @Param("custId") String custId,
                                            @Param("id") Long id,
                                            @Param("subAdvertiser") String subAdvertiser,
                                            @Param("effectiveStatus") String effectiveStatus);

    List<QueryXhsRebateInfoRespVo> findList(@Param("corporateId") Long corporateId,
                                           @Param("custId") String custId,
                                           @Param("subAdvertiserIds") List<String> subAdvertiserIds);

    Page<QueryHistoryRebateInfoRespVo> queryHistoryRebateInfo(Page<?> page, @Param("param") QueryHistoryRebateInfoExportReqVo param);
}
