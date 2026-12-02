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
import com.semple.manager.base.bean.vo.ExportWalletTransRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.WalletTransRecordExportServiceImpl;
import com.semple.manager.base.service.ocean.WalletSupplementService;
import com.semple.manager.base.service.ocean.WalletTransRecordService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.base.vo.resp.WalletTransRecordRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 钱包转账交易记录表 控制器
 *
 * @author ZZW
 * @since 2025-03-04
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/wallet/trans")
public class WalletTransRecordController {

	@Autowired
	private WalletTransRecordService walletTransRecordService;

	@Autowired
	private WalletTransRecordExportServiceImpl walletTransRecordExportService;

	@Autowired
	private WalletSupplementService walletSupplementService;




	/***
	 * 添加交易记录
	 * @author aofaming
	 * @date 2024/8/27 11:02
	 * @param reqVo
	 * @return Result<String>
	 */
	@PostMapping("add")
	public Result add(@RequestBody List<AddWalletTransRecordReqVo> reqVo) {
		walletTransRecordService.batchAdd(reqVo);
		return Result.success();
	}

	@GetMapping("/find/page")
	@PreAuthorize(prems = "walletTrans:page")
	public Result<Page<WalletTransRecordRespVo>> findPage(
			@RequestHeader("corporateId")Long corporateId,
			@RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
			@RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
			@RequestParam(value = "tranType", required = false) Integer tranType,
			@RequestParam(value = "tranStatus", required = false) Integer tranStatus,
			@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm") @RequestParam(value = "tranStartTime", required = false) Date tranStartTime,
			@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm") @RequestParam(value = "tranEndTime", required = false) Date tranEndTime,
			@RequestParam(value = "custId", required = false) String custId,
			@RequestParam(value = "acctTypeId", required = false) Long acctTypeId,
			@RequestParam(value = "tranInWalletName", required = false) String tranInWalletName,
			@RequestParam(value = "tranOutWalletName", required = false) String tranOutWalletName,
			@RequestParam(value = "tranNo", required = false) String transNo,
			@RequestParam(value = "orderType", required = false) Integer orderType){
		return Result.success(walletTransRecordService.findPage(
				corporateId, pageIndex, pageSize, tranType, tranStatus, tranStartTime, tranEndTime,
				custId, acctTypeId, tranInWalletName, tranOutWalletName, transNo,orderType
		));
	}

	@PostMapping("/exportData")
	@PreAuthorize(prems = "walletTrans:export")
	public Result<Boolean> exportExcel(@RequestBody WalletTransRecordExportReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(walletTransRecordExportService.executeExport(reqVo, ExportTypeEnum.WALLET_TRANS_RECORD_LIST, userId, ExportWalletTransRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}
	/***
	 * 更新交易状态为失败
	 * @author aofaming
	 * @date 2024/8/28 10:38
	 * @param id
	 * @param tranStatus
	 * @param reason
	 * @return Result<Integer>
	 */
	@PostMapping("updateFailStatus")
	public Result updateFailStatus(@RequestBody UpdateWalletTransRecordFailStatusReqVo reqVo) {
		walletTransRecordService.updateFailStatus(reqVo);
		return Result.success();
	}

	/***
	 * 更新交易状态
	 * @param reqVo
	 * @return
	 */
	@GetMapping("updateStatus")
	public Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
							   @RequestParam("tranStatus") int tranStatus,
							   @RequestParam("reason") String reason) {
		return Result.success(walletTransRecordService.updateStatus(ids, tranStatus, reason));
	}

	/***
	 * 更新交易状态为成功
	 * @param reqVo
	 * @return
	 */
	@PostMapping("updateSuccessStatus")
	public Result<UpdateTransSuccessRespVo> updateSuccessStatus(@RequestBody UpdateWalletTransStatusReqVo reqVo) {
		return Result.success(walletTransRecordService.updateSuccessStatus(reqVo));
	}


	/***
	 * 查询钱包账户平台交易充值记录
	 * @param advertiserId
	 * @return
	 */
	@GetMapping("queryRechagreList")
	public Result<Map<String,List<GetWalletRechargeRespVo>>> queryRechagreList(@RequestParam("walletIds") List<Long>  walletIds){
		return Result.success(walletTransRecordService.queryRechagreList(walletIds));
	}


	/**
	 * 导入钱包补录订单
	 * @param userId
	 * @param corporateId
	 * @param fileName
	 * @return
	 */
	@GetMapping("/importSupplementExcel")
	@PreAuthorize(prems = "walletTrans:import")
	public Result<String> importSupplementExcel(@RequestHeader String userId,
												@RequestHeader Long corporateId,
												@RequestParam String fileName) {
		walletSupplementService.importSupplementExcel(userId, corporateId, fileName);
		return Result.success();
	}

}
