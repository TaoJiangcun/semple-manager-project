package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryAllAdvAcctReqVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsAdvertiserAcctInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhsAdvertiserAcctInfoMapper extends BaseMapper<XhsAdvertiserAcctInfo> {

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)
    Page<QueryXhsAdvertiserAcctInfoRespVo> findPage(Page<QueryXhsAdvertiserAcctInfoRespVo> page,
                                                    @Param("custId") String custId,
                                                    @Param("subAdvertiserName") String subAdvertiserName,
                                                    @Param("corporateId") Long corporateId);

    /**
     * 查询可以看到的广告账户id列表
     * @return
     */
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)
    List<String> querySubAdvertiserIds();
     /**
       * @author feilong
       * @date 2025/3/21 14:36
        * @param subAdvertiserIds
        * @return List<String>
       * @description 查询未录入的子账户id
       */
    List<String> findNotInAdAcctSubAdvertiserId(@Param("subAdvertiserIds") List<String> subAdvertiserIds,@Param("corporateId") Long corporateId);

     /**
       * @author feilong
       * @date 2025/3/21 15:39
       * @param subAdvertiserIds  子账户id列表
       * @param corporateId 公司id
       * @param custId 客户id
       * @return null
       * @description 查实传入的子账户列表中，不属于这个客户的子账户
       */
    List<String> findNotInAdvertiserAcctInfoIdByCustId(@Param("advertiserAcctInfoIds") List<Long> advertiserAcctInfoIds,
                                                       @Param("corporateId") Long corporateId,
                                                       @Param("custId") String custId);

    List<XhsAdvertiserAcctInfo> findBySubAdvertiserIds(@Param("subAdvertiserIds") List<String> subAdvertiserIds);

    QueryXhsAdvertiserAcctInfoRespVo findBySubAdvertiserId(@Param("subAdvertiserId") String subAdvertiserId);

    /**
     * 通过投放账户id 获取广告账户信息
     * @param campaignAccountIds
     * @return
     */
    List<GetXhsAdvertiserInfoRespVo> queryByCampaignAccountId(@Param("accountIds") List<String> accountIds);

    /**
     * 查询所有的广告账户
     * @param agents
     * @param custId
     * @return
     */
    List<QueryAllAdvAcctReqVo> queryAllAdv(@Param("agents") List<Long> agents, @Param("custId") String custId);

}
