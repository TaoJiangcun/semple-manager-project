package com.semple.manager.report.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.annotation.PreAuthorize;
import com.semple.manager.report.service.PerformanceUserService;
import com.semple.manager.report.vo.AddPerformanceUserReqVo;
import com.semple.manager.report.vo.resp.GetUserRespVo;
import com.semple.manager.report.vo.resp.PerformanceUserRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 业绩报表-用户管理
 *
 * @author aofaming
 * @date 2020/05/07
 */
@RestController
@RequestMapping("/performance/user")
public class PerformanceUserController {



    @Autowired
    private PerformanceUserService businessUserService;


    /***
     * 新增
     * @param reqVo
     * @param corporateId
     * @return
     */
    @PostMapping("/add")
    public Result add(@RequestBody AddPerformanceUserReqVo reqVo, @RequestHeader Long corporateId){
        businessUserService.add(reqVo,corporateId);
        return Result.success();
    }


    /***
     * 查询列表
     * @param pageNum
     * @param pageSize
     * @param corporateId
     * @return
     */
    @GetMapping("/queryList")
    @PreAuthorize(prems = "performance:user")
    public Result<Page<PerformanceUserRespVo>> queryList(@RequestParam("pageNum") Integer pageNum,
                                                         @RequestParam("pageSize") Integer pageSize,
                                                         @RequestHeader("corporateId") Long corporateId){
        return Result.success(businessUserService.queryList(pageNum, pageSize, corporateId));
    }


    /***
     * 删除
     * @param id
     * @return
     */
    @DeleteMapping
    public Result<Integer> delete(@RequestParam("id") Long id){
        return Result.success(businessUserService.deleteById(id));
    }




    @GetMapping("/queryAll")
    public Result<List<GetUserRespVo>>  queryAll(@RequestHeader("corporateId") Long corporateId){
        return Result.success(businessUserService.queryAll(corporateId));
    }
}
