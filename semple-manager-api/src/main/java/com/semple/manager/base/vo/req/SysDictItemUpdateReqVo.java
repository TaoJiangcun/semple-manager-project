package com.semple.manager.base.vo.req;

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
public class SysDictItemUpdateReqVo implements Serializable {

	@NotNull(message = "dictItemId字典项ID不能为空")
	private Integer dictItemId;

	private String dictTypeCode;

	private String dictItemName;

	private String dictItemValue;

	private int sort;

	private String remark;

}