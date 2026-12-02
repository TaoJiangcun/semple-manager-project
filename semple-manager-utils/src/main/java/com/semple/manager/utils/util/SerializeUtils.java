package com.semple.manager.utils.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * 文件名：SerializeUtil.java
 * 描述：序列化工具
 * 作者：
 * 日期：2018年12月3日上午9:51:12
 */
@Slf4j
public class SerializeUtils {

	/**
	 * 构造方法
	 */
	private SerializeUtils() {
		throw new IllegalStateException("SerializeUtil class");
	}

	/**
	 * 序列化
	 * @param object 序列化对象
	 * @return
	 * 作者：
	 * 日期：2018年8月16日下午4:25:54
	 */
	public static byte[] serialize(Object object) {
		ObjectOutputStream oos = null;
		ByteArrayOutputStream baos = null;
		byte[] bytes = null;
		try {
			// 序列化
			baos = new ByteArrayOutputStream();
			oos = new ObjectOutputStream(baos);
			oos.writeObject(object);
			bytes = baos.toByteArray();
			return bytes;
		} catch (Exception ex) {
			log.error("序列化对象失败{}", ExceptionUtils.getStackTrace(ex));
		}
		return bytes;
	}

	/**
	 * 反序列化
	 * @param bytes 反序列化字节
	 * @return
	 * 作者：
	 * 日期：2018年8月16日下午4:26:00
	 */
	public static Object unserialize(byte[] bytes) {
		ByteArrayInputStream bais = null;
		try {
			// 反序列化
			bais = new ByteArrayInputStream(bytes);
			ObjectInputStream ois = new ObjectInputStream(bais);
			return ois.readObject();
		} catch (Exception ex) {
			log.error("反序列化对象失败{}", ExceptionUtils.getStackTrace(ex));
		}
		return bais;
	}

	/**
	 * 序列化list
	 * @param value
	 * @return
	 * @return: byte[]
	 * 作者: Leon
	 * 日期: 2018年9月25日
	 */
	public static <T> byte[] serialize(List<T> value) {
		if (value == null) {
			log.error("不能序列化空值");
		}
		byte[] rv = null;
		ByteArrayOutputStream bos = null;
		ObjectOutputStream os = null;
		try {
			bos = new ByteArrayOutputStream();
			os = new ObjectOutputStream(bos);
			for (T obj : value) {
				os.writeObject(obj);
			}
			os.writeObject(null);
			os.close();
			bos.close();
			rv = bos.toByteArray();
		} catch (Exception e) {
			log.error("序列化list失败：{0}" , ExceptionUtils.getStackTrace(e));
		}
		return rv;
	}

	/**
	 * 反序列化list
	 * @param in
	 * @return
	 * @return: List<T>
	 * 作者: Leon
	 * 日期: 2018年9月25日
	 */
	public static <T> List<T> unserializeForList(byte[] in) {
		List<T> list = new ArrayList<T>();
		ByteArrayInputStream bis = null;
		ObjectInputStream is = null;
		try {
			if (in != null) {
				bis = new ByteArrayInputStream(in);
				is = new ObjectInputStream(bis);
				while (true) {
					T obj = (T) is.readObject();
					if (obj == null) {
						break;
					} else {
						list.add(obj);
					}
				}
				is.close();
				bis.close();
			}
		} catch (Exception e) {
			log.error("反序列化list失败：{0}" , ExceptionUtils.getStackTrace(e));
		}
		return list;
	}

	public static Object unserializeMGMAmontData(byte[] bytes) {
		ByteArrayInputStream bais = null;

		try {
			bais = new ByteArrayInputStream(bytes);
			ObjectInputStream ois = new ObjectInputStream(bais);
			return ois != null ? ois.readObject() : null;
		} catch (Exception var3) {
			log.error("对未序列化的对象反序列化,反序列化失败!");
			return null;
		}
	}
}
