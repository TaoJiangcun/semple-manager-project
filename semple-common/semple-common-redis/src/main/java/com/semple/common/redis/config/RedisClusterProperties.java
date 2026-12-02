package com.semple.common.redis.config;

import com.semple.common.redis.util.RedisUtils;
import lombok.Data;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

//import org.redisson.Redisson;
//import org.redisson.api.RedissonClient;
//import org.redisson.config.Config;

/**
 * @filename RedisClusterProperties
 * @description 配置Redis集群连接信息
 * @autor aofaming
 * @date 2023/5/23 10:50
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "spring.redis.cluster")
public class RedisClusterProperties {

	/**redis集群节点*/
	private String host;

	private Integer port;

	private Integer db;
	/**redis集群连接超时时间（毫秒）*/
	private Integer timeout;
	/**redis集群连接池最大连接数*/
	private Integer maxActive;
	/**redis集群连接池中的最小空闲连接*/
	private Integer minIdle;
	/**redis集群连接池中的最大空闲连接*/
	private Integer maxIdle;
	/**redis集群连接池最大阻塞等待时间*/
	private Long maxWaitMillis;
	/**redis集群在获取连接的时候检查有效性*/
	private Boolean testOnBorrow;
	/**redis集群在空闲时检查有效性*/
	private Boolean testWhileIdle;

	private Integer soTimeout;

	private Integer maxAttempts;

	private String password;

	private JedisPool pool;

//	@Bean
//	public JedisCluster jedisCluster() {
//		Set<HostAndPort> nodesSet = new HashSet<>();
//		String[] nodesArr = nodes.split(",");
//		for (String node : nodesArr) {
//			String[] hostAndPort = node.split(":");
//			nodesSet.add(new HostAndPort(hostAndPort[0], Integer.parseInt(hostAndPort[1])));
//		}
//		JedisPoolConfig poolConfig = new JedisPoolConfig();
//		poolConfig.setMaxTotal(maxActive);
//		poolConfig.setMaxIdle(maxIdle);
//		poolConfig.setMinIdle(minIdle);
//		poolConfig.setMaxWaitMillis(maxWaitMillis);
//		poolConfig.setTestOnBorrow(testOnBorrow);
//		poolConfig.setTestWhileIdle(testWhileIdle);
//		if(StringUtils.isEmpty(password)) {
//			return new JedisCluster(nodesSet, timeout, poolConfig);
//		}else {
//			return new JedisCluster(nodesSet, timeout,soTimeout,maxAttempts,password, poolConfig);
//		}
//	}

	@Bean
	public JedisPool jedisPool(){
		if (pool != null){
			return pool;
		}
		if (password != null && !"".equals(password)) {
			// redis 设置了密码
			pool = new JedisPool(jedisPoolConfig(),host,port,timeout,password,db==null?0:db);
		} else {
			// redis 未设置密码
			pool = new JedisPool(jedisPoolConfig(),host,port,timeout);
		}
		return pool;
	}


	public JedisPoolConfig jedisPoolConfig(){
		JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
		jedisPoolConfig.setMaxTotal(maxActive);
		jedisPoolConfig.setMaxIdle(maxIdle);
		jedisPoolConfig.setMaxWaitMillis(maxWaitMillis);
		jedisPoolConfig.setTestOnBorrow(testOnBorrow);
		jedisPoolConfig.setMaxWaitMillis(maxWaitMillis);
		jedisPoolConfig.setTestOnBorrow(testOnBorrow);
		jedisPoolConfig.setTestWhileIdle(testWhileIdle);
		jedisPoolConfig.setJmxEnabled(false);
		return jedisPoolConfig;
	}



	@Bean
	public RedisUtils redisUtils(JedisPool jedisPool) {
		return new RedisUtils(jedisPool);
	}

	/**
	 * Redisson集群配置
	 * @return org.redisson.api.RedissonClient
	 * @author
	 * @date 2019/6/3 8:48
	 */
	@Bean
	public RedissonClient getRedisson() {
		String address = "redis://"+host+":"+port;
		RedissonClient redisson = null;
		Config config = new Config();
		SingleServerConfig serverConfig =config.useSingleServer()
				.setAddress(address).setTimeout(3000)
				.setConnectionPoolSize(64).setConnectionMinimumIdleSize(10);
		if (password != null && !"".equals(password)) {
			serverConfig.setPassword(password);
		}
		redisson = Redisson.create(config);
		//可通过打印redisson.getConfig().toJSON().toString()来检测是否配置成功
		return redisson;
	}
}
