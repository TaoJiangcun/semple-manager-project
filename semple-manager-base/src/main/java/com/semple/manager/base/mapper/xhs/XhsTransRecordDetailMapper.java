package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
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
 * @date 2025/3/20 10:06
 * @description: 小红书转账交易明细 mapper
 */
@Mapper
public interface XhsTransRecordDetailMapper extends BaseMapper<XhsTransRecordDetail> {


    /**
     * 批量插入交易明细
     * @param list
     */
    void batchInsert(List<XhsTransRecordDetail> list);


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
     * 列表
     * @param queryTransDetailReqVo
     * @return
     */
    List<ExportTransDetailVo> queryAll(@Param("queryTransDetailReqVo") QueryTransDetailReqVo queryTransDetailReqVo);


    /**
     * 根据交易id 查询交易详细
     * @param id
     * @return
     */
    List<GetTransRecordRebateRespVo> getRebateInfo(@Param("id") String id);
}
