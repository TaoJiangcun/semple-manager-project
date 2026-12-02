package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsTransRecordDetail;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/20 10:20
 * @description: 小红书转账交易明细记录
 */
public interface XhsTransRecordDetailService extends IService<XhsTransRecordDetail> {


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
    Page<QueryTransDetailRespVo> queryList(QueryTransDetailReqVo reqVo);

    Page<QueryTransDetailRespVo> queryPage(SupplementPageReqVo reqVo);


    /**
     * 导出数据
     * @param reqVo
     * @return
     */
    String exportData(QueryTransDetailReqVo reqVo);


    /**
     * 获取交易记录对应返点记录
     * @param id
     * @return
     */
    List<GetTransRecordRebateRespVo> getRebate(String id);
}
