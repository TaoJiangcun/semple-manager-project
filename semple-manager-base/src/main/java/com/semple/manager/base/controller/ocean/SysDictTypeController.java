package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.ocean.SysDictTypeService;
import com.semple.manager.base.vo.req.SysDictTypeAddReqVo;
import com.semple.manager.base.vo.req.SysDictTypeListReqVo;
import com.semple.manager.base.vo.req.SysDictTypeUpdateReqVo;
import com.semple.manager.base.vo.resp.SysDictTypeRespVo;
import com.semple.manager.utils.util.Result;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 描述：字典类型表
 * 作者：aofaming
 * 日期：2024/07/02 17:07:14
 */
@RestController
@RequestMapping("/sysDictType")
public class SysDictTypeController {

	@Autowired
	private SysDictTypeService sysDictTypeService;

	/**
	 * 查询字典类型表列表
	 *
	 * @param record 请求参数
	 * @return SysDictTypeResp
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@PostMapping("/querySysDictTypeList")
	public Result<Page<SysDictTypeRespVo>> querySysDictTypeList(@RequestBody @Valid SysDictTypeListReqVo record) {
		return Result.success(sysDictTypeService.querySysDictTypeList(record));
	}

	/**
	 * 添加字典类型表
	 *
	 * @param record 请求参数
	 * @return Result<Integer>
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@PostMapping("/saveSysDictType")
	public Result<Integer> saveSysDictType(@RequestBody @Valid SysDictTypeAddReqVo record) {
		return Result.success(sysDictTypeService.saveSysDictType(record));
	}

	/**
	 * 删除字典类型表
	 *
	 * @param ids 请求参数
	 * @return Result<Integer>
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@GetMapping("/deleteSysDictType")
	public Result<Integer> deleteSysDictType(String ids) {
		return Result.success(sysDictTypeService.deleteSysDictType(ids));
	}

	/**
	 * 更新字典类型表
	 *
	 * @param record 请求参数
	 * @return Result<Integer>
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@PostMapping("/updateSysDictType")
	public Result<Integer> updateSysDictType(@RequestBody @Valid SysDictTypeUpdateReqVo record) {
		return Result.success(sysDictTypeService.updateSysDictType(record));
	}

}