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
import com.semple.manager.base.bean.ocean.WalletSecondAcctInfo;
import com.semple.manager.base.bean.vo.ExportWalletSecondAcctInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.WalletSecondAcctInfoExportServiceImpl;
import com.semple.manager.base.service.ocean.WalletSecondAcctInfoService;
import com.semple.manager.base.vo.req.ocean.WalletSecondAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.ocean.WalletSecondAcctInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 巨量二代钱包 控制器
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/walletSecond/info/")
public class WalletSecondAcctInfoController{

	private final WalletSecondAcctInfoService walletSecondAcctInfoService;

	private final WalletSecondAcctInfoExportServiceImpl walletSecondAcctInfoExportService;

	/**
	 * 新增二代钱包信息
	 * @param param
	 * @return
	 */
	@PostMapping("/saveWallet")
	@PreAuthorize(prems = "ocean:walletSecond:acct:saveWallet")
	public Result<Boolean> saveWallet(@RequestHeader("userId") String userId, @Valid @RequestBody WalletSecondAcctInfo param) {
		param.setCreateBy(userId);
		boolean isSuccess = walletSecondAcctInfoService.saveWallet(param);
		if (isSuccess) {
			return Result.success(true);
		}
		return Result.error();
	}


	/**
	 * 删除巨量二代钱包
	 * @param id
	 * @return
	 */
	@DeleteMapping("/remove/{id}")
	@PreAuthorize(prems = "ocean:walletSecond:acct:remove")
	public Result<Boolean> removeWallet(@PathVariable Long id) {
		boolean isSuccess = walletSecondAcctInfoService.removeWallet(id);
		if (isSuccess) {
			return Result.success(true);
		}
		return Result.error();
	}


	/**
	 * 分页
	 * @param param
	 * @return
	 */
	@PostMapping("/pageList")
	@PreAuthorize(prems = "ocean:walletSecond:acct:pageList")
	public Result<Page<WalletSecondAcctInfoRespVo>> pageList(@RequestBody WalletSecondAcctInfoPageReqVo param, @RequestHeader Long corporateId) {
		param.setCorporateId(corporateId);
		return Result.success(walletSecondAcctInfoService.pageList(param));
	}


	/**
	 * 导出巨量二代钱包
	 * @param reqVo
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportData")
	@PreAuthorize(prems = "ocean:walletSecond:acct:exportData")
	public Result<Boolean> exportData(@RequestBody WalletSecondAcctInfoPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(walletSecondAcctInfoExportService.executeExport(reqVo, ExportTypeEnum.WALLET_SECOND_ACCT_INFO_LIST, userId, ExportWalletSecondAcctInfoVo.class, ExportSourceTypeEnum.OCEAN));
	}


	/**
	 * 导入巨量二代钱包
	 * @param userId
	 * @param corporateId
	 * @param fileName
	 */
	@GetMapping("/import")
	@PreAuthorize(prems = "ocean:walletSecond:acct:import")
	public Result<String> importExcel(@RequestHeader String userId, @RequestHeader Long corporateId, @RequestParam String fileName) {
		walletSecondAcctInfoService.importExcel(userId, corporateId, fileName);
		return Result.success();
	}


	/**
	 * 客户钱包下拉框
	 * @param custId
	 * @param agentId
	 * @return
	 */
	@GetMapping("/find/listByCustId")
	public Result<List<QueryTxWalletInfoRespVo>> findListByCustId(@RequestParam(value = "custId") String custId, @RequestParam(required = false) Long agentId) {
		return Result.success(walletSecondAcctInfoService.findListByCustId(custId, agentId));
	}

}
