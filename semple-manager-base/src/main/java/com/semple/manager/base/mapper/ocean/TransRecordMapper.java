package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.TransRecord;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QueryRechargeListRespVo;
import com.semple.manager.base.vo.resp.QueryTransRecordRespVo;
import com.semple.manager.base.vo.resp.ocean.CustMinDateRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @ClassName TransRecordMapper
 * @Description 交易记录
 * @Author aofaming
 * @Date 2024/8/22 15:24
 * @Version 1.0
 */
@Repository
public interface TransRecordMapper extends BaseMapper<TransRecord> {


    /***
     * 根据广告账户id查询充值交易记录
     * @author aofaming
     * @date 2024/5/22 19:13
     * @param tranInAdvId
     * @return List<PlatformTransferBean>
     */
    List<GetAdvRechargeRespVo> queryByAdvId(@Param("tranInAdvId") Long tranInAdvId, @Param("agentId") Long agentId);


    /***
     * 
     * @author aofaming
     * @date 2024/9/2 13:31
       * @param page 
 * @param queryTransRecordListReqVo
       * @return Page<QueryTransRecordRespVo> 
     */
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryTransRecordRespVo> queryList(Page<QueryTransRecordListReqVo> page, @Param("queryTransRecordListReqVo") QueryTransRecordListReqVo queryTransRecordListReqVo);



    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<ExportTransRecordVo> queryAll(@Param("queryTransRecordListReqVo") QueryTransRecordListReqVo queryTransRecordListReqVo);



    List<QueryRechargeListRespVo> queryRechargeList(@Param("advertiserId") Long advertiserId,
                                                    @Param("custId") String custId,
                                                    @Param("customerReserveId") String customerReserveId);



    List<GetAdvRechargeRespVo> getRefundAmount(@Param("ids") List<Long> ids);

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
