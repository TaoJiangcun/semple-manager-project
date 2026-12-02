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
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportNewSecondaryOrderByOceanDetailRecordVo;
import com.semple.manager.base.bean.vo.ExportNewSecondaryOrderByOceanRecordVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.TransRecordOceanDetailNewSecondaryExportServiceImpl;
import com.semple.manager.base.export.service.ocean.TransRecordOceanNewSecondaryExportServiceImpl;
import com.semple.manager.base.service.ocean.TransRecordOceanNewSecondaryService;
import com.semple.manager.base.vo.req.AddTransRecordReqVo;
import com.semple.manager.base.vo.req.ChangeSecondaryRecordStatusReqVo;
import com.semple.manager.base.vo.req.CompanyPaidAmountReqVo;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsTransferInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.CompanyPaidAmountRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.GetAdvertiserAcctRebateInfoRespVo;
import com.semple.manager.base.vo.resp.GetRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 巨量二代订单（新） 控制器
 * {@link TransRecordOceanSecondaryController}
 * @author zengzhewen
 * @since 2026-04-08
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/ocean/newSecondary/trans")
public class TransRecordOceanNewSecondaryController{

	private final TransRecordOceanNewSecondaryService transRecordOceanNewSecondaryService;

	private final TransRecordOceanNewSecondaryExportServiceImpl transRecordOceanNewSecondaryExportService;

	private final TransRecordOceanDetailNewSecondaryExportServiceImpl transRecordOceanDetailNewSecondaryExportService;

	private final RedisUtils redisUtils;


	/**
	 * 补录订单——查询转账记录
	 */
	@PostMapping("/queryTransferInfo")
	@PreAuthorize(prems = "record:second:saveByOcean")
	public Result<EnterOrderTransferRecordRespVo> queryTransferInfo(@Valid @RequestBody QueryXhsTransferInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setUserId(userId);
		return Result.success(transRecordOceanNewSecondaryService.queryTransferInfo(reqVo, false, corporateId));
	}


	/**
	 * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
	 * @return
	 */
	@PostMapping("/findFillInfo")
	@PreAuthorize(prems = "record:second:saveByOcean")
	public Result<List<EnterOrderTransactionDetailsRespVo>> findFillInfo(@RequestBody XhsTransactionDetailsReqVo transactionDetailsReqVo, @RequestHeader Long corporateId) {
		return Result.success(transRecordOceanNewSecondaryService.findFillInfo(transactionDetailsReqVo, corporateId));
	}


	/**
	 * 手动补单提交
	 * @param reqVo
	 */
	@PostMapping("/saveTransRecord")
	@PreAuthorize(prems = "record:second:saveByOcean")
	public Result<Boolean> saveTransRecord(@Valid @RequestBody QueryXhsTransferInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setUserId(userId);
		if (reqVo.getChangeFundAccount() == null) {
			return Result.error("资金选项不能为空");
		}
		return Result.success(transRecordOceanNewSecondaryService.saveTransRecord(reqVo, false, corporateId));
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
		return Result.success(transRecordOceanNewSecondaryService.companyPaidAmount(reqvo));
	}


	/**
	 * 补录订单分页
	 * @return
	 */
	@PostMapping("/supplementPage")
	@PreAuthorize(prems = "record:second:pageByOcean")
	public Result<Page<EnterXhsOrderTransferRecordRespVo>> supplementPage(@RequestBody SupplementOceanPageReqVo param, @RequestHeader Long corporateId) {
		param.setCorporateId(corporateId);
		return Result.success(transRecordOceanNewSecondaryService.supplementPage(param));
	}


	/**
	 * 删除补录订单
	 * @return
	 */
	@DeleteMapping("/remove/{id}")
	@PreAuthorize(prems = "record:second:removeSupplementOrderByOcean")
	public Result<Boolean> removeSupplementOrder(@PathVariable String id) {
		return Result.success(transRecordOceanNewSecondaryService.removeSupplementOrder(id));
	}


	/**
	 * 导出交易记录
	 * @param reqVo
	 * @param userId
	 * @return
	 */
	@PostMapping("/export")
	@PreAuthorize(prems = "record:second:exportByOcean")
	public Result<Boolean> exportData(@RequestBody SupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(transRecordOceanNewSecondaryExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_SECONDARY_OCEAN, userId, ExportNewSecondaryOrderByOceanRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}


	/**
	 * 导出交易明细
	 * @param reqVo
	 * @param userId
	 * @param corporateId
	 * @return
	 */
	@PostMapping("/exportDetail")
	@PreAuthorize(prems = "record:second:exportByOceanDetail")
	public Result<Boolean> exportDetail(@RequestBody SupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
		reqVo.setCorporateId(corporateId);
		return Result.success(transRecordOceanDetailNewSecondaryExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_SECONDARY_DETAIL, userId, ExportNewSecondaryOrderByOceanDetailRecordVo.class, ExportSourceTypeEnum.OCEAN));
	}


	/**
	 * 交易状态变更
	 * @param reqVo
	 * @return
	 */
	@PostMapping("/changStatus")
	//@PreAuthorize(prems = "record:newSecondary:changOceanStatus")
	public Result<Boolean> changStatus(@Valid @RequestBody ChangeSecondaryRecordStatusReqVo reqVo,
									   @RequestHeader("corporateId")Long corporateId,
									   @RequestHeader("userId")String userId) {
		if (reqVo.getTranStatus() == 1 && (StringUtils.isBlank(reqVo.getTranVoucher())||reqVo.getTranVoucher().equals("[null]"))) {
			return Result.error("交易成功时，凭证不可为空,请重新上传");
		}
		reqVo.setCorporateId(corporateId);
		reqVo.setUserId(userId);
		Boolean isSuccess = transRecordOceanNewSecondaryService.changStatus(reqVo);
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
		return Result.success(transRecordOceanNewSecondaryService.updateCardMessage(id));
	}


	/***
	 * 添加交易记录
	 * @author aofaming
	 * @date 2024/8/27 11:02
	 * @return Result<String>
	 */
	@PostMapping("add")
	public Result add(@RequestBody List<AddTransRecordReqVo> list) {
		transRecordOceanNewSecondaryService.add(list);
		return Result.success();
	}


	@GetMapping("updateStatus")
	public Result<Integer> updateStatus(@RequestParam("ids") String[] ids,
										@RequestParam("tranStatus") int tranStatus,
										@RequestParam(value = "reason",required = false) String reason) {
		return Result.success(transRecordOceanNewSecondaryService.updateStatus(ids, tranStatus, reason));
	}


	/***
	 * 查询广告账户平台交易充值记录
	 * @param advertiserIds
	 * @param agentId
	 * @return
	 */
	@GetMapping("queryAdvRechagreList")
	public Result<Map<String, List<GetAdvRechargeRespVo>>> queryAdvRechagreList(@RequestParam("advertiserIds") List<Long> advertiserIds, @RequestParam Long agentId) {
		return Result.success(transRecordOceanNewSecondaryService.queryAdvRechagreList(advertiserIds, agentId));
	}

	/***
	 * 获取交易状态为处理中的状态数量
	 * @param advertiserIds
	 * @return
	 */
	@PostMapping("getTranStatusCount")
	public Result<Map<String,Long>>  getTranStatusCount(@RequestBody List<String> advertiserIds){
		return Result.success(transRecordOceanNewSecondaryService.getTranStatusCount(advertiserIds));
	}

	/**
	 * 配置对私利润系数
	 * @param coefficient 利润系数
	 * @return
	 */
	@GetMapping("settingPrivateProfitCoefficient")
	public Result settingPrivateProfitCoefficient(String coefficient) {
		if (StringUtils.isBlank(coefficient) || new BigDecimal(coefficient).compareTo(BigDecimal.ZERO) <= 0) {
			return Result.success("参数有误");
		}
		redisUtils.set(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY, coefficient);
		return Result.success();
	}

	/**
	 * 查询对私利润系数
	 * @return
	 */
	@GetMapping("getPrivateProfitCoefficient")
	public Result<String> getPrivateProfitCoefficient() {
		if (redisUtils.exists(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY)) {
			return Result.success(redisUtils.get(RedisKeyConstant.PRIVATE_PROFIT_COEFFICIENT_KEY));
		}
		return Result.success(BaseConstant.PRIVATE_PROFIT_COEFFICIENT);
	}

	@GetMapping("getRebateInfoByAgent")
	public Result<GetRebateSecondInfoRespVo> getRebateInfoByAgent(@RequestParam("agentId") Long agentId,
																  @RequestParam(value = "effectiveTime",required = false) Date effectiveTime,
																  @RequestParam("systemTagId") Long systemTagId,
																  @RequestParam("acctTypeId") Long acctTypeId,
																  @RequestParam("industryTypeId") Long industryTypeId){
		return Result.success(transRecordOceanNewSecondaryService.getRebateInfoByAgent(agentId, effectiveTime, systemTagId, acctTypeId, industryTypeId));
	}


	@GetMapping("getAcctHistoryRebate")
	Result<GetAdvertiserAcctRebateInfoRespVo> getAcctHistoryRebate(@RequestParam("advertiserId") Long advertiserId,
																   @RequestParam("effectiveTime") Date effectiveTime){
		return Result.success(transRecordOceanNewSecondaryService.getAcctHistoryRebate(advertiserId, effectiveTime));
	}

	@GetMapping("test")
	public void test(){
		transRecordOceanNewSecondaryService.test();
	}
}
