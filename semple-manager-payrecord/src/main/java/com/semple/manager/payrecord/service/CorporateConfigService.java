package com.semple.manager.payrecord.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.payrecord.bean.CorporateConfig;

public interface CorporateConfigService extends IService<CorporateConfig> {

    CorporateConfigRespVo findByCorporateIdAndCorporateConfigTypeName(Long corporateId, String corporateConfigTypeName);
}
