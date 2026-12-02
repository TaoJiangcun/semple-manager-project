package com.semple.manager.out.service;

import com.semple.manager.out.vo.resp.OceanAdImageMaterialRespVo;
import com.semple.manager.out.vo.resp.OceanAdVideoMaterialRespVo;

import java.util.List;

/**
   * @author feilong
   * @date 2025/6/10 16:36
   * @description 巨量广告素材接口
   */
public interface OceanQianChuanMaterialApiService {
  /**
    * @author feilong
    * @date 2025/6/10 17:19
    * @param advertiserId 广告主ID
    * @param materialIds 素材id列表
    * @return null
    * @description 获取图片素材
    */
   List<OceanAdImageMaterialRespVo> getImageMaterial(String accessToken, Long advertiserId, List<Long> materialIds);

    /**
     * @author feilong
     * @date 2025/6/10 17:19
     * @param advertiserId 广告主ID
     * @param materialIds 素材id列表
     * @return null
     * @description 获取视频素材
     */
    List<OceanAdVideoMaterialRespVo> getVideoMaterial(String accessToken, Long advertiserId, List<Long> materialIds);
}
