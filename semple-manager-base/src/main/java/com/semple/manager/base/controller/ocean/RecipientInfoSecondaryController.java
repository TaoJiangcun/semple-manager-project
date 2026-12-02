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
import com.semple.manager.base.bean.ocean.RecipientInfoSecondary;
import com.semple.manager.base.service.ocean.RecipientInfoSecondaryService;
import com.semple.manager.base.vo.resp.RecipientInfoSecondaryRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 二代_收款账户 控制器
 *
 * @author zengzhewen
 * @since 2025-07-23
 */
@RestController
@RequestMapping("/recipientInfo/secondary")
public class RecipientInfoSecondaryController {

	@Autowired
	private RecipientInfoSecondaryService recipientInfoSecondaryService;

	/**
	 * 新增二代收款账户
	 * @param param
	 * @return
	 */
	@PostMapping("/saveRecipient")
	@PreAuthorize(prems = "recipientInfo:secondary:saveRecipient")
	public Result<Boolean> saveRecipient(@RequestBody RecipientInfoSecondary param, @RequestHeader Long corporateId, @RequestHeader String userId) {
		param.setCorporateId(corporateId);
		param.setCreateBy(userId);
		return Result.success(recipientInfoSecondaryService.saveRecipient(param));
	}

	/**
	 * 删除二代收款账户
	 * @param id
	 * @return
	 */
	@DeleteMapping("/{id}")
	@PreAuthorize(prems = "recipientInfo:secondary:remove")
	public Result<Boolean> removeRecipient(@PathVariable Long id) {
		return Result.success(recipientInfoSecondaryService.removeById(id));
	}

	/**
	 * 二代收款账户分页
	 * @param pageIndex
	 * @param pageSize
	 * @param corporateId
	 * @return
	 */
	@GetMapping("/pageList")
	@PreAuthorize(prems = "recipientInfo:secondary:pageList")
	public Result<Page<RecipientInfoSecondaryRespVo>> pageList(@RequestParam Integer pageIndex, @RequestParam Integer pageSize, @RequestHeader Long corporateId) {
		return Result.success(recipientInfoSecondaryService.pageList(pageIndex, pageSize, corporateId));
	}

	/**
	 * 二代收款账户下拉列表
	 * @param businessType
	 * @param corporateId
	 * @return
	 */
	@GetMapping("/selectList")
	public Result<List<RecipientInfoSecondaryRespVo>> selectList(@RequestParam(required = false) String businessType, @RequestHeader Long corporateId) {
		return Result.success(recipientInfoSecondaryService.selectList(businessType, corporateId));
	}

}
