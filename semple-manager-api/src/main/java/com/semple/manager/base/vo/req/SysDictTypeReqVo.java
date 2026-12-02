package com.semple.manager.base.vo.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 描述：字典类型表
 * 作者：刘飞华
 * 日期：2023/03/28 17:07:14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysDictTypeReqVo implements Serializable {

	//@NotBlank(message = "dictTypeId字典类型ID不能为空")
	private Integer dictTypeId;

	//@NotBlank(message = "dictTypeName字典类型名称不能为空")
	private String dictTypeName;

	//@NotBlank(message = "dictTypeCode字典类型代码不能为空")
	private String dictTypeCode;

	//@NotBlank(message = "status状态(1:正常，0:停用)不能为空")
	private Integer deleted;

	//@NotBlank(message = "remark备注不能为空")
	private String remark;

	//@NotBlank(message = "createdBy创建人不能为空")
	private String createBy;

	//@NotBlank(message = "createdDate创建日期不能为空")
	private Date createTime;

	//@NotBlank(message = "updatedBy更新人不能为空")
	private String updateBy;

	//@NotBlank(message = "updatedDate更新日期不能为空")
	private Date updateTime;

}