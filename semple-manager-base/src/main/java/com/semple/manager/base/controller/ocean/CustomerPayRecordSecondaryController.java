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
import com.semple.manager.base.bean.vo.ExportCustomerPayRecordSecondaryVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.CustomerPayRecordSecondaryExportServiceImpl;
import com.semple.manager.base.service.ocean.CustomerPayRecordSecondaryService;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryAmountRespVo;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryReqVo;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 二代_对公打款记录 控制器
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
@RestController
@RequestMapping("/customer/payRecord/secondary")
public class CustomerPayRecordSecondaryController {

	@Autowired
	private CustomerPayRecordSecondaryService customerPayRecordSecondaryService;

	@Autowired
	private CustomerPayRecordSecondaryExportServiceImpl customerPayRecordSecondaryExportService;


	/**
	 * 认领二代对公打款
	 * @param param
	 * @param corporateId
	 * @param userId
	 * @return
	 */
	@PostMapping("/saveRecord")
	@PreAuthorize(prems = "payRecord:secondary:saveRecord")
	public Result<Boolean> saveRecord(@Valid @RequestBody CustomerPayRecordSecondaryReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setCorporateId(corporateId);
		param.setCreateBy(userId);
		return Result.success(customerPayRecordSecondaryService.saveRecord(param));
	}


	/**
	 * 二代对公打款分页
	 * @param param
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/pageList")
	@PreAuthorize(prems = "payRecord:secondary:pageList")
	public Result<Page<CustomerPayRecordSecondaryRespVo>> pageList(@Valid @RequestBody CustomerPayRecordSecondaryPageReqVo param, @RequestHeader Long corporateId) {
		param.setCorporateId(corporateId);
		return Result.success(customerPayRecordSecondaryService.pageList(param));
	}


	/**
	 * 金额统计
	 * @param param
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/statisticalAmount")
	@PreAuthorize(prems = "payRecord:secondary:pageList")
	public Result<CustomerPayRecordSecondaryAmountRespVo> statisticalAmount(@RequestBody CustomerPayRecordSecondaryPageReqVo param, @RequestHeader Long corporateId){
		param.setCorporateId(corporateId);
		return Result.success(customerPayRecordSecondaryService.statisticalAmount(param));
	}


	/**
	 * 审核状态变更回调
	 * @param approvalCode
	 * @param approvalStatus
	 * @return
	 */
	@GetMapping("/callback/updateApprovalStatus")
	public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
		return Result.success(customerPayRecordSecondaryService.updateApprovalStatus(approvalCode, approvalStatus));
	}


	/**
	 * 导出二代对公打款
	 * @param reqVo
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportData")
	@PreAuthorize(prems = "payRecord:secondary:exportData")
	public Result<Boolean> exportData(@RequestBody CustomerPayRecordSecondaryPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(customerPayRecordSecondaryExportService.executeExport(reqVo, ExportTypeEnum.PAY_RECORD_SECONDARY_LIST, userId, ExportCustomerPayRecordSecondaryVo.class, ExportSourceTypeEnum.OCEAN));
	}

}
