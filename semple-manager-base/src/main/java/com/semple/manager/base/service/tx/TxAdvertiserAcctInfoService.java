package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctInfo;
import com.semple.manager.base.bean.vo.ImportTxAdvertiserAcctRecordVo;
import com.semple.manager.base.vo.req.QueryBatchAdvAcctReqVo;
import com.semple.manager.base.vo.req.tx.AddTxAdvAcctReqVo;
import com.semple.manager.base.vo.req.tx.TxQueryBatchAdvAcctReqVo;
import com.semple.manager.base.vo.req.tx.TxUpdateBatchAdvAcctInfoReqVo;
import com.semple.manager.base.vo.req.tx.UpdateTxAdvAcctReqVo;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAdvAcctRespVo;
import com.semple.manager.base.vo.resp.QueryTxAdvAcctRespVo;
import com.semple.manager.base.vo.resp.tx.TxBatchUpdateSelectRespVo;

import java.util.List;
import java.util.Map;

public interface TxAdvertiserAcctInfoService extends IService<TxAdvertiserAcctInfo> {

    /****
     * 新增广告账户
     * @author feilong
     * @date 2024/6/28 17:00
     * @param advReqVo
     * @param userId
     * @return Boolean
     */
    Boolean addAdvAcct(AddTxAdvAcctReqVo advReqVo, String userId, Long corporateId);


     /**
       * @author feilong
       * @date 2025/8/12 16:02
      * @param id
      * @param userId
      * @return Boolean
       * @description
       */
    Boolean delAdvertiserAcctInfo(Long id, String userId);

    /***
     * 根据id更新广告账户
     * @author aofaming
     * @date 2024/7/2 17:37
     * @param reqVo
     * @return Integer
     */
    Boolean updateById(UpdateTxAdvAcctReqVo reqVo,String userId);


    Page<QueryTxAdvAcctRespVo> findPage(Long corporateId, String custId, String advertiserName, Integer pageIndex, Integer pageSize);

    Page<TxBatchUpdateSelectRespVo> queryAdvList(Long corporateId, TxQueryBatchAdvAcctReqVo reqVo);

    void importExcel(String createUser, Long corporateId, String fileName);


    void doImportExcel(List<ImportTxAdvertiserAcctRecordVo> importTxAdvertiserAcctRecordVos,String createUser, Long corporateId, String fileName);


    /***
     * 通过广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/8/22 17:55
     * @param advertiserId
     * @return GetAdvertiserInfoRespVo
     */
    Map<String, GetAdvertiserInfoRespVo> queryByAdvId(List<Long> advertiserIds, Long corporateId, int tranType);

    /**
     * 广告账户下拉框列表
     * @param custId
     * @param agentId
     * @return
     */
    List<TxAdvertiserAcctInfo> querySelectList(String custId, Long agentId);

    boolean batchUpdateAdvAcct(Long corporateId,String userId, TxUpdateBatchAdvAcctInfoReqVo reqVo);

    java.util.List<String> findExistingAccountIds(java.util.List<String> advertiserIds, Long corporateId);
}
