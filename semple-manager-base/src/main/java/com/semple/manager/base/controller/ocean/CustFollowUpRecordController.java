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

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.CustFollowUpRecord;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.bean.vo.ExportCustFollowUpRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.CustFollowUpRecordExportServiceImpl;
import com.semple.manager.base.service.ocean.CustFollowUpRecordService;
import com.semple.manager.base.vo.req.CustFollowUpRecordPageReqVo;
import com.semple.manager.base.vo.req.ocean.CustFollowUpClaimReqVo;
import com.semple.manager.base.vo.resp.CustFollowUpRecordRespVo;
import com.semple.manager.base.vo.resp.ocean.CustFollowUpRecordCirculationRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 客户跟进记录 控制器
 *
 * @author zengzhewen
 * @since 2025-09-18
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/followup")
public class CustFollowUpRecordController{

	private final CustFollowUpRecordService custFollowUpRecordService;

	private final CustFollowUpRecordExportServiceImpl custFollowUpRecordExportService;

	private final RedisUtils redisUtils;

	/**
	 * 新增
	 * @param param
	 * @return
	 */
	@PostMapping("/addRecord")
	@PreAuthorize(prems = "followup:addRecord")
	public Result<Boolean> addRecord(@RequestBody CustFollowUpRecord param, @RequestHeader("userId") String userId, @RequestHeader("corporateId") Long corporateId) {
		param.setCorporateId(corporateId);
		param.setUserId(userId);
		return Result.success(custFollowUpRecordService.submit(param));
	}

	/**
	 * 编辑
	 * @param param
	 * @return
	 */
	@PutMapping("/updateRecord")
	@PreAuthorize(prems = "followup:updateRecord")
	public Result<Boolean> updateRecord(@RequestBody CustFollowUpRecord param, @RequestHeader("userId") String userId) {
		param.setUserId(userId);
		return Result.success(custFollowUpRecordService.submit(param));
	}

	/**
	 * 分页
	 * @param param
	 * @return
	 */
	@PostMapping("/pageList")
	@PreAuthorize(prems = "followup:pageList")
	public Result<Page<CustFollowUpRecordRespVo>> pageList(@RequestBody CustFollowUpRecordPageReqVo param, @RequestHeader("corporateId") Long corporateId) {
		param.setCorporateId(corporateId);
		param.setIsPublic(1);
		return Result.success(custFollowUpRecordService.pageList(param));
	}
	/**
	 * 分页（公海）
	 * @param param
	 * @return
	 */
	@PostMapping("/pageByClaim")
	@PreAuthorize(prems = "followup:pageByClaim")
	public Result<Page<CustFollowUpRecordRespVo>> pageByClaim(@RequestBody CustFollowUpRecordPageReqVo param, @RequestHeader("corporateId") Long corporateId) {
		param.setCorporateId(corporateId);
		param.setIsPublic(0);
		return Result.success(custFollowUpRecordService.pageList(param));
	}

	/**
	 * 删除
	 * @param id
	 * @return
	 */
	@DeleteMapping("/deleteById/{id}")
	@PreAuthorize(prems = "followup:remove")
	public Result remove(@PathVariable("id") Long id) {
		Boolean aBoolean = custFollowUpRecordService.remove(id);
		if (aBoolean) {
			return Result.success();
		}
		return Result.error();
	}

	/**
	 * 详情
	 * @param id
	 * @return
	 */
	@GetMapping("/{id}")
	@PreAuthorize(prems = "followup:updateRecord")
	public Result<CustFollowUpRecordRespVo> detail(@PathVariable("id") Long id) {
		return Result.success(custFollowUpRecordService.detail(id));
	}


	/**
	 * 导出
	 * @param param
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportData")
	@PreAuthorize(prems = "followup:exportData")
	public Result<Boolean> exportData(@RequestBody CustFollowUpRecordPageReqVo param, @RequestHeader String userId, @RequestHeader("corporateId") Long corporateId) {
		param.setCorporateId(corporateId);
		param.setIsPublic(1);
		return Result.success(custFollowUpRecordExportService.executeExport(param, ExportTypeEnum.CUST_FOLLOW_UP_LIST, userId, ExportCustFollowUpRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}

	/**
	 * 导出（公海）
	 * @param param
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportDataByClaim")
	@PreAuthorize(prems = "followup:exportDataByClaim")
	public Result<Boolean> exportDataByClaim(@RequestBody CustFollowUpRecordPageReqVo param, @RequestHeader String userId, @RequestHeader("corporateId") Long corporateId) {
		param.setCorporateId(corporateId);
		param.setIsPublic(0);
		return Result.success(custFollowUpRecordExportService.executeExport(param, ExportTypeEnum.CUST_FOLLOW_UP_CLAIM_LIST, userId, ExportCustFollowUpRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}

	/**
	 * 字典列表
	 * @return
	 */
	@GetMapping("/dictList")
	public Result<Map<String, List<SysDictItem>>> dictList(){
		return Result.success(custFollowUpRecordService.dictList());
	}

	/**
	 * 跟进记录
	 * @param id
	 * @return
	 */
	@GetMapping("/circulationList/{id}")
	@PreAuthorize(prems = "followup:circulationList")
	public Result<List<CustFollowUpRecordCirculationRespVo>> circulationList(@PathVariable("id") Long id) {
		return Result.success(custFollowUpRecordService.circulationList(id));
	}


	/**
	 * 定时任务+接口，刷新开户时间+支付时间
	 * @return
	 */
	@GetMapping("/refreshTime")
	public Result refreshTime(){
		custFollowUpRecordService.refreshTime();
		return Result.success();
	}

	/**
	 * 获取刷新时间
	 * @return
	 */
	@GetMapping("/getLastRefreshTime")
	@PreAuthorize(prems = "followup:dataTally")
	public Result<String> getLastRefreshTime() {
		if (redisUtils.exists(RedisKeyConstant.BUSINESS_REFRESH_TIME_KEY)) {
			return Result.success(redisUtils.get(RedisKeyConstant.BUSINESS_REFRESH_TIME_KEY));
		}
		return Result.success(null);
	}

	/**
	 * 离职后检查状态，加入公海池
	 * @return
	 */
	@GetMapping("/refreshPublic")
	public Result<Boolean> refreshPublic(){
		custFollowUpRecordService.enterPublic();
		return Result.success(null);
	}

	/**
	 * 公海数据认领
	 * @return
	 */
	@PostMapping("/claimRecord")
	@PreAuthorize(prems = "followup:claimRecord")
	public Result<Boolean> claimRecord(@RequestBody CustFollowUpClaimReqVo param, @RequestHeader String userId) {
		param.setUserId(userId);
		if (StringUtils.isBlank(param.getRemark()) && CollectionUtil.isEmpty(param.getFiles())) {
			return Result.error("参数不可为空");
		}
		return Result.success(custFollowUpRecordService.claimRecord(param));
	}

//	/**
//	 * 测试首次开户、充值、消耗后同步商机状态
//	 * @param custId
//	 * @param operationType
//	 * @param date
//	 * @return
//	 */
//	@GetMapping("/test1")
//	public Result test1(String custId, Integer operationType, String date) {
//		custFollowUpRecordService.syncFirstState(custId, operationType, DateUtil.parseDateTime(date));
//		return Result.success(null);
//	}
//
//
//	/**
//	 * 客户绑定商机后，同步计算商机状态
//	 * @param custId
//	 * @param id
//	 * @return
//	 */
//	@GetMapping("/test2")
//	public Result test2(String custId, Long id) {
//		custFollowUpRecordService.syncStateByBuildCust(custId, id);
//		return Result.success(null);
//	}
}
