package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.TransRecordOceanSecondary;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.ocean.CustMinDateRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/12 09:39
 * @description: 巨量二代订单 mapper
 */
@Mapper
public interface TransRecordOceanSecondaryMapper extends BaseMapper<TransRecordOceanSecondary> {


    /**
     * 根据广告账户id查询充值交易记录
     * 查询所有未退订单第1条的资金账户的交易记录（之前是查询所有订单第1条的资金账户的交易记录）
     * @param tranInAdvId
     * @return
     */
    List<GetAdvRechargeRespVo> queryByAdvId(@Param("tranInAdvId") String tranInAdvId, @Param("agentId") Long agentId);


    /**
     * 订单补录分页
     * @param param
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(Page<EnterXhsOrderTransferRecordRespVo> page, @Param("param") SupplementOceanPageReqVo param);


    /**
     * 查询客户最早创建广告账户日期
     * @param custId
     * @return
     */
    Date queryMinBuildTimeByCust(@Param("custId") String custId);

    /**
     * 批量查询客户最早创建广告账户日期
     * @param custIds
     * @return
     */
    List<CustMinDateRespVo> queryMinBuildTimeByCustList(@Param("custIds") List<String> custIds);
}
