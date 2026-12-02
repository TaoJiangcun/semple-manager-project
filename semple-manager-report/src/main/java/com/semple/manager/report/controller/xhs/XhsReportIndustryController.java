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
package com.semple.manager.report.controller.xhs;

import com.semple.manager.report.annotation.PreAuthorize;
import com.semple.manager.report.bean.xhs.XhsReportIndustry;
import com.semple.manager.report.service.xhs.XhsReportIndustryService;
import com.semple.manager.report.vo.XhsIndustryInfoTreeVo;
import com.semple.manager.report.vo.XhsReportIndustryReqVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 小红书报表-行业分类 控制器
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/xhs/industry")
public class XhsReportIndustryController {

	private final XhsReportIndustryService xhsReportIndustryService;

	/**
	 * 新增
	 */
	@PreAuthorize(prems = "xhs:industry:submit")
	@PostMapping("/submit")
	public Result<Boolean> submit(@Valid @RequestBody XhsReportIndustry param, @RequestHeader("userId") String userId) {
		param.setUserId(userId);
		return Result.success(xhsReportIndustryService.submit(param));
	}

	/**
	 * 编辑
	 */
	@PreAuthorize(prems = "xhs:industry:update")
	@PutMapping("/updateById/{id}")
	public Result<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody XhsReportIndustry param, @RequestHeader("userId") String userId) {
		param.setId(id);
		param.setUserId(userId);
		return Result.success(xhsReportIndustryService.submit(param));
	}

	/**
	 * 列表
	 */
	@PreAuthorize(prems = "xhs:industry:list")
	@GetMapping("/list")
	public Result<List<XhsReportIndustryReqVo>> list(){
		return Result.success(xhsReportIndustryService.listRecord());
	}

	/**
	 * 详情
	 * @param id
	 * @return
	 */
	@GetMapping("/detail")
	public Result<List<List<String>>> detail(@RequestParam Long id){
		return Result.success(xhsReportIndustryService.detail(id));
	}

	/**
	 * 小红书行业分类树
	 * @param level 分类级别（例如：传2时，只返回1级和2级行业分类树）
	 * @return
	 */
	@GetMapping("/industryTree")
	public Result<List<XhsIndustryInfoTreeVo>> industryTree(@RequestParam(required = false) Integer level) {
		return Result.success(xhsReportIndustryService.tree(level));
	}

}
