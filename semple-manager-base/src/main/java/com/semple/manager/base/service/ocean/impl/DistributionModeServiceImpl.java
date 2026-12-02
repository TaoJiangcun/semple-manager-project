package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AdvertiserAcctInfo;
import com.semple.manager.base.bean.ocean.DistributionMode;
import com.semple.manager.base.bean.ocean.IndustryClassRuleInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.ocean.DistributionModeMapper;
import com.semple.manager.base.mapper.ocean.IndustryClassRuleInfoMapper;
import com.semple.manager.base.service.ocean.DistributionModeService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddDistributionModeReqVo;
import com.semple.manager.base.vo.resp.QueryDistributionModeRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className DistributionModeServiceImpl
 * @date 2024/7/24
 * @description 投放形式service实现类
 */
@Service
public class DistributionModeServiceImpl extends ServiceImpl<DistributionModeMapper, DistributionMode> implements DistributionModeService {


    @Autowired
    private DistributionModeMapper distributionModeMapper;

    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    @Autowired
    private IndustryClassRuleInfoMapper industryClassRuleInfoMapper;


    @Override
    public boolean insert(AddDistributionModeReqVo addDistributionMode, String createBy) {
        // 去除重复名称
        Set<String> distributionModeNames = new HashSet<>(addDistributionMode.getDistributionModeNames());
        // 判断同一账户分类，投放形式是否已经存在
        distributionModeNames.forEach(distributionModeName -> {
            LambdaQueryWrapper<DistributionMode> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(DistributionMode::getAcctTypeId, addDistributionMode.getAcctTypeId())
                    .eq(DistributionMode::getDistributionModeName, distributionModeName);
            if (distributionModeMapper.selectCount(queryWrapper) > 0) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"同一代理商，账户分类，投放形式是否已经存在");
            }
            DistributionMode distributionMode = new DistributionMode();
            distributionMode.setAcctTypeId(addDistributionMode.getAcctTypeId());
            distributionMode.setDistributionModeName(distributionModeName);
            distributionMode.setCreateBy(createBy);
            distributionMode.setUpdateBy(createBy);
            distributionModeMapper.insert(distributionMode);
        });
        return true;
    }

    @Override
    public boolean deleteById(Long id, String updateBy) {
        // 判断记录是否存在
        DistributionMode distributionMode = distributionModeMapper.selectById(id);
        if (distributionMode == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"投放形式不存在， 删除失败");
        }
        // 1.判断是否管理广告账户
        LambdaQueryWrapper<AdvertiserAcctInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdvertiserAcctInfo::getDistributionModeId, id)
                .eq(AdvertiserAcctInfo::getDeleted, 1);
        if (advertiserAcctInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"不可删除，该投放方式有关联的广告账户");
        }
        // 2.判断是否关联
        LambdaQueryWrapper<IndustryClassRuleInfo> industryClassRuleInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        industryClassRuleInfoLambdaQueryWrapper.eq(IndustryClassRuleInfo::getDistributionModeId, id)
                .eq(IndustryClassRuleInfo::getDeleted, 1);
        if (industryClassRuleInfoMapper.selectCount(industryClassRuleInfoLambdaQueryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"不可删除，该投放方式有关联的子分类规则");
        }
        // 逻辑删除数据
        LambdaUpdateWrapper<DistributionMode> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DistributionMode::getId, id)
                .set(DistributionMode::getDeleted, 0)
                .set(DistributionMode::getUpdateBy, updateBy);
        return distributionModeMapper.update(updateWrapper) == 1;
    }

    @Override
    public Page<QueryDistributionModeRespVo> findPage(Integer pageIndex, Integer pageSize, Long acctTypeId, String distributionModeName) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<DistributionMode> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(distributionModeName)){
            queryWrapper.like("t.distribution_mode_name", distributionModeName);
        }
        if (acctTypeId != null) {
            queryWrapper.eq("t.acct_type_id", acctTypeId);
        }
        return (Page<QueryDistributionModeRespVo>) distributionModeMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    @Override
    public List<QueryDistributionModeRespVo> findSelect(Long acctTypeId, String distributionModeName) {
        QueryWrapper<DistributionMode> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(distributionModeName)){
            queryWrapper.like("t.distribution_mode_name", distributionModeName);
        }
        if (acctTypeId != null) {
            queryWrapper.eq("t.acct_type_id", acctTypeId);
        }
        return distributionModeMapper.findList(queryWrapper);
    }
}
