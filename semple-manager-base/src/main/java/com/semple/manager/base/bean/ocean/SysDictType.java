package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName SysDictType
 * @Description 字典类型表
 * @Author aofaming
 * @Date 2024/6/28 13:48
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysDictType implements Serializable {

	//字典类型ID
	@TableId(type = IdType.AUTO)
	private Integer dictTypeId;

	//字典类型名称
	private String dictTypeName;

	//字典类型代码
	private String dictTypeCode;

	//备注
	private String remark;

	//记录状态 0 不可用，1 可用
	private Integer deleted;

	//创建人
	private String createBy;

	//创建时间
	private Date createTime;

	//更新人
	private String updateBy;

	//更新时间
	private Date updateTime;
}
