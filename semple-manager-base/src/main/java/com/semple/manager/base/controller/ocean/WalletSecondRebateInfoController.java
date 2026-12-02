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
import com.semple.manager.base.bean.vo.ExportWalletSecondRebateInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.service.ocean.WalletSecondRebateInfoExportServiceImpl;
import com.semple.manager.base.service.ocean.WalletSecondRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.ocean.WalletRebateInfoPageReqVo;
import com.semple.manager.base.vo.req.ocean.WalletUpdateRebateReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 巨量二代钱包返点信息表 控制器
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/walletSecond/rebate/")
public class WalletSecondRebateInfoController {

	private final WalletSecondRebateInfoService walletSecondRebateInfoService;

	private final WalletSecondRebateInfoExportServiceImpl walletSecondRebateInfoExportService;


	/**
	 * 删除返点
	 * @param id
	 * @param userId
	 * @return
	 */
	@DeleteMapping("delete/{id}")
	@PreAuthorize(prems = "ocean:walletSecond:rebate:delete")
	public Result<Boolean> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
		return Result.success(walletSecondRebateInfoService.delete(id, userId));
	}


	/**
	 * 返点状态统计
	 * @param corporateId
	 * @param custId
	 * @param rePointId
	 * @return
	 */
	@GetMapping("find/findGroupByEffectiveStatusCount")
	public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId,
																							   @RequestParam(value = "custId", required = false) String custId,
																							   @RequestParam(value = "rePointId", required = false) Long rePointId) {
		return Result.success(walletSecondRebateInfoService.findGroupByEffectiveStatusCount(corporateId, custId, rePointId));
	}


	/**
	 * 获取可更新钱包返点列表
	 * @param corporateId
	 * @param param
	 * @return
	 */
	@GetMapping("/findUpdateRebate")
	public Result<List<TxWalletRebateInfoRespVo>> findUpdateRebate( @RequestHeader Long corporateId, WalletUpdateRebateReqVo param) {
		param.setCorporateId(corporateId);
		return Result.success(walletSecondRebateInfoService.findUpdateRebate(param));
	}


	/**
	 * 分页
	 * @param corporateId
	 * @param param
	 * @return
	 */
	@PostMapping("/find/page")
	@PreAuthorize(prems = "ocean:walletSecond:rebate:page")
	public Result<Page<TxWalletRebateInfoRespVo>> findWalletRebateInfoPage(@RequestHeader Long corporateId, @RequestBody WalletRebateInfoPageReqVo param) {
		param.setCorporateId(corporateId);
		return Result.success(walletSecondRebateInfoService.findPage(param));
	}


	/**
	 * 更新返点审批状态（审批后调用）
	 * @param id
	 * @return
	 */
	@GetMapping("updateEffectiveStatusById")
	public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id) {
		if (!walletSecondRebateInfoService.updateEffectiveStatusById(id)) {
			throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
		}
		return Result.success("更新成功");
	}

	/**
	 * 导出返点
	 * @param reqVo
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportData")
	@PreAuthorize(prems = "ocean:walletSecond:rebate:exportData")
	public Result<Boolean> exportExcel(@RequestBody WalletRebateInfoPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(walletSecondRebateInfoExportService.executeExport(reqVo, ExportTypeEnum.WALLET_SECOND_REBATE_INFO_LIST, userId, ExportWalletSecondRebateInfoVo.class, ExportSourceTypeEnum.OCEAN));
	}
	
}
