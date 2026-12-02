package com.semple.manager.common.service;

import com.semple.manager.out.vo.resp.OceanAdAcctPublicInfoRespVo;

/**
 * @author longfei
 * @classname OceanADAcctInfoService
 * @date 2024-09-26 15:42
 * @description 巨量广告账户信息service
 */
public interface OceanAdAcctInfoService {

    /**
     * @param acctClassTypeName 账户分类类型名称
     * @param corporateId 公司ID
     * @param userId 一站式授权,授权人ID
     * @author longfei
     * @date 2024-09-26 16:33:58
     * @description 获取巨量广告主公开信息
     */
    OceanAdAcctPublicInfoRespVo getOneOceanAdAcctPublicInfo(String acctClassTypeName, Long corporateId, String userId, Long advertiserId);
}
