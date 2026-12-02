package com.semple.manager.hotmaterialderive.service;

import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserCost;
import com.semple.manager.hotmaterialderive.bean.HotMaterialAdvertiserMaterial;
import com.semple.manager.hotmaterialderive.bean.HotMaterialDeriveTaskVideo;
import com.semple.manager.hotmaterialderive.bean.HotMaterialUploadVideoCost;
import org.json.JSONArray;

import java.util.List;
import java.util.Map;

public interface OceanQianchuanService {



    Map<String, String> getAccountInfo(Long agentId, List<Long> advertiserIds, int retry);




    void getMaterialReport(Long agentId, String startDate, String endDate, Long advertiserId, List<HotMaterialAdvertiserCost> reportDataList,int page,int retry);



    void getUploadMaterialReport(Long agentId, String startDate, String endDate, Long advertiserId,List<Long> materialIds, List<HotMaterialUploadVideoCost> reportDataList, int page, int retry);


    /***
     * 获取全域数据
     * @param accessToken
     * @param startTime
     * @param endTime
     * @param advertiserId
     * @param filterMap
     * @param reportDataList
     * @param page
     * @param retry
     */
    void getUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId,
                               List<Map<String,Object>> filterMap,List<HotMaterialAdvertiserCost> reportDataList, int page, int retry);


    /****
     * 获取商品维度的全域数据
     * @param accessToken
     * @param startTime
     * @param endTime
     * @param advertiserId
     */
    void getProductUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId, List<HotMaterialAdvertiserCost> reportDataList, int page, int retry);




    /***
     * 获取全域数据
     * @param accessToken
     * @param startTime
     * @param endTime
     * @param advertiserId
     * @param filterMap
     * @param reportDataList
     * @param page
     * @param retry
     */
    void getUploadUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId,
                               List<Map<String,Object>> filterMap,List<HotMaterialUploadVideoCost> reportDataList, int page, int retry);


    /****
     * 获取商品维度的全域数据
     * @param accessToken
     * @param startTime
     * @param endTime
     * @param advertiserId
     */
    void getUploadProductUniPromotionReport(Long agentId, String startTime, String endTime, Long advertiserId,List<Map<String, Object>> filterMap,
                                            List<HotMaterialUploadVideoCost> reportDataList, int page, int retry);
    /***
     * 获取视频素材
     * @param accessToken
     * @param advertiserId
     * @param materialId
     * @param videoIds
     * @param retryCount
     * @return
     */
    void getVideoDetail(String accessToken, Long advertiserId, List<String> videoIds, List<HotMaterialDeriveTaskVideo> list, int page, int retryCount);



    void getVideoDetail(Long advertiserId,String advertiserName, List<Long> materialIds,List<HotMaterialUploadVideoCost> list,
                        Long corporateId,String acctType,String createBy,Long agentId, Long acctTypeId,int page, int retryCount);



    void getAdvMaterial(Long agentId, Long advertiserId, List<HotMaterialAdvertiserMaterial> materialAdvertisers, int page, int retryCount);


    /****
     * 可投全域推广抖音号列表
     * @param accessToken
     * @param advertiserId
     * @param filterMap
     * @param awemeIds
     * @param page
     * @param retryCount
     */
    void getUniAwemeAuthorize(Long agentId, Long advertiserId,Map<String,Object> filterMap,List<Long> awemeIds, int page, int retryCount);



    void getAdvMaterialDetail(Long agentId, Long advertiserId,List<Long> materialIds, List<HotMaterialAdvertiserCost> materialAdvertisers, int page, int retryCount);
}
