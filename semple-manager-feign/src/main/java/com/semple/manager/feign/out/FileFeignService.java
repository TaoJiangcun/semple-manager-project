package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.FileHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @interface FileFeignService
 * @date 2024/8/5
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "fileFeignService", fallback = FileHystrix.class,path = "/api")
public interface FileFeignService {
    @PostMapping("/out/file/upload.do")
    Result<String> uploadFile( @RequestParam(value = "file") MultipartFile file);
}
