package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.feign.base.hystrix.TransRecordDetailHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @ClassName TransRecordDetailFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 11:33
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "transRecordDetailFeginService", fallback = TransRecordDetailHystrix.class,path = "/api")
public interface TransRecordDetailFeginService {




    /***
     * 批量
     * @author aofaming
     * @date 2024/8/27 11:40
       * @param list 
       * @return Result 
     */
    @PostMapping("/base/trans/detail/batchInsert")
    Result batchInsert(@RequestBody List<AddTransRecordDetailReqVo> list);
}
