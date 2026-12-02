package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.AdvertiserAcctRebateInfo;

public interface AdvertiserAcctRebateInfoService extends IService<AdvertiserAcctRebateInfo> {
    // 新增生效返点信息时调用
    boolean addAdvertiserAcctRebateInfoByRebateId(Long rebateId);

    // 账户分类生效时调用
    boolean updateAdvertiserAcctRebateInfoByAdvertiserAcctInfo(Long acctTypeId);

}
