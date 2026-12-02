package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.AdvertiserAcctInfo;
import com.semple.manager.base.bean.ocean.RebateInfo;
import com.semple.manager.base.bean.ocean.SystemTagInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.ocean.RebateInfoMapper;
import com.semple.manager.base.mapper.ocean.SystemTagInfoMapper;
import com.semple.manager.base.service.ocean.SystemTagInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddSystemTagInfoReqVo;
import com.semple.manager.base.vo.resp.QuerySystemTagRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @ClassName SystemTagInfoServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:12
 * @Version 1.0
 */
@Service
public class SystemTagInfoServiceImpl implements SystemTagInfoService {

    @Autowired
    private SystemTagInfoMapper systemTagInfoMapper;
    @Autowired
    private RebateInfoMapper rebateInfoMapper;

    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    @Override
    public boolean add(AddSystemTagInfoReqVo systemTagInfo, String createBy) {
        Set<String> systemTagNameSet = new HashSet<>(systemTagInfo.getSystemTagNames());
        systemTagNameSet.forEach(
                systemTagName -> {
                    // 判断同一代理商下是否存在相同的标签
                    LambdaQueryWrapper<SystemTagInfo> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(SystemTagInfo::getAgentId, systemTagInfo.getAgentId())
                            .eq(SystemTagInfo::getSystemTagName, systemTagName);
                    if (systemTagInfoMapper.selectCount(queryWrapper) > 0) {
                        throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "该代理商下已存在相同的系统标签");
                    }
                    SystemTagInfo systemTagInfo1 = new SystemTagInfo();
                    systemTagInfo1.setAgentId(systemTagInfo.getAgentId());
                    systemTagInfo1.setSystemTagName(systemTagName);
                    systemTagInfo1.setCreateBy(createBy);
                    systemTagInfo1.setUpdateBy(createBy);
                    systemTagInfoMapper.insert(systemTagInfo1);
                }
        );
        return true;
    }

    @Override
    public boolean delete(Long id) {
        // 获取系统标签信息
        SystemTagInfo systemTagInfo = systemTagInfoMapper.selectById(id);
        if (systemTagInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "系统标签不能存在");
        }
        // 判断是否关联返点，广告账户
        LambdaQueryWrapper<RebateInfo> rebateInfoQueryWrapper = new LambdaQueryWrapper<>();
        rebateInfoQueryWrapper.eq(RebateInfo::getSystemTagId, systemTagInfo.getId());
        if (rebateInfoMapper.selectCount(rebateInfoQueryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "该系统标签已关联返点，不能删除");
        }
        LambdaQueryWrapper<AdvertiserAcctInfo> advertiserAcctInfoQueryWrapper = new LambdaQueryWrapper<>();
        advertiserAcctInfoQueryWrapper.eq(AdvertiserAcctInfo::getSystemTagId, systemTagInfo.getId());
        if (advertiserAcctInfoMapper.selectCount(advertiserAcctInfoQueryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "该系统标签已关联广告账户，不能删除");
        }
        return systemTagInfoMapper.deleteById(systemTagInfo) == 1;
    }

    @Override
    public Page<QuerySystemTagRespVo> findPage(Integer pageIndex, Integer pageSize, Long agentId, String systemTagName) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<SystemTagInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted", 1)
                .eq(agentId != null, "t.agent_id", agentId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(systemTagName)) {
            wrapper.like("t.system_tag_name", systemTagName);
        }
        return (Page<QuerySystemTagRespVo>) systemTagInfoMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), wrapper);
    }

    @Override
    public List<QuerySystemTagRespVo> findAll(Long agentId, String systemTagName) {
        QueryWrapper<SystemTagInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("t.deleted", 1)
                .eq(agentId != null, "t.agent_id", agentId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(systemTagName)) {
            wrapper.like("t.system_tag_name", systemTagName);
        }
        return systemTagInfoMapper.findList(wrapper);
    }


}
