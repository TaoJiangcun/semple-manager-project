package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.CorporateConfig;
import com.semple.manager.base.vo.req.AddCorporateConfigReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.utils.util.Result;

import java.util.List;

public interface CorporateConfigService extends IService<CorporateConfig> {

    boolean addOrUpdate(AddCorporateConfigReqVo corporateConfig);

    Result<String> update(Long id, CorporateConfig corporateConfig);
    Result<String> delete(Long id);
    Result<List<CorporateConfigRespVo>> find(Integer pageIndex, Integer pageSize);
    CorporateConfigRespVo findByCorporateIdAndCorporateConfigTypeName(Long corporateId, String corporateConfigTypeName);
}
