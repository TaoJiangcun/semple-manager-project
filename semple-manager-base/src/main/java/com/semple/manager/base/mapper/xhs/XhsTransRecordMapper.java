package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.bean.xhs.XhsTransRecord;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QueryTransRecordRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/20 10:06
 * @description: 小红书转账交易记录 mapper
 */
@Mapper
public interface XhsTransRecordMapper extends BaseMapper<XhsTransRecord> {


    /**
     * 根据广告账户id查询充值交易记录
     * @param tranInAdvId
     * @return
     */
    List<GetAdvRechargeRespVo> queryByAdvId(@Param("tranInAdvId") String tranInAdvId);


    /**
     * 分页
     * @param page
     * @param queryTransRecordListReqVo
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryTransRecordRespVo> queryList(Page<QueryTransRecordListReqVo> page, @Param("queryTransRecordListReqVo") QueryTransRecordListReqVo queryTransRecordListReqVo);


    /**
     * 列表
     * @param queryTransRecordListReqVo
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    List<ExportTransRecordVo> queryAll(@Param("queryTransRecordListReqVo") QueryTransRecordListReqVo queryTransRecordListReqVo);

    /**
     * 订单补录分页
     * @param param
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(Page<EnterXhsOrderTransferRecordRespVo> page, @Param("param") SupplementPageReqVo param);
}
