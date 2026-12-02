package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.WalletTransRecordDetail;
import com.semple.manager.base.vo.req.WalletTransRecordExportReqVo;
import com.semple.manager.base.vo.resp.WalletTransRecordDetailRespVo;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月11日 14:18
 * @description
 */
public interface WalletTransRecordDetailService extends IService<WalletTransRecordDetail> {
    List<WalletTransRecordDetailRespVo> findList(String tranId);

    Page<WalletTransRecordDetailRespVo> findPage(WalletTransRecordExportReqVo reqVo);
}
