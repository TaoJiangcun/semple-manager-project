package com.semple.manager.out.controller.ocean;

import com.semple.manager.out.service.OceanQianChuanMaterialApiService;
import com.semple.manager.out.vo.resp.OceanAdImageMaterialRespVo;
import com.semple.manager.out.vo.resp.OceanAdVideoMaterialRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author feilong
 * @date 2025年06月11日 15:56
 * @description
 */
@RestController
@RequestMapping("/ocean/qc/materialApi")
public class OceanQianChuanMaterialApiController {
    @Autowired
    private OceanQianChuanMaterialApiService oceanQianChuanMaterialApiService;

     /**
       * @author feilong
       * @date 2025/6/11 15:58
       * @description 获取图片素材信息
       */
    @GetMapping("/getImageMaterial")
    public Result<List<OceanAdImageMaterialRespVo>> getImageMaterial(@RequestParam String accessToken, @RequestParam Long advertiserId, @RequestParam List<Long> materialIds){
        return Result.success(oceanQianChuanMaterialApiService.getImageMaterial(accessToken, advertiserId, materialIds));
    }

     /**
       * @author feilong
       * @date 2025/6/11 15:58
       * @description 获取视频素材信息
       */
    @GetMapping("/getVideoMaterial")
    public Result<List<OceanAdVideoMaterialRespVo>> getVideoMaterial(@RequestParam String accessToken, @RequestParam Long advertiserId, @RequestParam List<Long> materialIds){
        return Result.success(oceanQianChuanMaterialApiService.getVideoMaterial(accessToken, advertiserId, materialIds));
    }
}
