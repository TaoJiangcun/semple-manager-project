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
package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportXhsFailReminderInfoDetailRecordVo;
import com.semple.manager.base.bean.xhs.XhsFailReminderInfo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsFailReminderDetailInfoExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsFailReminderInfoService;
import com.semple.manager.base.vo.req.PageReqVo;
import com.semple.manager.base.vo.req.xhs.XhsFailReminderInfoDetailPageReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoDetailPageRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoPageRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *  控制器
 * 小红书不达标提醒
 * @author zengzhewen
 * @since 2026-03-23
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/xhs/failReminder")
public class XhsFailReminderInfoController {

	private final XhsFailReminderInfoService xhsFailReminderInfoService;

	private final XhsFailReminderDetailInfoExportServiceImpl xhsFailReminderDetailInfoExportService;


	/**
	 * 新增
	 * @return
	 */
	@PostMapping("/add")
	@PreAuthorize(prems = "xhs:failReminder:add")
	public Result<Boolean> add(@RequestBody XhsFailReminderInfo reqVo, @RequestHeader("corporateId") Long corporateId, @RequestHeader("userId") String userId) {
		reqVo.setCorporateId(corporateId);
		reqVo.setCreateBy(userId);
		return Result.success(xhsFailReminderInfoService.submit(reqVo));
	}


	/**
	 * 编辑
	 */
	@PostMapping("/update")
	@PreAuthorize(prems = "xhs:failReminder:update")
	public Result<Boolean> update(@RequestBody XhsFailReminderInfo reqVo, @RequestHeader("corporateId") Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(xhsFailReminderInfoService.submit(reqVo));
	}


	/**
	 * 分页
	 */
	@PostMapping("/page")
	@PreAuthorize(prems = "xhs:failReminder:page")
	public Result<Page<XhsFailReminderInfoPageRespVo>> page(@RequestBody PageReqVo reqVo, @RequestHeader("corporateId") Long corporateId) {
		return Result.success(xhsFailReminderInfoService.page(reqVo, corporateId));
	}


	/**
	 * 详情
	 * @param id
	 * @return
	 */
	@GetMapping("/detail/{id}")
	public Result<XhsFailReminderInfo> detail(@PathVariable("id") Long id) {
		XhsFailReminderInfo failReminderInfo = xhsFailReminderInfoService.getById(id);
		failReminderInfo.setReminderUserList(StringUtils.isNotBlank(failReminderInfo.getReminderUsers()) ? Arrays.asList(failReminderInfo.getReminderUsers().split(",")) : Collections.EMPTY_LIST);
		return Result.success(failReminderInfo);
	}


	/**
	 * 删除
	 */
	@DeleteMapping("/remove/{id}")
	@PreAuthorize(prems = "xhs:failReminder:remove")
	public Result<Boolean> remove(@PathVariable("id") Long id) {
		return Result.success(xhsFailReminderInfoService.remove(id));
	}


	/**
	 * 明细
	 */
	@PostMapping("/detailPage")
	@PreAuthorize(prems = "xhs:failReminder:detailPage")
	public Result<Page<XhsFailReminderInfoDetailPageRespVo>> detailPage(@RequestBody XhsFailReminderInfoDetailPageReqVo reqVo) {
		return Result.success(xhsFailReminderInfoService.detailPage(reqVo));
	}

	/**
	 * 导出明细
	 * @param reqVo
	 * @param userId
	 * @return
	 */
	@PostMapping("/exportDetail")
	public Result<Boolean> exportDetail(@RequestBody XhsFailReminderInfoDetailPageReqVo reqVo, @RequestHeader String userId) {
		return Result.success(xhsFailReminderDetailInfoExportService.executeExport(reqVo, ExportTypeEnum.XHS_FAIL_REMINDER_DETAIL_LIST, userId, ExportXhsFailReminderInfoDetailRecordVo.class, ExportSourceTypeEnum.RED));
	}


	/**
	 * 明细下拉框
	 */
	@GetMapping("/detailTimeSelect/{id}")
	public Result<List<String>> detailSelect(@PathVariable("id") Long id) {
		return Result.success(xhsFailReminderInfoService.detailTimeSelect(id));
	}

}
