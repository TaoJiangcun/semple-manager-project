package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.service.ocean.SysDictItemService;
import com.semple.manager.base.vo.req.SysDictItemAddReqVo;
import com.semple.manager.base.vo.req.SysDictItemListReqVo;
import com.semple.manager.base.vo.req.SysDictItemReqVo;
import com.semple.manager.base.vo.req.SysDictItemUpdateReqVo;
import com.semple.manager.base.vo.resp.SysDictItemRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 描述：字典数据表
 * 作者：aofaming
 * 日期：2024/07/02 17:07:14
 */
@RestController
@RequestMapping("/sysDictItem")
public class SysDictItemController {

	@Autowired
	private SysDictItemService sysDictItemService;


	/***
	 * 查询字典类型下所有字典项
	 * @author aofaming
	 * @date 2024/7/3 16:30
	   * @param sysDictItem 
	   * @return Result<List<SysDictItemRespVo>> 
	 */
	@PostMapping("/querySysDictItem")
	public Result<List<SysDictItemRespVo>> querySysDictItem(@RequestBody @Valid SysDictItemReqVo sysDictItem) {
		return Result.success(sysDictItemService.querySysDictItem(sysDictItem));
	}

	/**
	 * 查询字典数据表列表
	 *
	 * @param record 请求参数
	 * @return SysDictItemResp
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@PostMapping("/querySysDictItemList")
	public Result<Page<SysDictItemRespVo>> querySysDictItemList(@RequestBody @Valid SysDictItemListReqVo record) {
		return Result.success(sysDictItemService.querySysDictItemList(record));
	}

	/**
	 * 添加字典数据表
	 *
	 * @param record 请求参数
	 * @return Result<Integer>
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@PostMapping("/saveSysDictItem")
	public Result<Integer> saveSysDictItem(@RequestBody @Valid SysDictItemAddReqVo record) {
		return Result.success(sysDictItemService.saveSysDictItem(record));
	}

	/**
	 * 删除字典数据表
	 *
	 * @param ids 请求参数
	 * @return Result<Integer>
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@GetMapping("/deleteSysDictItem")
	public Result<Integer> deleteSysDictItem(String ids) {
		return Result.success(sysDictItemService.deleteSysDictItem(ids));
	}

	/**
	 * 更新字典数据表
	 *
	 * @param record 请求参数
	 * @return Result<Integer>
	 * @author aofaming
	 * @date: 2024/07/02 17:07:14
	 */
	@PostMapping("/updateSysDictItem")
	public Result<Integer> updateSysDictItem(@RequestBody @Valid SysDictItemUpdateReqVo record) {
		return Result.success(sysDictItemService.updateSysDictItem(record));
	}

}