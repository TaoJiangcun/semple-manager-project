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
import com.semple.manager.base.service.ocean.WalletSecondRebateInsertApprovalService;
import com.semple.manager.base.vo.req.tx.AddTxWalletRebateApprovalReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletRebateInsertApprovalRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 巨量二代钱包新增返点审批 控制器
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/walletSecond/rebateInsert/approval")
public class WalletSecondRebateInsertApprovalController {

	private final WalletSecondRebateInsertApprovalService walletSecondRebateInsertApprovalService;

	/**
	 * 提交返点审批
	 * @param corporateId
	 * @param userId
	 * @param addWalletRebateApproval
	 * @return
	 */
	@PostMapping("/submit")
	@PreAuthorize(prems = "ocean:walletSecond:rebate:approval")
	public Result<Boolean> submit(@RequestHeader("corporateId") Long corporateId, @RequestHeader("userId") String userId, @Valid @RequestBody AddTxWalletRebateApprovalReqVo addWalletRebateApproval) {
		addWalletRebateApproval.setApplicantId(userId);
		return Result.success(walletSecondRebateInsertApprovalService.submit(corporateId, addWalletRebateApproval));
	}


	/**
	 * 飞书更新审批状态回调接口
	 * @param approvalCode
	 * @param approvalStatus
	 * @return
	 */
	@GetMapping("/callback/updateApprovalStatus")
	public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode,
												@RequestParam("approvalStatus") String approvalStatus) {
		return Result.success(walletSecondRebateInsertApprovalService.updateInsertRebateApproval(approvalCode, approvalStatus));
	}


	/**
	 * 分页
	 * @param corporateId
	 * @param pageIndex
	 * @param pageSize
	 * @param approvalStatusCode
	 * @param custId
	 * @return
	 */
	@GetMapping("/find/page")
	@PreAuthorize(prems = "ocean:walletSecond:rebateApproval:page")
	public Result<Page<QueryTxWalletRebateInsertApprovalRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
																		  @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
																		  @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
																		  @RequestParam(value = "approvalStatusCode", required = false) String approvalStatusCode,
																		  @RequestParam(value = "custId", required = false) String custId) {
		return Result.success(walletSecondRebateInsertApprovalService.findAddPage(corporateId, pageIndex, pageSize, approvalStatusCode, custId));
	}
	
}
