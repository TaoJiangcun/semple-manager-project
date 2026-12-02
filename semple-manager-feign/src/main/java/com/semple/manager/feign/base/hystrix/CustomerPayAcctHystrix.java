package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.req.QueryBySubjectNamesReqVo;
import com.semple.manager.base.vo.resp.GetPayAcctRespVo;
import com.semple.manager.feign.base.CustomerPayAcctFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;


@Component
public class CustomerPayAcctHystrix implements CustomerPayAcctFeginService {


    @Override
    public Result<Map<String, GetPayAcctRespVo>> queryBySubjectNames(QueryBySubjectNamesReqVo reqVo) {
        return Result.error();
    }
}
