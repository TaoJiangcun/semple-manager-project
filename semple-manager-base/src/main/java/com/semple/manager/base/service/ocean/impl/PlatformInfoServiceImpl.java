package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.PlatformInfo;
import com.semple.manager.base.mapper.ocean.PlatformInfoMapper;
import com.semple.manager.base.service.ocean.PlatformInfoService;
import com.semple.manager.base.vo.req.AddPlatformInfoReqVo;
import com.semple.manager.base.vo.req.QueryPlatformInfoReqVo;
import com.semple.manager.base.vo.resp.PlatformAgentCountRespVo;
import com.semple.manager.base.vo.resp.QueryPlatformInfoRespVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @ClassName PlatformInfoServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 18:12
 * @Version 1.0
 */
@Service
public class PlatformInfoServiceImpl implements PlatformInfoService {


    @Autowired
    private PlatformInfoMapper platformInfoMapper;


    @Override
    public Integer add(AddPlatformInfoReqVo addReqVo) {
        PlatformInfo platformInfo = new PlatformInfo();
        BeanUtils.copyProperties(addReqVo,platformInfo);
        return platformInfoMapper.insert(platformInfo);
    }

    @Override
    public Integer delete(String id) {
        PlatformInfo platformInfo = new PlatformInfo();
        platformInfo.setId(id);
        return platformInfoMapper.deleteById(platformInfo);
    }

    @Override
    public Page<QueryPlatformInfoRespVo> queryList(QueryPlatformInfoReqVo reqVo) {
        Page<QueryPlatformInfoReqVo> page = new Page<>(reqVo.getPageIndex(),reqVo.getPageSize());
        return platformInfoMapper.queryList(page);
    }

    @Override
    public Map<String, Object> queryAllByFeiShu() {
        List<PlatformInfo> platformInfos = platformInfoMapper.queryAll();
        Map<String,Object> resp = new HashMap<>();
        resp.put("code",0);
        resp.put("msg","success!");
        Map<String,Object> data = new HashMap<>();
        if (platformInfos == null){
            resp.put("data", data);
            return resp;
        }
        Map<String,Object> result = new HashMap<>();
        List<Map<String,Object> > options = new ArrayList<>();
        List<Map<String,Object> > i18nResources = new ArrayList<>();
        AtomicBoolean isDefault = new AtomicBoolean(true);
        platformInfos.forEach(item -> {
            Map<String,Object> option = new HashMap<>();
            option.put("id",item.getId());
            option.put("value",item.getId());
            if (isDefault.get()){
                option.put("isDefault", isDefault.get());
                isDefault.set(false);
            }
            options.add(option);
        });
        Map<String,Object> i18nResource = new HashMap<>();
        i18nResource.put("locale","zh_cn");
        i18nResource.put("isDefault", true);
        Map<String,Object> texts = new HashMap<>();
        platformInfos.forEach(element -> {
            texts.put(element.getId(),element.getPlatformName());
        });
        i18nResource.put("texts",texts);
        i18nResources.add(i18nResource);
        result.put("options",options);
        result.put("i18nResources",i18nResources);
        data.put("hasMore",false);
        data.put("result",result);
        resp.put("data",data);
        return resp;
    }

    @Override
    public List<PlatformInfo> queryAll() {
        return platformInfoMapper.queryAll();
    }

    @Override
    public PlatformInfo queryByName(String name) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("platform_name",name);
        return platformInfoMapper.selectOne(queryWrapper);
    }

    @Override
    public List<PlatformAgentCountRespVo> getPlatformAgentCount(Long corporateId) {
        return platformInfoMapper.getPlatformAgentCount(corporateId);
    }
}
