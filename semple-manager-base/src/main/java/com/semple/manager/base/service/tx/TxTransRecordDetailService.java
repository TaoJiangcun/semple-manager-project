package com.semple.manager.base.service.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.tx.TxTransRecordDetail;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/12 09:39
 * @description: 腾讯转账交易明细记录
 */
public interface TxTransRecordDetailService extends IService<TxTransRecordDetail> {


    /**
     * 批量添加
     * @param list
     */
    void batchInser(List<AddTransRecordDetailReqVo> list);


    /**
     * 查询交易详细列表
     * @param reqVo
     * @return
     */
    @Deprecated
    Page<QueryTransDetailRespVo> queryList(QueryTransDetailReqVo reqVo);

    /**
     * 详情导出分页
     * @param reqVo
     * @return
     */
    Page<QueryTransDetailRespVo> queryPage(SupplementPageReqVo reqVo);


    /**
     * 获取交易记录对应返点记录
     * @param id
     * @return
     */
    List<GetTransRecordRebateRespVo> getRebate(String id);
}
