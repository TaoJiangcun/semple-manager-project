package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxRebateInfo;
import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.AddTxRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.TxRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.UpdateTxRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface TxRebateInfoService extends IService<TxRebateInfo> {
    /**
     * @author feilong
     * @description //新增返点单点信息
     * @date  2024/7/2 下午6:18
     * @param txRebateInfoReqVo
     * @return * @return {@link AddTxRebateInfoReqVo }
     **/
    TxRebateInfo insert(AddTxRebateInfoReqVo txRebateInfoReqVo);

    /**
     * @author feilong
     * @description //删除返点信息
     * @date  2024/7/3 下午2:29
     * @param id
     * @return * @return {@link boolean }
     **/
    Boolean delete(Long id, String userId);


    Long update(UpdateTxRebateInfoReqVo updateTxRebateInfoReqVo);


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
    Page<QueryTxRebateInfoRespVo> findPage(TxRebateInfoReqVo reqVo);

    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, String custId, String rePointId);


    /***
     * @author feilong
     * @description //获取可以跟新的返点列表
     * @date  2024/8/19 下午3:42
     * @param agentId
     * @param industryClassId
     * @param id 返点id
     * @param custId 客户id
     * @return * @return {@link List<RebateInfoRespVo> }
     **/
    List<QueryTxRebateInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, Long industryClassId,
                                            String id, String custId);

    /***
     * 根据广告账户id 获取返点
     * @author aofaming
     * @date 2024/8/23 15:34
     * @param advertiserId
     * @return GetRebateInfoRespVo
     */
    Map<String, QueryTxRebateInfoRespVo> queryRebateInfo(List<QueryRebateInfoReqVo> queryRebateInfoList);
}
