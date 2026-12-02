package com.semple.manager.base.mapper.tx;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.tx.TxTransRecordDetail;
import com.semple.manager.base.bean.vo.ExportTransDetailVo;
import com.semple.manager.base.bean.xhs.XhsTransRecordDetail;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/12 09:39
 * @description: 腾讯转账交易明细 mapper
 */
@Mapper
public interface TxTransRecordDetailMapper extends BaseMapper<TxTransRecordDetail> {


    /**
     * 批量插入交易明细
     * @param list
     */
    void batchInsert(List<TxTransRecordDetail> list);

    /**
     * 查询列表
     * @param page
     * @param queryTransDetailReqVo
     * @return
     */
    @DataPermission(alias = "d", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryTransDetailRespVo> queryList(Page<QueryTransDetailReqVo> page, @Param("queryTransDetailReqVo") QueryTransDetailReqVo queryTransDetailReqVo);

    @DataPermission(alias = "d", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryTransDetailRespVo> queryPage(Page<QueryTransDetailReqVo> page, @Param("supplementPageReqVo") SupplementPageReqVo supplementPageReqVo);

    /**
     * 根据交易id 查询交易详细
     * @param id
     * @return
     */
    List<GetTransRecordRebateRespVo> getRebateInfo(@Param("id") String id);
}
