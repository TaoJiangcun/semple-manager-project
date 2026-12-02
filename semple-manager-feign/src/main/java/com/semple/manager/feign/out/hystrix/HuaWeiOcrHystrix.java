package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.HuaWeiOcrFeignService;
import com.semple.manager.out.vo.req.HuaWeiOrcReq;
import com.semple.manager.out.vo.resp.HuaWeiOcrInvoiceDateRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2026年01月21日 10:47
 * @description
 */
@Component
public class HuaWeiOcrHystrix implements HuaWeiOcrFeignService {
    @Override
    public Result<HuaWeiOcrInvoiceDateRespVo> invoiceDataExtraction(HuaWeiOrcReq req) {
        return Result.error();
    }
}
