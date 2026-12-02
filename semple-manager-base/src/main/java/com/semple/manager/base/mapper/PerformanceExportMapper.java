package com.semple.manager.base.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.req.PerformanceExportReqVo;
import com.semple.manager.report.vo.resp.AcctCostRespVo;
import com.semple.manager.report.vo.resp.FirstRechargeSubjectRespVo;
import com.semple.manager.report.vo.resp.NewAcctRespVo;
import com.semple.manager.report.vo.resp.NewSubjectRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author zengzhewen
 * @date 2026/1/28 10:39
 * @description: 业绩报表导出
 */
@Mapper
public interface PerformanceExportMapper {


    /**
     * 账户消耗排名
     * @param page
     * @param param
     * @return
     */
    Page<AcctCostRespVo> queryAcctCostRank(Page<?> page, @Param("param") PerformanceExportReqVo param);


    /**
     * 首充主体排名
     * @param page
     * @param param
     * @return
     */
    Page<FirstRechargeSubjectRespVo> queryFirstRechargeSubjectRank(Page<?> page, @Param("param") PerformanceExportReqVo param);


    /**
     * 新开主体排名
     * @param page
     * @param param
     * @return
     */
    Page<NewSubjectRespVo> queryNewSubjectRank(Page<?> page, @Param("param") PerformanceExportReqVo param);


    /**
     * 新开账户排名
     * @param page
     * @param param
     * @return
     */
    Page<NewAcctRespVo> queryNewAcctRank(Page<?> page, @Param("param") PerformanceExportReqVo param);


}
