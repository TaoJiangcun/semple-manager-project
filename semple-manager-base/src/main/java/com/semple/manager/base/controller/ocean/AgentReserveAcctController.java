package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportAgentReserveAcctTranDetailVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.AgentReserveAcctTranDetailExportServiceImpl;
import com.semple.manager.base.service.ocean.AgentReserveAcctService;
import com.semple.manager.base.vo.req.AddAgentReserveAcctReqVo;
import com.semple.manager.base.vo.req.QueryAgentReserveAcctTranDetailReqVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctListRespVo;
import com.semple.manager.base.vo.resp.QueryAgentReserveAcctTranDetailRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/****
 * 代理商备款账户控制层
 * @author aofaming
 * @date 2026/4/28
 */
@RestController
@RequestMapping("/agent/reserve/acct/")
@Slf4j
public class AgentReserveAcctController {


    @Autowired
    private AgentReserveAcctService agentReserveAcctService;

    @Autowired
    private AgentReserveAcctTranDetailExportServiceImpl agentReserveAcctTranDetailExportService;



    /***
     * 添加客户备款账户
     * @author aofaming
     * @date 2024/7/29 17:01
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("add")
    @PreAuthorize(prems = "agent:reserve:add")
    public Result<Integer> add(@Valid @RequestBody AddAgentReserveAcctReqVo reqVo,@RequestHeader("corporateId") Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(agentReserveAcctService.addCustomerReserveAcct(reqVo));
    }


    @DeleteMapping("/remove/{id}")
    @PreAuthorize(prems = "agent:reserve:remove")
    public Result<Boolean> remove(@PathVariable("id") String id,@RequestHeader("corporateId") Long corporateId) {
        return Result.success(agentReserveAcctService.remove(id, corporateId));
    }




    /***
     * 查询备款账户列表
     * @author aofaming
     * @date 2024/7/29 17:02
     * @return Result<Page<QueryCustomerReserveAcctListRespVo>>
     */
    @GetMapping ("queryList")
    @PreAuthorize(prems = "agent:reserve:queryList")
    public Result<Page<QueryAgentReserveAcctListRespVo>> queryList(@RequestParam(value = "agentId", required = false) Long agentId,
                                                                   @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                   @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                   @RequestHeader("corporateId") Long corporateId) {
        return Result.success(agentReserveAcctService.queryList(corporateId, pageIndex, pageSize, agentId));
    }


    /***
     * 查询备款账户资金记录列表
     * @author aofaming
     * @date 2024/7/29 17:05
     * @return Result<Page<QueryCustReserveAcctTranDetailRespVo>>
     */
    @GetMapping("queryTranDetailList")
    @PreAuthorize(prems = "agent:reserve:queryList")
    public Result<Page<QueryAgentReserveAcctTranDetailRespVo>> queryTranDetailList(
            @RequestHeader("corporateId") Long corporateId,
            @Valid QueryAgentReserveAcctTranDetailReqVo reqVo
    ){
        reqVo.setCorporateId(corporateId);
        return Result.success(agentReserveAcctService.queryTranDetailList(reqVo));
    }

    @GetMapping("exportData")
    @PreAuthorize(prems = "agent:reserve:queryList")
    public Result<Boolean> exportData(@Valid QueryAgentReserveAcctTranDetailReqVo reqVo,
                                      @RequestHeader String userId,
                                      @RequestHeader("corporateId") Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(agentReserveAcctTranDetailExportService.executeExport(reqVo, ExportTypeEnum.AGENT_RESERVE_ACCT_TRAN_DETAIL_LIST, userId, ExportAgentReserveAcctTranDetailVo.class, ExportSourceTypeEnum.OCEAN));
    }

}
