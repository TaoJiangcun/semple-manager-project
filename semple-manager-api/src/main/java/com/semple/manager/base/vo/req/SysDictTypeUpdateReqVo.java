package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * 描述：字典类型表
 * 作者：刘飞华
 * 日期：2023/03/28 17:07:14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysDictTypeUpdateReqVo implements Serializable {

	@NotNull(message = "dictTypeId字典类型ID不能为空")
	private Integer dictTypeId;

	private String dictTypeName;

	private String dictTypeCode;

	private Integer deleted;

	private String remark;

}