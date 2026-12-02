package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.CorporateRespVo;
import com.semple.manager.feign.base.CorporateFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className CorporateHystrix
 * @date 2024/7/18
 * @description TODO
 */
@Component
public class CorporateHystrix implements CorporateFeignService {
    @Override
    public Result<List<CorporateRespVo>> find() {
        return Result.error();
    }
}
