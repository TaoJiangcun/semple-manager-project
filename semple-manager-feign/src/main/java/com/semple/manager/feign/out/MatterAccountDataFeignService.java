package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.MatterAccountDataHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName: MatterAccountDataFeignService
 * @Description:
 * @Author: qinjing
 * @Date:2024/3/22 18:50
 * @Version: 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "MatterAccountDataFeignService",fallback = MatterAccountDataHystrix.class,path = "/api")
public interface MatterAccountDataFeignService {


    /***
     * @description 最后三个月的数据查询
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/matter/material.do")
    Result material();

    /***
     * @description 删除前三个月表第一天的数据
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/matter/advertiser.do")
    Result advertiser();

    /***
     * @description 插入每天每小时的数据
     * @author qinjing
     * @date 2024/3/22 16:48
     */
    @GetMapping("/out/matter/materDesigner.do")
    Result materDesigner();

    /***
     * @description 更新素材标签表
     * @author qinjing
     * @date 2024/3/26 14:29
     * @param
     * @returen
     */
    @GetMapping("/out/matter/getAdMaterialAttributesList.do")
    Result getAdMaterialAttributesList();

    /***
     * @description 更新素材标签表
     * @author qinjing
     * @date 2024/3/26 14:29
     * @param
     * @returen
     */
    @GetMapping("/out/matter/getQuanChuanMaterialAttributesList.do")
    Result getQianChuanMaterialAttributesList();
}
