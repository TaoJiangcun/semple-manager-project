package com.semple.manager.hotmaterialderive.service;

import com.semple.manager.hotmaterialderive.resp.vo.QueryAdvAllRespVo;

import java.util.List;

public interface HotMaterialAdvertiserService {


    /****
     * 同步代理商广告账户信息
     */
    void synAgentAdvertiser(Long corporateId);



    void synAdvertiserMaterial(Long corporateId);

    List<QueryAdvAllRespVo> queryAll(Long agentId);



    void deleteAdvertiserMaterial(String advertiserId,String materialId,Long corporateId);


    void addAdvertiserMaterial(String advertiserId,String materialId);
}
