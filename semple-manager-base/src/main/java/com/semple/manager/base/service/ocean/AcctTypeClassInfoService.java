package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AcctTypeClassInfo;

import java.util.List;

/**
 * packageName com.semple.manager.base.service
 *
 * @author feilong
 * @version JDK 8
 * @interface AcctTypeClassInfoService
 * @date 2024/8/12
 * @description 账户分类类型服务
 */
public interface AcctTypeClassInfoService extends IService<AcctTypeClassInfo> {

    List<AcctTypeClassInfo> findAll(String platformId);
}
