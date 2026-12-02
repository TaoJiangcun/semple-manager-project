package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxRebateInfo;
import com.semple.manager.base.bean.tx.TxRebateSecondInfo;
import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.tx.*;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;

import java.util.List;
import java.util.Map;

/**
 * @ClassName TxRebateSecondInfoService
 * @Author feilong
 * @Date 2026/4/28 13:49
 * @Description
 */
public interface TxRebateSecondInfoService extends IService<TxRebateSecondInfo> {
    /**
     * @author feilong
     * @description //新增返点单点信息
     * @date  2024/7/2 下午6:18
     * @param addTxRebateSecondInfoReqVo
     * @return * @return {@link TxRebateSecondInfo }
     **/
    TxRebateSecondInfo insert(AddTxRebateSecondInfoReqVo addTxRebateSecondInfoReqVo);

    /**
     * @author feilong
     * @description //删除返点信息
     * @date  2024/7/3 下午2:29
     * @param id
     * @return * @return {@link boolean }
     **/
    Boolean delete(Long id, String userId);


    Long update(UpdateTxRebateSecondInfoReqVo updateTxRebateSecondInfoReqVo);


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
     * @return * @return {@link Page < RebateInfoRespVo > }
     * @author feilong
     * @description // 翻页获取返点信息
     * @date 2024/7/4 下午2:11
     **/
    Page<QueryTxRebateSecondInfoRespVo> findPage(TxRebateSecondInfoReqVo reqVo);

    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, Long agentId, String rePointId);


    /***
     * @author feilong
     * @description //获取可以跟新的返点列表
     * @date  2024/8/19 下午3:42
     * @param agentId
     * @param industryClassId
     * @param id 返点id
     * @param custId 客户id
     * @return * @return {@link List< QueryTxRebateSecondInfoRespVo > }
     **/
    List<QueryTxRebateSecondInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, Long industryClassId,
                                                   String id);

    /***
     * 根据广告账户id 获取返点
     * @author aofaming
     * @date 2024/8/23 15:34
     * @return GetRebateInfoRespVo
     */
    Map<String, QueryTxRebateSecondInfoRespVo> queryRebateInfo(List<QueryRebateSecondInfoReqVo> queryRebateSecondInfoReqVos);
}
