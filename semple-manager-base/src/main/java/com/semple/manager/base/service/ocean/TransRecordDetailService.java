package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;

import java.util.List;

/**
 * @ClassName TransRecordDetailService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 10:08
 * @Version 1.0
 */
public interface TransRecordDetailService {




    
    /***
     * 批量添加
     * @author aofaming
     * @date 2024/8/27 10:22
       * @param reqVo 
       
     */
    void batchInser(List<AddTransRecordDetailReqVo> list);





    /***
     * 查询交易详细列表
     * @author aofaming
     * @date 2024/9/2 15:10
       * @param reqVo
       * @return Page<QueryTransDetailRespVo>
     */
    List<QueryTransDetailRespVo> queryList(String tranId);




    String  exportData(QueryTransDetailReqVo reqVo);

    Page<QueryTransDetailRespVo> queryPage(QueryTransRecordListReqVo reqVo);


    /***
     * 获取交易记录对应返点记录
     * @author aofaming
     * @date 2024/9/2 15:42
       * @param id
       * @return List<GetTransRecordRebateRespVo>
     */
    List<GetTransRecordRebateRespVo> getRebate(String id);
}
