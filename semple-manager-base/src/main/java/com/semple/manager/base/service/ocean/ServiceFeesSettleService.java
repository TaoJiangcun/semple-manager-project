package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.AddServiceSettleReqVo;
import com.semple.manager.base.vo.req.QuerySettleListReqVo;
import com.semple.manager.base.vo.req.UpdateServiceSettleReqVo;
import com.semple.manager.base.vo.resp.SettleListRespVo;
import com.semple.manager.base.vo.resp.SettlePageTitleSumRespVo;

public interface ServiceFeesSettleService {


    /***
     * 新增
     * @param reqVo
     * @return
     */
    boolean  add(AddServiceSettleReqVo reqVo);


    /***
     * 更新
     * @param reqVo
     * @return
     */
    boolean update(UpdateServiceSettleReqVo reqVo);


    /***
     * 查询列表
     * @param reqVo
     * @return
     */
    Page<SettleListRespVo> queryList(QuerySettleListReqVo reqVo);

     /**
       * @param reqVo:
       * @return: SettlePageTitleCountRespVo
       * @author feilong
       * @date 2026-03-26 16:44:08
       * @description 代运营结算-结算列表数据统计
       */
    SettlePageTitleSumRespVo queryPageTitleCount(QuerySettleListReqVo reqVo);

    SettleListRespVo queryById(String id);


    /***
     * 删除
     * @param id
     * @return
     */
    Integer deleteById(String id);


    /***
     * 提交审批
     * @param id
     * @return
     */
    boolean submitApproval(String id,Long corporateId);


    /****
     * 审批
     * @param id
     * @param approvalStatus
     * @param corporateId
     */
    void  approval(String id,String approvalStatus,Long corporateId);
}
