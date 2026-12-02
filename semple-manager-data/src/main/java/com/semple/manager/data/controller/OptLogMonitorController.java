package com.semple.manager.data.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.mapper.AdOptLogMonitorTaskMapper;
import com.semple.manager.data.service.AdOptLogMonitorTaskService;
import com.semple.manager.data.service.AdvAcctMonitorService;
import com.semple.manager.data.service.OptLogMonitorJobService;
import com.semple.manager.data.vo.req.AddAdvAcctReqVo;
import com.semple.manager.data.vo.req.AddMonitorTaskReqVo;
import com.semple.manager.data.vo.req.AddXhsAcctsReqVo;
import com.semple.manager.data.vo.req.QueryMonitorAcctListReqVo;
import com.semple.manager.data.vo.req.QueryMonitorTaskListReqVo;
import com.semple.manager.data.vo.resp.QueryMonitorTaskListRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;



@RestController
@RequestMapping("/optlog/monitor/")
public class OptLogMonitorController {



    @Autowired
    private OptLogMonitorJobService optLogMonitorJobService;


    @Autowired
    private AdOptLogMonitorTaskService adOptLogMonitorTaskService;


    @Autowired
    private AdvAcctMonitorService advAcctMonitorService;


    @GetMapping("/generateAdLog")
    public Result generateAdLog(@RequestParam("agentType") String agentType,@RequestParam("platform") String  platform) {
        optLogMonitorJobService.generateAdLog(platform,agentType,null, DataConstants.GENERATE_TYPE_AUTO,null,null,null);
        return Result.success();
    }


    @PostMapping("/addTask")
    public Result addTask(@RequestBody @Valid AddMonitorTaskReqVo reqVo) {
            optLogMonitorJobService.addTask(reqVo);
        return Result.success();
    }


    @PostMapping("/queryTaskList")
    public Result<Page<QueryMonitorTaskListRespVo>> queryTaskList(@RequestBody @Valid QueryMonitorTaskListReqVo reqVo) {
        return Result.success(adOptLogMonitorTaskService.queryList(reqVo));
    }



    @PostMapping("/queryAcctList")
    public Result<Page<AdvAcctMonitor>> queryAcctList(@RequestBody @Valid QueryMonitorAcctListReqVo reqVo) {
        return Result.success(advAcctMonitorService.queryList(reqVo));
    }


    @PostMapping("upload/excel")
    public Result<String> importExcel(@RequestParam("file") MultipartFile file){
        return Result.success(adOptLogMonitorTaskService.uploadImportExcel(file));
    }


    @GetMapping("import/excel")
    public Result uploadImportExcel(@RequestParam("fileName") String fileName,
                                    @RequestParam("agentType") String agentType,
                                    @RequestParam(value = "platform",required = false) String platform) {
       adOptLogMonitorTaskService.uploadImportExcel(fileName, agentType,platform);
        return Result.success();
    }


    @PostMapping("addAcct")
    public Result  addAcct(@RequestBody @Valid AddAdvAcctReqVo reqVo) {
        advAcctMonitorService.add(reqVo);
        return Result.success();
    }


    /***
     * 添加广告账户
     * @param reqVo
     * @return
     */
    @PostMapping("addXhsAcct")
    public Result addXhsAcct(@RequestBody AddXhsAcctsReqVo reqVo){
        advAcctMonitorService.addXhs(reqVo);
        return Result.success();
    }


    @GetMapping("/retry/{id}")
    public Result  retry(@PathVariable("id") Long id){
        adOptLogMonitorTaskService.retry(id);
        return Result.success();
    }


    @DeleteMapping("/batch/delete/{ids}")
    public Result batchDelete(@PathVariable("ids") String[] ids) {
        advAcctMonitorService.batchDelete(ids);
        return Result.success();
    }
}
