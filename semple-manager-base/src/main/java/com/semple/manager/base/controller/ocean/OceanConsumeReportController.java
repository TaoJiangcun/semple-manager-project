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
import com.semple.manager.base.bean.vo.ExportOceanConsumeReportRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.OceanConsumeReportExportServiceImpl;
import com.semple.manager.base.service.ocean.OceanConsumeReportService;
import com.semple.manager.base.vo.req.OceanConsumeReportReqVo;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportUpdateReqVo;
import com.semple.manager.base.vo.resp.OceanConsumeReportStatisticsRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 *  控制器
 *
 * @author zengzhewen
 * @since 2025-06-17
 */
@RestController
@RequestMapping("/ocean/consume")
@RequiredArgsConstructor
public class OceanConsumeReportController{

	private final OceanConsumeReportService oceanConsumeReportService;

	private final OceanConsumeReportExportServiceImpl oceanConsumeReportExportService;


	/**
	 * 同步数据
	 * @param dayStr 日期（格式：yyyy-MM）
	 * @return
	 */
	@GetMapping("/syncData")
	public Result syncData(String dayStr) {
		oceanConsumeReportService.syncData(dayStr);
		return Result.success();
	}

    /**
     * 轮巡同步近期巨量消耗报表数据
     *
     * @return 实际触发同步的日期列表，日期格式为 yyyy-MM-dd
     */
    @GetMapping("/syncRecentData")
    public Result<List<String>> syncRecentData() {
        return Result.success(oceanConsumeReportService.syncRecentData());
    }

    /**
     * 同步前端指定日期列表的巨量消耗报表数据
     *
     * @param reqVo
     * @return 实际触发同步的日期列表
     */
    @PostMapping("/syncSelectedData")
	@PreAuthorize(prems = "oceanReport:syncSelectedData")
    public Result<List<String>> syncSelectedData(@RequestBody XhsConsumeReportUpdateReqVo reqVo) {
        return Result.success(oceanConsumeReportService.syncSelectedData(reqVo));
    }

    /**
     * 判断当前是否可以执行巨量消耗同步任务
     *
     * @return true 表示没有任务处理中，false 表示已有任务处理中
     */
    @GetMapping("/checkSyncTaskAvailable")
    public Result<Boolean> checkSyncTaskAvailable() {
        return Result.success(oceanConsumeReportService.checkSyncTaskAvailable());
    }

    /**
     * 查询巨量消耗同步任务最新执行时间
     *
     * @return 最新执行时间，格式为 yyyy-MM-dd HH:mm:ss
     */
    @GetMapping("/lastSyncTime")
    public Result<String> getLastSyncTime() {
        return Result.success(oceanConsumeReportService.getLastSyncTime());
    }

	/**
	 * 分页
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/pageList")
	@PreAuthorize(prems = "consumeReport:page")
	public Result<Page<OceanConsumeReportStatisticsRespVo>> pageList(@Valid @RequestBody OceanConsumeReportReqVo reqVo, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(oceanConsumeReportService.pageList(reqVo));
	}

	/**
	 * 详情分页
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/detailList")
	@PreAuthorize(prems = "consumeReport:detail")
	public Result<Page<OceanConsumeReportStatisticsRespVo>> detailList(@Valid @RequestBody OceanConsumeReportReqVo reqVo, @RequestHeader Long corporateId) {
		if (reqVo.getAdvertiserId() == null) {
			return Result.error("广告账户id不能为空");
		}
		reqVo.setCorporateId(corporateId);
		reqVo.setCustId(null);
		reqVo.setCompanyId(null);
		reqVo.setCompanyName(null);
		reqVo.setAdvertiserName(null);
		return Result.success(oceanConsumeReportService.detailList(reqVo));
	}

	/**
	 * 金额统计
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/amountStatistics")
	@PreAuthorize(prems = "consumeReport:page")
	public Result<OceanConsumeReportStatisticsRespVo> amountStatistics(@Valid @RequestBody OceanConsumeReportReqVo reqVo, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(oceanConsumeReportService.amountStatistics(reqVo));
	}

	/**
	 * 导出消耗报表
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/exportList")
	@PreAuthorize(prems = "consumeReport:export")
	public Result<Boolean> exportList(@Valid @RequestBody OceanConsumeReportReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		//默认导出消耗列表
		reqVo.setExportType(reqVo.getExportType() != null ? reqVo.getExportType() : 1);
		ExportTypeEnum exportTypeEnum = reqVo.getExportType() == 1 ? ExportTypeEnum.OCEAN_CONSUME_REPORT_LIST : ExportTypeEnum.OCEAN_CONSUME_REPORT_DETAIL_LIST;
		return Result.success(oceanConsumeReportExportService.executeExport(reqVo, exportTypeEnum, userId, ExportOceanConsumeReportRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}

}
