package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.bean.ocean.RecipientContentType;
import com.semple.manager.base.service.ocean.RecipientContentTypeService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @ClassName RecipientContentTypeController
 * @Author feilong
 * @Date 2026/5/14 18:12
 * @Description
 */
@RestController
@RequestMapping("recipient/contentType/")
public class RecipientContentTypeController {
    @Autowired
    private RecipientContentTypeService recipientContentTypeService;

    @GetMapping("list")
    public Result<List<RecipientContentType>> list() {
        return Result.success(recipientContentTypeService.queryList());
    }
}
