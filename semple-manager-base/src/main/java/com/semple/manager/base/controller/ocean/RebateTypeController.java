package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.service.ocean.RebateTypeService;
import com.semple.manager.base.vo.resp.QueryRebateTypeRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className RebateTypeController
 * @date 2024/8/16
 * @description 返点类型
 */
@RestController
@RequestMapping("/rebateType")
public class RebateTypeController {
    @Autowired
    private RebateTypeService rebateTypeService;
    @GetMapping("/find/all")
    public Result<List<QueryRebateTypeRespVo>> findAll(
            @RequestParam(value = "id", required = false)Long id,
            @RequestParam(value = "rebateTypeName", required = false) String rebateTypeName

    ) {
        return Result.success(rebateTypeService.findAll(rebateTypeName, id));
    }
}
