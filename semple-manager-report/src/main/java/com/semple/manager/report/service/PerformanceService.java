package com.semple.manager.report.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.vo.resp.AcctCostRespVo;
import com.semple.manager.report.vo.resp.DataOverviewRespVo;
import com.semple.manager.report.vo.resp.FirstRechargeSubjectRespVo;
import com.semple.manager.report.vo.resp.NewAcctRespVo;
import com.semple.manager.report.vo.resp.NewSubjectRespVo;
import com.semple.manager.report.vo.resp.PerformDataOverviewRespVo;

import java.util.List;

public interface PerformanceService {


    /***
     * 数据概览
     * @param platformId
     * @param userId
     * @param periodType
     * @param corporateId
     * @return
     */
    List<DataOverviewRespVo> dataOverview(String platformId, String userId, String periodType, Long corporateId);




    /***
     * 账户消耗排名
     * @param platformId
     * @param acctType
     * @param periodType
     * @param pageNum
     * @param pageSize
     * @param corporateId
     * @return
     */
    Page<AcctCostRespVo> acctCostRank(String platformId, String acctType, String periodType, Integer pageNum, Integer pageSize, Long corporateId);



    /***
     * 首充主体排名
     * @param platformId
     * @param acctType
     * @param periodType
     * @param pageNum
     * @param pageSize
     * @param corporateId
     * @return
     */
    Page<FirstRechargeSubjectRespVo> firstRechargeSubjectRank(String platformId,String acctType, String periodType,Integer pageNum,Integer pageSize,Long corporateId);





    /***
     * 新开主体排名
     * @param platformId
     * @param periodType
     * @param pageNum
     * @param pageSize
     * @param corporateId
     * @return
     */
    Page<NewSubjectRespVo> newSubjectRank(String platformId,String periodType,Integer pageNum,Integer pageSize,Long corporateId);





    /***
     * 新开账户排名
     * @param platformId
     * @param acctType
     * @param periodType
     * @param pageNum
     * @param pageSize
     * @param corporateId
     * @return
     */
    Page<NewAcctRespVo> newAcctRank(String platformId,String acctType,String periodType,Integer pageNum,Integer pageSize,Long corporateId);




    String count(Long corporateId);




    String getSynTime(Long corporateId);

    void checkTableExists(String tableName);
}
