package com.semple.manager.gateway.filter;

import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.gateway.config.GateWayConfig;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.DevicesUtils;
import com.semple.manager.utils.util.RSAUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.security.PrivateKey;

/**
 * @ClassName AutherFilter
 * @Description 拦截器
 * @Author aofaming
 * @Date 2024/7/17 17:17
 * @Version 1.0
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AutherFilter implements GlobalFilter {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private GateWayConfig gateWayConfig;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().toString();
        HttpHeaders headers = exchange.getRequest().getHeaders();
        String token = headers.getFirst("accessToken");
        String refreshToken = headers.getFirst("refreshToken");
        String corporateId = headers.getFirst("corporateId");
        String userAgent = headers.getFirst("user-agent");        //刷新token
        log.info("path:{}",path);
        if(gateWayConfig.getAllowedPaths().contains(path)){
            return chain.filter(exchange);
        }
        if (!StringUtils.hasText(token)) {
            return unauthorized(exchange, "100002","accessToken参数缺失!");
        }
        if (!StringUtils.hasText(corporateId)) {
            return unauthorized(exchange, "100002","corporateId参数缺失!");
        }
        try {
            String redisPrivateKeykey =   String.format(RedisKeyConstant.CORPORATE_PRIVATEKEY_KEY,corporateId);
            if (redisUtils.exists(redisPrivateKeykey)) {
                String  pKey =redisUtils.get(redisPrivateKeykey);
                PrivateKey privateKey = RSAUtils.base64ToPrivateKey(pKey);
                String decryptToken = null;
                try {
                    decryptToken =RSAUtils.decryptWithPrivateKey(privateKey, token);
                }catch (Exception e){
                    log.error("解析token异常:{}", ExceptionUtils.getThrowables(e));
                    return unauthorized(exchange, ExceptionEnum.PLATFORM_USER_TOKEN_EXPIRE);
                }
                log.info("解析 decryptToken :{} ",decryptToken);
                if (!StringUtils.isEmpty(decryptToken)) {
                    JSONObject tokenJson = new JSONObject(decryptToken);
                    String userId = tokenJson.getString("userId");
                    Long corporate = tokenJson.getLong("corporateId");
                    String deptId = "";
                    if(!tokenJson.isNull("deptId")){
                        deptId = tokenJson.getString("deptId");
                    }
                    Long timestamp = tokenJson.getLong("timestamp");
                    String redisTokenkey;
                    if (DevicesUtils.isMobileDevice(userAgent)){
                        if (DevicesUtils.isFeiShuDevice(userAgent)) {
                            redisTokenkey = String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_MOBILE,corporate,userId);
                        } else {
                            redisTokenkey = String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_MOBILE,corporate,userId);
                        }
                    } else {
                        if (DevicesUtils.isFeiShuDevice(userAgent)) {
                            redisTokenkey = String.format(RedisKeyConstant.PLATFORM_TOKEN_FS_KEY_PC,corporate,userId);
                        } else {
                            redisTokenkey = String.format(RedisKeyConstant.PLATFORM_TOKEN_KEY_PC,corporate,userId);
                        }
                    }
                    if (!redisUtils.exists(redisTokenkey)) {
                        log.error("redis中 token不存在！token:{}",token);
                        return unauthorized(exchange, ExceptionEnum.PLATFORM_USER_TOKEN_EXPIRE);
                    }else{
                       JSONObject jsonObject = new JSONObject(redisUtils.get(redisTokenkey));
                       String access_token = jsonObject.getString("access_token");
                       if(!access_token.equals(token)){
                           log.error("redis中 不相等！token:{}",token);
                           return unauthorized(exchange, ExceptionEnum.PLATFORM_USER_TOKEN_EXPIRE);
                       }

                    }
                    //获取当前时间戳，与token 时间戳比较 如果大于则token过期
                    Long currentTimestamp = System.currentTimeMillis();
                    if (currentTimestamp > timestamp) {
                        log.error("token 已过期！token:{}",token);
                        return unauthorized(exchange, ExceptionEnum.PLATFORM_USER_TOKEN_EXPIRE);
                    }

                    exchange.getRequest().mutate().header("userId", userId)
                                .header("deptId", deptId).header("corporateId", corporateId).build();

                } else {
                    log.error("token 解密失败！token:{}",token);
                    return unauthorized(exchange, ExceptionEnum.PLATFORM_USER_TOKEN_EXPIRE);
                }
            } else {
                log.error("获取公司配置失败,redis中 不存在 {}", redisPrivateKeykey);
                return unauthorized(exchange, "100002","获取公司配置失败，请检查公司id!");
            }

            return chain.filter(exchange);
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            log.error("解析token异常:{}", ExceptionUtils.getThrowables(e));
            return unauthorized(exchange, ExceptionEnum.SYSTEM_ERROR);
        }

    }


    /**
     * 认证失败时返回
     *
     * @param exchange 转换
     * @param message  返回的信息
     * @return Mono<Void>
     * @author 刘飞华
     * @date: 2023/4/19 14:43
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange,String code, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.OK);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        String body = "{\"code\":"+code+",\"msg\":\"" + message + "\"}";
        return exchange.getResponse()
                .writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body.getBytes())));
    }

    /**
     * 认证失败时返回
     *
     * @param exchange 转换
     * @param message  返回的信息
     * @return Mono<Void>
     * @author 刘飞华
     * @date: 2023/4/19 14:43
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, ExceptionEnum e) {
        exchange.getResponse().setStatusCode(HttpStatus.OK);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        String body = "{\"code\":"+e.getCode()+",\"msg\":\"" + e.getMsg() + "\"}";
        return exchange.getResponse()
                .writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body.getBytes())));
    }
}
