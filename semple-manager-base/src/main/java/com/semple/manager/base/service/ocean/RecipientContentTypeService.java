package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.RecipientContentType;

import java.util.List;

/**
 * @ClassName RecipientContentTypeService
 * @Author feilong
 * @Date 2026/5/13 16:18
 * @Description
 */
public interface RecipientContentTypeService extends IService<RecipientContentType> {
    List<RecipientContentType> queryList();
}
