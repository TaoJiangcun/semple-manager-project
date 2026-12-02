package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.SysDeptFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * packageName com.semple.manager.feign.base.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className SysDeptFenginHystrix
 * @date 2024/7/12
 * @description TODO
 */
@Component
public class SysDeptFeignHystrix implements SysDeptFeignService {
    @Override
    public Result<String> insert(Map<String, Object> body) {
        return Result.error();
    }

    @Override
    public Result<String> update(Map<String, Object> body) {
        return Result.error();
    }
}
