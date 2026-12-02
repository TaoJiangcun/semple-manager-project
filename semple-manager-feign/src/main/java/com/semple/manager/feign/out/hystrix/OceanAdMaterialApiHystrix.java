package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanAdMaterialApiFeignService;
import com.semple.manager.out.vo.resp.OceanAdImageMaterialRespVo;
import com.semple.manager.out.vo.resp.OceanAdVideoMaterialRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author feilong
 * @date 2025年06月12日 18:23
 * @description
 */
@Component
public class OceanAdMaterialApiHystrix implements OceanAdMaterialApiFeignService {
    @Override
    public Result<List<OceanAdImageMaterialRespVo>> getImageMaterial(String accessToken, Long advertiserId, List<Long> materialIds) {
        return Result.error();
    }

    @Override
    public Result<List<OceanAdVideoMaterialRespVo>> getVideoMaterial(String accessToken, Long advertiserId, List<Long> materialIds) {
        return Result.error();
    }
}
