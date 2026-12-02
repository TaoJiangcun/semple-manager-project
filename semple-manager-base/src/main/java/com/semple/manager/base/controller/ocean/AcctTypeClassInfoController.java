package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.bean.ocean.AcctTypeClassInfo;
import com.semple.manager.base.service.ocean.AcctTypeClassInfoService;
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
 * @className AcctTypeClassController
 * @date 2024/8/12
 * @description 账户分类类型控制器
 */
@RestController
@RequestMapping("/acctTypeClassInfo")
public class AcctTypeClassInfoController {

    @Autowired
    private AcctTypeClassInfoService acctTypeClassInfoService;

    @GetMapping("/find/all")
    public Result<List<AcctTypeClassInfo>> findAll(@RequestParam(value = "platformId", required = false)String platformId){
        return Result.success(acctTypeClassInfoService.findAll(platformId));
    }

}
