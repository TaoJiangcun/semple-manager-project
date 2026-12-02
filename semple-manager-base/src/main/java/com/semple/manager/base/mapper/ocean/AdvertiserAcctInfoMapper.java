package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.AdvertiserAcctInfo;
import com.semple.manager.base.bean.vo.ExportAdvertiserAcctInfoVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryAdvAcctReqVo;
import com.semple.manager.base.vo.req.QueryAllAdvAcctReqVo;
import com.semple.manager.base.vo.req.QueryBatchAdvAcctReqVo;
import com.semple.manager.base.vo.resp.AdvAcctRespVo;
import com.semple.manager.base.vo.resp.AdvertiserAcctTypeRespVO;
import com.semple.manager.base.vo.resp.AdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.GetAdvAcctRespVo;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.PointsAccountInfo;
import com.semple.manager.base.vo.resp.QueryAdvAcctRespVo;
import com.semple.manager.base.vo.resp.ocean.CustMinDateRespVo;
import com.semple.manager.base.vo.resp.ocean.MaterialDashboardAdvertiserAcctInfoRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @ClassName AdvertiserAcctInfoMapper
 * @Description 广告账户mappser
 * @Author aofaming
 * @Date 2024/6/28 16:53
 * @Version 1.0
 */
@Repository
public interface AdvertiserAcctInfoMapper  extends BaseMapper<AdvertiserAcctInfo> {


    /***
     * 查询所有的广告账户
     * @author aofaming
     * @date 2024/6/28 17:38
       
       * @return List<QueryAllAdvAcctVo> 
     */
    List<QueryAllAdvAcctReqVo> queryAllAdv(@Param("platformId") String platformId, @Param("agents") List<Long> agents, @Param("custId") String custId);


    /***
     * 查询列表
     * @author aofaming
     * @date 2024/7/2 16:20
     * @param page
     * @param queryAdvAcctReqVo
     * @return Page<QueryAdvAcctRespVo>
     */
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)
    Page<QueryAdvAcctRespVo> queryList(Page<QueryAdvAcctReqVo> page,@Param("queryAdvAcctReqVo") QueryAdvAcctReqVo queryAdvAcctReqVo);

    Page<QueryAdvAcctRespVo> queryAdvList(Page<QueryBatchAdvAcctReqVo> page, @Param("corporateId") Long corporateId, @Param("queryBatchAdvAcctReqVo") QueryBatchAdvAcctReqVo queryBatchAdvAcctReqVo);

    List<AdvertiserAcctInfo> queryAdvertiser(@Param("corporateId") Long corporateId,@Param("agentId") Long agentId, @Param("custId")String custId, @Param("ids") List<Long> ids);

    PointsAccountInfo queryPointsAccountInfoByAdvertiserIdAndCorporateId(@Param("advertiserId") Long advertiserId,@Param("corporateId") Long corporateId);

    /**
     * 导出列表
     * @param queryWrapper
     * @return
     */
    @DataPermission(alias = "cust",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<ExportAdvertiserAcctInfoVo> exportAdvAcct(@Param("ew") Wrapper<AdvertiserAcctInfo> queryWrapper);

    @DataPermission(alias = "ad",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryAdvAcctRespVo> acctQuery(Page<?> page, @Param(Constants.WRAPPER) QueryWrapper<AdvertiserAcctInfo> queryWrapper);


    /***
     * 查询广告账户是否存在
     * @author aofaming
     * @date 2024/8/16 10:49
       * @param ids 
       * @return int 
     */
    int queryAdvCount(@Param("ids") List<Long> ids, @Param("corporateId") Long corporateId);


    /***
     * 分页获取开户申请的广告账户
     * @author aofaming
     * @date 2024/8/16 15:06
       * @param applyId 
       * @return Page<GetAdvAcctRespVo> 
     */
    Page<GetAdvAcctRespVo> queryApplyAdv(Page page,@Param("applyId") Long applyId);


    /****
     * 批量添加广告账户
     * @author aofaming
     * @date 2024/8/17 14:28
       * @param list 
       
     */
    void batchInsert(List<AdvertiserAcctInfo> list);


    /***
     * 通过广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/8/22 17:53
       * @param advertiserId 
       * @return GetAdvertiserInfoRespVo 
     */
    List<GetAdvertiserInfoRespVo> queryByAdvId(@Param("advertiserIds") List<Long> advertiserIds,@Param("corporateId") Long corporateId);

    AdvertiserInfoRespVo queryByAdvertiserId(@Param("advertiserId") Long advertiserId, @Param("corporateId") Long corporateId);

    List<GetAdvertiserInfoRespVo> queryByRebateInfo(@Param("rebateId") Long rebateId, @Param("custId") Long custId, @Param("agentId") Long agentId,@Param("acctTypeId") Long acctTypeId,@Param("systemTagId") Long systemTagId);

    /***
     * @author feilong
     * @description //获取删除返点关联的广告账户id
     * @date  2024/9/7 下午3:22
     * @param id
     * @return * @return {@link List<Long> }
     **/
    List<Long> findDeleteRebateLinkAdvertiser(@Param("id") Long id);

    List<AdvertiserAcctInfo> findAdvertiserInfosByAgentIdAndacctTypeClassId(@Param("agentId") Long agentId, @Param("acctTypeClassId") Long acctTypeClassId);

    int delAdvertiserAcctInfo(@Param("id") Long id);

     /**
       * @author feilong
       * @date 2025/12/22 16:51
      * @param advertiserId
      * @param corporateId
      * @return AdvertiserAcctInfo
       * @description 根据公司id和广告账户id查询广告账户信息
       */
    AdvertiserAcctInfo queryByAdvertiserIdAndCorporateId(@Param("advertiserId") Long advertiserId,@Param("corporateId") Long corporateId);

    /**
     * @author feilong
     * @date 2025/12/22 16:51
     * @param advertiserIds
     * @param corporateId
     * @return AdvertiserAcctInfo
     * @description 根据公司id和广告账户id列表查询广告账户信息
     */
    List<AdvertiserAcctInfo> queryListByAdvertiserIdAndCorporateId(@Param("advertiserIds") List<Long> advertiserIds,@Param("corporateId") Long corporateId);


    /**
     * 统计代理商一代广告账户分类
     * @return
     */
    List<AdvertiserAcctTypeRespVO> queryAcctTypeInfoByAgentId();

    /**
     * 根据账户类型和类型id获取对应广告账户列表
     * @param agentId
     * @param acctTypeClassId
     * @param acctId
     * @return
     */
    List<AdvertiserAcctInfo> queryListByAcctTypeInfo(@Param("agentId") Long agentId, @Param("acctTypeClassId") Long acctTypeClassId, @Param("acctId") Long acctId);

    /**
     * 查询可以看到的广告账户id列表
     * @return
     */
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<Long> queryAdvertiserIds();



    List<AdvAcctRespVo> queryAdvAcct(@Param("acctTypeId") Long acctTypeId,@Param("systemTagId") Long systemTagId,@Param("agentId") Long agentId ,@Param("filterParam") String filterParam,@Param("custId") String custId);



    List<AdvAcctRespVo> queryCustAcct(@Param("acctTypeId") Long acctTypeId,
                                      @Param("systemTagId") Long systemTagId,
                                      @Param("agentId") Long agentId ,
                                      @Param("filterParam") String filterParam,
                                      @Param("custId") String custId,
                                      @Param("tags")List<String> tags);

    /**
     * id详情
     * @return
     */
    QueryAdvAcctRespVo queryById(@Param("advertiserId") Long advertiserId,@Param("corporateId") Long corporateId);



    /**
     * 通过广告账户主体查询广告账户信息
     * @param advertiserSubject
     * @param advertiserId
     * @param corporateId
     * @return
     */
    List<AdvertiserAcctInfo> queryByAdvSub(@Param("advertiserSubject") String advertiserSubject,@Param("advertiserId") Long advertiserId,@Param("corporateId") Long corporateId);




    int updateAcct(AdvertiserAcctInfo advertiserAcctInfo);



    void batchUpdate(@Param("list") List<AdvertiserAcctInfo>  list);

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



    List<QueryAllAdvAcctReqVo> queryAdvByCustResponsId(@Param("userId") String userId,
                                                       @Param("acctTypeId") Long acctTypeId,
                                                       @Param("advertiserId") String advertiserId);

    Page<MaterialDashboardAdvertiserAcctInfoRespVo> queryAdvertiserByCorporateIdAndAgentType(Page<?> page,
                                                                                             @Param("corporateId") Long corporateId,
                                                                                             @Param("agentType") Long agentType);
    List<String> findExistingAccountIds(@Param("advertiserIds") List<String> advertiserIds, @Param("corporateId") Long corporateId);
}
