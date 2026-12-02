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
import com.semple.manager.base.bean.vo.ExportNewSecondaryOrderByXhsDetailRecordVo;
import com.semple.manager.base.bean.vo.ExportNewSecondaryOrderByXhsRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsTransRecordDetaiNewSecondarylExportServiceImpl;
import com.semple.manager.base.export.service.xhs.XhsTransRecordNewSecondaryExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsTransRecordNewSecondaryService;
import com.semple.manager.base.vo.req.ChangeSecondaryRecordStatusReqVo;
import com.semple.manager.base.vo.req.CompanyPaidAmountReqVo;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsTransRecordReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsNewSecondaryTransferInfoReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionNewSecondaryDetailsReqVo;
import com.semple.manager.base.vo.resp.CompanyPaidAmountRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetXhsRebateInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsRebateSecondInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 小红书二代交易记录表（新） 控制器
 * @author zengzhewen
 * @since 2026-04-08
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/xhs/newSecondary/trans")
public class XhsTransRecordNewSecondaryController {

	private final XhsTransRecordNewSecondaryService xhsTransRecordNewSecondaryService;

	private final XhsTransRecordNewSecondaryExportServiceImpl xhsTransRecordNewSecondaryExportService;

	private final XhsTransRecordDetaiNewSecondarylExportServiceImpl xhsTransRecordDetaiNewSecondarylExportService;


	/**
	 * 添加交易记录
	 * @param list
	 * @return
	 */
	@PostMapping("/add")
	public Result add(@RequestBody List<AddXhsTransRecordReqVo> list) {
		xhsTransRecordNewSecondaryService.add(list);
		return Result.success();
	}


	/**
	 * 更新交易状态
	 * @param ids
	 * @param tranStatus
	 * @param reason
	 * @return
	 */
	@GetMapping("updateStatus")
	public Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
										@RequestParam("tranStatus") int tranStatus,
										@RequestParam(value = "reason",required = false) String reason) {
		return Result.success(xhsTransRecordNewSecondaryService.updateStatus(ids, tranStatus, reason));
	}
	/**
	 * 补录订单——查询转账记录
	 */
	@PostMapping("/queryTransferInfo")
	@PreAuthorize(prems = "record:second:saveByRedBook")
	public Result<EnterOrderTransferRecordRespVo> queryTransferInfo(@Valid @RequestBody QueryXhsNewSecondaryTransferInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setUserId(userId);
		return Result.success(xhsTransRecordNewSecondaryService.queryTransferInfo(reqVo, false, corporateId));
	}

	/**
	 * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
	 * @return
	 */
	@PostMapping("/findFillInfo")
	@PreAuthorize(prems = "record:second:saveByRedBook")
	public Result<List<EnterOrderTransactionDetailsRespVo>> findFillInfo(@RequestBody XhsTransactionNewSecondaryDetailsReqVo transactionDetailsReqVo, @RequestHeader Long corporateId) {
		return Result.success(xhsTransRecordNewSecondaryService.findFillInfo(transactionDetailsReqVo, corporateId));
	}

	/**
	 * 手动补单提交
	 * @param reqVo
	 */
	@PostMapping("/saveTransRecord")
	@PreAuthorize(prems = "record:second:saveByRedBook")
	public Result<Boolean> saveTransRecord(@Valid @RequestBody QueryXhsNewSecondaryTransferInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setUserId(userId);
		if (reqVo.getChangeFundAccount() == null) {
			return Result.error("资金选项不能为空");
		}
		return Result.success(xhsTransRecordNewSecondaryService.saveTransRecord(reqVo, false, corporateId));
	}



	/**
	 * 充值补单时，根据自定义返点计算客户实付和代理商利润
	 * @param reqvo
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/companyPaidAmount")
	public Result<CompanyPaidAmountRespVo> companyPaidAmount(@RequestBody CompanyPaidAmountReqVo reqvo, @RequestHeader Long corporateId) {
		reqvo.setCorporateId(corporateId);
		return Result.success(xhsTransRecordNewSecondaryService.companyPaidAmount(reqvo));
	}


	/**
	 * 补录订单分页
	 * @return
	 */
	@PostMapping("/supplementPage")
	@PreAuthorize(prems = "record:second:pageByRedBook")
	public Result<Page<EnterXhsOrderTransferRecordRespVo>> supplementPage(@RequestBody SupplementOceanPageReqVo param, @RequestHeader Long corporateId) {
		param.setCorporateId(corporateId);
		return Result.success(xhsTransRecordNewSecondaryService.supplementPage(param));
	}

	/**
	 * 删除补录订单
	 * @return
	 */
	@DeleteMapping("/remove/{id}")
	@PreAuthorize(prems = "record:second:removeSupplementOrderByRedBook")
	public Result<Boolean> removeSupplementOrder(@PathVariable String id) {
		return Result.success(xhsTransRecordNewSecondaryService.removeSupplementOrder(id));
	}

	/**
	 * 导出交易记录
	 * @param reqVo
	 * @param userId
	 * @return
	 */
	@PostMapping("/export")
	@PreAuthorize(prems = "record:second:exportByRedBook")
	public Result<Boolean> exportData(@RequestBody SupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(xhsTransRecordNewSecondaryExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_SECONDARY_REDBOOK, userId, ExportNewSecondaryOrderByXhsRecordVo.class, ExportSourceTypeEnum.RED));
	}

	/**
	 * 导出交易明细
	 * @param reqVo
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportDetail")
	@PreAuthorize(prems = "record:second:exportByXhsDetail")
	public Result<Boolean> exportDetail(@RequestBody SupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(xhsTransRecordDetaiNewSecondarylExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_SECONDARY_DETAIL, userId, ExportNewSecondaryOrderByXhsDetailRecordVo.class, ExportSourceTypeEnum.RED));
	}


	/**
	 * 交易状态变更
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/changStatus")
	//@PreAuthorize(prems = "record:newSecondary:changTencentStatus")
	public Result<Boolean> changStatus(@Valid @RequestBody ChangeSecondaryRecordStatusReqVo reqVo,
									   @RequestHeader("corporateId")Long corporateId,
									   @RequestHeader("userId") String userId) {
		if (reqVo.getTranStatus() == 1 && (StringUtils.isBlank(reqVo.getTranVoucher())||reqVo.getTranVoucher().equals("[null]"))) {
			return Result.error("交易成功时，凭证不可为空");
		}
		reqVo.setCorporateId(corporateId);
		reqVo.setUserId(userId);
		Boolean isSuccess = xhsTransRecordNewSecondaryService.changStatus(reqVo);
		if (isSuccess) {
			return Result.success(isSuccess);
		}
		return Result.error(null);
	}

	@PostMapping("/batchChangStatus")
	public Result<Boolean> batchChangStatus(@Valid @RequestBody ChangeSecondaryRecordStatusReqVo reqVo,
											@RequestHeader("corporateId")Long corporateId,
											@RequestHeader("userId") String userId) {
		if (reqVo.getTranStatus() == 1 && (StringUtils.isBlank(reqVo.getTranVoucher())||reqVo.getTranVoucher().equals("[null]"))) {
			return Result.error("交易成功时，凭证不可为空");
		}
		reqVo.setCorporateId(corporateId);
		reqVo.setUserId(userId);
		Boolean isSuccess = xhsTransRecordNewSecondaryService.batchChangStatus(reqVo);
		if (isSuccess) {
			return Result.success(isSuccess);
		}
		return Result.error(null);
	}

	/****
	 * 更新飞书卡片消息 未交易成功/交易失败
	 * @param id
	 * @return
	 */
	@GetMapping("/updateCardMessage")
	public Result<Boolean>  updateCardMessage(@RequestParam("id") String id){
		return Result.success(xhsTransRecordNewSecondaryService.updateCardMessage(id));
	}

	/** 后台单笔预警充值继续交易，id 为订单 ID。 */
	@GetMapping("/updateSingleCardMessage")
	public Result<Boolean> updateSingleCardMessage(@RequestParam("id") String id,
			@RequestHeader("corporateId") Long corporateId, @RequestHeader("userId") String userId) {
		return Result.success(xhsTransRecordNewSecondaryService.updateSingleCardMessage(id, corporateId, userId));
	}


	/**
	 * 查询广告账户平台交易充值记录
	 * @param advertiserIds
	 * @return
	 */
	@GetMapping("queryAdvRechagreList.do")
	public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<String> advertiserIds,@RequestParam("agentId") Long agentId) {
		return Result.success(xhsTransRecordNewSecondaryService.queryAdvRechagreList(advertiserIds, agentId));
	}

	/***
	 * 获取交易状态为处理中的状态数量
	 * @param advertiserIds
	 * @return
	 */
	@PostMapping("getTranStatusCount")
	public Result<Map<String,Long>>  getTranStatusCount(@RequestBody List<String> advertiserIds){
		return Result.success(xhsTransRecordNewSecondaryService.getTranStatusCount(advertiserIds));
	}


	@GetMapping("getRebateInfoByAgent")
	public Result<GetXhsRebateSecondInfoRespVo> getRebateInfoByAgent(@RequestParam("agentId") Long agentId,
																	 @RequestParam(value = "effectiveTime", required = false) Date effectiveTime,
																	 @RequestParam("subAdvertiserId") String subAdvertiserId) {
		return Result.success(xhsTransRecordNewSecondaryService.getRebateInfoByAgent(agentId, effectiveTime, subAdvertiserId));
	}



	@GetMapping("getAcctHistoryRebate")
	public Result<GetXhsRebateInfoRespVo> getAcctHistoryRebate(@RequestParam("advertiserId") String advertiserId,@RequestParam("effectiveTime") Date effectiveTime){
		return Result.success(xhsTransRecordNewSecondaryService.getAcctHistoryRebate(advertiserId, effectiveTime));
	}

	@GetMapping("test")
	public void test(){
		xhsTransRecordNewSecondaryService.test();
	}
}
