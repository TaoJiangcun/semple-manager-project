package com.semple.manager.hotmaterialderive.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.hotmaterialderive.req.vo.QueryMaterialReqVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryAllMaterialRespVo;
import com.semple.manager.hotmaterialderive.resp.vo.QueryMaterialRespVo;

import java.util.List;

public interface HotMaterialAdvertiserCostService {


    /****
     * 同步ad广告账户消耗数据
     */
    void synAdAdvertiserCost(Long corporateId);


    /****
     * 同步千川广告账户消耗数据
     * @param corporateId
     */
    void synQianchuanAdvertiserCost(Long corporateId);



    /****
     * 同步上传的ad广告账户视频素材消耗数据
     */
    void synUploadAdAdvertiserCost(Long corporateId);


    /****
     * 同步上传的千川广告账户视频素材消耗数据
     * @param corporateId
     */
    void synUploadQianchuanAdvertiserCost(Long corporateId);


    /***
     * 同步广告账户素材数据
     */
    void synAdAdvertiserMaterialData(Long corporateId);


    /***
     * 同步千川广告账户视频素材数据
     * @param corporateId
     */
    void synQianchuanAdvertiserMaterialData(Long corporateId);


    Page<QueryMaterialRespVo> queryMaterialByCost(QueryMaterialReqVo reqVo,Long corporateId);



    List<QueryAllMaterialRespVo> queryAllVideo(Long agentId,String advertiserId,Long corporateId);



    void synAllVideo(Long corporateId);
}
