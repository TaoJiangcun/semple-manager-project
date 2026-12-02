package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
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
public class SysDictTypeAddReqVo implements Serializable {

	@NotBlank(message = "dictTypeName字典类型名称不能为空")
	private String dictTypeName;

	@NotBlank(message = "dictTypeCode字典类型代码不能为空")
	private String dictTypeCode;

	private String remark;

}