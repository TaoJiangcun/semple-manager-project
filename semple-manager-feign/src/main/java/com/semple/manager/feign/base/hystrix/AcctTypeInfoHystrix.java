package com.semple.manager.feign.base.hystrix;


import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.feign.base.AcctTypeInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AcctTypeInfoHystrix implements AcctTypeInfoFeginService {


    @Override
    public Result<List<AcctTypeInfoRespVo>> queryByIds(List<Long> ids) {
        return Result.error();
    }
}
