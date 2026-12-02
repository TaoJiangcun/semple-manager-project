package com.semple.manager.data.run;

import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.SquidLog;
import com.semple.manager.data.bean.SquidUserPage;
import com.semple.manager.data.entity.SquidLogUserCountBean;
import com.semple.manager.data.mapper.SquidLogMapper;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.data.util.SquidTimestampUtil;
import com.semple.manager.utils.util.DateUtils;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@Order(1)
@Slf4j
public class SquidLogListener implements CommandLineRunner, DisposableBean {


    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private RedissonClientTemplate redissonClientTemplate;

    // 控制线程生命周期
    private volatile boolean running = true;

    private Thread consumerThread;

    @Override
    public void run(String... args) {
        consumerThread = new Thread(this::consumeLogs, "squid-log-consumer");
        consumerThread.setDaemon(false);
        consumerThread.start();
        log.info("Squid 日志消费者已启动");
    }


    private void consumeLogs() {
        while (running) {
            try {
                List<String> list = redisUtils.blpop(5, "squid:logs"); // 非永久阻塞，便于退出
                if (CollectionUtils.isEmpty(list)) continue;

                String rawJson = list.get(0);
//                log.info("Squid 日志: {}", rawJson);
                processLog(rawJson);
            } catch (Exception e) {
                log.error("处理 Squid 日志异常", e);
            }
        }
    }

    private void processLog(String rawJson) {
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONObject squid = root.getJSONObject("squid");
            String rfc931 = squid.optString("rfc931", "-").trim();
            if ("-".equals(rfc931)) return; // 忽略匿名用户

            // 安全校验
            String bytesStr = squid.optString("bytes", "0");
            long bytes = isNumeric(bytesStr) ? Long.parseLong(bytesStr) : 0L;

            String timestamp = squid.optString("timestamp");
            String serverIp = root.getJSONObject("fields").optString("server_ip", "unknown");
            String day = parseDayFromTimestamp(timestamp); // 提取 yyyy-MM-dd

            String cacheKey = buildUserCacheKey(day, rfc931, serverIp);

            // 使用 Redis Hash 或自定义结构更高效，但此处保留原逻辑
            updateCacheAtomic(cacheKey, squid, bytes, serverIp, day);
        } catch (Exception e) {
            log.warn("解析日志失败: {}", rawJson, e);
        }
    }


    private void updateCacheAtomic(String key, JSONObject squid, long bytes, String serverIp, String day) {
        boolean locked = false;
        // 锁key
        String lockKey = "lock:" + key;
        try {
            // 锁时间建议缩短，避免阻塞
            locked = redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 10, 3);
            if (!locked) {
                log.warn("获取锁超时，跳过处理: {}", key);
                return;
            }

            SquidLogUserCountBean bean = (SquidLogUserCountBean) redisUtils.getObj(key);
            if (bean == null) {
                bean = new SquidLogUserCountBean();
                bean.setLoginTotalNum(0);
                bean.setTotalTraffic(0L);
                bean.setSquidUserPages(new ArrayList<>());
            }

            // 更新计数
            bean.setLoginTotalNum(bean.getLoginTotalNum() + 1);
            bean.setTotalTraffic(bean.getTotalTraffic() + bytes);
            bean.setLatestLoginTime(SquidTimestampUtil.parseSquidTimestamp(squid.getString("timestamp")));
            SquidUserPage page = new SquidUserPage();
            page.setUserAccount(squid.getString("rfc931").trim());
            page.setUrl(squid.getString("url"));
            page.setTime(DateUtils.strToDateTime(
                    SquidTimestampUtil.parseSquidTimestamp(squid.getString("timestamp")),
                    DateUtils.DATETIME_FORMAT_SSS
            ));
            page.setServerIp(serverIp);
            bean.getSquidUserPages().add(page);
            redisUtils.setObjex(key, bean, 172800); // 48小时
        } catch (Exception e) {
            log.error("更新缓存失败: {}", key, e);
        } finally {
            if (locked) {
                redissonClientTemplate.unlock(lockKey);
            }
        }
    }

    private String buildUserCacheKey(String day, String user, String serverIp) {
        return String.format(DataConstants.SQUID_LOG_USER_KEY, day, user, serverIp);
    }

    private String parseDayFromTimestamp(String ts) {
        try {
            String parsed = SquidTimestampUtil.parseSquidTimestamp(ts);
            return DateUtils.dateTimeToStr(
                    DateUtils.strToDateTime(parsed, DateUtils.DATETIME_FORMAT_SSS),
                    DateUtils.DATE_DEFAULT_SHORT_FORMAT
            );
        } catch (Exception e) {
            log.warn("时间戳解析失败: {}", ts);
            return DateUtils.dateToStr(new Date(), DateUtils.DATE_DEFAULT_SHORT_FORMAT);
        }
    }

    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return false;
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public void destroy() {
        log.info("正在停止 Squid 日志消费者...");
        running = false;
        if (consumerThread != null && consumerThread.isAlive()) {
            try {
                consumerThread.interrupt();
                consumerThread.join(5000);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        log.info("Squid 日志消费者已停止");
    }
}
