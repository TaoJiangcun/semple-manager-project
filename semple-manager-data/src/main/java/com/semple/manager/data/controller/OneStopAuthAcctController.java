package com.semple.manager.data.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.service.OneStopAuthAcctService;
import com.semple.manager.data.vo.req.AddOneStopAuthAcctReqVo;
import com.semple.manager.data.vo.resp.OneStopAuthAcctRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/oneStopAuthAcct/")
public class OneStopAuthAcctController {


    @Autowired
    private OneStopAuthAcctService oneStopAuthAcctService;

    /***
     * 批量添加一站式账号
     * @param reqVo
     * @return
     */
    @PostMapping("add")
    public Result add(@RequestBody AddOneStopAuthAcctReqVo reqVo){
        oneStopAuthAcctService.add(reqVo);
        return Result.success();
    }


    /***
     * 查询列表
     * @param pageIndex
     * @param pageSize
     * @param platform
     * @return
     */
    @GetMapping("queryList")
    Result<Page<OneStopAuthAcctRespVo>> queryList(@RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
                                                  @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize,
                                                  @RequestParam(value = "platform") String  platform){
        return Result.success(oneStopAuthAcctService.queryList(pageIndex,pageSize,platform));
    }


    /***
     * 删除
     * @param id
     * @return
     */
    @DeleteMapping("{id}")
    public Result delete(@PathVariable Long id){
        oneStopAuthAcctService.deleteById(id);
        return Result.success();
    }
}
