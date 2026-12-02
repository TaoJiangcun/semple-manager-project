package com.semple.manager.out.service.xhs;

import com.semple.manager.out.vo.resp.XhsIndustryInfoRespVo;

import java.util.List;

/**
   * @author feilong
   * @date 2025/8/29 14:22
   * @description 小红书开放平台工具服务
   */
public interface XhsToolService {

     /**
      * 获取小红书全部行业信息
      *
      * @param token
      * @param advertiserId
      * @return List<XhsIndustryInfoRespVo>
      */
    List<XhsIndustryInfoRespVo> getXhsIndustryInfos(String token, Long advertiserId);
}
