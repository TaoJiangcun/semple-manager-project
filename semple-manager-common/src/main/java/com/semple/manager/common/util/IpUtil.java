package com.semple.manager.common.util;

import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @ClassName IpUtil
 * @Description ip获取
 * @Author aofaming
 * @Date 2024/1/24 17:18
 * @Version 1.0
 */
@Slf4j
public class IpUtil {


    public static String getIpAddr2(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
            // 多次反向代理后会有多个ip值，第一个ip才是真实ip
            if (ip.indexOf(",") != -1) {
                ip = ip.split(",")[0];
            }
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }


    public static String getClientIp(HttpServletRequest request) {
        String ip = null;
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("x-forwarded-for");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-Ip");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-Ip");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("entrust-client-ip");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip.trim())) {
                InetAddress inetAddress = null;
                try {
                    inetAddress = InetAddress.getLocalHost();
                } catch (UnknownHostException e) {
                    log.error("获取IP地址失败");
                }
                ip = inetAddress.getHostAddress();
            }
        }
        //多级 方向代理
        if (ip.indexOf(",") > 0) {
            ip = ip.substring(0, ip.indexOf(",")).trim();
        }

        return ip;
    }


    public static void main(String[] args) {



        String content = "【账户转账】\\n转出账户ID：1782141849523332\\n转入账户ID：1782141849523333\\n转入金额：5287.19\\n转入账户ID：3232323\\n转入金额：587.19\\n@星裴小助手  ";

        String payAccoutIdStrRegx = "转出账户ID(\\：|\\:){1}([a-zA-Z0-9]|\\d)+";
        String payAccoutIdRegx1 = "[a-zA-Z0-9]+";
        String payAccoutIdRegx2 = "\\d+";
        String payAccountIdStr = MsgMatcherUtil.getMatcher(payAccoutIdStrRegx, content);

        String payAccountId = MsgMatcherUtil.getMatcher(payAccoutIdRegx1, payAccountIdStr);
        if (StringUtils.isBlank(payAccountId)) {
            payAccountId = MsgMatcherUtil.getMatcher(payAccoutIdRegx2, payAccountIdStr);
        }
        Pattern pattern = Pattern.compile("转入账户ID(\\：|\\:){1}(\\d+)\\s*转入金额(\\：|\\:){1}((\\d|\\.)*)");
        List<Map<String, String>> collectAccoutIdList = new ArrayList<>();
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            Map<String, String> map = new HashMap<>();
            map.put("accountId", matcher.group(2));
            map.put("amount", matcher.group(4));
            collectAccoutIdList.add(map);
        }
        System.out.println("转出账户"+payAccountId);
        System.out.println("转入账户："+ JsonUtils.toJson(collectAccoutIdList));
    }
}
