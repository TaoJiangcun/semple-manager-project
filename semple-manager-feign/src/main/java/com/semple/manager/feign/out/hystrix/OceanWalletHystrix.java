package com.semple.manager.feign.out.hystrix;

import com.semple.manager.data.vo.req.QueryWalletInfoListReqVo;
import com.semple.manager.feign.out.OceanWalletFeigenService;
import com.semple.manager.out.vo.resp.OceanWalletAccountRelationRespVo;
import com.semple.manager.out.vo.resp.OceanWalletIdListRespVo;
import com.semple.manager.out.vo.resp.OceanWalletInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月04日 15:03
 * @description
 */
@Component
public class OceanWalletHystrix implements OceanWalletFeigenService{
    @Override
    public Result<OceanWalletIdListRespVo> getWalletIdList(String accessToken, String accountId, String accountType) {
        return Result.error();
    }

    @Override
    public Result<List<OceanWalletInfoRespVo>> getWalletInfoList(QueryWalletInfoListReqVo queryWalletInfoListReqVo) {
        return Result.error();
    }

    @Override
    public Result<List<OceanWalletAccountRelationRespVo>> getWalletAccountRelationList(String accessToken, String accountId, String accountType, Long walletId) {
        return Result.error();
    }

    @Override
    public Result<OceanWalletInfoRespVo> getMainWalletInfo(String accessToken, String accountId, String accountType, Long mainWalletId) {
        return Result.error();
    }
}
