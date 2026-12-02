package com.semple.manager.base.vo.req;
import jakarta.validation.constraints.NotBlank;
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
public class SysDictItemAddReqVo implements Serializable {

	@NotBlank(message = "dictTypeCode字典类型代码不能为空")
	private String dictTypeCode;

	@NotBlank(message = "dictItemName字典项名称不能为空")
	private String dictItemName;

	@NotBlank(message = "dictItemValue字典项值不能为空")
	private String dictItemValue;

	@NotNull(message = "sort排序不能为空")
	private Integer sort;

	private Integer deleted;

	private String remark;

}