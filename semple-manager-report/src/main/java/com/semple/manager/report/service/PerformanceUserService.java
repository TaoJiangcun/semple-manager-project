package com.semple.manager.report.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.vo.AddPerformanceUserReqVo;
import com.semple.manager.report.vo.resp.GetUserRespVo;
import com.semple.manager.report.vo.resp.PerformanceUserRespVo;

import java.util.List;

public interface PerformanceUserService {



    void add(AddPerformanceUserReqVo reqVo, Long corporateId);


    /***
     * 查询列表
     * @param pageNum
     * @param pageSize
     * @param corporateId
     * @return
     */
    Page<PerformanceUserRespVo> queryList(Integer pageNum, Integer pageSize, Long corporateId);




    Integer deleteById(Long id);




    List<GetUserRespVo>  queryAll(Long corporateId);
}
