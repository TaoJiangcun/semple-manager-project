package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.CorporateConfig;
import com.semple.manager.base.bean.ocean.CorporateConfigType;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CorporateConfigMapper;
import com.semple.manager.base.mapper.ocean.CorporateConfigTypeMapper;
import com.semple.manager.base.mapper.ocean.CorporateMapper;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.vo.req.AddCorporateConfigReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CorporateConfigServiceImpl extends ServiceImpl<CorporateConfigMapper, CorporateConfig> implements CorporateConfigService {

    @Autowired
    private CorporateConfigMapper corporateConfigMapper;

    @Autowired
    private CorporateConfigTypeMapper corporateConfigTypeMapper;

    @Autowired
    private CorporateMapper corporateMapper;

    @Override
    public boolean addOrUpdate(AddCorporateConfigReqVo corporateConfig) {
        // 判断当前公司配置类型是否存在
        if (corporateMapper.selectById(corporateConfig.getCorporateId()) == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"公司不存在");
        }
        CorporateConfigType corporateConfigType =  corporateConfigTypeMapper.selectOne(new LambdaQueryWrapper<>(CorporateConfigType.class).eq(CorporateConfigType::getCorporateConfigName, corporateConfig.getCorporateConfigTypeName()));
        if (corporateConfigType == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"公司配置类型不存在");
        }
        LambdaQueryWrapper<CorporateConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CorporateConfig::getCorporateId, corporateConfig.getCorporateId())
                .eq(CorporateConfig::getCorporateConfigTypeId, corporateConfigType.getId())
                .eq(CorporateConfig::getDeleted, 1);
        CorporateConfig config = this.getOne(queryWrapper);
        if (config != null) {
            config.setCorporateConfigTypeId(corporateConfigType.getId());
            config.setConfig(corporateConfig.getConfig());
            this.updateById(config);
        } else {
            CorporateConfig corporateConfig1 = new CorporateConfig();
            corporateConfig1.setCorporateConfigTypeId(corporateConfigType.getId());
            corporateConfig1.setCorporateId(corporateConfig.getCorporateId());
            corporateConfig1.setConfig(corporateConfig.getConfig());
            this.save(corporateConfig1);
        }
        return true;
    }

    @Override
    public Result<String> update(Long id, CorporateConfig corporateConfig) {
        CorporateConfig corporateConfig1 = corporateConfigMapper.selectById(id);
        if (corporateConfig1 == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        corporateConfig1.setCorporateConfigTypeId(corporateConfig.getCorporateConfigTypeId());
        corporateConfig1.setCorporateId(corporateConfig.getId());
        corporateConfig1.setConfig(corporateConfig.getConfig());
        if(corporateConfigMapper.updateById(corporateConfig1) != 1){
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    @Override
    public Result<String> delete(Long id) {
        CorporateConfig corporateConfig1 = corporateConfigMapper.selectById(id);
        if (corporateConfig1 == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        if (corporateConfigMapper.deleteById(id) != 1) {
            throw new BaseServiceException(ExceptionEnum.DELETE_ERROR);
        }
        return Result.success("删除成功");
    }

    @Override
    public Result<List<CorporateConfigRespVo>> find(Integer pageIndex, Integer pageSize) {
        IPage<CorporateConfig> corporateConfigIPage = corporateConfigMapper.selectPage(new Page<>(pageIndex, pageSize), null);
        List<CorporateConfigRespVo> corporateConfigRespVoList = corporateConfigIPage.getRecords().stream().map(
                corporateConfig -> {
                    CorporateConfigRespVo corporateConfigRespVo = new CorporateConfigRespVo();
                    BeanUtils.copyProperties(corporateConfig, corporateConfigRespVo);
                    return corporateConfigRespVo;
                }
        ).collect(Collectors.toList());
        return Result.success(corporateConfigRespVoList);
    }

    @Override
    public CorporateConfigRespVo findByCorporateIdAndCorporateConfigTypeName(Long corporateId, String corporateConfigTypeName) {
        QueryWrapper<CorporateConfig> corpConfigWrapper = new QueryWrapper<>();
        corpConfigWrapper.eq("t.corporate_id", corporateId)
                .eq("t.deleted",1)
                .eq("t2.corporate_config_name",corporateConfigTypeName);
        return corporateConfigMapper.findJoinOne( corpConfigWrapper);
    }
}


