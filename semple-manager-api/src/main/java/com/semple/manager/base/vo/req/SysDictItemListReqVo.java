package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 描述：字典数据表
 * 作者：刘飞华
 * 日期：2023/03/28 17:07:14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysDictItemListReqVo implements Serializable {

	@NotNull(message = "pageNum当前页不能为空")
	@Min(value = 1, message = "pageNum当前页不能小于1")
	private int pageIndex;

	@NotNull(message = "pageSize每页的数量不能为空")
	private int pageSize;

	private String dictTypeCode;

	private String dictItemName;

	private Integer deleted;



}