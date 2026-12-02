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
import com.semple.manager.base.bean.ocean.ExportTaskRecord;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.service.ocean.ExportTaskRecordService;
import com.semple.manager.base.vo.resp.ExportTaskRecordVO;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 导出任务记录 控制器
 *
 * @author zengzhewen
 * @since 2024-12-31
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/exportTask")
public class ExportTaskRecordController {

	private final ExportTaskRecordService exportTaskRecordService;

	/**
	 * 分页
	 * @param pageIndex
	 * @param pageSize
	 * @return
	 */
	@GetMapping("/page")
	@PreAuthorize(prems = "exportTask:page")
	public Result<Page<ExportTaskRecordVO>> page(@RequestParam Integer pageIndex, @RequestParam Integer pageSize, @RequestHeader("corporateId") String corporateId) {
		return Result.success(exportTaskRecordService.findPage(pageIndex, pageSize, corporateId, ExportSourceTypeEnum.OCEAN.getType()));
	}

	@GetMapping("/xhs/page")
	@PreAuthorize(prems = "xhs:exportTask:page")
	public Result<Page<ExportTaskRecordVO>> xhsPage(@RequestParam Integer pageIndex, @RequestParam Integer pageSize, @RequestHeader("corporateId") String corporateId) {
		return Result.success(exportTaskRecordService.findPage(pageIndex, pageSize, corporateId, ExportSourceTypeEnum.RED.getType()));
	}

	/**
	 * 导出详情
	 * @param id
	 * @return
	 */
	@GetMapping("/detail/{id}")
	@PreAuthorize(prems = "exportTask:detail")
	public Result<ExportTaskRecord> detail(@PathVariable("id") Long id) {
		ExportTaskRecord exportTaskRecord = exportTaskRecordService.getById(id);
		return Result.success(exportTaskRecord);
	}
	@GetMapping("/xhs/detail/{id}")
	@PreAuthorize(prems = "xhs:exportTask:detail")
	public Result<ExportTaskRecord> xhsDetail(@PathVariable("id") Long id) {
		ExportTaskRecord exportTaskRecord = exportTaskRecordService.getById(id);
		return Result.success(exportTaskRecord);
	}

}
