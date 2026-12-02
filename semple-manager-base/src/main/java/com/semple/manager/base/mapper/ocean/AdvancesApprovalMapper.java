package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AdvancesApproval;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryAdvancesInfoPageReqVo;
import com.semple.manager.base.vo.resp.QueryAdvancesApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoDataDetailRespVo;
import com.semple.manager.base.vo.resp.QueryAdvancesInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * @author longfei
 * @classname AdvancesApprovalMapper
 * @date 2024-10-12 14:30
 * @description 垫款审批mapper
 */
public interface AdvancesApprovalMapper extends BaseMapper<AdvancesApproval> {

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<QueryAdvancesApprovalRespVo> findAdvancesApprovalPage(IPage<?> page, @Param(Constants.WRAPPER)Wrapper<AdvancesApproval> queryWrapper);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)
    Page<QueryAdvancesInfoRespVo> findAdvancesInfoPage(IPage<?> page, @Param(Constants.WRAPPER)Wrapper<AdvancesApproval> queryWrapper);

    // 获取申请垫款总金额
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)
    BigDecimal queryAdvancesAmount(@Param("param") QueryAdvancesInfoPageReqVo param);
    // 获取垫款已用总金额
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)
    BigDecimal queryAdvancesUsedAmount(@Param("param") QueryAdvancesInfoPageReqVo param,@Param("isUnlimited") boolean isUnlimited);
    QueryAdvancesApprovalRespVo findByCustId(String custId);
    // 获取垫款明细列表的数据明细列表
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)
    Page<QueryAdvancesInfoDataDetailRespVo> queryAdvancesInfoDataDetailPage(Page<?> page, @Param("param") QueryAdvancesInfoPageReqVo param);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    BigDecimal findSumTotalUsedAmount();
}
