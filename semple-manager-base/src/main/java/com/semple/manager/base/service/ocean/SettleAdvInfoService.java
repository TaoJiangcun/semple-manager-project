package com.semple.manager.base.service.ocean;

import com.semple.manager.base.vo.resp.SettleAdvInfoRespVo;

import java.util.List;
import java.util.Map;

public interface SettleAdvInfoService {


    List<SettleAdvInfoRespVo> queryList(String id);


    /***
     * 导入账户信息
     * @param filePath
     * @param calculateType
     * @param corporateId
     */
    Map<String,Object> importExcel(String filePath, String calculateType, String custId,Long corporateId, String userId);


    /****
     * 删除账户信息
     * @param id
     * @return
     */
    Integer delete(String id);
}
