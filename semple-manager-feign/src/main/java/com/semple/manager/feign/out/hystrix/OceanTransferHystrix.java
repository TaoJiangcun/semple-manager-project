package com.semple.manager.feign.out.hystrix;


import com.semple.manager.feign.out.OceanTransferFeginService;
import com.semple.manager.out.vo.req.QueryCanTransferReqVo;
import com.semple.manager.out.vo.resp.QueryCanTransferResultRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OceanTransferHystrix implements OceanTransferFeginService {


    @Override
    public Result<List<QueryCanTransferResultRespVo>> queryCanTransferBlance(QueryCanTransferReqVo queryCanTransferReqVo) {
        return Result.error();
    }
}
