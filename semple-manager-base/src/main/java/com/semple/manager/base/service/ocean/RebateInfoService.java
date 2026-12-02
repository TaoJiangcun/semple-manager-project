package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RebateInfo;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateInfoService
 * @date 2024/7/2
 * @description 返点信息服务
 */
public interface RebateInfoService extends IService<RebateInfo> {

    /**
     * @author feilong
     * @description //新增返点单点信息
     * @date  2024/7/2 下午6:18
     * @param rebateInfo
     * @return * @return {@link RebateInfoRespVo }
     **/
    RebateInfo insert(AddRebateInfoReqVo rebateInfo);

    /**
     * @author feilong
     * @description //删除返点信息
     * @date  2024/7/3 下午2:29
     * @param id
     * @return * @return {@link boolean }
     **/
    Boolean delete(Long id, String userId);



    Long update(UpdateRebateInfoReqVo updateRebateInfoReqVo);

    /***
     * @author feilong
     * @description //根据id修改待生效返点为生效
     * @date  2024/8/21 下午4:48
     * @param id
     * @return * @return {@link Boolean }
     **/
    Boolean updateEffectiveStatusById(Long id);


    /***
     * @author feilong
     * @description //获取返点关联的广告账户
     * @date  2024/8/19 下午3:07
     * @param id  返点信息记录id
     * @return * @return {@link List<Long> }
     **/
    List<Long> findDeleteRebateLinkAdvertiser(Long id);

    /**
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Page<RebateInfoRespVo> }
     * @author feilong
     * @description // 翻页获取返点信息
     * @date 2024/7/4 下午2:11
     **/
    Page<RebateInfoRespVo> findAll(QueryRebateInforReqVo reqVo);

    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId,Long custId,String rePointId);


    /***
     * @author feilong
     * @description //获取可以跟新的返点列表
     * @date  2024/8/19 下午3:42
     * @param agentId
     * @param acctTypeId
     * @param industryClassId
     * @param systemTagId
     * @param publicPolicy
     * @param privatePolicy
     * @param id 返点id
     * @param custId 客户id
     * @return * @return {@link List<RebateInfoRespVo> }
     **/
    List<RebateInfoRespVo> findUpdateRebate(Long corporateId,Long agentId, Long acctTypeId,Long acctTypeRuleId,
                                            Long industryClassId, Long systemTagId,
                                            BigDecimal publicPolicy,String publicPolicyWhere,
                                            BigDecimal privatePolicy,String privatePolicyWhere,
                                            String id, String custId);


    List<RebateInfoRespVo> findList(Wrapper<RebateInfo> wrapper);





    /***
     * 根据广告账户id 获取返点
     * @author aofaming
     * @date 2024/8/23 15:34
       * @param advertiserId
       * @return GetRebateInfoRespVo
     */
    Map<String,GetRebateInfoRespVo> queryRebateInfo(List<QueryRebateInfoReqVo> queryRebateInfoList);

    /**
     * 查询历史返点
     * @param param
     * @return
     */
    Page<QueryHistoryRebateInfoRespVo> queryHistoryRebateInfo(QueryHistoryRebateInfoExportReqVo param);


    RebateInfo getRebateInfoByAdvertiserInfo(Long agentId, Long custId, Long advertiserId, Long acctTypeId, Long acctTypeRuleId, Long industryClassId, Long systemTagId, Integer effectiveStatus);
}
