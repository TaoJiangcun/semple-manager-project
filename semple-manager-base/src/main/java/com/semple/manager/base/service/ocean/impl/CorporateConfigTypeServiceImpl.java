package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.CorporateConfigType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CorporateConfigTypeMapper;
import com.semple.manager.base.mapper.ocean.CorporateMapper;
import com.semple.manager.base.service.ocean.CorporateConfigTypeService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.CorporateConfigTypeRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CorporateConfigTypeServiceImpl extends ServiceImpl<CorporateConfigTypeMapper, CorporateConfigType> implements CorporateConfigTypeService {
    @Autowired
    private CorporateConfigTypeMapper corporateConfigTypeMapper;
    @Autowired
    private CorporateMapper corporateMapper;

    @Override
    public Result<CorporateConfigTypeRespVo> insertCorporateConfigType(CorporateConfigType corporateConfigType) {
        LambdaQueryWrapper<CorporateConfigType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CorporateConfigType::getCorporateConfigName, corporateConfigType.getCorporateConfigName());
        queryWrapper.eq(CorporateConfigType::getDeleted, 1);
        if (corporateConfigTypeMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"配置名称已存在");
        }
        if (corporateConfigTypeMapper.insert(corporateConfigType) != 1) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        CorporateConfigType corporateConfigTypeGet = corporateConfigTypeMapper.selectById(corporateConfigType.getId());
        CorporateConfigTypeRespVo corporateConfigTypeRespVo=new CorporateConfigTypeRespVo();
        BeanUtils.copyProperties(corporateConfigTypeGet, corporateConfigTypeRespVo);
        return Result.success(corporateConfigTypeRespVo);
    }

    @Override
    public Result<String> deleteCorporateConfigType(Long id) {
        CorporateConfigType corporateConfigType = corporateConfigTypeMapper.selectById(id);
        if (corporateConfigType == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        if (corporateConfigTypeMapper.deleteById(id) != 1) {
            throw new BaseServiceException(ExceptionEnum.DELETE_ERROR);
        }
        return Result.success("删除成功");
    }

    @Override
    public Result<String> updateCorporateConfigType(Long id, CorporateConfigType corporateConfigType) {
        CorporateConfigType corporateConfigTypeGet = corporateConfigTypeMapper.selectById(id);
        if (corporateConfigTypeGet == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        corporateConfigTypeGet.setCorporateConfigName(corporateConfigType.getCorporateConfigName());
        if(corporateConfigTypeMapper.updateById(corporateConfigTypeGet) != 1) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("修改成功");
    }

    @Override
    public Result<List<CorporateConfigTypeRespVo>> selectCorporateConfigTypeList(Integer pageIndex, Integer pageSize) {
        IPage<CorporateConfigType> corporateConfigTypeIPage = corporateConfigTypeMapper.selectPage(new Page<>(pageIndex, pageSize), null);
        List<CorporateConfigTypeRespVo> corporateConfigTypeRespVoList = corporateConfigTypeIPage.getRecords().stream()
                .map(
                        corporateConfigType -> {
                            CorporateConfigTypeRespVo corporateConfigTypeRespVo = new CorporateConfigTypeRespVo();
                            BeanUtils.copyProperties(corporateConfigType, corporateConfigTypeRespVo);
                            return corporateConfigTypeRespVo;
                        }
                ).collect(Collectors.toList());
        return Result.success(corporateConfigTypeRespVoList);
    }
}
