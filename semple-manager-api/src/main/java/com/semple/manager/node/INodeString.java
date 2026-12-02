package com.semple.manager.node;

import java.io.Serializable;
import java.util.List;

/**
 * @auther ZZW
 * @date 2023/9/13 9:59
 * @desc
 */
public interface INodeString<T> extends Serializable {

	/**
	 * 主键
	 *
	 * @return Integer
	 */
	String getId();

	/**
	 * 父主键
	 *
	 * @return Integer
	 */
	String getParentId();

	/**
	 * 子孙节点
	 *
	 * @return List
	 */
	List<? extends INodeString<T>> getChildren();

	/**
	 * 是否有子孙节点
	 *
	 * @return Boolean
	 */
	default Boolean getHasChildren() {
		return false;
	}

}
