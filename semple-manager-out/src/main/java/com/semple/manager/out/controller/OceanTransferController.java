package com.semple.manager.out.controller;


import com.semple.manager.common.service.OceanTransferService;
import com.semple.manager.out.vo.req.QueryCanTransferReqVo;
import com.semple.manager.out.vo.resp.QueryCanTransferResultRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ocean/transfer/")
public class OceanTransferController {



    @Autowired
    private OceanTransferService oceanTransferService;


    @PostMapping("queryCanTransferBlance")
    public Result<List<QueryCanTransferResultRespVo>> queryCanTransferBlance(@RequestBody QueryCanTransferReqVo queryCanTransferReqVo) {
        List<QueryCanTransferResultRespVo> queryCanTransferResult = oceanTransferService.queryCanTransferBlance(queryCanTransferReqVo.getAcctTypeClassName(),
                queryCanTransferReqVo.getAuthOwner(), queryCanTransferReqVo.getAgentId(), queryCanTransferReqVo.getAccountId(), queryCanTransferReqVo.getTargetAccountIdList(), queryCanTransferReqVo.getTransferDirection(), queryCanTransferReqVo.getRetryCount());
        return Result.success(queryCanTransferResult);
    }



}
