package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RebateSecondInfo;
import com.semple.manager.base.vo.req.AddRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.UpdateRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName RebateSecondInfoService
 * @Author feilong
 * @Date 2026/4/28 11:09
 * @Description
 */
public interface RebateSecondInfoService extends IService<RebateSecondInfo> {

    /**
     * @Param addRebateSecondInfoReqVo
     * @Return com.semple.manager.base.bean.ocean.RebateSecondInfo
     * @Author feilong
     * @Date 2026/4/30 16:15
     * @Description 添加返点审批通过后调用
     */
    RebateSecondInfo insert(AddRebateSecondInfoReqVo addRebateSecondInfoReqVo);

    /**
     * @author feilong
     * @description //删除返点信息
     * @date  2024/7/3 下午2:29
     * @param id
     * @return * @return {@link boolean }
     **/
    Boolean delete(Long id, String userId);


    /**
     * @Param updateRebateSecondInfoReqVo
     * @Return java.lang.Long
     * @Author feilong
     * @Date 2026/4/30 16:17
     * @Description 更新返点审批通过后调用
     */
    Long update(UpdateRebateSecondInfoReqVo updateRebateSecondInfoReqVo);

    /***
     * @author feilong
     * @description //根据id修改待生效返点为生效
     * @date  2024/8/21 下午4:48
     * @param id
     * @return * @return {@link Boolean }
     **/
    Boolean updateEffectiveStatusById(Long id);


    /**
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Page <RebateInfoRespVo> }
     * @author feilong
     * @description // 翻页获取返点信息
     * @date 2024/7/4 下午2:11
     **/
    Page<RebateSecondInfoRespVo> findAll(Integer pageIndex, Integer pageSize,Long corporateId, Long agentId, String id,String effectiveStatus);

    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long agentId, Long rePointId);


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
     * @return * @return {@link List<RebateSecondInfoRespVo> }
     **/
    List<RebateSecondInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, Long acctTypeId, Long acctTypeRuleId,
                                            Long industryClassId, Long systemTagId,
                                            BigDecimal publicPolicy, String publicPolicyWhere,
                                            BigDecimal privatePolicy, String privatePolicyWhere,
                                            String id);


    List<RebateSecondInfoRespVo> findList(List<Long> ids);



}
