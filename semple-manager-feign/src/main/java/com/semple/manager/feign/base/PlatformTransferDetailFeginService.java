package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddPlatformTransferDetailReqVo;
import com.semple.manager.feign.base.hystrix.PlatformTransferDetailHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @ClassName PlatformTransferDetailFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 17:38
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "platformTransferDetailFeginService", fallback = PlatformTransferDetailHystrix.class,path = "/api")
public interface PlatformTransferDetailFeginService {


    @PostMapping("/base/transfer/platform/detail/add.do")
    Result add(@RequestBody AddPlatformTransferDetailReqVo reqVo);


    @PostMapping("/base/transfer/platform/detail/batchInsert.do")
    public Result batchInsert(@RequestBody List<AddPlatformTransferDetailReqVo> list);

    @PostMapping("/base/transfer/platform/detail/platformTransferDetailData.do")
    public Result platformTransferDetailData();
}
