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
import com.semple.manager.base.bean.xhs.XhsBalanceDayAgent;
import com.semple.manager.base.bean.xhs.vo.ExportXhsBalanceDayAccountRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsBalanceDayAgentRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsBalanceDayAccountExportServiceImpl;
import com.semple.manager.base.export.service.xhs.XhsBalanceDayAgentExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsBalanceDayAccountService;
import com.semple.manager.base.service.xhs.XhsBalanceDayAgentService;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayAccountReqVo;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayAgentReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsBalanceDayAccountRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

/**
 * 小红书账户日结余 控制器
 *
 * @author zengzhewen
 * @since 2026-01-04
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/xhs/balance")
public class XhsBalanceDayAccountController{

	private final XhsBalanceDayAccountService xhsBalanceDayAccountService;

	private final XhsBalanceDayAgentService xhsBalanceDayAgentService;

	private final XhsBalanceDayAccountExportServiceImpl xhsBalanceDayAccountExportService;

	private final XhsBalanceDayAgentExportServiceImpl xhsBalanceDayAgentExportService;

	/**
	 * 发送请求获取账户余额数据
	 * @return
	 */
	@GetMapping("/syncData")
	public Result syncData() {
		xhsBalanceDayAccountService.syncData();
		return Result.success();
	}

	/**
	 * 接口获取数据入库
	 * @param data
	 * @return
	 */
	@PostMapping("/receiveData")
	public Result receiveData(@RequestBody byte[] data){
		xhsBalanceDayAccountService.receiveData(data);
		return Result.success();
	}

	/**
	 * 账户余额分页
	 * @param param
	 * @return
	 */
	@PostMapping("/pageByAccount")
	@PreAuthorize(prems = "xhs:balance:page")
	public Result<Page<XhsBalanceDayAccountRespVo>> pageByAccount(@RequestBody XhsBalanceDayAccountReqVo param, @RequestHeader Long corporateId) {
		param.setCorporateId(corporateId);
		if (StringUtils.isAnyBlank(param.getStartTime(), param.getEndTime())) {
			return Result.error("日期不能为空");
		}
		return Result.success(xhsBalanceDayAccountService.pageList(param));
	}

	/**
	 * 代理商余额查询
	 * @param param
	 * @return
	 */
	@PostMapping("/pageByAgent")
	@PreAuthorize(prems = "xhs:balance:page")
	public Result<Page<XhsBalanceDayAgent>> pageByAgent(@RequestBody XhsBalanceDayAgentReqVo param, @RequestHeader Long corporateId) {
		param.setCorporateId(corporateId);
		return Result.success(xhsBalanceDayAgentService.pageList(param));
	}


	/**
	 * 导出广告账户结余列表
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/exportByAccount")
	@PreAuthorize(prems = "xhs:balance:export")
	public Result<Boolean> exportByAccount(@RequestBody XhsBalanceDayAccountReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		if (StringUtils.isAnyBlank(reqVo.getStartTime(), reqVo.getEndTime())) {
			return Result.error("日期不能为空");
		}
		return Result.success(xhsBalanceDayAccountExportService.executeExport(reqVo, ExportTypeEnum.ACCT_BALANCE_LIST, userId, ExportXhsBalanceDayAccountRecordVo.class, ExportSourceTypeEnum.RED));
	}


	/**
	 * 导出代理商账户结余列表
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/exportByAgent")
	@PreAuthorize(prems = "xhs:balance:export")
	public Result<Boolean> exportByAgent(@RequestBody XhsBalanceDayAgentReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(xhsBalanceDayAgentExportService.executeExport(reqVo, ExportTypeEnum.AGNET_BALANCE_LIST, userId, ExportXhsBalanceDayAgentRecordVo.class, ExportSourceTypeEnum.RED));
	}

}
