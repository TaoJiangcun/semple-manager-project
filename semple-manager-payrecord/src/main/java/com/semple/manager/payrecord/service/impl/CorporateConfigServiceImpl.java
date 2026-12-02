package com.semple.manager.payrecord.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.payrecord.bean.CorporateConfig;
import com.semple.manager.payrecord.mapper.CorporateConfigMapper;
import com.semple.manager.payrecord.service.CorporateConfigService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class CorporateConfigServiceImpl extends ServiceImpl<CorporateConfigMapper, CorporateConfig> implements CorporateConfigService {

    @Autowired
    private CorporateConfigMapper corporateConfigMapper;




    @Override
    public CorporateConfigRespVo findByCorporateIdAndCorporateConfigTypeName(Long corporateId, String corporateConfigTypeName) {
        QueryWrapper<CorporateConfig> corpConfigWrapper = new QueryWrapper<>();
        corpConfigWrapper.eq("t.corporate_id", corporateId)
                .eq("t.deleted",1)
                .eq("t2.corporate_config_name",corporateConfigTypeName);
        return corporateConfigMapper.findJoinOne( corpConfigWrapper);
    }
}


