package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.ocean.AdvancesStatusRecordService;
import com.semple.manager.base.vo.resp.QueryAdvancesStatusRecordRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author longfei
 * @classname AdvancesStatusRecordController
 * @date 2024-10-26 15:12
 * @description 垫款状态变更记录
 */
@RestController
@RequestMapping("/advancesStatusRecord")
public class AdvancesStatusRecordController {
    @Autowired
    private AdvancesStatusRecordService advancesStatusRecordService;
    @GetMapping("/find/page/advancesStatusRecord")
    public Result<Page<QueryAdvancesStatusRecordRespVo>> findAdvancesStatusRecordPage(
            @RequestParam Long advancesId,
            @RequestParam Integer pageIndex,
            @RequestParam Integer pageSize){
        return Result.success(advancesStatusRecordService.findAdvancesStatusRecordPage(advancesId, pageIndex, pageSize));
    }
}
