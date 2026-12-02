package com.semple.manager.out.service.xhs;

import com.semple.manager.base.vo.req.xhs.XhsBalanceDayFeignReqVo;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/1/5 13:42
 * @description:
 */
public interface XhsBalanceDayAccountService {

    /**
     * 同步小红书账户余额数据
     * @param paramList
     * @return
     */
    void syncData(List<XhsBalanceDayFeignReqVo> paramList);
}
