package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddPlatformTransferDetailReqVo;
import com.semple.manager.feign.base.PlatformTransferDetailFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName PlatformTransferDetailHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 17:39
 * @Version 1.0
 */
@Component
public class PlatformTransferDetailHystrix implements PlatformTransferDetailFeginService {


    @Override
    public Result add(AddPlatformTransferDetailReqVo reqVo) {
        return Result.error();
    }

    @Override
    public Result batchInsert(List<AddPlatformTransferDetailReqVo> list) {
        return Result.error();
    }

    @Override
    public Result platformTransferDetailData() {
        return Result.error();
    }
}
