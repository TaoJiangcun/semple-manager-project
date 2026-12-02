package com.semple.manager.data.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdvAcct;
import com.semple.manager.data.service.*;
import com.semple.manager.data.vo.req.AddTaskReqVo;
import com.semple.manager.data.vo.req.BatchInserReqVo;
import com.semple.manager.data.vo.req.QueryAcctListReqVo;
import com.semple.manager.data.vo.req.QueryTaskListReqVo;
import com.semple.manager.data.vo.resp.QueryTaskListRespVo;
import com.semple.manager.out.vo.req.AddAccountReqVo;
import com.semple.manager.out.vo.req.DeleteAccountReqVo;
import com.semple.manager.out.vo.req.GetAccountReqVo;
import com.semple.manager.utils.util.Result;
import com.semple.manager.utils.util.ResultPage;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @ClassName OceanQianchuanJobController
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 16:10
 * @Version 1.0
 */
@RestController
@RequestMapping("/ocean")
public class OceanOptLogJobController {


    @Autowired
    private OceanQianchuanJobService oceanQianchuanJobService;

    @Autowired
    private OceanQianchuanToolService oceanQianchuanToolService;

    @Autowired
    private OceanAdJobService oceanAdJobService;


    @Autowired
    private XhsJgJobService xhsJgJobService;


    @Autowired
    private OceanBendituiJobService oceanBendituiJobService;


    @Autowired
    private OceanAdToolService oceanAdToolService;



    @Autowired
    private OceanBendituiToolService oceanBendituiToolService;


    @Autowired
    private XhsJgToolService xhsJgToolService;


    @Autowired
    private AdOptLogTaskService adOptLogTaskService;

    @Autowired
    private AdvAcctService advAcctService;


    @GetMapping("/generateAdLog.do")
    public Result generateAdLog(@RequestParam("agentType") String agentType, @RequestParam("acctType") String acctType) {
        if (acctType.equals("ad")) {
            oceanAdJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,null,null);
        } else if(acctType.equals("qianchuan")) {
            oceanQianchuanJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,null,null);
        }else if(acctType.equals("jg")){
            xhsJgJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,null,null);
        }else if (acctType.equals("benditui")){
            oceanBendituiJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,null,null);
        }
        return Result.success();
    }


    @GetMapping("/geneAdLog.do")
    public Result generateAdLog(@RequestParam("agentType") String agentType,
                                @RequestParam("acctType") String acctType,
                                @RequestParam("startTime") String startTime,
                                @RequestParam("endTime") String endTime) {
        if (acctType.equals("ad")) {
            oceanAdJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,startTime,endTime);
        } else if(acctType.equals("qianchuan")) {
            oceanQianchuanJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,startTime,endTime);
        }else if(acctType.equals("jg")){
            xhsJgJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,startTime,endTime);
        }else if (acctType.equals("benditui")){
            oceanBendituiJobService.generateAdLog(agentType,null,DataConstants.GENERATE_TYPE_AUTO,null,startTime,endTime);
        }
        return Result.success();
    }


    /***
     * 添加任务
     * @author aofaming
     * @date 2024/11/5 11:40
       * @param reqVo 
       * @return Result 
     */
    @PostMapping("/addTask")
    public Result addTask(@RequestBody AddTaskReqVo reqVo) {
        if (reqVo.getAcctType().equals("ad")) {
            oceanAdJobService.addTask(reqVo);
        }else if (reqVo.getAcctType().equals("qianchuan")){
            oceanQianchuanJobService.addTask(reqVo);
        }else if (reqVo.getAcctType().equals("jg")){
            xhsJgJobService.addTask(reqVo);
        }else if (reqVo.getAcctType().equals("benditui")){
            oceanBendituiJobService.addTask(reqVo);
        }
        return Result.success();
    }

    /**
     * 查询任务列表
     * @author aofaming
     * @date 2024/11/5 11:35
       * @param reqVo 
       * @return Result<Page<QueryTaskListRespVo>> 
     */
    @PostMapping("/queryTaskList")
    public Result<Page<QueryTaskListRespVo>> queryList(@RequestBody @Valid QueryTaskListReqVo reqVo) {
        return Result.success(adOptLogTaskService.queryList(reqVo));
    }


    /***
     * 获取广告计划操作日志的账户列表
     * @author aofaming
     * @date 2024/4/1 18:43
     * @param reqVo
     * @return ResultPage<String>
     */
    @PostMapping("/getAccountList")
    public ResultPage<String> getAccountList(@RequestBody @Valid GetAccountReqVo reqVo) {
        if (reqVo.getAcctType().equals("ad")) {
            return oceanAdToolService.getAdAccountList(reqVo, reqVo.getAgentType());
        } else if (reqVo.getAcctType().equals("qianchuan")){
            return oceanQianchuanToolService.getAdAccountList(reqVo, reqVo.getAgentType());
        }else if (reqVo.getAcctType().equals("jg")){
            return xhsJgToolService.getAdAccountList(reqVo, reqVo.getAgentType());
        }else if (reqVo.getAcctType().equals("benditui")){
            return oceanBendituiToolService.getAdAccountList(reqVo, reqVo.getAgentType());
        }
        return null;
    }


    @PostMapping("/queryAcctList")
    public Result<Page<AdvAcct>> queryAcctList(@RequestBody @Valid QueryAcctListReqVo reqVo) {
        return Result.success(advAcctService.queryList(reqVo));
    }

    /***
     * 添加广告计划操作日志的账户
     * @author aofaming
     * @date 2024/4/1 18:32
     * @param reqVo
     * @return Result
     */
    @PostMapping("/addAdAccount")
    public Result addAdAccount(@RequestBody AddAccountReqVo reqVo) {
        if (reqVo.getAcctType().equals("ad")) {
            oceanAdToolService.addAdAccount(reqVo.getAccts(), reqVo.getAgentType());
        } else if (reqVo.getAcctType().equals("qianchuan")){
            oceanQianchuanToolService.addAdAccount(reqVo.getAccts(), reqVo.getAgentType());
        }else if (reqVo.getAcctType().equals("jg")){
            xhsJgToolService.addAdAccount(reqVo.getAccts(), reqVo.getAgentType());
        }else if (reqVo.getAcctType().equals("benditui")){
            oceanBendituiToolService.addAdAccount(reqVo.getAccts(), reqVo.getAgentType());
        }
        return Result.success();
    }


    /***
     * 添加固定账户的广告账户
     * @author aofaming
     * @date 2024/11/5 11:35
       * @param reqVo 
       * @return Result 
     */
    @PostMapping("/addAdAcc")
    public Result addAdAcct(@RequestBody @Valid BatchInserReqVo reqVo) {
        advAcctService.batchInsert(reqVo);
        return Result.success();
    }

    /***
     * 删除固定广告账户
     * @author aofaming
     * @date 2024/11/5 11:35
       * @param id 
       * @return Result 
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteAcct(@PathVariable("id") Long id) {
        advAcctService.delete(id);
        return Result.success();
    }


    @DeleteMapping("/batch/delete/{ids}")
    public Result batchDelete(@PathVariable("ids") Long[] ids) {
        advAcctService.batchDelete(ids);
        return Result.success();
    }


    /***
     * 删除广告计划操作日志的账户
     * @author aofaming
     * @date 2024/4/1 18:32
     * @param reqVo
     * @return Result
     */
    @PostMapping("/deleteAdAccout.do")
    public Result deleteAdAccout(@RequestBody DeleteAccountReqVo reqVo) {
        if (reqVo.getAcctType().equals("ad")) {
            oceanAdToolService.deleteAccount(reqVo, reqVo.getAgentType());
        } else if (reqVo.getAcctType().equals("qianchuan")){
            oceanQianchuanToolService.deleteAccount(reqVo, reqVo.getAgentType());
        }else if (reqVo.getAcctType().equals("jg")){
            xhsJgToolService.deleteAccount(reqVo, reqVo.getAgentType());
        }else if (reqVo.getAcctType().equals("benditui")){
            oceanBendituiToolService.deleteAccount(reqVo, reqVo.getAgentType());
        }
        return Result.success();
    }


    /***
     * 设置广告计划日志查询起止时间
     * @author aofaming
     * @date 2024/4/1 18:32
     * @param scheduleTime
     * @param agentType
     * @return Result
     */
    @GetMapping("/setQueryLogTime.do")
    public Result setQueryLogTime( @RequestParam("startTime") String startTime,
                                  @RequestParam("endTime") String endTime,
                                   @RequestParam("type") String type) {
        oceanQianchuanToolService.setQueryLogTime(startTime, endTime, type, DataConstants.AGENT_TYPE_BOXIN);
        return Result.success();
    }


    /***
     * 查询广告计划日志查询起止时间
     * @author aofaming
     * @date 2024/4/12 14:20

     * @return Result<Map < String>>
     */
    @GetMapping("/getQueryLogTime.do")
    public Result<List<String>> getQueryLogTime() {
        return Result.success(oceanQianchuanToolService.getQueryLogTime(DataConstants.AGENT_TYPE_BOXIN));
    }



    @GetMapping("/retry/{id}")
    public Result  retry(@PathVariable("id") Long id){
        adOptLogTaskService.retry(id);
        return Result.success();
    }
}
