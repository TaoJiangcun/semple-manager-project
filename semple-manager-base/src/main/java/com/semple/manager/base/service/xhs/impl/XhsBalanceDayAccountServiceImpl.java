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
package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.core.constants.enums.AgentType;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.xhs.*;
import com.semple.manager.base.enums.XhsAppSceneEnum;
import com.semple.manager.base.mapper.ocean.AgentInfoMapper;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.SysDeptMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.xhs.*;
import com.semple.manager.base.service.xhs.XhsBalanceDayAccountService;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayAccountReqVo;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayFeignReqVo;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsBalanceDayAccountRespVo;
import com.semple.manager.feign.out.XhsBalanceDayFeignService;
import com.semple.manager.utils.enums.ResponseExceptionEnum;
import com.semple.manager.utils.util.CommonUtils;
import com.semple.manager.utils.util.GlobalConstant;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 小红书账户日结余 服务实现类
 *
 * @author zengzhewen
 * @since 2026-01-04
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class XhsBalanceDayAccountServiceImpl implements XhsBalanceDayAccountService {

	private final XhsBalanceDayAccountMapper xhsBalanceDayAccountMapper;

	private final AgentInfoMapper agentInfoMapper;

	private final XhsAppConfigInfoMapper xhsAppConfigInfoMapper;

	private final XhsAcctTypeInfoMapper xhsAcctTypeInfoMapper;

	private final XhsBalanceDayFeignService xhsBalanceDayFeignService;

	private final XhsBalanceDayAgentMapper xhsBalanceDayAgentMapper;

	private final XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;

	private final CustomerInfoMapper customerInfoMapper;

	private final SysUserMapper sysUserMapper;

	private final SysDeptMapper sysDeptMapper;

	/**
	 * 表名
	 */
	private static final String TABLE_NAME = "xhs_balance_day_account";


	@Override
	public void syncData() {
		//一代小红书账号
		List<AgentInfo> agentInfoList = agentInfoMapper.selectList(new LambdaQueryWrapper<AgentInfo>()
				.eq(AgentInfo::getAgentType, AgentType.FIRST_LEVEL_AGENT.getType())
				.eq(AgentInfo::getPlatformId, GlobalConstant.PLATFORM_LITTLE_RED_BOOK_ID)
		);
		if (CollectionUtil.isEmpty(agentInfoList)) {
			log.error("一代小红书账号获取为空");
			return;
		}

		//代理商信息
		Map<Long, AgentInfo> agentMap = agentInfoList.stream().collect(Collectors.toMap(AgentInfo::getId, Function.identity()));

		List<Long> agentIds = agentInfoList.stream().map(AgentInfo::getId).collect(Collectors.toList());

		//聚光授权信息，获取appId
		List<XhsAppConfigInfo> xhsAppConfigInfoList = xhsAppConfigInfoMapper.selectList(new LambdaQueryWrapper<XhsAppConfigInfo>()
				.eq(XhsAppConfigInfo::getConfigTypeCode, XhsAppSceneEnum.SPOTLIGHT.getType())
				.in(XhsAppConfigInfo::getAgentId, agentIds));
		if (CollectionUtil.isEmpty(agentInfoList)) {
			log.error("小红书应用配置信息获取为空");
			return;
		}

		//小红书应用配置信息
		Map<Long, XhsAppConfigInfo> xhsAppConfigInfoMap = xhsAppConfigInfoList.stream().collect(Collectors.toMap(XhsAppConfigInfo::getAgentId, Function.identity(), (x1, x2) -> x1));

		//小红书账户分类信息
		Map<Long, XhsAcctTypeInfo> xhsAcctTypeInfoMap = xhsAcctTypeInfoMapper.selectList(new LambdaQueryWrapper<XhsAcctTypeInfo>()
				.in(XhsAcctTypeInfo::getAgentId, agentIds)).stream().collect(Collectors.toMap(XhsAcctTypeInfo::getAgentId, Function.identity(), (x1, x2) -> x1));

		List<XhsBalanceDayFeignReqVo> paramList = new ArrayList<>();
		XhsBalanceDayFeignReqVo xhsBalanceDayFeignReqVo = null;
		XhsAppConfigInfo xhsAppConfigInfo = null;
		XhsAcctTypeInfo xhsAcctTypeInfo = null;
		AgentInfo agentInfo = null;

		for (Long agentId : agentIds) {
			xhsAppConfigInfo = xhsAppConfigInfoMap.get(agentId);
			xhsAcctTypeInfo = xhsAcctTypeInfoMap.get(agentId);
			if (xhsAppConfigInfo == null || xhsAcctTypeInfo == null) {
				log.error("代理商id:{}配置信息缺失，xhsAppConfigInfo：{}，xhsAcctTypeInfo：{}", agentId, JSONUtil.toJsonStr(xhsAppConfigInfo), JSONUtil.toJsonStr(xhsAcctTypeInfo));
				continue;
			}

			agentInfo = agentMap.get(agentId);

			xhsBalanceDayFeignReqVo = new XhsBalanceDayFeignReqVo();
			xhsBalanceDayFeignReqVo.setAgentId(agentId);
			xhsBalanceDayFeignReqVo.setAgentName(agentInfo.getAgentName());
			xhsBalanceDayFeignReqVo.setAppid(xhsAppConfigInfo.getAppid());
			xhsBalanceDayFeignReqVo.setCorporateId(agentInfo.getCorporateId());
			xhsBalanceDayFeignReqVo.setAcctId(xhsAcctTypeInfo.getAcctId());
			xhsBalanceDayFeignReqVo.setVirtualSellerId(xhsAcctTypeInfo.getVirtualSellerId());
			paramList.add(xhsBalanceDayFeignReqVo);
		}

		//调用feign接口 同步实时账户余额
		CompletableFuture.runAsync(() -> xhsBalanceDayFeignService.syncData(paramList));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void receiveData(byte[] data) {
		String today = DateUtil.today();
		Date date = new Date();

		//获取动态表名,建表
		String tableName = this.initializeTable(today);

		//同步前先清除今日数据
		xhsBalanceDayAccountMapper.removeByDay(tableName, today);
		xhsBalanceDayAgentMapper.delete(new LambdaQueryWrapper<XhsBalanceDayAgent>().eq(XhsBalanceDayAgent::getDateStr, today));

		String decompressedJson = null;
		try {
			decompressedJson = CommonUtils.decompressString(data);
		} catch (IOException e) {
			log.error("解压数据失败", e);
			throw new RuntimeException("数据解压失败", e);
		}

		// 将解压后的JSON转换为对象进行处理
		XhsBalanceDayReqVo xhsBalanceDayReqVo = JSONUtil.toBean(decompressedJson, XhsBalanceDayReqVo.class);
		//子账户余额
		if (CollectionUtil.isNotEmpty(xhsBalanceDayReqVo.getAccountBlanceList())) {
			List<XhsBalanceDayAccount> balanceDayAccounts = BeanUtil.copyToList(xhsBalanceDayReqVo.getAccountBlanceList(), XhsBalanceDayAccount.class);
			balanceDayAccounts.forEach(x -> {
				x.setId(IdUtil.getSnowflake().nextId());
				x.setDateStr(today);
				x.setCreateTime(date);
			});
			xhsBalanceDayAccountMapper.batchInsert(balanceDayAccounts, tableName);
		}

		//代理商余额
		if (CollectionUtil.isNotEmpty(xhsBalanceDayReqVo.getAgentBlanceList())) {
			List<XhsBalanceDayAgent> balanceDayAgents = BeanUtil.copyToList(xhsBalanceDayReqVo.getAgentBlanceList(), XhsBalanceDayAgent.class);
			balanceDayAgents.forEach(x -> {
				x.setId(IdUtil.getSnowflake().nextId());
				x.setDateStr(today);
				x.setCreateTime(date);
			});
			xhsBalanceDayAgentMapper.insert(balanceDayAgents);
		}
	}

	/**
	 * 动态建表
	 * @param dayStr
	 */
	private String initializeTable(String dayStr) {
		//获取动态表名
		String tableName = getTableNames(dayStr, dayStr).get(0);
		//校验表是否存在，不存在就新建
		this.checkTableExists(tableName);
		return tableName;
	}

	/**
	 * 根据日期范围，获取要查询的表名
	 * @param startDay
	 * @param endDay
	 * @return
	 */
	public List<String> getTableNames(String startDay, String endDay) {
		return this.getMonthList(startDay, endDay).stream().map(x -> "`" + TABLE_NAME + "_" + x + "`").collect(Collectors.toList());
	}

	/**
	 * 校验表是否存在，不存在就新建
	 * @param tableName
	 */
	public void checkTableExists(String tableName) {
		tableName = tableName.replace("`", "");
		// 检查表是否存在
		if (xhsBalanceDayAccountMapper.checkTableExists(tableName) == 0) {
			String createTableSql = "CREATE TABLE `" + tableName + "` LIKE `" + TABLE_NAME + "`"; // 基于模板表创建
			xhsBalanceDayAccountMapper.createTable(createTableSql);
		}
	}

	/**
	 * 获取月份列表（查询不同数据库）
	 * @param startDay yyyy-mm-dd
	 * @param endDay
	 * @return
	 */
	public List<String> getMonthList(String startDay, String endDay) {
		List<String> monthList = new ArrayList<>();

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM");

		LocalDate startDate = LocalDate.parse(startDay, formatter);
		LocalDate endDate = LocalDate.parse(endDay, formatter);

		LocalDate current = startDate.withDayOfMonth(1); // 统一从每月第一天开始
		LocalDate endMonth = endDate.withDayOfMonth(1);

		while (!current.isAfter(endMonth)) {
			monthList.add(current.format(outputFormat));
			current = current.plusMonths(1);
		}
		return monthList;
	}

	@Override
	public Page<XhsBalanceDayAccountRespVo> pageList(XhsBalanceDayAccountReqVo param) {

		//需要查的数据库
		List<String> tableNames = this.getTableNames(param.getStartTime(), param.getEndTime());

		Page<XhsBalanceDayAccountRespVo> respVoPage = xhsBalanceDayAccountMapper.pageList(new Page<>(param.getPageIndex(), param.getPageSize()), tableNames, param);
		if (CollectionUtil.isEmpty(respVoPage.getRecords())) {
			return respVoPage;
		}

		//查询出的子账户id
		List<String> advertiserIds = respVoPage.getRecords().stream().map(XhsBalanceDayAccountRespVo::getSubAdvertiserId).collect(Collectors.toList());

		//子账户id-客户id
		Map<String, String> advertiserCustMap = xhsAdvertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().in(XhsAdvertiserAcctInfo::getSubAdvertiserId, advertiserIds)).stream().filter(x -> StringUtils.isNotBlank(x.getCustId())).collect(Collectors.toMap(XhsAdvertiserAcctInfo::getSubAdvertiserId, XhsAdvertiserAcctInfo::getCustId));
		if (CollectionUtil.isEmpty(advertiserCustMap)) {
			return respVoPage;
		}

		//客户id
		List<String> custIds = advertiserCustMap.values().stream().collect(Collectors.toList());

		List<CustomerInfo> customerInfoList = customerInfoMapper.selectBatchIds(custIds);
		Map<String, String> custMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
		Map<String, String> custResponseMap = customerInfoList.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));

		//客户负责人
		List<String> responsIds = customerInfoList.stream().map(CustomerInfo::getResponsId).distinct().collect(Collectors.toList());
		List<SysUser> sysUserList = CollectionUtil.isNotEmpty(responsIds) ? sysUserMapper.selectBatchIds(responsIds) : Collections.EMPTY_LIST;
		Map<String, String> userMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
		Map<String, String> userDeptMap = sysUserList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));

		//负责人部门
		List<String> deptIdList = sysUserList.stream().map(SysUser::getDeptId).distinct().collect(Collectors.toList());
		Map<String, String> deptMap = CollectionUtil.isNotEmpty(deptIdList) ? sysDeptMapper.selectBatchIds(deptIdList).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;

		respVoPage.getRecords().forEach(x -> {
			x.setCustId(advertiserCustMap.get(x.getSubAdvertiserId()));
			if (StringUtils.isNotBlank(x.getCustId())) {
				x.setCustName(custMap.get(x.getCustId()));
				String responsId = custResponseMap.get(x.getCustId());
				x.setResponsName(userMap.get(responsId));
				String deptId = userDeptMap.get(responsId);
				x.setResponsDept(deptMap.get(deptId));
			}
		});

		return respVoPage;
	}

}
