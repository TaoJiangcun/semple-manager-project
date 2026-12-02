package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.AdvertiserAcctEditRecordService;
import com.semple.manager.base.vo.resp.QueryAdvertiserAcctEditRecordRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author feilong
 * @date 2025年08月08日 15:00
 * @description
 */
@RestController
@RequestMapping("/advertiserAcctEditRecord")
public class AdvertiserAcctEditRecordController {

    @Autowired
    private AdvertiserAcctEditRecordService advertiserAcctEditRecordService;

    @GetMapping("/find/page")
    @PreAuthorize(prems = "advertiserAcctEditRecord:find")
    public Result<Page<QueryAdvertiserAcctEditRecordRespVo>> findPage(
            @RequestHeader Long corporateId,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize
    ){
        return Result.success(advertiserAcctEditRecordService.findPage(corporateId,pageIndex, pageSize));
    }

}
