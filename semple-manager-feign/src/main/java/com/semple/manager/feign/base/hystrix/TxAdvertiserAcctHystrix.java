package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.feign.base.TxAdvertiserAcctFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class TxAdvertiserAcctHystrix implements TxAdvertiserAcctFeginService {

    @Override
    public Result<Map<String, GetAdvertiserInfoRespVo>> queryByAdvId(List<Long> advertiserIds, int tranType,Long corporateId) {
        return Result.error();
    }
    @Override
    public Result<List<String>> findExistingAccountIds(List<String> advertiserIds, Long corporateId) {
        return Result.error();
    }
}
