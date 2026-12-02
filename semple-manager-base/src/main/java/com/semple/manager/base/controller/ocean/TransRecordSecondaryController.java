/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByKwaiRecordVo;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByTencentRecordVo;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderCommonRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.TransRecordSecondaryExportServiceImpl;
import com.semple.manager.base.service.ocean.TransRecordSecondaryService;
import com.semple.manager.base.vo.req.TransRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.req.TransRecordSecondaryReqVo;
import com.semple.manager.base.vo.resp.TransRecordSecondaryPageRespVo;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 二代交易记录 控制器
 *
 * @author zengzhewen
 * @since 2025-07-18
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/record/second")
public class TransRecordSecondaryController {

	private final TransRecordSecondaryService transRecordSecondaryService;

	private final TransRecordSecondaryExportServiceImpl transRecordSecondaryExportService;

//	/**
//	 * 录入-巨量
//	 * @param param
//	 * @param corporateId
//	 * @return
//	 */
//	@PreAuthorize(prems = "record:second:saveByOcean")
//	@PostMapping("/saveByOcean")
//	public Result<Boolean> saveByOcean(@Valid @RequestBody TransRecordSecondaryReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
//		param.setUserId(userId);
//		param.setCorporateId(corporateId);
//		param.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
//		boolean isSuccess = transRecordSecondaryService.saveRecord(param);
//		return Result.success(isSuccess);
//	}
//
//	/**
//	 * 分页-巨量
//	 * @param param
//	 */
//	@PreAuthorize(prems = "record:second:pageByOcean")
//	@PostMapping("/pageByOcean")
//	public Result<Page<TransRecordSecondaryPageRespVo>> pageByOcean(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId){
//		param.setCorporateId(corporateId);
//		param.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
//		return Result.success(transRecordSecondaryService.pageList(param));
//	}
//
//	/**
//	 * 导入-巨量
//	 * @param userId
//	 * @param corporateId
//	 * @param fileName
//	 */
//	@PreAuthorize(prems = "record:second:importByOcean")
//	@GetMapping("/importByOcean")
//	public Result<String> importByOcean(@RequestHeader String userId, @RequestHeader Long corporateId, @RequestParam String fileName) {
//		transRecordSecondaryService.importExcel(userId, corporateId, fileName, GlobalConstant.PLATFORM_OCEAN_ID);
//		return Result.success();
//	}
//
//	/**
//	 * 导出-巨量
//	 * @param param
//	 * @param corporateId
//	 * @param userId
//	 * @return
//	 */
//	@PreAuthorize(prems = "record:second:exportByOcean")
//	@PostMapping("/exportByOcean")
//	public Result<Boolean> exportByOcean(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
//		param.setCorporateId(corporateId);
//		param.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
//		return Result.success(transRecordSecondaryExportService.executeExport(param, ExportTypeEnum.TRANS_RECORD_SECONDARY_OCEAN, userId, ExportSecondaryOrderByOceanRecordVo.class, ExportSourceTypeEnum.OCEAN));
//	}
//
//	/**
//	 * 删除补录订单-巨量
//	 * @return
//	 */
//	@PreAuthorize(prems = "record:second:removeSupplementOrderByOcean")
//	@DeleteMapping("/removeSupplementOrderByOcean/{id}")
//	public Result<Boolean> removeSupplementOrderByOcean(@PathVariable Long id) {
//		return Result.success(transRecordSecondaryService.removeSupplementOrder(id, GlobalConstant.PLATFORM_OCEAN_ID));
//	}

	//----------------------------------------------------------------------------------

	/**
	 * 录入-小红书
	 * @param param
	 * @param corporateId
	 * @return
	 */
	@PreAuthorize(prems = "record:second:saveByRedBook")
	@PostMapping("/saveByRedBook")
	public Result<Boolean> saveByRedBook(@Valid @RequestBody TransRecordSecondaryReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setUserId(userId);
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
		boolean isSuccess = transRecordSecondaryService.saveRecord(param);
		return Result.success(isSuccess);
	}

	/**
	 * 分页-小红书
	 * @param param
	 */
	@PreAuthorize(prems = "record:second:pageByRedBook")
	@PostMapping("/pageByRedBook")
	public Result<Page<TransRecordSecondaryPageRespVo>> pageByRedBook(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId){
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
		return Result.success(transRecordSecondaryService.pageList(param));
	}

	/**
	 * 导入-小红书
	 * @param userId
	 * @param corporateId
	 * @param fileName
	 */
	@PreAuthorize(prems = "record:second:importByRedBook")
	@GetMapping("/importByRedBook")
	public Result<String> importByRedBook(@RequestHeader String userId, @RequestHeader Long corporateId, @RequestParam String fileName) {
		transRecordSecondaryService.importExcel(userId, corporateId, fileName, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
		return Result.success();
	}

	/**
	 * 导出-小红书
	 * @param param
	 * @param corporateId
	 * @param userId
	 * @return
	 */
	@PreAuthorize(prems = "record:second:exportByRedBook")
	@PostMapping("/exportByRedBook")
	public Result<Boolean> exportByRedBook(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID);
		return Result.success(transRecordSecondaryExportService.executeExport(param, ExportTypeEnum.TRANS_RECORD_SECONDARY_REDBOOK, userId, ExportSecondaryOrderCommonRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}

	/**
	 * 删除补录订单-小红书
	 * @return
	 */
	@PreAuthorize(prems = "record:second:removeSupplementOrderByRedBook")
	@DeleteMapping("/removeSupplementOrderByRedBook/{id}")
	public Result<Boolean> removeSupplementOrderByRedBook(@PathVariable Long id) {
		return Result.success(transRecordSecondaryService.removeSupplementOrder(id, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID));
	}

	//----------------------------------------------------------------------------------

	/**
	 * 录入-快手
	 * @param param
	 * @param corporateId
	 * @return
	 */
	@PreAuthorize(prems = "record:second:saveByKwai")
	@PostMapping("/saveByKwai")
	public Result<Boolean> saveByKwai(@Valid @RequestBody TransRecordSecondaryReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setUserId(userId);
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_KUAISHOU_ID);
		boolean isSuccess = transRecordSecondaryService.saveRecord(param);
		return Result.success(isSuccess);
	}

	/**
	 * 分页-快手
	 * @param param
	 */
	@PreAuthorize(prems = "record:second:pageByKwai")
	@PostMapping("/pageByKwai")
	public Result<Page<TransRecordSecondaryPageRespVo>> pageByKwai(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId){
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_KUAISHOU_ID);
		return Result.success(transRecordSecondaryService.pageList(param));
	}

	/**
	 * 导入-快手
	 * @param userId
	 * @param corporateId
	 * @param fileName
	 */
	@PreAuthorize(prems = "record:second:importByKwai")
	@GetMapping("/importByKwai")
	public Result<String> importByKwai(@RequestHeader String userId, @RequestHeader Long corporateId, @RequestParam String fileName) {
		transRecordSecondaryService.importExcel(userId, corporateId, fileName, GlobalConstant.PLATFORM_KUAISHOU_ID);
		return Result.success();
	}

	/**
	 * 导出-快手
	 * @param param
	 * @param corporateId
	 * @param userId
	 * @return
	 */
	@PreAuthorize(prems = "record:second:exportByKwai")
	@PostMapping("/exportByKwai")
	public Result<Boolean> exportByKwai(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_KUAISHOU_ID);
		return Result.success(transRecordSecondaryExportService.executeExport(param, ExportTypeEnum.TRANS_RECORD_SECONDARY_KWAI, userId, ExportSecondaryOrderByKwaiRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}

	/**
	 * 删除补录订单-快手
	 * @return
	 */
	@PreAuthorize(prems = "record:second:removeSupplementOrderByKwai")
	@DeleteMapping("/removeSupplementOrderByKwai/{id}")
	public Result<Boolean> removeSupplementOrderByKwai(@PathVariable Long id) {
		return Result.success(transRecordSecondaryService.removeSupplementOrder(id, GlobalConstant.PLATFORM_KUAISHOU_ID));
	}

	//----------------------------------------------------------------------------------

	/**
	 * 录入-腾讯
	 * @param param
	 * @param corporateId
	 * @return
	 */
	@PreAuthorize(prems = "record:second:saveByTencent")
	@PostMapping("/saveByTencent")
	public Result<Boolean> saveByTencent(@Valid @RequestBody TransRecordSecondaryReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setUserId(userId);
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
		boolean isSuccess = transRecordSecondaryService.saveRecord(param);
		return Result.success(isSuccess);
	}

	/**
	 * 分页-腾讯
	 * @param param
	 */
	@PreAuthorize(prems = "record:second:pageByTencent")
	@PostMapping("/pageByTencent")
	public Result<Page<TransRecordSecondaryPageRespVo>> pageByTencent(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId){
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
		return Result.success(transRecordSecondaryService.pageList(param));
	}

	/**
	 * 导入-腾讯
	 * @param userId
	 * @param corporateId
	 * @param fileName
	 */
	@PreAuthorize(prems = "record:second:importByTencent")
	@GetMapping("/importByTencent")
	public Result<String> importByTencent(@RequestHeader String userId, @RequestHeader Long corporateId, @RequestParam String fileName) {
		transRecordSecondaryService.importExcel(userId, corporateId, fileName, GlobalConstant.PLATFORM_TENCENT_ID);
		return Result.success();
	}

	/**
	 * 导出-腾讯
	 * @param param
	 * @param corporateId
	 * @param userId
	 * @return
	 */
	@PreAuthorize(prems = "record:second:exportByTencent")
	@PostMapping("/exportByTencent")
	public Result<Boolean> exportByTencent(@RequestBody TransRecordSecondaryPageReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setCorporateId(corporateId);
		param.setPlatformId(GlobalConstant.PLATFORM_TENCENT_ID);
		return Result.success(transRecordSecondaryExportService.executeExport(param, ExportTypeEnum.TRANS_RECORD_SECONDARY_TENCENT, userId, ExportSecondaryOrderByTencentRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}

	/**
	 * 删除补录订单-腾讯
	 * @return
	 */
	@PreAuthorize(prems = "record:second:removeSupplementOrderByTencent")
	@DeleteMapping("/removeSupplementOrderByTencent/{id}")
	public Result<Boolean> removeSupplementOrderByTencent(@PathVariable Long id) {
		return Result.success(transRecordSecondaryService.removeSupplementOrder(id, GlobalConstant.PLATFORM_TENCENT_ID));
	}

}
