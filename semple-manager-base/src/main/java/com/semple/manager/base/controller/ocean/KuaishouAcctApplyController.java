package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.ocean.KuaishouAcctApplyService;
import com.semple.manager.base.vo.req.AddKuaishouAcctApplyReqVo;
import com.semple.manager.base.vo.req.QueryKuaishouAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryKuaishouAcctApplyRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName KuaishouAcctApplyController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/1 17:44
 * @Version 1.0
 */

@RestController
@RequestMapping("/kuaishou/acct/apply/")
@Slf4j
public class KuaishouAcctApplyController {


    @Autowired
    private KuaishouAcctApplyService kuaishouAcctApplyService;



    /***
     * 添加开户申请
     * @author aofaming
     * @date 2024/7/1 17:48
       * @param reqVo 
       * @return Result<Integer> 
     */
    @PostMapping("add")
    public Result<Integer> add(@RequestBody AddKuaishouAcctApplyReqVo reqVo){
        return Result.success(kuaishouAcctApplyService.add(reqVo));
    }


    /***
     * 删除开户申请
     * @author aofaming
     * @date 2024/7/1 17:49
       * @param id 
       * @return Result<Integer> 
     */
    @GetMapping("deleteById/{id}")
    public Result<Integer> deleteById(@PathVariable("id") Long id){
        return Result.success(kuaishouAcctApplyService.deleteById(id));
    }

    /***
     * 分页查询列表
     * @author aofaming
     * @date 2024/7/1 17:58
       * @param queryKuaishouAcctApplyReqVo 
       * @return Result<Page<QueryKuaishouAcctApplyRespVo>> 
     */
    @PostMapping("queryList")
    public Result<Page<QueryKuaishouAcctApplyRespVo>> queryList(@RequestBody QueryKuaishouAcctApplyReqVo queryKuaishouAcctApplyReqVo){
        return Result.success(kuaishouAcctApplyService.queryList(queryKuaishouAcctApplyReqVo));
    }

}
