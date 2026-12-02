package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.SysDeptMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.service.ocean.AuthService;
import com.semple.manager.base.service.ocean.CorporateConfigService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.FeiShuLoginReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.LoginRespVo;
import com.semple.manager.feign.out.FeiShuAuthFeignService;
import com.semple.manager.feign.out.FeiShuUserFeignService;
import com.semple.manager.out.vo.req.FeiShuGetUserAccessToken;
import com.semple.manager.out.vo.req.FeiShuGetUserInfo;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DevicesUtils;
import com.semple.manager.utils.util.RSAUtils;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className LoginServiceImpl
 * @date 2024/7/16
 * @description TODO
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private FeiShuAuthFeignService feiShuAuthFeignService;

    @Autowired
    private FeiShuUserFeignService feiShuUserFeignService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysDeptMapper sysDeptMapper;

    @Autowired
    private CorporateConfigService corporateConfigService;

    @Autowired
    private RedisUtils redisUtils;


    @Override
    public LoginRespVo FeiShuLogin(String userAgent, FeiShuLoginReqVo req) {
        // 获取appAccessToken
        String appAccessToken =  redisUtils.get(
                String.format(RedisKeyConstant.FEISHU_APP_ACCESS_TOKEN_KEY, req.getCorporateId())
        );
        if (!StringUtils.hasLength(appAccessToken)){
            log.error("获取appAccessToken失败");
            throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
        }
        // 获取userAccessToken
        FeiShuGetUserAccessToken feiShuGetUserAccessToken = new FeiShuGetUserAccessToken();
        feiShuGetUserAccessToken.setCode(req.getCode());
        feiShuGetUserAccessToken.setAppAccessToken(appAccessToken);
        Result<Map<String, String>> userAccessTokenResp = feiShuAuthFeignService.getUserAccessToken(feiShuGetUserAccessToken);
        if (!"000000".equals(userAccessTokenResp.getCode())){
            log.error("获取userAccessToken失败");
            throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
        }
        Map<String, String> userToken = userAccessTokenResp.getData();
        if (userToken.isEmpty()){
            throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
        }
        // 获取用户信息
        feiShuGetUserAccessToken.setAccessToken(userToken.get("access_token"));
        Result<FeiShuUserInfoRespVo> userMap = feiShuAuthFeignService.userInfo(feiShuGetUserAccessToken);
        FeiShuUserInfoRespVo userData = userMap.getData();
        if (userData == null){
            log.error("获取登录用户信息失败");
            throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
        }
        LambdaQueryWrapper<SysUser> userLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userLambdaQueryWrapper.eq(SysUser::getCorporateId, req.getCorporateId())
                .eq(SysUser::getOpenUserId, userData.getOpenID());
        SysUser sysUser = sysUserMapper.selectOne(userLambdaQueryWrapper);
        // 用户不存在则新增用户
        if (sysUser == null){
            // 新增用户
            // 获取飞书单个用户信息
            FeiShuGetUserInfo params = new FeiShuGetUserInfo();
            params.setOpenId(userData.getOpenID());
            params.setUserAccessToken(feiShuGetUserAccessToken.getAccessToken());
            Result<FeiShuUserInfoRespVo> userInfoRes = feiShuUserFeignService.getUserInfo(params);
            if (userInfoRes.getData() == null){
                log.error("获取飞书单个用户信息失败");
                throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
            }
            FeiShuUserInfoRespVo userInfo = userInfoRes.getData();
            sysUser = new SysUser();
            sysUser.setOpenUserId(userInfo.getOpenID());
            sysUser.setMobile(userInfo.getMobile());
            sysUser.setUserName(userInfo.getName());
            sysUser.setStatus("EMPLOYED");
            sysUser.setCorporateId(req.getCorporateId());
            sysUser.setAvatar(userInfo.getAvatarUrl());
            sysUser.setGender(userInfo.getGender());
            sysUser.setEmail(userInfo.getEmail());
            // 获取部门信息
            List<String> deptList = userInfo.getDeptIdList();
            // 当部门为0时，部门不存在
            if (!"0".equals(deptList.get(0))){
                LambdaQueryWrapper<SysDept> deptQuery = new LambdaQueryWrapper<>();
                deptQuery.eq(SysDept::getOpenDeptId, deptList.get(0));
                deptQuery.eq(SysDept::getCorporateId, req.getCorporateId());
                SysDept sysDept = sysDeptMapper.selectOne(deptQuery);
                if (sysDept == null) {
                    // 调用out服务，同步部门信息

                    log.error("部门不存在，user{}", userInfo);
                    throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
                }
                sysUser.setDeptId(sysDept.getId());
            }
            if (sysUserMapper.insert(sysUser) != 1){
                log.error("登录新增用户失败，user{}", userInfo);
                throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
            }
        }
        // 读取公司秘钥配置
       CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(
               sysUser.getCorporateId(), "TOKEN_KEY"
       );
        if (corporateConfig == null){
            log.error("获取公司配置信息失败， {}",sysUser.getCorporateId());
            throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
        }
        JSONObject tokenKeyJson = new JSONObject(corporateConfig.getConfig());
        PublicKey publicKey = RSAUtils.base64ToPublicKey(tokenKeyJson.getString("publicKey"));
        // 缓存飞书用户token， refresh_token
        JSONObject tokenData = new JSONObject();
        tokenData.put("access_token", userToken.get("access_token"));
        tokenData.put("refresh_token", userToken.get("refresh_token"));
        redisUtils.set(String.format(RedisKeyConstant.FEISHU_TOKEN_KEY,sysUser.getCorporateId(), sysUser.getId()),
                tokenData.toString(),60*60*24*20);
        // 生成平台token 、refresh_token并缓存
        Long weekDay =Instant.now().plus(Duration.ofDays(7)).toEpochMilli(); //获取7天后的时间错
        Long monthDay = Instant.now().plus(Duration.ofDays(20)).toEpochMilli(); // 获取30天后的时间戳
        JSONObject tokenParamsMap = new JSONObject();
        tokenParamsMap.put("userId", sysUser.getId());
        tokenParamsMap.put("corporateId", sysUser.getCorporateId());
        tokenParamsMap.put("deptId", sysUser.getDeptId());
        tokenParamsMap.put("timestamp", weekDay);
        String token= RSAUtils.encryptWithPublicKey(publicKey, tokenParamsMap.toString());
        JSONObject refreshParamsMap =  new JSONObject();
        refreshParamsMap.put("userId", sysUser.getId());
        refreshParamsMap.put("corporateId", sysUser.getCorporateId());
        refreshParamsMap.put("deptId", sysUser.getDeptId());
        refreshParamsMap.put("timestamp", monthDay);
        String refreshToken= RSAUtils.encryptWithPublicKey(publicKey, refreshParamsMap.toString());
        JSONObject platformToken = new JSONObject();
        platformToken.put("access_token", token);
        platformToken.put("refresh_token", refreshToken);
        if (DevicesUtils.isMobileDevice(userAgent)) {
            if (DevicesUtils.isFeiShuDevice(userAgent)){
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE, sysUser.getCorporateId(), sysUser.getId()),
                        platformToken.toString(),60*60*24*20);
            } else {
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE, sysUser.getCorporateId(), sysUser.getId()),
                        platformToken.toString(),60*60*24*20);
            }
        } else {
            if (DevicesUtils.isFeiShuDevice(userAgent)) {
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC, sysUser.getCorporateId(), sysUser.getId()),
                        platformToken.toString(),60*60*24*20);
            } else {
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC, sysUser.getCorporateId(), sysUser.getId()),
                        platformToken.toString(),60*60*24*20);
            }
        }
        return new LoginRespVo(token,refreshToken);
    }

    @Override
    public LoginRespVo RefreshToken(String userAgent, Long corporateId, String refreshToken) {
        boolean isMobile = DevicesUtils.isMobileDevice(userAgent);
        // 解密refreshToken
        CorporateConfigRespVo corporateConfig = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(
                corporateId, "TOKEN_KEY"
        );
        if (corporateConfig == null ){
            log.error("获取公司配置信息失败， {}",corporateId);
            throw new BaseServiceException(ExceptionEnum.LOGIN_ERROR);
        }
        JSONObject tokenKeyJson = new JSONObject(corporateConfig.getConfig());
        PrivateKey privateKey = RSAUtils.base64ToPrivateKey(tokenKeyJson.getString("privateKey"));
        String decryptRefreshToken = RSAUtils.decryptWithPrivateKey(privateKey, refreshToken);
        if (StringUtils.isEmpty(decryptRefreshToken)){
            log.error("用户refreshToken解密失败，corporateId{}", corporateId);
            throw new BaseServiceException(ExceptionEnum.REFRESH_TOKEN_ERROR);
        }
        // 判断refreshToken是否过期
        JSONObject refreshTokenDecrypt =   new JSONObject(decryptRefreshToken);
        if (refreshTokenDecrypt.getLong("timestamp") < Instant.now().toEpochMilli()){
            throw new BaseServiceException(ExceptionEnum.REFRESH_TOKEN_EXPIRE);
        }
        // 获取用户信息
        SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getCorporateId, corporateId)
                .eq(SysUser::getId, refreshTokenDecrypt.getString("userId")));
        if (sysUser == null){
            log.error("用户不存在，corporateId{},userId{}", corporateId, refreshTokenDecrypt.getString("userId"));
            throw new BaseServiceException(ExceptionEnum.USER_NOT_EXISTS);
        }
        // 获取历史登录信息
        String tokenInfo;
        if (isMobile) {
            if (DevicesUtils.isFeiShuDevice(userAgent)) {
                tokenInfo = redisUtils.get(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE, corporateId, sysUser.getId()));

            } else {
                tokenInfo = redisUtils.get(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE, corporateId, sysUser.getId()));
            }
        } else {
            if (DevicesUtils.isFeiShuDevice(userAgent)) {
                tokenInfo = redisUtils.get(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC, corporateId, sysUser.getId()));
            } else {
                tokenInfo = redisUtils.get(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC, corporateId, sysUser.getId()));
            }
        }
        if (StringUtils.isEmpty(tokenInfo)){
            throw new BaseServiceException(ExceptionEnum.NOT_LOGIN);
        }
        JSONObject tokenJson = new JSONObject(tokenInfo);
        if (!refreshToken.equals(tokenJson.getString("refresh_token"))){
            throw new BaseServiceException(ExceptionEnum.REFRESH_TOKEN_ERROR);
        }
        // 生成新的token和refreshToken
        Long weekDay =Instant.now().plus(Duration.ofDays(7)).toEpochMilli(); //获取7天后的时间错
        Long monthDay = Instant.now().plus(Duration.ofDays(20)).toEpochMilli(); // 获取30天后的时间戳
        JSONObject tokenParamsMap =  new JSONObject();
        tokenParamsMap.put("userId", sysUser.getId());
        tokenParamsMap.put("corporateId", sysUser.getCorporateId());
        tokenParamsMap.put("deptId", sysUser.getDeptId());
        tokenParamsMap.put("timestamp", weekDay);
        PublicKey publicKey = RSAUtils.base64ToPublicKey(tokenKeyJson.getString("publicKey"));
        String token= RSAUtils.encryptWithPublicKey(publicKey, tokenParamsMap.toString());
        JSONObject refreshParamsMap = new JSONObject();
        refreshParamsMap.put("userId", sysUser.getId());
        refreshParamsMap.put("corporateId", sysUser.getCorporateId());
        refreshParamsMap.put("deptId", sysUser.getDeptId());
        refreshParamsMap.put("timestamp", monthDay);
        refreshToken= RSAUtils.encryptWithPublicKey(publicKey, refreshParamsMap.toString());
        JSONObject platformToken = new JSONObject();
        platformToken.put("access_token", token);
        platformToken.put("refresh_token", refreshToken);
        if (isMobile){
            if (DevicesUtils.isFeiShuDevice(userAgent)) {
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE, sysUser.getCorporateId(), sysUser.getId()), platformToken.toString(),60*60*24*20);
            } else {
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE, sysUser.getCorporateId(), sysUser.getId()), platformToken.toString(),60*60*24*20);
            }
        } else {
            if (DevicesUtils.isFeiShuDevice(userAgent)) {
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC, sysUser.getCorporateId(), sysUser.getId()), platformToken.toString(),60*60*24*20);
            } else {
                redisUtils.set(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC, sysUser.getCorporateId(), sysUser.getId()), platformToken.toString(),60*60*24*20);
            }
        }
        return new LoginRespVo(token,refreshToken);
    }

    @Override
    public boolean FeiShuLogout(String userAgent, Long corporateId, String userId) {
        if (DevicesUtils.isMobileDevice(userAgent)){
            if (DevicesUtils.isFeiShuDevice(userAgent)) {
                redisUtils.delete(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE, corporateId, userId));
                // 判断pc端登录信息是否存在，不存在，删除飞书平台key
                if (!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC,corporateId, userId))
                        &&!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC,corporateId, userId))
                        && !redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE,corporateId, userId))){
                    redisUtils.delete(String.format(RedisKeyConstant.FEISHU_TOKEN_KEY, corporateId, userId));
                }
            } else {
                redisUtils.delete(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE, corporateId, userId));
                // 判断pc端登录信息是否存在，不存在，删除飞书平台key
                if (!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC,corporateId, userId))
                        &&!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC,corporateId, userId))
                        && !redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE,corporateId, userId))){
                    redisUtils.delete(String.format(RedisKeyConstant.FEISHU_TOKEN_KEY, corporateId, userId));
                }
            }
        } else {
            if (DevicesUtils.isFeiShuDevice(userAgent)) {
                redisUtils.delete(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC, corporateId, userId));
                // 判断pc端登录信息是否存在，不存在，删除飞书平台key
                if (!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE,corporateId, userId))
                        &&!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC,corporateId, userId))
                        && !redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE,corporateId, userId))){
                    redisUtils.delete(String.format(RedisKeyConstant.FEISHU_TOKEN_KEY, corporateId, userId));
                }
            } else {
                redisUtils.delete(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC, corporateId, userId));
                if (!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE,corporateId, userId))
                        &&!redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC,corporateId, userId))
                        && !redisUtils.exists(String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE,corporateId, userId))){
                    redisUtils.delete(String.format(RedisKeyConstant.FEISHU_TOKEN_KEY, corporateId, userId));
                }
            }
        }
        return true;
    }

}
