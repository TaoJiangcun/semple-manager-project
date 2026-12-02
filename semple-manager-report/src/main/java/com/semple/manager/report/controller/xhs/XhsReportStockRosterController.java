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
import com.semple.manager.report.bean.xhs.XhsReportStockRoster;
import com.semple.manager.report.service.xhs.XhsReportStockRosterService;
import com.semple.manager.report.vo.XhsReportStockRosterRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 小红书报表-存量名单 控制器
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/xhs/stockRoster")
public class XhsReportStockRosterController{

	private final XhsReportStockRosterService xhsReportStockRosterService;


	/**
	 * 新增
	 * @param param
	 * @return
	 */
	@PostMapping("/submit")
	@PreAuthorize(prems = "xhs:stockRoster:submit")
	public Result<Boolean> submit(@Valid @RequestBody XhsReportStockRoster param, @RequestHeader("userId") String userId){
		param.setUserId(userId);
		return Result.success(xhsReportStockRosterService.submit(param));
	}


	/**
	 * 列表
	 * @return
	 */
	@PreAuthorize(prems = "xhs:stockRoster:list")
	@GetMapping("/list")
	public Result<List<XhsReportStockRosterRespVo>> list(){
		return Result.success(xhsReportStockRosterService.listRecord());
	}


	/**
	 * 删除
	 * @param id
	 * @return
	 */
	@DeleteMapping("/delete/{id}")
	public Result<Boolean> remove(@PathVariable("id") Long id){
		return Result.success(xhsReportStockRosterService.remove(id));
	}

}
