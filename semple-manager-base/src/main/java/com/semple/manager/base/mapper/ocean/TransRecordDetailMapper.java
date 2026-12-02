package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.TransRecordDetail;
import com.semple.manager.base.bean.vo.ExportTransDetailVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName TransRecordDetailMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/22 15:26
 * @Version 1.0
 */
@Repository
public interface TransRecordDetailMapper extends BaseMapper<TransRecordDetail> {



    /***
     * 批量插入交易明细
     * @author aofaming
     * @date 2024/8/27 10:06
       * @param list 
       
     */
    void  batchInsert(List<TransRecordDetail> list);
    
    
    
    /**
     * 查询列表
     * @author aofaming
     * @date 2024/9/2 15:07
       * @param page 
 * @param queryTransDetailReqVo 
       * @return Page<QueryTransDetailRespVo> 
     */
    List<QueryTransDetailRespVo> queryList(@Param("tranId") String tranId);



    /***
     *
     * @author aofaming
     * @date 2024/9/9 19:00
       * @param queryTransDetailReqVo
       * @return List<ExportTransDetailVo>
     */
    List<ExportTransDetailVo> queryAll(@Param("queryTransDetailReqVo") QueryTransDetailReqVo queryTransDetailReqVo);
    @DataPermission(alias = "d",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryTransDetailRespVo> queryPage(Page<?> page,@Param("queryTransRecordListReqVo") QueryTransRecordListReqVo queryTransRecordListReqVo);




    /***
     * 根据交易id 查询交易详细
     * @author aofaming
     * @date 2024/9/2 15:40

       * @return List<GetTransRecordRebateRespVo>
     */
    List<GetTransRecordRebateRespVo> getRebateInfo(@Param("id") String id);
}
