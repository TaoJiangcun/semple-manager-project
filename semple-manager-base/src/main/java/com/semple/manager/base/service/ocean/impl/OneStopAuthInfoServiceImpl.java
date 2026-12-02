package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentConfigInfo;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.OneStopAuthInfo;
import com.semple.manager.base.bean.xhs.XhsAcctTypeInfo;
import com.semple.manager.base.bean.xhs.XhsAppConfigInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentConfigInfoMapper;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.OneStopAuthInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsAcctTypeInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsAppConfigInfoMapper;
import com.semple.manager.base.service.ocean.OneStopAuthInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.GlobalConstant;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className OneStopAuthInfoServiceImpl
 * @date 2024/7/29
 * @description 一站式授权服务实现类
 */
@Service
@Slf4j
public class OneStopAuthInfoServiceImpl extends ServiceImpl<OneStopAuthInfoMapper, OneStopAuthInfo> implements OneStopAuthInfoService {
    @Autowired
    private OneStopAuthInfoMapper oneStopAuthInfoMapper;

    @Autowired
    private AgentConfigInfoMapper agentConfigInfoMapper;

    @Autowired
    private AgentInfoMapper agentInfoMapper;

    /**
     * 小红书授权回调地址
     */
    @Value("${xhs.auth.redirectUri:''}")
    public String xhsRedirectUri;

    @Autowired
    private XhsAppConfigInfoMapper xhsAppConfigInfoMapper;

    @Autowired
    private XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Long insert(String userId, OneStopAuthInfo oneStopAuthInfo) {
        // 判断当前代理商，授权类型是否存在
        LambdaQueryWrapper<OneStopAuthInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OneStopAuthInfo::getAgentId, oneStopAuthInfo.getAgentId())
                .eq(OneStopAuthInfo::getAuthTypeCode, oneStopAuthInfo.getAuthTypeCode());
        if (oneStopAuthInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商存在相同的授权类型");
        }

        AgentInfo agentInfo = agentInfoMapper.selectById(oneStopAuthInfo.getAgentId());
        if (agentInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前代理商不存在");
        }
        if (GlobalConstant.PLATFORM_OCEAN_ID.equals(agentInfo.getPlatformId())||GlobalConstant.PLATFORM_TENCENT_ID.equals(agentInfo.getPlatformId())) {
            // 巨量/腾讯-判断当前代理商配置信息是否填写
            LambdaQueryWrapper<AgentConfigInfo> agentConfigInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
            agentConfigInfoLambdaQueryWrapper.eq(AgentConfigInfo::getAgentId, oneStopAuthInfo.getAgentId())
                    .eq(AgentConfigInfo::getConfigTypeCode, oneStopAuthInfo.getAuthTypeCode())
                    .eq(AgentConfigInfo::getDeleted, 1);
            AgentConfigInfo agentConfigInfo = agentConfigInfoMapper.selectOne(agentConfigInfoLambdaQueryWrapper);
            if (agentConfigInfo == null || agentConfigInfo.getConfig().equals("{}")) {
                if(GlobalConstant.PLATFORM_OCEAN_ID.equals(agentInfo.getPlatformId())){
                    throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "无法提交，当前巨量代理商授权应用的appid和secret未填写，请先填写");
                } else if(GlobalConstant.PLATFORM_TENCENT_ID.equals(agentInfo.getPlatformId())){
                    throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "无法提交，当前腾讯代理商授权应用的appid和secret未填写，请先填写");
                }
            }
        } else if (ObjectUtil.equal(agentInfo.getPlatformId(), GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)) {
            // 小红书-判断当前代理商配置信息是否填写
            XhsAppConfigInfo xhsAppConfigInfo = xhsAppConfigInfoMapper.selectOne(new LambdaQueryWrapper<XhsAppConfigInfo>()
                    .eq(XhsAppConfigInfo::getConfigTypeCode, oneStopAuthInfo.getAuthTypeCode())
                    .eq(XhsAppConfigInfo::getAgentId, oneStopAuthInfo.getAgentId()));
            if (xhsAppConfigInfo == null || org.apache.commons.lang3.StringUtils.isAnyBlank(xhsAppConfigInfo.getAppid(), xhsAppConfigInfo.getSecret())) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "无法提交，当前小红书代理商授权应用的appid和secret未填写，请先填写");
            }
        }

        oneStopAuthInfo.setAuthStatusCode("UNAUTHORIZED");
        oneStopAuthInfo.setCreateBy(userId);
        oneStopAuthInfo.setUpdateBy(userId);
        if (oneStopAuthInfoMapper.insert(oneStopAuthInfo) != 1) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return oneStopAuthInfo.getId();
    }

    @Override
    public boolean update(String userId, Long id, OneStopAuthInfo req) {
        OneStopAuthInfo oneStopAuthInfo = oneStopAuthInfoMapper.selectById(id);
        if (oneStopAuthInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "当前授权信息不存在");
        }
        if (!oneStopAuthInfo.getAuthTypeCode().equals(req.getAuthTypeCode())) {
            oneStopAuthInfo.setAuthTypeCode(req.getAuthTypeCode());
        }
        if (!oneStopAuthInfo.getAccountOwner().equals(req.getAccountOwner())) {
            oneStopAuthInfo.setAccountOwner(req.getAccountOwner());
        }
        if (!oneStopAuthInfo.getAuthAccount().equals(req.getAuthAccount())) {
            oneStopAuthInfo.setAuthAccount(req.getAuthAccount());
        }
        oneStopAuthInfo.setUpdateBy(userId);
        oneStopAuthInfo.setUpdateTime(null);
        return oneStopAuthInfoMapper.updateById(oneStopAuthInfo) == 1;
    }

    @Override
    public Boolean updateAuthStatusCode(Long agentId, String authUser, String authTypeCode, String authStatusCode) {
        LambdaQueryWrapper<OneStopAuthInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OneStopAuthInfo::getAgentId, agentId)
                .eq(OneStopAuthInfo::getAuthTypeCode, authTypeCode);
        OneStopAuthInfo oneStopAuthInfo = oneStopAuthInfoMapper.selectOne(queryWrapper);
        if (oneStopAuthInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未找到该授权信息");
        }
        oneStopAuthInfo.setAuthStatusCode(authStatusCode);
        if (StringUtils.hasLength(authUser)) {
            oneStopAuthInfo.setUpdateBy(authUser);
        }
        oneStopAuthInfo.setUpdateTime(new Date());
        return oneStopAuthInfoMapper.updateById(oneStopAuthInfo) == 1;
    }

    @Override
    public String auth(String authUser, Long id) {
        OneStopAuthInfo oneStopAuthInfo = oneStopAuthInfoMapper.selectById(id);
        if (oneStopAuthInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未找到该授权信息");
        }

        String authUrl = null;

        AgentInfo agentInfo = agentInfoMapper.selectById(oneStopAuthInfo.getAgentId());
        if (GlobalConstant.PLATFORM_OCEAN_ID.equals(agentInfo.getPlatformId())|| GlobalConstant.PLATFORM_TENCENT_ID.equals(agentInfo.getPlatformId())) {
            //巨量 生成授权链接
            LambdaQueryWrapper<AgentConfigInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(AgentConfigInfo::getAgentId, oneStopAuthInfo.getAgentId())
                    .eq(AgentConfigInfo::getConfigTypeCode, oneStopAuthInfo.getAuthTypeCode());
            AgentConfigInfo agentConfigInfo = agentConfigInfoMapper.selectOne(queryWrapper);
            if (agentConfigInfo == null || agentConfigInfo.getConfig().equals("{}")) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "请补全代理授权配置信息");
            }
            JSONObject config = new JSONObject(agentConfigInfo.getConfig());
            authUrl = config.getString("authUrl");
            authUrl = authUrl.replace("your_custom_params", oneStopAuthInfo.getAgentId() + "_" + oneStopAuthInfo.getAccountOwner() + "_" + authUser);
            if (authUrl.contains("your_redirect_uri") && config.has("resetUrl")){
                authUrl = authUrl.replace("your_redirect_uri", config.getString("resetUrl"));
            }
        } else if (GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID.equals(agentInfo.getPlatformId())) {
            //小红书 生成授权链接
            String url = "https://ad-market.xiaohongshu.com/auth?appId={APPID}&scope=[%22report_service%22,%22ad_query%22,%22ad_manage%22,%22account_manage%22]&redirectUri={REDIRECTURI}&state={APPID}";

            //根据授权类型，小红书应用配置表获取应用信息
            XhsAppConfigInfo xhsAppConfigInfo = xhsAppConfigInfoMapper.selectOne(new LambdaQueryWrapper<XhsAppConfigInfo>()
                    .eq(XhsAppConfigInfo::getConfigTypeCode, oneStopAuthInfo.getAuthTypeCode())
                    .eq(XhsAppConfigInfo::getAgentId, agentInfo.getId()));
            String appId = xhsAppConfigInfo.getAppid();
            try {
                xhsRedirectUri = URLEncoder.encode(xhsRedirectUri, StandardCharsets.UTF_8.toString());
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            authUrl = url.replace("{APPID}",appId).replace("{REDIRECTURI}", xhsRedirectUri);
        }
        return authUrl;
    }

    @Override
    public Page<OneStopAuthInfoRespVo> findPage(Long corporateId, Integer pageIndex, Integer pageSize, String accountOwner) {
        PageRequest pageRequest = PageUtil.buildPageRequest(pageIndex, pageSize);
        QueryWrapper<OneStopAuthInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .eq("agent_info.corporate_id",corporateId)
                .orderByDesc("t.create_time");
        if (StringUtils.hasLength(accountOwner)) {
            queryWrapper.like("t.account_owner", accountOwner);
        }
        return oneStopAuthInfoMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    @Override
    public List<OneStopAuthInfoRespVo> findByAgentIdAndAuthTypeCode(Long agentId, String AuthTypeCode) {
        QueryWrapper<OneStopAuthInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("t.deleted", 1)
                .orderByDesc("t.create_time");
        if (agentId != null && agentId > 0L) {
            queryWrapper.eq("t.agent_id", agentId);
        }
        if (StringUtils.hasLength(AuthTypeCode)) {
            queryWrapper.eq("t.auth_type_code", AuthTypeCode);
        }

        List<OneStopAuthInfoRespVo> oneStopAuthInfoMapperList = oneStopAuthInfoMapper.findList(queryWrapper);
        if (CollectionUtil.isNotEmpty(oneStopAuthInfoMapperList) && agentId != null) {
            AgentInfo agentInfo = agentInfoMapper.selectById(agentId);
            if (ObjectUtil.equal(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID, agentInfo.getPlatformId())) {
                List<String> authTypeCodes = oneStopAuthInfoMapperList.stream().map(OneStopAuthInfoRespVo::getAuthTypeCode).distinct().collect(Collectors.toList());

                Map<String, String> xhsAppConfigMap = xhsAppConfigInfoMapper.selectList(new LambdaQueryWrapper<XhsAppConfigInfo>()
                        .in(XhsAppConfigInfo::getConfigTypeCode, authTypeCodes).eq(XhsAppConfigInfo::getAgentId,agentId)).stream().collect(Collectors.toMap(XhsAppConfigInfo::getConfigTypeCode, XhsAppConfigInfo::getAppid, (x1, x2) -> x1));
                oneStopAuthInfoMapperList.forEach(x -> x.setAppId(xhsAppConfigMap.get(x.getAuthTypeCode())));
            }
        }
        return oneStopAuthInfoMapperList;
    }

    @Override
    public Boolean updateAuthInfo(OneStopAuthInfo oneStopAuthInfo) {
        LambdaUpdateWrapper<OneStopAuthInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OneStopAuthInfo::getId, oneStopAuthInfo.getId());
        updateWrapper.set(OneStopAuthInfo::getAuthAccount, oneStopAuthInfo.getAuthAccount());
        updateWrapper.set(OneStopAuthInfo::getAccountOwner, oneStopAuthInfo.getAccountOwner());
        return baseMapper.update(updateWrapper) > 0;
    }

    @Override
    public List<String> queryXhsAppTypeList(Long agentId) {
        List<XhsAppConfigInfo> xhsAppConfigInfoList = xhsAppConfigInfoMapper.selectList(new LambdaQueryWrapper<XhsAppConfigInfo>().eq(XhsAppConfigInfo::getAgentId, agentId));
        if (CollectionUtil.isEmpty(xhsAppConfigInfoList)) {
            return Collections.EMPTY_LIST;
        }
        return xhsAppConfigInfoList.stream().map(XhsAppConfigInfo::getConfigTypeCode).collect(Collectors.toList());
    }

    @Override
    public XhsAppConfigInfo querySecretByAppId(String appId) {
        List<XhsAppConfigInfo> xhsAppConfigInfoList = xhsAppConfigInfoMapper.selectList(new LambdaQueryWrapper<XhsAppConfigInfo>().eq(XhsAppConfigInfo::getAppid, appId));
        if (CollectionUtil.isEmpty(xhsAppConfigInfoList)) {
            return null;
        }
        return xhsAppConfigInfoList.get(0);
    }

    @Override
    public Boolean changeAuthStatusCode(String appId, String authStatusCode, String acctId, String virtualSellerId) {
        //获取一站式授权信息
        XhsAppConfigInfo xhsAppConfigInfo = this.querySecretByAppId(appId);
        if (xhsAppConfigInfo == null) {
            return false;
        }

        List<OneStopAuthInfo> oneStopAuthInfoList = baseMapper.selectList(new LambdaQueryWrapper<OneStopAuthInfo>()
                .eq(OneStopAuthInfo::getAgentId, xhsAppConfigInfo.getAgentId())
                .eq(OneStopAuthInfo::getAuthTypeCode, xhsAppConfigInfo.getConfigTypeCode()));
        if (CollectionUtil.isEmpty(oneStopAuthInfoList)) {
            return false;
        }

        //更新代理商账户信息
        if (org.apache.commons.lang3.StringUtils.isNoneBlank(acctId, virtualSellerId)) {
            XhsAcctTypeInfo xhsAcctTypeInfo = xhsAcctTypeInfoMapper.selectOne(new LambdaQueryWrapper<XhsAcctTypeInfo>()
                    .eq(XhsAcctTypeInfo::getAgentId, xhsAppConfigInfo.getAgentId()));

            AgentInfo agentInfo = agentInfoMapper.selectById(xhsAppConfigInfo.getAgentId());

            if (xhsAcctTypeInfo == null) {
                xhsAcctTypeInfo = new XhsAcctTypeInfo();
            }
            xhsAcctTypeInfo.setAcctId(acctId);
            xhsAcctTypeInfo.setAgentId(xhsAppConfigInfo.getAgentId());
            xhsAcctTypeInfo.setVirtualSellerId(virtualSellerId);
            xhsAcctTypeInfo.setAcctTypeName(agentInfo.getAgentName());
            xhsAcctTypeInfoMapper.insertOrUpdate(xhsAcctTypeInfo);
        }

        OneStopAuthInfo oneStopAuthInfo = oneStopAuthInfoList.get(0);
        oneStopAuthInfo.setAuthStatusCode(authStatusCode);
        return baseMapper.updateById(oneStopAuthInfo) > 0;
    }

    @Override
    public String getOceanAccessToken(Long agentId, String acctTypeClassName) {

        //千川、ad的token key
        String tokenKey = null;
        //千川、ad的配置类型
        String authTypeCode = null;
        if ("巨量千川".equals(acctTypeClassName)) {
            tokenKey = RedisKeyConstant.OCEAN_QIANCHUAN_ACCESS_TOKEN_KEY;
            authTypeCode = BaseConstant.AGENT_TYPE_OCEAN_QIANCHUAN;
        } else if ("巨量广告".equals(acctTypeClassName) || "信息流".equals(acctTypeClassName) || "本地推".equals(acctTypeClassName) || "巨量星图".equals(acctTypeClassName)) {
            tokenKey = RedisKeyConstant.OCEAN_AD_ACCESS_TOKEN_KEY;
            authTypeCode = BaseConstant.AGENT_TYPE_OCEAN_AD;
        } else {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "暂不支持的账户分类类型：" + acctTypeClassName);
        }

        //根据数据库agenid获取授权用户id
        List<OneStopAuthInfoRespVo> authInfoList = findByAgentIdAndAuthTypeCode(agentId, authTypeCode);
        if (CollectionUtils.isEmpty(authInfoList)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "获取授权人信息失败");
        }

        String accountOwner = authInfoList.get(0).getAccountOwnerId();
        String accessTokenKey = String.format(tokenKey, agentId, accountOwner);

        String accessToken = null;
        if (redisUtils.exists(accessTokenKey)) {
            accessToken = redisUtils.hget(accessTokenKey, "accessToken");
        } else {
            log.error("调用巨量查询转账单信息时，获取巨量千川token失败，key:{}", accessTokenKey);
            throw new BaseServiceException(ExceptionEnum.OCEAN_ACCESS_TOKEN_EXPIRE);
        }
        return accessToken;
    }
}
