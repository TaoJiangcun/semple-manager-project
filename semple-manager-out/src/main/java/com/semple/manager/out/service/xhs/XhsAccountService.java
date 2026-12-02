package com.semple.manager.out.service.xhs;

import com.semple.manager.out.vo.resp.XhsAdOrderInfoRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountPageRespVo;
import com.semple.manager.out.vo.resp.XhsSubAccountRespVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年09月01日 16:52
 * @description  小红书账户服务
 */
public interface XhsAccountService {
     /**
       * @author feilong
       * @date 2025/9/1 17:30
      * @param token
      * @param userId 代理商主账号ID
      * @param page 第几页
      * @param pageSize 每页数量
      * @param virtualSellerId 子账户ID
      * @param createTimeStart 子账户开户开始时间	时间戳ms
      * @param createTimeEnd 子账户开户结束时间	时间戳ms
      * @return null
       * @description
       */
     XhsSubAccountPageRespVo queryXhsSubAccount(String token, String userId, Integer page, Integer pageSize, String virtualSellerId, Long createTimeStart, Long createTimeEnd);

     List<XhsAdOrderInfoRespVo> queryXhsAdOrderInfo(String token, Long advertiserId,String startTime, String endTime, Integer page, Integer pageSize);

     /**
      * 批量查询小红书子账号指定日期的资金流水消耗。
      *
      * @param token 小红书 token
      * @param userId 代理商主账号ID
      * @param virtualSellerIds 子账号ID列表
      * @param startTime 开始日期
      * @param endTime 结束日期
      * @param page 页码
      * @param pageSize 每页数量
      * @param dateKey 日期口径
      * @param walletTypeList 钱包类型
      * @param tradeTypeList 交易类型
      * @return 子账号ID与消耗金额的映射
      */
     Map<String, BigDecimal> queryTransactionRecord(String token, String userId, List<String> virtualSellerIds, String startTime, String endTime, Integer page, Integer pageSize, Integer dateKey, List<Integer> walletTypeList, List<Integer> tradeTypeList);
}
