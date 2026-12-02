package com.semple.manager.base.vo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName SysDictItemRespVo
 * @Description 字典数据表
 * @Author aofaming
 * @Date 2024/7/1 11:35
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysDictItemRespVo implements Serializable {

	private Integer dictItemId;

	private String dictTypeCode;

	private String dictItemName;

	private String dictItemValue;

	private int sort;

	private Integer deleted;

	private String remark;

	private String createBy;

	private Date createTime;

	private String updateBy;

	private Date updateTime;

}