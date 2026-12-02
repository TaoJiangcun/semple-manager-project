package com.semple.manager.base.vo.resp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName SysDictTypeRespVo
 * @Description 字典类型表
 * @Author aofaming
 * @Date 2024/7/1 11:35
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysDictTypeRespVo implements Serializable {

	private Integer dictTypeId;

	private String dictTypeName;

	private String dictTypeCode;

	private Integer deleted;

	private String remark;

	private String createBy;

	private Date createTime;

	private String updateBy;

	private Date updateTime;

}