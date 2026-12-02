package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanAdMaterialApiHystrix;
import com.semple.manager.out.vo.resp.OceanAdImageMaterialRespVo;
import com.semple.manager.out.vo.resp.OceanAdVideoMaterialRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "oceanAdMaterialApiFeignService", fallback = OceanAdMaterialApiHystrix.class,path = "/api")
public interface OceanAdMaterialApiFeignService {
    @GetMapping("/out/ocean/ad/materialApi/getImageMaterial")
    Result<List<OceanAdImageMaterialRespVo>> getImageMaterial(@RequestParam("accessToken") String accessToken, @RequestParam("advertiserId") Long advertiserId, @RequestParam("materialIds") List<Long> materialIds);

    /**
     * @author feilong
     * @date 2025/6/11 15:58
     * @description 获取视频素材信息
     */
    @GetMapping("/out/ocean/ad/materialApi/getVideoMaterial")
    Result<List<OceanAdVideoMaterialRespVo>> getVideoMaterial(@RequestParam("accessToken") String accessToken, @RequestParam("advertiserId") Long advertiserId, @RequestParam("materialIds") List<Long> materialIds);

    }
