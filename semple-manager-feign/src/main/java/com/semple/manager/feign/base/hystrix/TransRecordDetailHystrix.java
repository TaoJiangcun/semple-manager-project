package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.feign.base.TransRecordDetailFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName TransRecordDetailHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 16:41
 * @Version 1.0
 */
@Component
public class TransRecordDetailHystrix implements TransRecordDetailFeginService {

    @Override
    public Result batchInsert(List<AddTransRecordDetailReqVo> list) {
        return Result.error();
    }
}
