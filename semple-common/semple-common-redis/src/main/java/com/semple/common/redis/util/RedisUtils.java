package com.semple.common.redis.util;

import com.semple.manager.utils.util.SerializeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import redis.clients.jedis.Transaction;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.params.SetParams;
import redis.clients.jedis.resps.ScanResult;
import redis.clients.jedis.resps.Tuple;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * @filename RedisUtils
 * @description Redis工具类
 * @autor aofaming
 * @date 2023/5/23 10:25
 */
@Slf4j
public class RedisUtils {
    /**
     * lua语言判断是否删除锁
     */
    private static final String RELEASE_LOCK_SCRIPT = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";


    private JedisPool pool;


    public RedisUtils(JedisPool pool) {
        this.pool = pool;
    }

    /**
     * 写入缓存
     *
     * @param key
     * @param value
     * @return boolean
     * @author aofaming
     * @date 2023/5/23 11:38
     */
    public boolean set(String key, String value) {

        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.set(key, value);
            return true;
        } catch (Exception e) {
            log.info("set异常 key:{},value:{},异常信息:{}", key, value, ExceptionUtils.getStackTrace(e));
            return false;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 写入缓存并设置过期时间
     *
     * @param key
     * @param value
     * @param expireTime 过期时间（单位:s）
     * @return boolean
     * @author aofaming
     * @date 2023/5/23 11:38
     */
    public boolean set(String key, String value, int expireTime) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.setex(key, expireTime, value);
            return true;
        } catch (Exception e) {
            log.info("set异常 key:{},value:{},expireTime:{},异常信息:{}", key, value, expireTime,
                    ExceptionUtils.getStackTrace(e));
            return false;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }


    /***
     * 获取事物
     * @return
     */
    public Transaction multi() {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.multi();
        } catch (Exception e) {
            log.info("获取事物异常：{}",
                    ExceptionUtils.getStackTrace(e));
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }


    /**
     * 获取有序集合
     * @param key
     * @param max
     * @param min
     * @param start
     * @param size
     * @return
     */
    public List<Tuple> zrevrangeByScoreWithScores(String key, double max, double min, int start, int size){
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.zrevrangeByScoreWithScores(key, max, min, start, size);
            return jedis.zrevrangeByScoreWithScores(key, max, min, start, size);
        } catch (Exception e) {
            log.info("获取事物异常：{}",
                    ExceptionUtils.getStackTrace(e));
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }

    /**
     * 读取缓存
     *
     * @param key
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/23 11:40
     */
    public String get(String key) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.get(key);
        } catch (Exception e) {

        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }


    public Object get(byte[] keyByte) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();

            byte[] data =  jedis.get(keyByte);
            if (data == null){
                return null;
            }
            return SerializeUtils.unserialize(data);
        } catch (Exception e) {
            log.info("get 异常信息:{}",ExceptionUtils.getStackTrace(e));
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }



    public double zscore(String key, String member) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.zscore(key, member);
        } catch (Exception e) {
            log.info("zscore异常 key:{},member:{},异常信息:{}", key, member, ExceptionUtils.getStackTrace(e));
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return 0;
     }


     public Long zcount(String key,double min,double max){
         Jedis jedis = null;
         try {
             jedis = pool.getResource();
             return jedis.zcount(key, min, max);
         } catch (Exception e) {
             log.info("zscore异常 key:{},异常信息:{}", key,ExceptionUtils.getStackTrace(e));
         } finally {
             if (jedis != null) {
                 jedis.close();
             }
         }
         return 0L;
     }


    /***
     * 自增
     * @author aofaming
     * @date 2024/5/22 14:22
     * @param key
     * @return Long
     */
    public Long incr(String key) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.incr(key);
        } catch (Exception e) {

        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return 0L;
    }

    /**
     * 写入Map数据
     *
     * @param key
     * @param field
     * @param value
     * @return boolean
     * @author aofaming
     * @date 2023/5/23 13:59
     */
    public boolean hset(String key, String field, String value) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.hset(key, field, value);
            return true;
        } catch (Exception e) {
            log.info("hset异常 key:{},field:{},value:{},异常信息:{}", key, field, value, ExceptionUtils.getStackTrace(e));
            return false;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 写入Map数据并设置过期时间
     *
     * @param key
     * @param field
     * @param value
     * @param expireTime 过期时间（单位:s）
     * @return boolean
     * @author aofaming
     * @date 2023/5/23 13:59
     */
    public boolean hset(String key, String field, String value, int expireTime) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.hset(key, field, value);
            jedis.expire(key, expireTime);
            return true;
        } catch (Exception e) {
            log.info("hset异常 key:{},field:{},value:{},expireTime:{},异常信息:{}", key, field, value, expireTime,
                    ExceptionUtils.getStackTrace(e));
            return false;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 批量写入Map数据
     *
     * @param key
     * @param map
     * @return boolean
     * @author aofaming
     * @date 2023/5/23 14:00
     */
    public boolean hmset(String key, Map<String, String> map) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.hmset(key, map);
            return true;
        } catch (Exception e) {
            log.info("hmset异常 key:{},map:{},异常信息:{}", key, map, ExceptionUtils.getStackTrace(e));
            return false;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 批量写入Map数据并设置过期时间
     *
     * @param key
     * @param map
     * @param expireTime 过期时间（单位:s）
     * @return boolean
     * @author aofaming
     * @date 2023/5/23 14:01
     */
    public boolean hmset(String key, Map<String, String> map, int expireTime) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.hmset(key, map);
            jedis.expire(key, expireTime);
            return true;
        } catch (Exception e) {
            log.info("hmset异常 key:{},map:{},expireTime:{},异常信息:{}", key, map, expireTime,
                    ExceptionUtils.getStackTrace(e));
            return false;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 读取map数据
     *
     * @param key
     * @param field
     * @return java.lang.String
     * @author aofaming
     * @date 2023/5/23 14:02
     */
    public String hget(String key, String field) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.hget(key, field);
        } catch (Exception e) {
            log.info("hget异常 key:{},field:{},异常信息:{}", key, field, ExceptionUtils.getStackTrace(e));
            return null;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 批量读取map数据
     *
     * @param key
     * @param fields
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @author aofaming
     * @date 2023/5/23 14:03
     */
    public List<String> hmget(String key, String... fields) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.hmget(key, fields);
        } catch (Exception e) {
            log.info("hmget异常 key:{},fields:{},异常信息:{}", key, fields, ExceptionUtils.getStackTrace(e));
            return null;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 读取Map所有数据
     *
     * @param key
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @author aofaming
     * @date 2023/5/23 14:04
     */
    public Map<String, String> hgetAll(String key) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.hgetAll(key);
        } catch (Exception e) {
            log.info("hgetAll异常 key:{},异常信息:{}", key, ExceptionUtils.getStackTrace(e));
            return null;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 删除缓存
     *
     * @param key
     * @return boolean
     * @author aofaming
     * @date 2023/5/23 11:40
     */
    public boolean delete(String key) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.del(key);
            return true;
        } catch (Exception e) {
            log.info("delete异常 key:{},异常信息:{}", key, ExceptionUtils.getStackTrace(e));
            return false;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 分布式锁-加锁
     *
     * @param key     键
     * @param value   值
     * @param seconds 有效期 单位秒
     * @return java.lang.Boolean
     * @author aofaming
     * @date 2019/5/31 16:03
     */
    public Boolean lock(String key, String value, int seconds) {
        if (StringUtils.isEmpty(key)) {
            return false;
        }
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            String result = jedis.set(key, value, SetParams.setParams().nx().ex(seconds));
            return "OK".equalsIgnoreCase(result);
        } catch (Exception e) {

        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }

        return Boolean.FALSE;
    }

    /**
     * 分布式锁-删除锁
     *
     * @param key   键
     * @param value 值
     * @return void
     * @author aofaming
     * @date 2019/5/31 16:04
     */
    public void unlock(String key, String value) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            /**为保证原子性，采用官网推荐的是 用Lua 脚本来实现*/
            jedis.eval(RELEASE_LOCK_SCRIPT, Collections.singletonList(key), Collections.singletonList(value));
        } catch (Exception e) {
            log.error("分布式锁解锁异常 key:{}, value:{}, 异常信息:{}", key, value, ExceptionUtils.getStackTrace(e));
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 判断是否存在某个key
     *
     * @param key 键
     * @return Boolean
     * @author aofaming
     * @date 2019/5/31 16:04
     */
    public Boolean exists(String key) {
        if (StringUtils.isEmpty(key)) {
            return false;
        }
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.exists(key);
        } catch (Exception e) {
            log.error("判断是否存在某个key异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return false;
    }

    /**
     * 保存对象到redis
     *
     * @param key     键
     * @param seconds 有效期（秒）
     * @param value   值
     * @return String
     * 作者：
     * 日期：2018年12月11日下午4:41:25
     */
    public String setObjex(String key, Object value, int seconds) {
        String result = null;
        if (StringUtils.isBlank(key)) {
            return result;
        }
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            byte[] serialize = SerializeUtils.serialize(value);
            result = jedis.setex(key.getBytes(), seconds, serialize);
        } catch (Exception e) {
            log.error("保存对象到redis异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return result;
    }


    /**
     * 保存对象到redis
     *
     * @param key     键
     * @param value   值
     * @return String
     * 作者：
     * 日期：2018年12月11日下午4:41:25
     */
    public String setObj(String key, Object value) {
        String result = null;
        if (StringUtils.isBlank(key)) {
            return result;
        }
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            byte[] serialize = SerializeUtils.serialize(value);
            result = jedis.set(key.getBytes(), serialize);
        } catch (Exception e) {

        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return result;
    }

    /**
     * 从redis里获取对应对象
     *
     * @param key 键
     * @return Object
     * 作者：sz05392_Leo
     * 日期：2016年5月2日下午4:28:06
     */
    public Object getObj(String key) {
        Object obj = null;
        if (StringUtils.isBlank(key)) {
            return obj;
        }
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            byte[] bs = jedis.get(key.getBytes());
            if (null == bs) {
                return obj;
            }
            return SerializeUtils.unserialize(bs);
        } catch (Exception e) {
            log.error("从redis里获取对应对象异常！");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }

    /***
     * 遍历key
     * @author aofaming
     * @date 2023/12/6 11:28
     * @param pattern
     * @return Set<String>
     */
    public TreeSet<String> keys(String pattern) {
        TreeSet<String> keys = new TreeSet<String>();
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            keys.addAll(jedis.keys(pattern));
        } catch (Exception e) {
            log.error("获取keys发生异常！");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return keys;
    }

    /***
     * 获取key剩余过期时间
     * @author aofaming
     * @date 2023/12/6 11:29
     * @param key
     * @return Long
     */
    public Long ttl(String key) {
        if (StringUtils.isEmpty(key)) {
            return null;
        }
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.ttl(key);
        } catch (Exception e) {
            log.error("获取key剩余过期时间 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return 0L;
    }


    /***
     * 获取list列表中的数据
     * @author aofaming
     * @date 2024/3/6 15:44
     * @param key
     * @param startIndex
     * @param endIndex
     * @return List<String>
     */
    public List<String> lrange(String key, int startIndex, int endIndex) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.lrange(key, startIndex, endIndex);
        } catch (Exception e) {
            log.error("获取list列表中的数据 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }

    public List<String> lrange(String key, Long startIndex, Long endIndex) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.lrange(key, startIndex, endIndex);
        } catch (Exception e) {
            log.error("获取list列表中的数据 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }

    public void lpush(String key, List<String> values) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            for (String value : values) {
                jedis.lpush(key, value.trim());
            }
        } catch (Exception e) {
            log.error("向map中push 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }


    public void lpush(String key, String values) {
        Jedis jedis = null;
        try {
            jedis.lpush(key, values.trim());
        } catch (Exception e) {
            log.error("向map中push 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }


    public List<String> blpop(int timeout, String key) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            List<byte[]> bs =jedis.blpop(timeout,key.getBytes());
            if (bs != null && bs.size() > 0) {
                // BLPOP 返回 [key, value]
                byte[] valueBytes = bs.get(1);
                String value = new String(valueBytes, StandardCharsets.UTF_8);
                return Collections.singletonList(value);
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("向map中push 异常,异常信息：{}", ExceptionUtils.getThrowables(e));
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return null;
    }

    /***
     * 获取list列表中的长度
     * @author aofaming
     * @date 2024/4/1 14:16
     * @param key
     * @return Long
     */
    public Long llen(String key) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.llen(key);
        } catch (Exception e) {
            log.error("获取list列表中的长度 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return 0L;
    }

    /***
     * 移除key 中指定的值
     * @author aofaming
     * @date 2024/4/1 18:12
     * @param key
     * @param value

     */
    public void lrem(String key, String value) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            jedis.lrem(key, 0, value);
        } catch (Exception e) {
            log.error("移除key 中指定的值 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /***
     * 获取key剩余过期时间
     * @param key
     * @param expireTime
     * @return
     */
    public Long expire(String key, int expireTime) {
        if (StringUtils.isEmpty(key)) {
            return null;
        }
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            return jedis.expire(key, expireTime);
        } catch (Exception e) {
            log.error("获取key剩余过期时间 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return 0L;
    }


    /***
     * 移除key 中指定的值
     * @author aofaming
     * @date 2024/4/1 18:12
     * @param key
     * @param list

     */
    public void lrem(String key, List<String> list) {
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            for (String value : list) {
                jedis.lrem(key, 0, value);
            }
        } catch (Exception e) {
            log.error("移除key 中指定的值 异常");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }


    /***
     * @author feilong
     * @description // 获取指定key下面所有的key
     * @date 2024/7/18 上午9:40
     * @param pattern  key匹配路径
     * @param count  获取数量， -1表示全部获取
     * @return * @return {@link List< String> }
     **/
    public List<String> scan(String pattern, int count) {
        List<String> keys = new ArrayList<>();

        ScanParams scanParams = new ScanParams().match(pattern);
        if (count > 0) {
            scanParams.count(count);
        }
        String cursor = ScanParams.SCAN_POINTER_START;
        Jedis jedis = null;
        try {
            jedis = pool.getResource();
            do {
                ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
                cursor = scanResult.getCursor();
                keys.addAll(scanResult.getResult());
            } while (!ScanParams.SCAN_POINTER_START.equals(cursor));
        } catch (Exception e) {
            log.error("scan keys发生异常！");
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
        return keys;
    }


    public Jedis getJedis() {
        return pool.getResource();
    }

}
