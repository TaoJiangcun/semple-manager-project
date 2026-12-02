package com.semple.common.redis.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @filename RedissonClientTemplate
 * @description 分布式锁客户端
 * @autor
 * @date 2019/6/1 21:51
 */
@Component
@Slf4j
public class RedissonClientTemplate {

	@Autowired
	private RedissonClient redissonClient;

	/**锁默认失效时间(单位:秒)*/
	public static final long LOCK_EXPIRE = 20L;

	/**
	 * 加锁
	 * @param lockKey 锁名称
	 * @return org.redisson.api.RLock
	 * @author
	 * @date 2019/6/3 8:41
	 */
	public RLock lock(String lockKey) {
		RLock lock = redissonClient.getLock(lockKey);
		lock.lock(LOCK_EXPIRE, TimeUnit.SECONDS);
		lock.lock();
		return lock;
	}

	/**
	 * 加锁
	 * @param lockKey 锁名称
	 * @param leaseTime 锁失效时间（单位：秒）
	 * @return org.redisson.api.RLock
	 * @author
	 * @date 2019/6/3 8:42
	 */
	public RLock lock(String lockKey, long leaseTime) {
		RLock lock = redissonClient.getLock(lockKey);
		lock.lock(leaseTime, TimeUnit.SECONDS);
		return lock;
	}

	/**
	 * 加锁
	 * @param lockKey 锁名称
	 * @param unit 时间单位
	 * @param timeout 加锁时间（时间单位由unit确定）
	 * @return org.redisson.api.RLock
	 * @author
	 * @date 2019/6/3 8:43
	 */
	public RLock lock(String lockKey, TimeUnit unit, long timeout) {
		RLock lock = redissonClient.getLock(lockKey);
		lock.lock(timeout, unit);
		return lock;
	}

	/**
	 * 加锁
	 * 获取锁定（如果可用）并立即返回值true。
	 * 如果锁定不可用，则此方法将立即返回值false
	 * @param lockKey 锁名称
	 * @param unit 时间单位
	 * @param waitTime 等待时间（时间单位由unit确定）
	 * @param leaseTime 失效时间（时间单位由unit确定）
	 * @return boolean
	 * @author
	 * @date 2019/6/3 8:45
	 */
	public boolean tryLock(String lockKey, TimeUnit unit, long waitTime, long leaseTime) {
		RLock lock = redissonClient.getLock(lockKey);
		try {
			return lock.tryLock(waitTime, leaseTime, unit);
		} catch (InterruptedException e) {
			return false;
		}
	}

	/**
	 * 解锁
	 * @param lockKey 锁名称
	 * @return void
	 * @author
	 * @date 2019/6/3 8:46
	 */
	public void unlock(String lockKey) {
		/**优化解锁代码避免出现：attempt to unlock lock, not locked by current thread by node id:xx异常*/
		RLock lock = redissonClient.getLock(lockKey);
		try {
			if (lock.isLocked() && lock.isHeldByCurrentThread()) {
				lock.unlock();
			}
		} catch (Exception ex) {
			log.error("Redisson解锁异常：{0}", ExceptionUtils.getThrowables(ex));
		}
	}

	/**
	 * 解锁
	 * @param lock lock对象
	 * @return void
	 * @author
	 * @date 2019/6/3 8:47
	 */
	public void unlock(RLock lock) {
		lock.unlock();
	}

}
