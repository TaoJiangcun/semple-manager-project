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
package com.semple.manager.report.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.XhsReportTypeEnum;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.xhs.XhsReportDarkSpotDataReqVo;
import com.semple.manager.report.bean.vo.ImportSpuCustVo;
import com.semple.manager.report.bean.vo.ImportTotalConsumptionVo;
import com.semple.manager.report.bean.vo.XhsReportCalculateParamVo;
import com.semple.manager.report.bean.xhs.*;
import com.semple.manager.report.exception.ReportServiceException;
import com.semple.manager.report.mapper.xhs.*;
import com.semple.manager.report.service.xhs.XhsReportDarkSpotAssessmentService;
import com.semple.manager.report.vo.XhsReportDarkSpotAssessmentRespVo;
import com.semple.manager.report.vo.XhsSubmitFileReqVo;
import com.semple.manager.utils.util.CommonUtils;
import com.semple.manager.utils.util.DecimalUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 小红书暗点考核报表 服务实现类
 *
 * @author zengzhewen
 * @since 2025-09-09
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class XhsReportDarkSpotAssessmentServiceImpl extends ServiceImpl<XhsReportDarkSpotAssessmentMapper, XhsReportDarkSpotAssessment> implements XhsReportDarkSpotAssessmentService {

	private final XhsReportImportSpuCustMapper spuCustMapper;

	private final XhsReportImportTotalConsumptionMapper totalConsumptionMapper;

	private final XhsReportIndustryMapper industryMapper;

	private final RedisUtils redisUtils;

	private final XhsIndustryInfoMapper xhsIndustryInfoMapper;


	/**
	 * 上双月key
	 */
	private static final String BEFORE_MONTH_KEY = "before";
	/**
	 * 本双月key
	 */
	private static final String CURRENT_MONTH_KEY = "current";

	/**
	 * 获取上传文件地址
	 */
	private static final String UPLOAD_FILE_PATH = "/usr/local/nginx/html/file/uploadfile/xhsReport/";

	/**
	 * 小红书消耗报表导入redis锁key
	 */
	private static final String IMPORT_LOCK_KEY = "xhs_consume_report";

	/**
	 * 分页写入数据库单页数量
	 */
	private static final int PAGE_SIZE = 10000;

	/**
	 * 导入数据默认公司ID
	 */
	private static final Long CORPORATEID = 100000L;

	@Override
	public void calculateData(String date) {

		//本双月和上双月数据
		Map<String, List<String>> monthMap = this.monthMap(date);

		//单spu单客户（上双月+本双月），按是否本双月分组，是:true  否:false
		CompletableFuture<Map<Boolean, List<XhsReportImportSpuCust>>> spuCustFuture = CompletableFuture.supplyAsync(() -> {
			Map<Boolean, List<XhsReportImportSpuCust>> listMap = spuCustMapper.selectList(new LambdaQueryWrapper<XhsReportImportSpuCust>()
							.between(XhsReportImportSpuCust::getDateStr, monthMap.get(BEFORE_MONTH_KEY).get(0), monthMap.get(CURRENT_MONTH_KEY).get(1)))
					.stream().filter(x -> x.getSpuAdRevenue().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.partitioningBy(x -> x.getDateStr().compareTo(monthMap.get(CURRENT_MONTH_KEY).get(0)) >= 0 && x.getDateStr().compareTo(monthMap.get(CURRENT_MONTH_KEY).get(1)) <= 0));
			return listMap;
		});

		//总消耗（上双月+本双月），按是否本双月分组，是:true  否:false
		CompletableFuture<Map<Boolean, List<XhsReportImportTotalConsumption>>> totalConsumptionFuture = CompletableFuture.supplyAsync(() -> {
			Map<Boolean, List<XhsReportImportTotalConsumption>> listMap = totalConsumptionMapper.selectList(new LambdaQueryWrapper<XhsReportImportTotalConsumption>()
							.between(XhsReportImportTotalConsumption::getDateStr, monthMap.get(BEFORE_MONTH_KEY).get(0), monthMap.get(CURRENT_MONTH_KEY).get(1)))
					.stream().filter(x -> x.getBidOpinionsCost().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.partitioningBy(x -> x.getDateStr().compareTo(monthMap.get(CURRENT_MONTH_KEY).get(0)) >= 0 && x.getDateStr().compareTo(monthMap.get(CURRENT_MONTH_KEY).get(1)) <= 0));
			return listMap;
		});

		//获取统计月份对应的存量名单主体，按是否本双月分组，是:true  否:false
//		CompletableFuture<Map<Boolean, List<String>>> subjectNameFuture = CompletableFuture.supplyAsync(() -> {
//			Map<Boolean, List<String>> retMap = new HashMap<>();
//			List<XhsReportStockRoster> stockRosterList = null;
//
//			for (Map.Entry<String, List<String>> entry : monthMap.entrySet()) {
//				stockRosterList = stockRosterMapper.selectList(new LambdaQueryWrapper<XhsReportStockRoster>()
//						.like(XhsReportStockRoster::getMonthStr, entry.getValue().get(0).substring(0, 7)));
//				if (CollectionUtil.isEmpty(stockRosterList)) {
//					retMap.put(entry.getKey().equals(CURRENT_MONTH_KEY), Collections.EMPTY_LIST);
//				} else {
//					retMap.put(entry.getKey().equals(CURRENT_MONTH_KEY), Arrays.asList(stockRosterList.get(0).getSubjectName().split(",")));
//				}
//			}
//			return retMap;
//		});

		//存放类别对应的一二级行业信息 <行业分类记录ID，一级行业名称+二级行业名称>
		CompletableFuture<Map<Long, List<String>>> industryMapFuture = CompletableFuture.supplyAsync(() -> {
			Map<Long, List<String>> industryMap = new HashMap<>();
			List<XhsReportIndustry> reportIndustryList = industryMapper.selectList(null);
			Map<String, XhsIndustryInfo> xhsIndustryInfoMap = xhsIndustryInfoMapper.selectList(null).stream().collect(Collectors.toMap(XhsIndustryInfo::getTaxonomyId, Function.identity()));

			for (XhsReportIndustry xhsReportIndustry : reportIndustryList) {
				List<String> industryList = Arrays.asList(xhsReportIndustry.getIndustryIds().split(",")).stream().map(x -> {
					XhsIndustryInfo current = xhsIndustryInfoMap.get(x);
					XhsIndustryInfo parent = xhsIndustryInfoMap.get(current.getParentTaxonomyId());
					return parent.getTaxonomyName() + "," + current.getTaxonomyName();
				}).collect(Collectors.toList());
				industryMap.put(xhsReportIndustry.getId(), industryList);
			}
			return industryMap;
		});

		CompletableFuture.allOf(spuCustFuture, totalConsumptionFuture, industryMapFuture);

		//计算所需数据
		XhsReportCalculateParamVo xhsReportCalculateParamVo = new XhsReportCalculateParamVo();
		xhsReportCalculateParamVo.setSpuCustMap(spuCustFuture.join());
		xhsReportCalculateParamVo.setTotalConsumptionMap(totalConsumptionFuture.join());
		xhsReportCalculateParamVo.setIndustryMap(industryMapFuture.join());
		xhsReportCalculateParamVo.setMonthMap(monthMap);

		//行业分类信息
		Map<Long, XhsReportIndustry> industryMap = industryMapper.selectBatchIds(xhsReportCalculateParamVo.getIndustryMap().keySet().stream().collect(Collectors.toList())).stream().collect(Collectors.toMap(XhsReportIndustry::getId, Function.identity()));

		List<XhsReportImportSpuCust> spuCustList = null;
		List<XhsReportImportTotalConsumption> totalConsumptionList = null;
		List<XhsReportImportTotalConsumption> totalConsumptionBeforeList = null;
		List<XhsReportDarkSpotAssessment> xhsReportDarkSpotAssessmentList = new ArrayList<>();
		XhsReportDarkSpotAssessment xhsReportDarkSpotAssessment = null;
		for (Map.Entry<Long, List<String>> entry : xhsReportCalculateParamVo.getIndustryMap().entrySet()) {

			// 行业分类
			List<String> industryList = entry.getValue();

			//本双月spu数据，过滤一二级行业分类
			spuCustList = xhsReportCalculateParamVo.getSpuCustMap().get(true).stream().filter(x -> industryList.contains(x.getPrimaryIndustry() + "," + x.getSecondIndustry())).collect(Collectors.toList());
			//本双月总消耗数据，过滤一二级行业分类
			totalConsumptionList = xhsReportCalculateParamVo.getTotalConsumptionMap().get(true).stream().filter(x -> industryList.contains(x.getPrimaryIndustry() + "," + x.getSecondIndustry())).collect(Collectors.toList());
			//上双月总消耗数据，过滤一二级行业分类
			totalConsumptionBeforeList = xhsReportCalculateParamVo.getTotalConsumptionMap().get(false).stream().filter(x -> industryList.contains(x.getPrimaryIndustry() + "," + x.getSecondIndustry())).collect(Collectors.toList());


			//1、双月绑定spu赛道行业竞价消耗
			BigDecimal spuCost = spuCustList.stream().map(XhsReportImportSpuCust::getSpuAdRevenue).reduce(BigDecimal.ZERO, BigDecimal::add);

			//2、双月赛道行业竞价消耗
			BigDecimal bidOpinionsCost = totalConsumptionList.stream().map(XhsReportImportTotalConsumption::getBidOpinionsCost).reduce(BigDecimal.ZERO, BigDecimal::add);

			//3、重点行业业绩
			BigDecimal importantAmount = BigDecimal.ZERO;
			//4、其它行业业绩
			BigDecimal otherAmount = BigDecimal.ZERO;
			//行业属性
			String attributeName = null;
			if (ObjectUtil.equal(industryMap.get(entry.getKey()).getIndustryAttribute(), 1)) {
				//【spu广告流水】≥50万的数据
				importantAmount = this.commonFunctionBySpu(spuCustList, new BigDecimal("500000"));
				attributeName = "重点行业";
			} else {
				//【spu广告流水】≥30万的数据
				otherAmount = this.commonFunctionBySpu(spuCustList, new BigDecimal("300000"));
				attributeName = "其他行业";
			}

			//5、上双月总消耗≥18万客户
			List<String> beforeList = this.commonFunctionByTotal(totalConsumptionBeforeList, new BigDecimal("180000"));
			//6、本双月总消耗≥18万客客户
			List<String> currentList = this.commonFunctionByTotal(totalConsumptionList, new BigDecimal("180000"));
			currentList.retainAll(beforeList);

			xhsReportDarkSpotAssessment = new XhsReportDarkSpotAssessment();
			xhsReportDarkSpotAssessment.setDateStr(date);
			xhsReportDarkSpotAssessment.setIndustryTypeId(entry.getKey());
			xhsReportDarkSpotAssessment.setIndustryTypeName(industryMap.get(entry.getKey()).getType());
			xhsReportDarkSpotAssessment.setIndustryAttributeName(attributeName);
			xhsReportDarkSpotAssessment.setData1(spuCost);
			xhsReportDarkSpotAssessment.setData2(bidOpinionsCost);
			xhsReportDarkSpotAssessment.setData3(importantAmount);
			xhsReportDarkSpotAssessment.setData4(otherAmount);
			xhsReportDarkSpotAssessment.setData5(currentList.size());
			xhsReportDarkSpotAssessment.setData6(beforeList.size());

			xhsReportDarkSpotAssessmentList.add(xhsReportDarkSpotAssessment);
		}

		//写入数据库
		this.submitData(date, xhsReportDarkSpotAssessmentList);
	}

	/**
	 * 过滤总消耗金额大于18w的客户主体ID
	 * @param totalConsumptionList
	 * @return
	 */
	public List<String> commonFunctionByTotal(List<XhsReportImportTotalConsumption> totalConsumptionList,BigDecimal amount){
		Map<String, BigDecimal> subjectIdCostMap = totalConsumptionList.stream()
				.collect(Collectors.groupingBy(
						XhsReportImportTotalConsumption::getCustSubjectId,
						Collectors.mapping(
								XhsReportImportTotalConsumption::getBidOpinionsCost,
								Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
						)
				));

		//【竞价&口碑通业绩消耗】>=18万的主体数
		return subjectIdCostMap.entrySet().stream()
				.filter(entry -> entry.getValue().compareTo(amount) >= 0)
				.map(Map.Entry::getKey)
				.collect(Collectors.toList());
	}

	/**
	 * 过滤SPU广告流水大于指定值 的金额
	 * @param spuCustList
	 * @param amount
	 * @return
	 */
	public BigDecimal commonFunctionBySpu(List<XhsReportImportSpuCust> spuCustList, BigDecimal amount) {
		Map<String, BigDecimal> subjectIdCostMap = spuCustList.stream()
				.collect(Collectors.groupingBy(
						XhsReportImportSpuCust::getCustSubjectId,
						Collectors.mapping(
								XhsReportImportSpuCust::getSpuAdRevenue,
								Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
						)
				));

		//【SPU广告流水】>= 指定值 的金额
		return subjectIdCostMap.entrySet().stream()
				.filter(entry -> entry.getValue().compareTo(amount) >= 0)
				.map(Map.Entry::getValue)  // 改为映射 value
				.reduce(BigDecimal.ZERO, BigDecimal::add);  // 对满足条件的 value 进行求和
	}

	/**
	 * 写入数据（重新计算就删了重新保存）
	 * @param date
	 * @param list
	 */
	@Transactional(rollbackFor = Exception.class)
	public void submitData(String date, List<XhsReportDarkSpotAssessment> list) {
		baseMapper.delete(new LambdaQueryWrapper<XhsReportDarkSpotAssessment>()
				.eq(XhsReportDarkSpotAssessment::getDateStr, date));

		baseMapper.insert(list);
	}


	/**
	 * 获取当前日期对应本双月和上双月的日期界限
	 * @param date 日期字符串，格式为 yyyy-MM-dd
	 * @return Map<String, List < String>> 日期映射，格式为 yyyy-MM-dd
	 */
	public Map<String, List<String>> monthMap(String date) {
		String[] parts = date.split("-");
		int year = Integer.parseInt(parts[0]);
		int month = Integer.parseInt(parts[1]);

		Map<String, List<String>> result = new HashMap<>();
		List<String> dates = new ArrayList<>();

		// 获取指定月份的最后一天
		Calendar calendar = Calendar.getInstance();

		if (month % 2 == 1) {
			// 当前月份是奇数，返回前2个月+当月
			for (int i = month - 2; i <= month; i++) {
				if (i > 0 && i <= 12) {
					if (i == month - 1) {
						// 第二个月取最后一天
						calendar.set(year, i - 1, 1); // 注意：月份从0开始计数
						int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
						dates.add(String.format("%d-%02d-%02d", year, i, lastDay));
					} else {
						// 其他月份取第一天
						dates.add(String.format("%d-%02d-01", year, i));
					}
				} else if (i > 12) {
					// 跨年情况
					if (i == month - 1) {
						// 第二个月取最后一天
						calendar.set(year + 1, (i - 12) - 1, 1);
						int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
						dates.add(String.format("%d-%02d-%02d", year + 1, i - 12, lastDay));
					} else {
						// 其他月份取第一天
						dates.add(String.format("%d-%02d-01", year + 1, i - 12));
					}
				} else if (i <= 0) {
					// 上一年情况
					if (i == month - 1) {
						// 第二个月取最后一天
						calendar.set(year - 1, (12 + i) - 1, 1);
						int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
						dates.add(String.format("%d-%02d-%02d", year - 1, 12 + i, lastDay));
					} else {
						// 其他月份取第一天
						dates.add(String.format("%d-%02d-01", year - 1, 12 + i));
					}
				}
			}
		} else {
			// 当前月份是偶数，返回前3个月+当月
			for (int i = month - 3; i <= month; i++) {
				if (i > 0 && i <= 12) {
					if (i == month - 2) {
						// 第二个月取最后一天
						calendar.set(year, i - 1, 1);
						int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
						dates.add(String.format("%d-%02d-%02d", year, i, lastDay));
					} else {
						// 其他月份取第一天
						dates.add(String.format("%d-%02d-01", year, i));
					}
				} else if (i <= 0) {
					// 上一年情况
					if (i == month - 2) {
						// 第二个月取最后一天
						calendar.set(year - 1, (12 + i) - 1, 1);
						int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
						dates.add(String.format("%d-%02d-%02d", year - 1, 12 + i, lastDay));
					} else {
						// 其他月份取第一天
						dates.add(String.format("%d-%02d-01", year - 1, 12 + i));
					}
				}
			}
		}

		//最后日期就是查询日期
		dates.set(dates.size() - 1, date);
		if (dates.size() == 3) {
			dates.add(date);
			dates.set(dates.size() - 2, date.substring(0, 7) + "-01");
		}

		result.put(BEFORE_MONTH_KEY, dates.subList(0, 2));
		result.put(CURRENT_MONTH_KEY, dates.subList(2, dates.size()));

		return result;
	}

	/**
	 * 自定义排序方法
	 * @param list 待排序列表
	 * @param sortField 排序字段
	 * @param sortType 排序类型：1-升序，2-降序
	 */
	private void customSort(List<XhsReportDarkSpotAssessment> list, String sortField, Integer sortType) {
		if (CollectionUtil.isEmpty(list) || StringUtils.isBlank(sortField) || sortType == null) {
			return;
		}

		Comparator<XhsReportDarkSpotAssessment> comparator = null;

		switch (sortField) {
			case "data1":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData1,
					Comparator.nullsLast(BigDecimal::compareTo));
				break;
			case "data2":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData2,
					Comparator.nullsLast(BigDecimal::compareTo));
				break;
			case "data3":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData3,
					Comparator.nullsLast(BigDecimal::compareTo));
				break;
			case "data4":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData4,
					Comparator.nullsLast(BigDecimal::compareTo));
				break;
			case "data5":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData5,
					Comparator.nullsLast(Integer::compareTo));
				break;
			case "data6":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData6,
					Comparator.nullsLast(Integer::compareTo));
				break;
			case "data7":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData7,
					Comparator.nullsLast(String::compareTo));
				break;
			case "data8":
				comparator = Comparator.comparing(XhsReportDarkSpotAssessment::getData8,
					Comparator.nullsLast(String::compareTo));
				break;
			default:
				log.warn("不支持的排序字段: {}", sortField);
				return;
		}

		// 根据排序类型应用排序
		if (sortType == 2) { // 降序
			comparator = comparator.reversed();
		}

		list.sort(comparator);
	}

	@Override
	public XhsReportDarkSpotAssessmentRespVo getData(XhsReportDarkSpotDataReqVo param) {

		//获取最大日期
		String maxDate = baseMapper.queryLastDate();
		if (StringUtils.isBlank(maxDate)) {
			return null;
		}

		List<XhsReportDarkSpotAssessment> xhsReportDarkSpotAssessmentList = baseMapper.listRecord(maxDate);
		if (CollectionUtil.isEmpty(xhsReportDarkSpotAssessmentList)) {
			return null;
		}

		xhsReportDarkSpotAssessmentList.forEach(x -> {
			x.setData7(CommonUtils.calculatePercentage(x.getData1(), x.getData2(), 2).toPlainString() + "%");
			x.setData8(CommonUtils.calculatePercentage(new BigDecimal(x.getData5()), new BigDecimal(x.getData6()), 2).toPlainString() + "%");
		});

		// 自定义排序逻辑
		if (param != null && StringUtils.isNotBlank(param.getSortField()) && param.getSortType() != null) {
			this.customSort(xhsReportDarkSpotAssessmentList, param.getSortField(), param.getSortType());
		} else {
			// 默认排序：按 industryAttributeName 字段排序：重点行业 → 其他行业
			xhsReportDarkSpotAssessmentList.sort(Comparator.comparing(XhsReportDarkSpotAssessment::getIndustryAttributeName,
					(s1, s2) -> {
						if ("重点行业".equals(s1) && "其他行业".equals(s2)) {
							return -1; // 重点行业排在前面
						} else if ("其他行业".equals(s1) && "重点行业".equals(s2)) {
							return 1;  // 其他行业排在后面
						}
						return 0; // 相等时不改变顺序
					}));
		}

		List<XhsReportDarkSpotAssessmentRespVo.DarkSpot> darkSpotList = BeanUtil.copyToList(xhsReportDarkSpotAssessmentList, XhsReportDarkSpotAssessmentRespVo.DarkSpot.class);

		// 按 industryAttributeName 字段排序：重点行业 → 其他行业
		darkSpotList.sort(Comparator.comparing(XhsReportDarkSpotAssessmentRespVo.DarkSpot::getIndustryAttributeName,
				(s1, s2) -> {
					if ("重点行业".equals(s1) && "其他行业".equals(s2)) {
						return -1; // 重点行业排在前面
					} else if ("其他行业".equals(s1) && "重点行业".equals(s2)) {
						return 1;  // 其他行业排在后面
					}
					return 0; // 相等时不改变顺序
				}));

		XhsReportDarkSpotAssessmentRespVo retVo = new XhsReportDarkSpotAssessmentRespVo();
		retVo.setDateStr(maxDate);
		retVo.setCreateTime(xhsReportDarkSpotAssessmentList.get(0).getCreateTime());
		retVo.setDataList(darkSpotList);
		return retVo;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean dataImport(XhsSubmitFileReqVo param) {
		if (CollectionUtil.isEmpty(param.getFileRecordList()) || param.getFileRecordList().size() != 2) {
			throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "导入文件缺失，必须2个文件都上传才行");
		}


		String date = this.validateAndReturnLastDayOfMonth(param.getDate1(), param.getDate2());
		if (StringUtils.isBlank(date)) {
			throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "双月数据选择有误");
		}

		//所有报表类型
		List<String> typeEnumList = Arrays.asList(XhsReportTypeEnum.values()).stream().map(XhsReportTypeEnum::getType).collect(Collectors.toList());
		//参数报表类型
		List<String> paramTypes = param.getFileRecordList().stream().map(XhsSubmitFileReqVo.FileRecord::getReportType).distinct().filter(x -> StringUtils.isNotBlank(x)).collect(Collectors.toList());
		typeEnumList.removeAll(paramTypes);

		if (CollectionUtil.isNotEmpty(typeEnumList)) {
			throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "导入文件缺失，必须2个文件都上传才行");
		}

		Map<String, String> fileMap = param.getFileRecordList().stream().collect(Collectors.toMap(XhsSubmitFileReqVo.FileRecord::getReportType, XhsSubmitFileReqVo.FileRecord::getFilePath));
		File file = null;
		for (Map.Entry<String, String> entry : fileMap.entrySet()) {
			String filePath = UPLOAD_FILE_PATH + fileMap.get(entry.getKey());
			file = new File(filePath);
			if (!file.exists()) {
				log.error("文件不存在：{}", filePath);
				throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "导入文件获取失败");
			}
		}

		//redis锁
		Boolean lockSuccess = redisUtils.lock(IMPORT_LOCK_KEY, "XHS", 6 * 60);
		if (!lockSuccess) {
			throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "前一个导入统计正在计算中，请稍后再试");
		}

		//清空表
		spuCustMapper.truncateTable();
		totalConsumptionMapper.truncateTable();

		//异步执行
		CompletableFuture.runAsync(() -> {
			//执行写入

			String key = XhsReportTypeEnum.SPU_CUST_REPORT.getType();
			String filePath = UPLOAD_FILE_PATH + fileMap.get(key);
			this.executeImport(key, filePath);

			key = XhsReportTypeEnum.TOTAL_CONSUMPTION_REPORT.getType();
			filePath = UPLOAD_FILE_PATH + fileMap.get(key);
			this.executeImport(key, filePath);

			//重新计算
			this.calculateData(date);

			//清除锁
			redisUtils.delete(IMPORT_LOCK_KEY);
		});

		return true;
	}

	/**
	 * 校验月份格式和规则
	 * 规则：第 1 个月份必须是奇数月，第 2 个月份比第 1 个月大 2 个月
	 * @param month1 第 1 个月份 (yyyy-MM)
	 * @param month2 第 2 个月份 (yyyy-MM)
	 * @return 校验成功返回第 2 个月的最后一天的日期字符串 (yyyy-MM-dd)，校验失败返回 null
	 */
	public String validateAndReturnLastDayOfMonth(String month1, String month2) {
		try {
			// 解析月份字符串
			LocalDate date1 = LocalDate.parse(month1 + "-01", DateTimeFormatter.ofPattern("yyyy-MM-dd"));

			// 获取年份和月份
			int monthValue1 = date1.getMonthValue();

			// 校验第 1 个月份是否为奇数月
			if (monthValue1 % 2 == 0) {
				return null; // 第 1 个月份不是奇数月
			}

			// 计算第 2 个月的日期（第 1 个月 + 2 个月）
			LocalDate date2 = date1.plusMonths(2);

			// 校验传入的 month2 是否正确
			String expectedMonth2 = date2.format(DateTimeFormatter.ofPattern("yyyy-MM"));
			if (!expectedMonth2.equals(month2)) {
				return null; // 第 2 个月份不符合要求
			}

			// 获取第 2 个月的最后一天
			LocalDate lastDayOfMonth2 = date2.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth());

			// 返回最后一天的日期字符串（yyyy-MM-dd 格式）
			return lastDayOfMonth2.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

		} catch (Exception e) {
			// 日期格式解析失败
			return null;
		}
	}

	/**
	 * 执行导入
	 * @param reportTypeName
	 * @param filePath
	 * @return
	 */
	public boolean executeImport(String reportTypeName, String filePath) {
		log.info("执行导入入参：{}，{}", reportTypeName, filePath);
		try {
			if (reportTypeName.equals(XhsReportTypeEnum.SPU_CUST_REPORT.getType())) {
				log.info("开始读取-{} 的数据", XhsReportTypeEnum.SPU_CUST_REPORT.getDesc());
				//spu表
				CommonUtils.readLargeExcelFile(filePath, 0, ImportSpuCustVo.class, this::saveSpuCustRecord);
			} else if (reportTypeName.equals(XhsReportTypeEnum.TOTAL_CONSUMPTION_REPORT.getType())) {
				log.info("开始读取-{} 的数据", XhsReportTypeEnum.TOTAL_CONSUMPTION_REPORT.getDesc());
				//总消耗表
				CommonUtils.readLargeExcelFile(filePath, 0, ImportTotalConsumptionVo.class, this::saveTotalConsumptionRecord);
			}
		} catch (Exception e) {
			log.error("导入暗点考核数据数据异常！异常信息：{}", ExceptionUtils.getStackTrace(e));
			throw new ReportServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "导入暗点考核数据数据失败:" + ExceptionUtils.getStackTrace(e));
		}
		return true;
	}

	/**
	 * 写入SPU表数据
	 * @param importReportList
	 */
	public void saveSpuCustRecord(List<ImportSpuCustVo> importReportList) {
		log.info("导入SPU表数据，数据量：{}", importReportList.size());
		if (CollectionUtil.isEmpty(importReportList)) {
			return;
		}
		List<XhsReportImportSpuCust> list = new ArrayList<>();

		importReportList.forEach(x -> {
			x.setSpuAdRevenue(DecimalUtil.format(x.getSpuAdRevenue()).toPlainString());
		});

		XhsReportImportSpuCust report = null;
		for (ImportSpuCustVo vo : importReportList) {
			if (StringUtils.isBlank(vo.getSpuAdRevenue())
					|| new BigDecimal(vo.getSpuAdRevenue()).compareTo(BigDecimal.ZERO) <= 0
					|| StringUtils.isAllBlank(vo.getCustSubjectId(), vo.getCustSubjectName(), vo.getPrimaryIndustry(), vo.getSecondIndustry())
					|| StringUtils.isBlank(vo.getDateStr())
			) {
				continue;
			}
			report = new XhsReportImportSpuCust();
			report.setDateStr(vo.getDateStr());
			report.setCustSubjectName(vo.getCustSubjectName());
			report.setCustSubjectId(vo.getCustSubjectId());
			report.setSpuId(vo.getSpuId());
			report.setSpuName(vo.getSpuName());
			report.setPrimaryIndustry(vo.getPrimaryIndustry());
			report.setSecondIndustry(vo.getSecondIndustry());
			report.setSpuAdRevenue(new BigDecimal(vo.getSpuAdRevenue()));
			report.setCorporateId(CORPORATEID);
			list.add(report);
		}

		if (CollectionUtil.isEmpty(list)) {
			return;
		}

		log.info("开始执行导入SPU表数据，数据量：{}", list.size());
		int totalPages = (int) Math.ceil((double) list.size() / PAGE_SIZE);
		List<XhsReportImportSpuCust> pageList = null;
		for (int i = 1; i <= totalPages; i++) {
			pageList = CommonUtils.pageByList(list, i, PAGE_SIZE);
			spuCustMapper.batchInsert(pageList);
		}
	}

	/**
	 * 写入总消耗表数据
	 * @param importReportList
	 */
	public void saveTotalConsumptionRecord(List<ImportTotalConsumptionVo> importReportList) {
		log.info("导入总消耗表数据，数据量：{}", importReportList.size());
		if (CollectionUtil.isEmpty(importReportList)) {
			return;
		}

		importReportList.forEach(x -> {
			x.setBidOpinionsCost(DecimalUtil.format(x.getBidOpinionsCost()).toPlainString());
		});

		List<XhsReportImportTotalConsumption> list = new ArrayList<>();
		XhsReportImportTotalConsumption report = null;
		for (ImportTotalConsumptionVo vo : importReportList) {
			if (StringUtils.isBlank(vo.getBidOpinionsCost())
					|| new BigDecimal(vo.getBidOpinionsCost()).compareTo(BigDecimal.ZERO) <= 0
					|| StringUtils.isAllBlank(vo.getCustSubjectId(), vo.getCustSubjectName(), vo.getPrimaryIndustry(), vo.getSecondIndustry())
					|| StringUtils.isBlank(vo.getDateStr())
			) {
				continue;
			}
			report = new XhsReportImportTotalConsumption();
			report.setDateStr(vo.getDateStr());
			report.setCustSubjectName(vo.getCustSubjectName());
			report.setCustSubjectId(vo.getCustSubjectId());
			report.setPrimaryIndustry(vo.getPrimaryIndustry());
			report.setSecondIndustry(vo.getSecondIndustry());
			report.setBidOpinionsCost(new BigDecimal(vo.getBidOpinionsCost()));
			report.setCorporateId(CORPORATEID);
			list.add(report);
		}

		if (CollectionUtil.isEmpty(list)) {
			return;
		}

		log.info("开始执行导入总消耗表数据，数据量：{}", list.size());
		int totalPages = (int) Math.ceil((double) list.size() / PAGE_SIZE);
		List<XhsReportImportTotalConsumption> pageList = null;
		for (int i = 1; i <= totalPages; i++) {
			pageList = CommonUtils.pageByList(list, i, PAGE_SIZE);
			totalConsumptionMapper.batchInsert(pageList);
		}
	}

	@Override
	public String uploadImportExcel(MultipartFile multipartFile) {
		if (multipartFile.isEmpty()) {
			throw new ReportServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "参数不可为空");
		}
		String originalFilename = multipartFile.getOriginalFilename();
		String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
		String historyFileName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
		String fileName = historyFileName + "_" + System.currentTimeMillis() + suffix;
		String path = UPLOAD_FILE_PATH + fileName;
		try {
			multipartFile.transferTo(new File(path));
		} catch (IOException e) {
			log.error("上传记录失败{}", e);
			throw new ReportServiceException(ExceptionEnum.FILE_UPLOAD_ERROR);
		}
		return fileName;
	}
}
