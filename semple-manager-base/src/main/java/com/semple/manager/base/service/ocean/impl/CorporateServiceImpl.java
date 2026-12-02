package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.Corporate;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CorporateMapper;
import com.semple.manager.base.service.ocean.CorporateService;
import com.semple.manager.base.vo.resp.CorporateRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CorporateServiceImpl extends ServiceImpl<CorporateMapper, Corporate> implements CorporateService {

    @Override
    public boolean addOrUpdate(Corporate corporate) {
        // 判断是否新增
        if (corporate.getId() == null) {
            LambdaQueryWrapper<Corporate> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Corporate::getCorporateName, corporate.getCorporateName());
            if (this.count(queryWrapper) > 0) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"公司名称已存在");
            }
            return this.save(corporate);
        }
        Corporate c = this.getById(corporate.getId());
        if (c == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"未获取到公司，修改失败");
        }
        LambdaQueryWrapper<Corporate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Corporate::getCorporateName, corporate.getCorporateName()).ne(Corporate::getId, corporate.getId());
        if (this.count(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"公司名称已存在");
        }
        c.setCorporateName(corporate.getCorporateName());
        return this.updateById(c);
    }

    @Override
    public Result<String> deleteByPrimaryKey(Long id) {
        Corporate corporate = this.getById(id);
        if (corporate == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        if (!this.removeById(corporate.getId())) {
            throw new BaseServiceException(ExceptionEnum.DELETE_ERROR);
        }
        return Result.success("删除成功");
    }

    @Override
    public Result<String> updateByPrimaryKeySelective(Long id, Corporate record) {
        Corporate corporateGet = this.getById(id);
        if (corporateGet == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT);
        }
        corporateGet.setCorporateName(record.getCorporateName());
        corporateGet.setCorporateAbbreviation(record.getCorporateAbbreviation());
        if (!this.updateById(corporateGet)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    @Override
    public Page<CorporateRespVo> selectAll(Integer pageIndex, Integer pageSize) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        IPage<Corporate> corporatePage = this.page(
                new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), null
        );
        List<CorporateRespVo> corporateRespVoList = corporatePage.getRecords().stream().map(corporate -> {
            CorporateRespVo corporateRespVo = new CorporateRespVo();
            BeanUtils.copyProperties(corporate, corporateRespVo);
            return corporateRespVo;
        }).collect(Collectors.toList());
        Page<CorporateRespVo> corporateRespVoPage = new Page<>(corporatePage.getCurrent(), corporatePage.getSize(), corporatePage.getTotal());
        corporateRespVoPage.setRecords(corporateRespVoList);
        return corporateRespVoPage;
    }

    @Override
    public List<CorporateRespVo> findList() {
        LambdaQueryWrapper<Corporate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Corporate::getDeleted,1);
        List<Corporate> corporates = this.list(queryWrapper);
        return corporates.stream().map(corporate -> {
            CorporateRespVo corporateRespVo = new CorporateRespVo();
            BeanUtils.copyProperties(corporate, corporateRespVo);
            return corporateRespVo;
        }).collect(Collectors.toList());
    }

    @Override
    public CorporateRespVo findOne(Long corporateId) {
        Corporate byId = this.getById(corporateId);
        if (byId == null){
            return null;
        }
        CorporateRespVo corporateRespVo = new CorporateRespVo();
        BeanUtils.copyProperties(byId, corporateRespVo);
        return corporateRespVo;
    }
}
