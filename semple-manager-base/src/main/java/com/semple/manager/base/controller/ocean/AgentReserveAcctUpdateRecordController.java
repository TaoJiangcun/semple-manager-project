package com.semple.manager.base.controller.ocean;


import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.AgentReserveAcctUpdateRecordService;
import com.semple.manager.base.vo.req.AddAgentReservUpdateRecordReqVo;
import com.semple.manager.base.vo.req.AddCustReservUpdateRecordReqVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveUpdateRecordRespVo;
import com.semple.manager.base.vo.resp.QueryCustReserveUpdateRecordRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/****
 *
 * @Description: 代理商备款账户更新记录
 * @Date: 2026/4/28
 * @Author: aofaming
 */
@RestController
@RequestMapping("/agent/reserve/acct/updateRecord/")
@Slf4j
public class AgentReserveAcctUpdateRecordController {




    @Autowired
    private AgentReserveAcctUpdateRecordService agentReserveAcctUpdateRecordService;


    /***
     * 添加资金账户更新记录
     * @param reqVo
     * @return
     */
    @PostMapping("/add")
    @PreAuthorize(prems = "agent:reserve:updateRecord:add")
    public Result<Integer> add(@Valid @RequestBody AddAgentReservUpdateRecordReqVo reqVo) {
        return Result.success(agentReserveAcctUpdateRecordService.add(reqVo));
    }



    @GetMapping("/queryList")
    @PreAuthorize(prems = "agent:reserve:updateRecord:queryList")
    public Result<QueryAgentReserveUpdateRecordRespVo> queryList(@RequestParam(value = "pageIndex") Integer pageIndex,
                                                                 @RequestParam(value = "pageSize") Integer pageSize,
                                                                 @RequestParam(value = "agentId",required = false) Long agentId,
                                                                 @RequestParam(value = "optType",required = false) Integer optType,
                                                                 @RequestParam(value = "id",required = false) String id,
                                                                 @RequestHeader(value = "corporateId") Long corporateId)
    {
        return Result.success(agentReserveAcctUpdateRecordService.queryList(pageIndex,pageSize,agentId,optType,id,corporateId));
    }
}
