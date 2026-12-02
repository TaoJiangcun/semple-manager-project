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
import com.semple.manager.base.bean.vo.ExportWalletSecondTransDetailRecordVo;
import com.semple.manager.base.bean.vo.ExportWalletSecondTransRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.WalletSecondTransRecordDetailExportServiceImpl;
import com.semple.manager.base.export.service.ocean.WalletSecondTransRecordExportServiceImpl;
import com.semple.manager.base.service.ocean.WalletSecondTransRecordService;
import com.semple.manager.base.vo.req.ocean.WalletSecondTransRecordPageReqVo;
import com.semple.manager.base.vo.req.tx.QueryTxWalletTransReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 巨量二代钱包转账交易记录表 控制器
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/walletSecond/trans/")
public class WalletSecondTransRecordController {

	private final WalletSecondTransRecordService walletSecondTransRecordService;

	private final WalletSecondTransRecordExportServiceImpl walletSecondTransRecordExportService;

	private final WalletSecondTransRecordDetailExportServiceImpl walletSecondTransRecordDetailExportService;

	/**
	 * 补录订单——查询转账记录
	 */
	@PostMapping("queryTransferInfo")
	@PreAuthorize(prems = "ocean:walletSecond:trans:submit")
	public Result<EnterOrderTransferRecordRespVo> queryTransferInfo(@Valid @RequestBody QueryTxWalletTransReqVo reqVo, @RequestHeader String userId) {
		if (reqVo.getTransferType() == TransferTypeEnum.RECHARGE.getType() && StringUtils.isBlank(reqVo.getCustomerReserveId())) {
			return Result.error("资金账户不能为空");
		}
		reqVo.setUserId(userId);
		return Result.success(walletSecondTransRecordService.queryTransferInfo(reqVo, false));
	}

	/**
	 * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
	 * @return
	 */
	@PostMapping("findFillInfo")
	@PreAuthorize(prems = "ocean:walletSecond:trans:submit")
	public Result<List<EnterOrderTransactionDetailsRespVo>> findFillInfo(@RequestBody XhsTransactionDetailsReqVo transactionDetailsReqVo) {
		return Result.success(walletSecondTransRecordService.findFillInfo(transactionDetailsReqVo));
	}

	/**
	 * 手动补单提交
	 * @param reqVo
	 */
	@PostMapping("/saveTransRecord")
	@PreAuthorize(prems = "ocean:walletSecond:trans:submit")
	public Result<Boolean> saveTransRecord(@Valid @RequestBody QueryTxWalletTransReqVo reqVo,@RequestHeader String userId) {
		reqVo.setUserId(userId);
		if (reqVo.getChangeFundAccount() == null) {
			return Result.error("资金选项不能为空");
		}
		return Result.success(walletSecondTransRecordService.saveTransRecord(reqVo, false));
	}

	/**
	 * 补录订单分页
	 * @return
	 */
	@PostMapping("/supplementPage")
	@PreAuthorize(prems = "ocean:walletSecond:trans:supplementPage")
	public Result<Page<EnterXhsOrderTransferRecordRespVo>> supplementPage(@RequestBody WalletSecondTransRecordPageReqVo param, @RequestHeader Long corporateId) {
		param.setCorporateId(corporateId);
		return Result.success(walletSecondTransRecordService.supplementPage(param));
	}

	/**
	 * 导出交易记录
	 *
	 * @param reqVo
	 * @param userId
	 * @return
	 */
	@PostMapping("/export")
	@PreAuthorize(prems = "ocean:walletSecond:trans:export")
	public Result<Boolean> exportData(@RequestBody WalletSecondTransRecordPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(walletSecondTransRecordExportService.executeExport(reqVo, ExportTypeEnum.WALLET_SECOND_TRANS_RECORD_LIST, userId, ExportWalletSecondTransRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}


	/**
	 * 导出交易明细
	 *
	 * @param reqVo
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportDetail")
	@PreAuthorize(prems = "ocean:walletSecond:trans:exportDetail")
	public Result<Boolean> exportDetail(@RequestBody WalletSecondTransRecordPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(walletSecondTransRecordDetailExportService.executeExport(reqVo, ExportTypeEnum.WALLET_SECOND_TRANS_RECORD_DETAIL_LIST, userId, ExportWalletSecondTransDetailRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}

	/**
	 * 删除补录订单
	 * @return
	 */
	@DeleteMapping("/removeSupplementOrder/{id}")
	@PreAuthorize(prems = "ocean:walletSecond:trans:remove")
	public Result<Boolean> removeSupplementOrder(@PathVariable String id) {
		return Result.success(walletSecondTransRecordService.removeSupplementOrder(id));
	}
}
