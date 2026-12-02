package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.CustPayRecordScreenshot;
import com.semple.manager.base.bean.ocean.CustomerPrivatePayRecord;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryCustPrivPayRecordReqVo;
import com.semple.manager.base.vo.resp.CustPriPayRecordPageRespVo;
import com.semple.manager.base.vo.resp.PrivatePayRecordStatisticsRespVo;
import com.semple.manager.base.vo.resp.QueryCustPriPayRecordRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName CustomerPrivatePayRecordMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/24 19:07
 * @Version 1.0
 */
@Repository
public interface CustomerPrivatePayRecordMapper extends BaseMapper<CustomerPrivatePayRecord> {


    /***
     * 批量添加打款截图记录
     * @author aofaming
     * @date 2024/10/25 15:17
       * @param list 
       
     */
    void batchInsertScreenshot(List<CustPayRecordScreenshot> list);


    /***
     * 分页查询对私打款记录
     * @author aofaming
     * @date 2024/10/25 16:28
       * @param page 
 * @param queryCustPrivPayRecordReqVo 
       * @return Page<QueryCustPriPayRecordRespVo> 
     */
    @DataPermission(alias = "p",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryCustPriPayRecordRespVo> queryList(Page<QueryCustPrivPayRecordReqVo> page,@Param("param") QueryCustPrivPayRecordReqVo queryCustPrivPayRecordReqVo);



    List<CustomerPrivatePayRecord> queryPayRecord(Map<String,Object> paramMap);

    /**
     * 认领打款-对私-金额统计
     * @param reqVo
     * @return
     */
    @DataPermission(alias = "p",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    PrivatePayRecordStatisticsRespVo amountStatistics(@Param("param") QueryCustPrivPayRecordReqVo reqVo);

    /**
     * 对私打款分页
     * @param reqVo
     * @return
     */
    @DataPermission(alias = "p",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<CustPriPayRecordPageRespVo> pageList(Page<CustPriPayRecordPageRespVo> page, @Param("param") QueryCustPrivPayRecordReqVo reqVo);

    /**
     * 对私打款页面-金额统计
     * @param reqVo
     * @return
     */
    @DataPermission(alias = "p",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    BigDecimal amountStatisticsTwo(@Param("param") QueryCustPrivPayRecordReqVo reqVo);

    /**
     * 根据公司id和审核状态查询订单数量
     * @param corporateId
     * @param approvalStatus
     * @return
     */
    Long queryByCorporateIdAndApprovalStatus(@Param("corporateId") Long corporateId, @Param("approvalStatus") Integer approvalStatus);
}
