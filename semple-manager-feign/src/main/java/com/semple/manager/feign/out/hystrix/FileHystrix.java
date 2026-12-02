package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.FileFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * packageName com.semple.manager.feign.out.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className FileHystrix
 * @date 2024/8/5
 * @description TODO
 */
@Component
public class FileHystrix implements FileFeignService {
    @Override
    public Result<String> uploadFile(MultipartFile file) {
        return Result.error();
    }
}
