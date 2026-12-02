package com.semple.manager.common.service.ocean.ad;

import com.semple.manager.out.vo.resp.OceanAdRiskPromotionListRespVo;
import com.semple.manager.out.vo.resp.OceanAdScoreTotalRespVo;
import com.semple.manager.out.vo.resp.OceanAdToolsIndustryRespVo;
import com.semple.manager.out.vo.resp.OceanScoreViolationEventRespVo;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.common.service.ocean.ad
 *
 * @author feilong
 * @version JDK 8
 * @interface OceanToolsService
 * @date 2024/7/24
 * @description 巨量广告工具服务类
 */
public interface OceanToolsService {
    Map<String, List<OceanAdToolsIndustryRespVo>> getIndustryList(String accessToken);

     /**
       * @author feilong
       * @date 2025/6/10 13:58
      * @param advertiserId 广告主id
      * @param businessLine 业务线 AD QIANCHUAN
      * @return List<OceanAdScoreTotalRespVo>
       * @description
       */
    List<OceanAdScoreTotalRespVo> getScoreTotalList(String accessToken, Long advertiserId, String businessLine, String year);

    List<OceanScoreViolationEventRespVo> getScoreViolationEvent(String accessToken, Long advertiserId, String businessLine, String startDate, String endDate);

     /**
       * @author feilong
       * @date 2025/6/12 11:42
      * @param agentId 代理商账户id
      * @param materialIds 素材
      * @param businessLine 业务线
      * @param startDate 开始时间
      * @param endDate 结束时间
      * @return null
       * @description
       */
    List<OceanAdRiskPromotionListRespVo> getRiskPromotionList(String accessToken,Long agentId, List<Long> materialIds, String businessLine,
                                                              String startDate,String endDate);


}
