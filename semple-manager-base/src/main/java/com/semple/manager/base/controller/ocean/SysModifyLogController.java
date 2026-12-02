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
import com.semple.manager.base.service.ocean.SysModifyLogService;
import com.semple.manager.base.vo.req.SysModifyLogReqVo;
import com.semple.manager.base.vo.resp.SysModifyLogRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 编辑日志 控制器
 *
 * @author zzw
 * @since 2025-05-27
 */
@RestController
@RequestMapping("/modifyLog")
public class SysModifyLogController {

	@Autowired
	private SysModifyLogService sysModifyLogService;


	/**
	 * 分页
	 * @return
	 */
	@PostMapping("/pageList")
	@PreAuthorize(prems="modifyLog:pageList")
	public Result<Page<SysModifyLogRespVo>> pageList(@Valid @RequestBody SysModifyLogReqVo sysModifyLogReqVo, @RequestHeader Long corporateId) {
		sysModifyLogReqVo.setCorporateId(corporateId);
		return Result.success(sysModifyLogService.pageList(sysModifyLogReqVo));
	}


	@PostMapping("/public/pageList")
	@PreAuthorize(prems="modifyLog:public:pageList")
	public Result<Page<SysModifyLogRespVo>> publicPageList(@Valid @RequestBody SysModifyLogReqVo sysModifyLogReqVo, @RequestHeader Long corporateId) {
		sysModifyLogReqVo.setCorporateId(corporateId);
		return Result.success(sysModifyLogService.pageList(sysModifyLogReqVo));
	}



}
