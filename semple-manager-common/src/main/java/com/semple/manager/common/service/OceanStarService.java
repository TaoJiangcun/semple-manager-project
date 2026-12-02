package com.semple.manager.common.service;

import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;

import java.util.List;

public interface OceanStarService {


    GetAdvAcctInfoRespVo getAccountInfo(String accessToken, Long starId);



    List<GetAdvAcctInfoRespVo> getAccountInfo(String accessToken, List<Long> advertiserId, Long corporateId, String openUserId,
                                              String groupName, String custName, TransferTypeEnum typeEnum, int retry);
}
