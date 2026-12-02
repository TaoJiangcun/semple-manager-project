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
import com.semple.manager.base.bean.vo.ExportAfterPointApplicationVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.AfterPointApplicationExportServiceImpl;
import com.semple.manager.base.service.ocean.AfterPointApplicationService;
import com.semple.manager.base.vo.req.AfterPointApplicationPageReqVo;
import com.semple.manager.base.vo.req.AfterPointApplicationReqVo;
import com.semple.manager.base.vo.resp.AfterPointApplicationRespVo;
import com.semple.manager.base.vo.resp.AfterPointApplicationTitleSumRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 后返申请 控制器
 *
 * @author zengzhewen
 * @since 2025-08-05
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/afterPoint")
public class AfterPointApplicationController {

	private final AfterPointApplicationService afterPointApplicationService;

	private final AfterPointApplicationExportServiceImpl afterPointApplicationExportService;

	/**
	 * 新增
	 * @param reqVo
	 * @param corporateId
	 * @param userId
	 * @return
	 */
	@PostMapping("/saveRecord")
	@PreAuthorize(prems = "afterPoint:saveRecord")
	public Result<Boolean> saveRecord(@Valid @RequestBody AfterPointApplicationReqVo reqVo, @RequestHeader Long corporateId, @RequestHeader String userId) {
		reqVo.setCorporateId(corporateId);
		reqVo.setUserId(userId);
		return Result.success(afterPointApplicationService.saveRecord(reqVo));
	}

	/**
	 * 分页
	 * @param reqVo
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/pageList")
	@PreAuthorize(prems = "afterPoint:pageList")
	public Result<Page<AfterPointApplicationRespVo>> pageList(@RequestBody AfterPointApplicationPageReqVo reqVo, @RequestHeader Long corporateId){
		reqVo.setCorporateId(corporateId);
		return Result.success(afterPointApplicationService.pageList(reqVo));
	}


	@GetMapping("/queryPageTitleSum")
	@PreAuthorize(prems = "afterPoint:pageList")
	public Result<AfterPointApplicationTitleSumRespVo> queryPageTitleSum(AfterPointApplicationPageReqVo reqVo, @RequestHeader Long corporateId){
		reqVo.setCorporateId(corporateId);
		return Result.success(afterPointApplicationService.queryPageTitleSum(reqVo));
	}

	/**
	 * 详情
	 * @param id
	 * @return
	 */
	@GetMapping("/detail/{id}")
	@PreAuthorize(prems = "afterPoint:detail")
	public Result<AfterPointApplicationRespVo> detail(@PathVariable("id") Long id) {
		return Result.success(afterPointApplicationService.detail(id));
	}


	/**
	 * 导出
	 * @param param
	 * @param corporateId
	 * @param userId
	 * @return
	 */
	@PostMapping("/export")
	@PreAuthorize(prems = "afterPoint:export")
	public Result<Boolean> export(@RequestBody AfterPointApplicationPageReqVo param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setCorporateId(corporateId);
		return Result.success(afterPointApplicationExportService.executeExport(param, ExportTypeEnum.AFTER_POINT_APPLICATION_LIST, userId, ExportAfterPointApplicationVo.class, ExportSourceTypeEnum.OCEAN));
	}


	/**
	 * 审核状态变更回调
	 * @param approvalCode
	 * @param approvalStatus
	 * @return
	 */
	@GetMapping("/callback/updateApprovalStatus")
	public Result<Boolean> updateApprovalStatus(@RequestParam String approvalCode, @RequestParam String approvalStatus) {
		return Result.success(afterPointApplicationService.updateApprovalStatus(approvalCode, approvalStatus));
	}

}
