package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentConfigInfo;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.PlatformInfo;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.bean.xhs.XbotInfo;
import com.semple.manager.base.bean.xhs.XhsAppConfigInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentConfigInfoMapper;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.PlatformInfoMapper;
import com.semple.manager.base.mapper.ocean.SysDictItemMapper;
import com.semple.manager.base.mapper.xhs.XbotInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsAppConfigInfoMapper;
import com.semple.manager.base.service.ocean.AgentInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddAgentConfigReqVo;
import com.semple.manager.base.vo.req.AddAgentInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsAppConfigInfoReqVo;
import com.semple.manager.base.vo.resp.QueryAgentInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.GlobalConstant;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @ClassName AgentInfoServiceImpl
 * @Description 代理商服务信息
 * @Author aofaming
 * @Date 2024/7/8 18:10
 * @Version 1.0
 */
@Service
@Slf4j
public class AgentInfoServiceImpl extends ServiceImpl<AgentInfoMapper, AgentInfo> implements AgentInfoService {

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    @Autowired
    private SysDictItemMapper sysDictItemMapper;

    @Autowired
    private AgentConfigInfoMapper agentConfigInfoMapper;

    @Autowired
    private PlatformInfoMapper platformInfoMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private XbotInfoMapper xbotInfoMapper;

    @Autowired
    private XhsAppConfigInfoMapper xhsAppConfigInfoMapper;

    /**
     * 小红书授权回调地址
     */
    @Value("${xhs.auth.redirectUri:''}")
    public String xhsRedirectUri;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(AddAgentInfoReqVo addReqVo, Long corporateId, String userId) {
        // 获取代理商类型
        SysDictItem agentType = sysDictItemMapper.selectOne(new LambdaQueryWrapper<>(SysDictItem.class).eq(SysDictItem::getDictTypeCode, "AGENT_TYPE").eq(SysDictItem::getDictItemValue, addReqVo.getAgentType()));
        if (agentType == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "代理商类型不存在");
        }
        // 判断当前平台下代理商是否存在
        LambdaQueryWrapper<AgentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentInfo::getPlatformId, addReqVo.getPlatformId())
                .eq(AgentInfo::getCorporateId, corporateId)
                .eq(AgentInfo::getAgentName, addReqVo.getAgentName());
        if (agentInfoMapper.selectCount(wrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商信息已存在");
        }

        // 判断当前平台下代理商简称是否存在
        LambdaQueryWrapper<AgentInfo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(AgentInfo::getPlatformId, addReqVo.getPlatformId())
                .eq(AgentInfo::getCorporateId, corporateId)
                .eq(AgentInfo::getShortName, addReqVo.getShortName());
        if (agentInfoMapper.selectCount(lambdaQueryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商简称已存在");
        }
        //判断所属平台
        PlatformInfo platformInfo = platformInfoMapper.selectById(addReqVo.getPlatformId());
        if (platformInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前平台信息不存在");
        }
        // 新增代理商
        AgentInfo agentInfo = new AgentInfo();
        agentInfo.setAgentName(addReqVo.getAgentName());
        agentInfo.setShortName(addReqVo.getShortName());
        agentInfo.setAgentType(Integer.valueOf(agentType.getDictItemValue()));
        agentInfo.setPlatformId(addReqVo.getPlatformId());
        agentInfo.setResponId(addReqVo.getResponId());
        agentInfo.setCorporateId(corporateId);
        agentInfo.setCreateBy(userId);
        agentInfo.setUpdateBy(userId);
        if (!this.save(agentInfo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "新增代理商失败");
        }
        // 当为巨量平台时，遍历新增配置信息
        if (platformInfo.getId().equals(GlobalConstant.PLATFORM_OCEAN_ID)) {
            if (addReqVo.getAgentConfigList().isEmpty()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "平台为巨量时, 配置信息不可为空");
            }
            if (!this.buildAgentConfigInfoList(addReqVo.getAgentConfigList(), agentInfo.getId(), userId, platformInfo.getPlatformName())) {
                throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "新增配置信息失败");
            }
        } else if (platformInfo.getId().equals(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
            if (CollectionUtil.isEmpty(addReqVo.getAgentConfigList())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "平台为小红书时, 配置信息不可为空");
            }
            if (CollectionUtil.isEmpty(addReqVo.getXhsAppConfigInfoReqVoList())) {
                int size = addReqVo.getXhsAppConfigInfoReqVoList().size();
                Long distinctSize = addReqVo.getXhsAppConfigInfoReqVoList().stream().map(XhsAppConfigInfoReqVo::getConfigTypeCode).distinct().collect(Collectors.counting());
                if (size - distinctSize.intValue() != 0) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "小红书开放平台应用配置，应用类型重复");
                }
            }
            if (!this.buildAgentConfigInfoList(addReqVo.getAgentConfigList(), agentInfo.getId(), userId, platformInfo.getPlatformName())) {
                throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "新增配置信息失败");
            }

            //保存小红书配置信息
            AgentInfoService proxy = (AgentInfoService) AopContext.currentProxy();
            proxy.addXhsConfig(addReqVo, agentInfo.getId(), userId);
        } else if (platformInfo.getId().equals(GlobalConstant.PLATFORM_TENCENT_ID)) {
            if (addReqVo.getAgentConfigList().isEmpty()) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "平台为腾讯时, 配置信息不可为空");
            }
            if (!this.buildAgentConfigInfoList(addReqVo.getAgentConfigList(), agentInfo.getId(), userId, platformInfo.getPlatformName())){
                throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "新增配置信息失败");
            }
        }
        return true;
    }

    /**
     * 构建配置列表
     *
     * @param agentConfigList
     * @param agentId
     * @param userId
     * @return
     */
    public boolean buildAgentConfigInfoList(List<AddAgentConfigReqVo> agentConfigList, Long agentId, String userId, String platform) {
        List<AgentConfigInfo> agentConfigInfoList = new ArrayList<>();
        agentConfigList.forEach(config -> {
            // 判断当前代理商配置类型是否存在
            LambdaQueryWrapper<AgentConfigInfo> agentConfigInfoQueryWrapper = new LambdaQueryWrapper<>();
            agentConfigInfoQueryWrapper.eq(AgentConfigInfo::getConfigTypeCode, config.getConfigTypeCode())
                    .eq(AgentConfigInfo::getAgentId, agentId);
            if (agentConfigInfoMapper.selectCount(agentConfigInfoQueryWrapper) > 0) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前配置类型已存在");
            }
            AgentConfigInfo agentConfigInfo = new AgentConfigInfo();
            agentConfigInfo.setAgentId(agentId);
            agentConfigInfo.setConfig(config.getConfig());
            agentConfigInfo.setConfigTypeCode(config.getConfigTypeCode());
            agentConfigInfo.setCreateBy(userId);
            agentConfigInfo.setUpdateBy(userId);
            agentConfigInfoList.add(agentConfigInfo);
        });
        return !agentConfigInfoMapper.insert(agentConfigInfoList).isEmpty();
    }

    @Override
    public boolean addXhsConfig(AddAgentInfoReqVo addReqVo, Long agentId, String userId) {
        //addReqVo.setXhsAcctTypeInfoReqVoList(CollectionUtil.isNotEmpty(addReqVo.getXhsAcctTypeInfoReqVoList()) ? addReqVo.getXhsAcctTypeInfoReqVoList().stream().filter(x -> org.apache.commons.lang3.StringUtils.isNoneBlank(x.getAcctId(), x.getAcctTypeName()) && x.getId() == null).collect(Collectors.toList()) : Collections.EMPTY_LIST);
        addReqVo.setXbotInfoReqVoList(CollectionUtil.isNotEmpty(addReqVo.getXbotInfoReqVoList()) ? addReqVo.getXbotInfoReqVoList().stream().filter(x -> org.apache.commons.lang3.StringUtils.isNoneBlank(x.getIp(), x.getClientId(), x.getCallbackUrl()) && x.getId() == null).collect(Collectors.toList()) : Collections.EMPTY_LIST);
        addReqVo.setXhsAppConfigInfoReqVoList(CollectionUtil.isNotEmpty(addReqVo.getXhsAppConfigInfoReqVoList()) ? addReqVo.getXhsAppConfigInfoReqVoList().stream().filter(x -> org.apache.commons.lang3.StringUtils.isNoneBlank(x.getAppid(), x.getSecret(), x.getConfigTypeCode()) && x.getId() == null).collect(Collectors.toList()) : Collections.EMPTY_LIST);
        //小红书代理商账号分类信息
//        if (CollectionUtil.isNotEmpty(addReqVo.getXhsAcctTypeInfoReqVoList())) {
//            List<XhsAcctTypeInfo> xhsAcctTypeInfoList = BeanUtil.copyToList(addReqVo.getXhsAcctTypeInfoReqVoList(), XhsAcctTypeInfo.class);
//            xhsAcctTypeInfoList.forEach(x -> {
//                x.setAgentId(agentId);
//                x.setCreateBy(userId);
//            });
//            xhsAcctTypeInfoMapper.insert(xhsAcctTypeInfoList);
//        }
        //xbot机器人配置
        if (CollectionUtil.isNotEmpty(addReqVo.getXbotInfoReqVoList())) {
            List<XbotInfo> xbotInfoList = BeanUtil.copyToList(addReqVo.getXbotInfoReqVoList(), XbotInfo.class);
            xbotInfoList.forEach(x -> {
                x.setAgentId(agentId);
                x.setCreateBy(userId);
            });
            xbotInfoMapper.insert(xbotInfoList);
        }
        //小红书应用配置信息
        if (CollectionUtil.isNotEmpty(addReqVo.getXhsAppConfigInfoReqVoList())) {

            List<String> appIds = addReqVo.getXhsAppConfigInfoReqVoList().stream().map(XhsAppConfigInfoReqVo::getAppid).distinct().collect(Collectors.toList());
            //校验appId重复
            Long count = xhsAppConfigInfoMapper.selectCount(new LambdaQueryWrapper<XhsAppConfigInfo>()
                    .in(XhsAppConfigInfo::getAppid, appIds));
            if (count > 0) {
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "appId已被录制，不可重复");
            }

            List<XhsAppConfigInfo> xhsAppConfigInfoList = BeanUtil.copyToList(addReqVo.getXhsAppConfigInfoReqVoList(), XhsAppConfigInfo.class);
            xhsAppConfigInfoList.forEach(x -> {
                x.setAgentId(agentId);
                x.setCallbackUrl(xhsRedirectUri);
                x.setCreateBy(userId);
            });
            xhsAppConfigInfoMapper.insert(xhsAppConfigInfoList);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Long id, AddAgentInfoReqVo reqVo, Long corporateId, String userId) {
        // 获取代理商信息
        AgentInfo agentInfo = agentInfoMapper.selectById(id);
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商信息不存在");
        }
        // 获取代理商类型
        SysDictItem agentType = sysDictItemMapper.selectOne(new LambdaQueryWrapper<>(SysDictItem.class).eq(SysDictItem::getDictTypeCode, "AGENT_TYPE").eq(SysDictItem::getDictItemValue, reqVo.getAgentType()));
        if (agentType == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "代理商类型不存在");
        }
        LambdaQueryWrapper<AgentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentInfo::getPlatformId, reqVo.getPlatformId())
                .eq(AgentInfo::getAgentName, reqVo.getAgentName())
                .eq(AgentInfo::getCorporateId, corporateId)
                .ne(AgentInfo::getId, id);
        if (agentInfoMapper.selectCount(wrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商名称已存在");
        }
        // 判断当前平台下代理商简称是否存在
        LambdaQueryWrapper<AgentInfo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(AgentInfo::getPlatformId, reqVo.getPlatformId())
                .eq(AgentInfo::getCorporateId, corporateId)
                .eq(AgentInfo::getShortName, reqVo.getShortName())
                .ne(AgentInfo::getId, id);
        if (agentInfoMapper.selectCount(lambdaQueryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商简称已存在");
        }
        agentInfo.setAgentName(reqVo.getAgentName());
        agentInfo.setShortName(reqVo.getShortName());
        agentInfo.setResponId(reqVo.getResponId());
        agentInfo.setAgentType(reqVo.getAgentType());
        agentInfo.setUpdateBy(userId);
        agentInfo.setUpdateTime(new Date());
        if (!this.updateById(agentInfo)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR.getCode(), "更新代理商失败");
        }
        //判断所属平台
        PlatformInfo platformInfo = platformInfoMapper.selectById(reqVo.getPlatformId());
        if (platformInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前平台信息不存在");
        }
        AgentInfoService proxy = (AgentInfoService) AopContext.currentProxy();

        // 当为巨量平台时，遍历新增配置信息
        if (platformInfo.getId().equals(GlobalConstant.PLATFORM_OCEAN_ID) || platformInfo.getId().equals(GlobalConstant.PLATFORM_TENCENT_ID)) {
            proxy.changeAgentConfigInfo(reqVo.getAgentConfigList(), agentInfo, userId);
        } else if (platformInfo.getId().equals(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
            //基础信息-域名配置
            proxy.changeAgentConfigInfo(reqVo.getAgentConfigList(), agentInfo, userId);

            //保存小红书配置信息（新增的数据才传过来，修改数据不传）
            proxy.addXhsConfig(reqVo, agentInfo.getId(), userId);
        }
        return true;
    }

    @Override
    public boolean changeAgentConfigInfo(List<AddAgentConfigReqVo> agentConfigList, AgentInfo agentInfo, String userId) {
        agentConfigList.forEach(config -> {
            // 判断当前配置类型是否存在
            LambdaQueryWrapper<AgentConfigInfo> agentConfigInfoQueryWrapper = new LambdaQueryWrapper<>();
            agentConfigInfoQueryWrapper.eq(AgentConfigInfo::getAgentId, agentInfo.getId())
                    .eq(AgentConfigInfo::getConfigTypeCode, config.getConfigTypeCode());
            AgentConfigInfo agentConfigInfo = agentConfigInfoMapper.selectOne(agentConfigInfoQueryWrapper);
            if (agentConfigInfo == null) {
                AgentConfigInfo agentConfigInfoInsert = new AgentConfigInfo();
                agentConfigInfoInsert.setAgentId(agentInfo.getId());
                agentConfigInfoInsert.setCreateBy(userId);
                agentConfigInfoInsert.setUpdateBy(userId);
                agentConfigInfoInsert.setConfigTypeCode(config.getConfigTypeCode());
                agentConfigInfoInsert.setConfig(config.getConfig());
                if (agentConfigInfoMapper.insert(agentConfigInfoInsert) != 1) {
                    throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "更新配置信息失败");
                }
            } else {
//                if (agentInfo.getAgentType() == 1 && StringUtils.hasLength(agentConfigInfo.getConfig()) && !agentConfigInfo.getConfig().equals("{}")) {
//                    return;
//                }
                agentConfigInfo.setConfig(mergeEditableAgentConfig(agentConfigInfo, config.getConfig()));
                agentConfigInfo.setConfigTypeCode(config.getConfigTypeCode());
                agentConfigInfo.setUpdateBy(userId);
                agentConfigInfo.setUpdateTime(new Date());
                if (agentConfigInfoMapper.updateById(agentConfigInfo) != 1) {
                    throw new BaseServiceException(ExceptionEnum.INSERT_ERROR.getCode(), "更新配置信息失败");
                }
            }
        });
        return true;
    }

    /** 已有应用配置仅允许编辑授权地址，防止页面脱敏值覆盖真实凭据。 */
    private String mergeEditableAgentConfig(AgentConfigInfo storedConfig, String submittedConfig) {
        String type = storedConfig.getConfigTypeCode();
        if (!"OCEAN_AD".equals(type) && !"OCEAN_QIANCHUAN".equals(type) && !"APP_INFO".equals(type)) {
            return submittedConfig;
        }
        // 未提交配置不应清空已保存的凭据。
        if (!StringUtils.hasText(submittedConfig)) {
            return storedConfig.getConfig();
        }
        try {
            JSONObject submitted = new JSONObject(submittedConfig);
            if (!submitted.has("authUrl")) {
                return storedConfig.getConfig();
            }
            if (!(submitted.get("authUrl") instanceof String)) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "authUrl 必须为字符串");
            }
            if (!StringUtils.hasText(storedConfig.getConfig())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "原始应用配置为空，请先完善应用配置");
            }
            JSONObject original = new JSONObject(storedConfig.getConfig());
            original.put("authUrl", submitted.getString("authUrl"));
            return original.toString();
        } catch (JSONException e) {
            // 不将配置或解析异常内容写入日志、响应，避免泄露 secret。
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "应用配置 JSON 格式错误");
        }
    }

    @Override
    public QueryAgentInfoRespVo findById(Long id) {
        return agentInfoMapper.findById(id);
    }

    @Override
    public Page<QueryAgentInfoRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String platformId, String agentName, Long agentId) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<AgentInfo> wrapper = new QueryWrapper<>();
        if (StringUtils.hasLength(platformId)) {
            wrapper.eq("platform.id", platformId);
        }
        if (StringUtils.hasLength(agentName)) {
            wrapper.like("t.agent_name", agentName);
        }
        if (agentId != null && agentId > 0L) {
            wrapper.eq("t.id", agentId);
        }
        return (Page<QueryAgentInfoRespVo>) agentInfoMapper.findPage(
                new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), corporateId, wrapper);
    }

    @Override
    public List<QueryAgentInfoRespVo> findList(Long corporateId, String platformId, String agentName, Long agentId, Integer agentType) {
        QueryWrapper<AgentInfo> wrapper = new QueryWrapper<>();
        if (StringUtils.hasLength(platformId)) {
            wrapper.eq("platform.id", platformId);
        }
        if (StringUtils.hasLength(agentName)) {
            wrapper.like("t.agent_name", agentName);
        }
        if (agentId != null && agentId > 0L) {
            wrapper.eq("t.id", agentId);
        }
        if (agentType != null) {
            wrapper.eq("t.agent_type", agentType);
        }
        return agentInfoMapper.findList(corporateId, wrapper);
    }

    @Override
    public List<Long> queryAgentIdByCorporateIdAndPlatform(Long corporateId, String platformId) {
        String redisKey = String.format(RedisKeyConstant.CORPORATE_AGENTS_KEY, corporateId);
        //这个缓存只缓存公司下代理商列表，不区分平台
        if (org.apache.commons.lang3.StringUtils.isBlank(platformId)) {
            if (redisUtils.exists(redisKey)) {
                return (List<Long>) redisUtils.getObj(redisKey);
            }
        }

        List<Long> agentIds = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                        .eq(AgentInfo::getCorporateId, corporateId)
                        .eq(org.apache.commons.lang3.StringUtils.isNotBlank(platformId), AgentInfo::getPlatformId, platformId))
                .stream().map(AgentInfo::getId).collect(Collectors.toList());

        if (org.apache.commons.lang3.StringUtils.isBlank(platformId)) {
            redisUtils.setObj(redisKey, agentIds);
        }
        return agentIds;
    }

    @Override
    public AgentInfo queryByCorporateIdAgentName(Long corporateId, String platformId, String agentName) {
        LambdaQueryWrapper<AgentInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AgentInfo::getCorporateId, corporateId)
                .eq(AgentInfo::getAgentName, agentName);
        if (StringUtils.hasLength(platformId)) {
            queryWrapper.eq(AgentInfo::getPlatformId, platformId);
        }
        return agentInfoMapper.selectOne(queryWrapper);
    }

    @Override
    public Long getEarliestAgentId(Long corporateId) {

        return agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
                        .eq(AgentInfo::getCorporateId, corporateId)
                        .orderByAsc(AgentInfo::getCreateTime) // 按创建时间升序排序
                        .select(AgentInfo::getId) // 只查询ID字段
                        .last("LIMIT 1")) // 限制结果为1条
                .stream()
                .findFirst()
                .map(AgentInfo::getId)
                .orElse(null);
    }

    @Override
    public List<Long> queryByPlatformIdAndAgentType( String platformId, Integer agentType) {
        LambdaQueryWrapper<AgentInfo> agentInfoLambdaQueryWrapper = new LambdaQueryWrapper<>(AgentInfo.class).select(AgentInfo::getId);
        if (StringUtils.hasLength(platformId)){
            agentInfoLambdaQueryWrapper.eq(AgentInfo::getPlatformId, platformId);
        }
        if (agentType != null){
            agentInfoLambdaQueryWrapper.eq(AgentInfo::getAgentType, agentType);
        }
        return this.listObjs(agentInfoLambdaQueryWrapper, obj->(Long) obj);
    }
}
