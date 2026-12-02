package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.ocean.LittleRedBookAcctApplyService;
import com.semple.manager.base.vo.req.AddLittleRedBookAcctApplyReqVo;
import com.semple.manager.base.vo.req.QueryLittleRedBookAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryLittleRedBookAcctApplyRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName LittleRedBookAcctApplyController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/1 17:33
 * @Version 1.0
 */
@RestController
@RequestMapping("/littleRedBook/acct/apply/")
@Slf4j
public class LittleRedBookAcctApplyController {


    @Autowired
    private LittleRedBookAcctApplyService littleRedBookAcctApplyService;



    /***
     * 添加开户申请
     * @author aofaming
     * @date 2024/7/1 17:37
       * @param reqVo 
       * @return Result<Integer> 
     */
    @PostMapping("add")
    public Result<Integer> add(@RequestBody AddLittleRedBookAcctApplyReqVo reqVo){
        return Result.success(littleRedBookAcctApplyService.add(reqVo));
    }

    /***
     * 删除开户申请
     * @author aofaming
     * @date 2024/7/1 17:40
       * @param id 
       * @return Result<Integer> 
     */
    @GetMapping("deleteById/{id}")
    public Result<Integer> deleteById(@PathVariable("id") Long id){
        return Result.success(littleRedBookAcctApplyService.deleteById(id));
    }


    /***
     * 分页查询列表
     * @author aofaming
     * @date 2024/7/1 17:43
       * @param queryLittleRedBookAcctApplyReqVo
       * @return Result<Page<QueryLittleRedBookAcctApplyRespVo>> 
     */
    @PostMapping("queryList")
    public Result<Page<QueryLittleRedBookAcctApplyRespVo>> queryList(@RequestBody QueryLittleRedBookAcctApplyReqVo queryLittleRedBookAcctApplyReqVo){
        return Result.success(littleRedBookAcctApplyService.queryList(queryLittleRedBookAcctApplyReqVo));
    }
    
}
