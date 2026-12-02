package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.tx.TxIndustryClassInfo;
import com.semple.manager.base.service.tx.TxIndustryClassInfoService;
import com.semple.manager.base.vo.req.tx.AddTxIndustryClassInfoReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxIndustryClassInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @author feilong
 * @date 2025年08月15日 15:02
 * @description 腾讯行业分类信息
 */
@RestController
@RequestMapping("/tx/industryClassInfo")
public class TxIndustryClassInfoController {
    @Autowired
    private TxIndustryClassInfoService txIndustryClassInfoService;

    @PostMapping("/add")
    public Result<Boolean> add(@RequestHeader String userId, @Valid @RequestBody AddTxIndustryClassInfoReqVo reqVo){
        return Result.success(txIndustryClassInfoService.add(reqVo, userId));
    }

    @PostMapping("/deleted")
    public Result<Boolean> deleted(@RequestHeader String userId, @RequestBody TxIndustryClassInfo txIndustryClassInfo){
        return Result.success(txIndustryClassInfoService.delete(txIndustryClassInfo.getId(), userId));
    }

    @GetMapping("/find/page")
    public Result<Page<QueryTxIndustryClassInfoRespVo>> findPage(@RequestParam(value = "agentId")Long agentId,
                                                                 @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                 @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize){
        return Result.success(txIndustryClassInfoService.findPage(agentId, pageIndex, pageSize));
    }


    @GetMapping("/find/list")
    public Result<List<QueryTxIndustryClassInfoRespVo>> findList(@RequestParam(value = "agentId")Long agentId){
        return Result.success(txIndustryClassInfoService.findList(agentId));
    }


}
