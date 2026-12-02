package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryAllAdvAcctReqVo;
import com.semple.manager.base.vo.req.tx.TxQueryBatchAdvAcctReqVo;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxAdvAcctRespVo;
import com.semple.manager.base.vo.resp.tx.TxBatchUpdateSelectRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author feilong
 * @date 2025年08月11日 15:57
 * @description
 */
public interface TxAdvertiserAcctInfoMapper extends BaseMapper<TxAdvertiserAcctInfo> {
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS, filter = "cust_id")
    Page<QueryTxAdvAcctRespVo> findPage(Page<?>page, @Param("corporateId")Long corporateId,
                                        @Param("custId") String custId, @Param("advertiserName") String advertiserName);

    Page<TxBatchUpdateSelectRespVo> batchUpdateSelect(Page<TxQueryBatchAdvAcctReqVo> page, @Param("corporateId") Long corporateId, @Param("txQueryBatchAdvAcctReqVo") TxQueryBatchAdvAcctReqVo txQueryBatchAdvAcctReqVo);

    List<QueryTxAdvAcctRespVo> queryList( @Param("custId")String custId, @Param("agentId")Long agentId, @Param("industryClassId")Long industryClassId);

    List<TxAdvertiserAcctInfo> queryAdvertiser(@Param("corporateId") Long corporateId, @Param("agentId") Long agentId, @Param("custId")String custId, @Param("ids") List<Long> ids);


    /**
     * 按广告账户 ID 和公司查询唯一腾讯广告账户。
     *
     * @param advertiserId 广告账户 ID
     * @param corporateId 公司 ID
     * @return 当前公司下的广告账户，不存在时返回空
     */
    TxAdvertiserAcctInfo selectByAdvertiserIdAndCorporateId(@Param("advertiserId") Long advertiserId,
                                                             @Param("corporateId") Long corporateId);

    /**
     * 按广告账户 ID 集合和公司批量查询腾讯广告账户。
     *
     * @param advertiserIds 广告账户 ID 集合
     * @param corporateId 公司 ID
     * @return 当前公司下的广告账户集合
     */
    List<TxAdvertiserAcctInfo> selectByAdvertiserIdsAndCorporateId(@Param("advertiserIds") List<String> advertiserIds,
                                                                     @Param("corporateId") Long corporateId);

    /**
     * 按广告账户 ID 集合和公司查询腾讯广告账户展示信息。
     *
     * @param advertiserIds 广告账户 ID 集合
     * @param corporateId 公司 ID
     * @return 当前公司下的广告账户展示信息
     */
    List<GetAdvertiserInfoRespVo> queryByAdvId(@Param("advertiserIds") List<Long> advertiserIds,
                                                @Param("corporateId") Long corporateId);

    Integer countByAdvertiserIdAndCorporateId(@Param("advertiserId") Long advertiserId,
                                              @Param("corporateId") Long corporateId);

    Integer countRelationAdvByIndustryClassId(@Param("industryClassId") Long industryClassId);

    /**
     * 查询所有的广告账户
     * @param agents
     * @param custId
     * @return
     */
    List<QueryAllAdvAcctReqVo> queryAllAdv(@Param("agents") List<Long> agents, @Param("custId") String custId);

    List<String> findExistingAccountIds(@Param("advertiserIds") List<String> advertiserIds, @Param("corporateId") Long corporateId);
}
