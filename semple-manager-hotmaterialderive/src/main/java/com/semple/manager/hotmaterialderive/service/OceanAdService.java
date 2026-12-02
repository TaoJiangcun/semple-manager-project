package com.semple.manager.hotmaterialderive.service;

import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiser;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserCost;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserMaterial;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTaskVideo;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import com.semple.manager.hotmaterialderive.bean.vo.AdvReportDataVo;
import org.json.JSONArray;

import java.util.List;
import java.util.Map;

public interface OceanAdService {




    Map<String, String> getAccountInfo(Long agentId, List<Long> advertiserIds,int retry);


    /***
     *
     * @param accessToken
     * @param advertiserId
     * @param retry
     */
    void  getReport(Long agentId, Long advertiserId,int page, int retry,String startTime,String endTime,List<HotMaterialAdvertiserCost> reportDataList);


    void  getUploadReport(Long agentId, Long advertiserId,int page, int retry,String startTime,String endTime,List<HotMaterialUploadVideoCost> reportDataList,List<Map<String, Object>> filtersMap);




    /***
     *  巨量广告获取视频素材信息
     * @param accessToken
     * @param advertiserId
     * @param materialId
     * @param videoIds
     */
    void getVideoDetail(String accessToken, Long advertiserId, List<String> videoIds, List<HotMaterialDeriveTaskVideo> list,int page, int retryCount);


    void getVideoDetail(Long advertiserId,String advertiserName, List<Long> materialIds,List<HotMaterialUploadVideoCost> list,
                        Long corporateId,String acctType,String createBy,Long agentId,Long acctTypeId, int page, int retryCount);
    void getAdvMaterial(Long agentId, Long advertiserId, List<HotMaterialAdvertiserMaterial> materialAdvertisers, int page, int retryCount);


    void getAdvMaterialDetail(Long agentId, Long advertiserId,List<Long> materialIds, List<HotMaterialAdvertiserCost> materialAdvertisers, int page, int retryCount);
}
