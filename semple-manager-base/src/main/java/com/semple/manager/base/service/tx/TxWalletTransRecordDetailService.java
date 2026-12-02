package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxWalletTransRecordDetail;
import com.semple.manager.base.vo.req.tx.TxWalletSupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import com.semple.manager.base.vo.resp.WalletTransRecordDetailRespVo;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月11日 14:18
 * @description
 */
public interface TxWalletTransRecordDetailService extends IService<TxWalletTransRecordDetail> {



    List<WalletTransRecordDetailRespVo> findList(String tranId);
    /**
     * 详情分页（导出用）
     * @param reqVo
     * @return
     */
    Page<QueryTransDetailRespVo> queryPage(TxWalletSupplementOceanPageReqVo reqVo);

}
