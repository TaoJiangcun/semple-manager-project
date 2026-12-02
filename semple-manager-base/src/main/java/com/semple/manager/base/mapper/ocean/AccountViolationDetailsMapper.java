package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AccountViolationDetails;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryPointsAccountInfoReqVo;
import com.semple.manager.base.vo.resp.PointsAccountInfo;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年06月13日 10:49
 * @description
 */
public interface AccountViolationDetailsMapper extends BaseMapper<AccountViolationDetails> {
    List<AccountViolationDetails> findByCorporateIdAndStatus(@Param("corporateId") Long corporateId, @Param("status") Integer status);

    @DataPermission(alias = "s1",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<PointsAccountInfo> queryPointsAccountInfo(Page<?> page, @Param("reqVo")QueryPointsAccountInfoReqVo reqVo);

    List<AccountViolationDetails> findList(@Param("corporateId") Long corporateId,@Param("advertiserIds") List<Long> advertiserIds, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    PointsAccountInfo getCountByAdvertiserId(@Param("corporateId") Long corporateId,@Param("advertiserId") Long advertiserId);

    @MapKey("illegalType")
    Map<Integer, Object> getSumByAdvertiserId(@Param("advertiserId") Long advertiserId);

    BigDecimal sumScoreByAdvertiserId(@Param("corporateId") Long corporateId,
                                      @Param("advertiserId") Long advertiserId,
                                      @Param("illegalType") Integer illegalType,
                                      @Param("startTime") Date startTime);
}
