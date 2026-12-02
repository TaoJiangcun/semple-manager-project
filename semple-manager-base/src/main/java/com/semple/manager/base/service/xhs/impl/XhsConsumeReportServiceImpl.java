package com.semple.manager.base.service.xhs.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.SysDept;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.bean.xhs.XhsConsumeReport;
import com.semple.manager.base.enums.XhsOperationTypeEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.ocean.CustomerInfoMapper;
import com.semple.manager.base.mapper.ocean.SysDeptMapper;
import com.semple.manager.base.mapper.ocean.SysDictItemMapper;
import com.semple.manager.base.mapper.ocean.SysUserMapper;
import com.semple.manager.base.mapper.xhs.XhsAdvertiserAcctInfoMapper;
import com.semple.manager.base.mapper.xhs.XhsConsumeReportMapper;
import com.semple.manager.base.service.xhs.XhsConsumeReportService;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportReqVo;
import com.semple.manager.base.vo.resp.XhsConsumeReportStatisticsRespVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author feilong
 * @date 2025年09月03日 10:07
 * @description
 */
@Slf4j
@Service
public class XhsConsumeReportServiceImpl extends ServiceImpl<XhsConsumeReportMapper, XhsConsumeReport> implements XhsConsumeReportService {
    @Autowired
    private XhsAdvertiserAcctInfoMapper xhsAdvertiserAcctInfoMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysDeptMapper sysDeptMapper;
    @Autowired
    private SysDictItemMapper sysDictItemMapper;


    private static final String TABLE_NAME = "xhs_consume_report";


    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");


    /**
     * 动态建表
     *
     * @param dayStr
     */
    private String initializeTable(String dayStr) {
        //获取动态表名
        String tableName = getTableNames(dayStr, dayStr).get(0);
        //校验表是否存在，不存在就新建
        this.checkTableExists(tableName);
        return tableName;
    }

    @Override
    public Page<XhsConsumeReportStatisticsRespVo> queryPage(XhsConsumeReportReqVo reqVo) {
        //当月表不存在就建表
        this.initializeTable(DateUtil.formatDate(new Date()));
        //获取可见的广告账户id列表
        List<String> querySubAdvertiserIds = this.queryVisibleAdvertiserIds(reqVo);
        if (CollectionUtil.isEmpty(querySubAdvertiserIds)) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDate(), reqVo.getEndDate());

        //分页获取广告id，就是页面显示的广告账户数据
        List<String> advertiserIdsByPage = AbstractExtendStrategy.pageByList(querySubAdvertiserIds, reqVo.getPageIndex(), reqVo.getPageSize());
        if (CollectionUtil.isEmpty(advertiserIdsByPage)) {
            //超过最大页了
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        //获取消耗记录(这里只获取记录id，下面在根据id单独获取详情)
        List<XhsConsumeReport> xhsConsumeReportList = baseMapper.queryRecords(tableNames, advertiserIdsByPage, reqVo.getStartDate(), reqVo.getEndDate());
        if (CollectionUtil.isEmpty(xhsConsumeReportList)) {
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }
        //表名分组
        Map<String, List<Long>> xhsConsumeReportMap = xhsConsumeReportList.stream().collect(Collectors.groupingBy(XhsConsumeReport::getTableName, Collectors.mapping(XhsConsumeReport::getId, Collectors.toList())));
        xhsConsumeReportList.clear();
        for (Map.Entry<String, List<Long>> entry : xhsConsumeReportMap.entrySet()) {
            xhsConsumeReportList.addAll(baseMapper.queryByIds(entry.getKey(), entry.getValue()));
        }

        //构建数据
        List<XhsConsumeReportStatisticsRespVo> respVoList = this.buildReturn(xhsConsumeReportList);

        // 分组并聚合
        respVoList = respVoList.stream()
                .collect(Collectors.groupingBy(XhsConsumeReportStatisticsRespVo::getSubAdvertiserId))
                .values().stream()
                .map(group -> {
                    XhsConsumeReportStatisticsRespVo first = group.get(0);

                    // 累加所有 BigDecimal 字段
                    BigDecimal fee = sumBigDecimal(group, XhsConsumeReportStatisticsRespVo::getFee);

                    XhsConsumeReportStatisticsRespVo vo = BeanUtil.copyProperties(first, XhsConsumeReportStatisticsRespVo.class);
                    vo.setDateStr(ObjectUtil.equal(reqVo.getStartDate(), reqVo.getEndDate()) ? reqVo.getStartDate() : reqVo.getStartDate() + "至" + reqVo.getEndDate());
                    vo.setFee(fee);
//                    vo.setRefundAmount(refundAmount);
                    return vo;
                })
                .collect(Collectors.toList());


        Page<XhsConsumeReportStatisticsRespVo> retPage = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        retPage.setTotal(querySubAdvertiserIds.size());
        retPage.setRecords(respVoList);
        return retPage;
    }

    @Override
    public Page<XhsConsumeReportStatisticsRespVo> detailList(XhsConsumeReportReqVo reqVo) {
        reqVo.setStartDate(StringUtils.isNotBlank(reqVo.getStartDate()) ? reqVo.getStartDate() : null);
        reqVo.setEndDate(StringUtils.isNotBlank(reqVo.getEndDate()) ? reqVo.getEndDate() : null);

        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDate(), reqVo.getEndDate());

        //查询日期数量
        List<String> dateStrs = baseMapper.queryDates(tableNames, reqVo);
        //日期去重，就是筛选条件具体查询出数量总数（倒序）
        dateStrs = dateStrs.stream().distinct().sorted(Collections.reverseOrder()).collect(Collectors.toList());

        //分页获取日期，就是页面显示的广告账户数据
        List<String> dateStrsByPage = AbstractExtendStrategy.pageByList(dateStrs, reqVo.getPageIndex(), reqVo.getPageSize());
        if (CollectionUtil.isEmpty(dateStrsByPage)) {
            //超过最大页了
            return new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        }

        //获取消耗记录
        List<XhsConsumeReport> xhsConsumeReportList = baseMapper.queryRecords(tableNames, Arrays.asList(reqVo.getSubAdvertiserId()), dateStrsByPage.get(dateStrsByPage.size() - 1), dateStrsByPage.get(0));
        //表名分组
        Map<String, List<Long>> oceanConsumeReportMap = xhsConsumeReportList.stream().collect(Collectors.groupingBy(XhsConsumeReport::getTableName, Collectors.mapping(XhsConsumeReport::getId, Collectors.toList())));
        xhsConsumeReportList.clear();
        for (Map.Entry<String, List<Long>> entry : oceanConsumeReportMap.entrySet()) {
            xhsConsumeReportList.addAll(baseMapper.queryByIds(entry.getKey(), entry.getValue()));
        }

        //构建数据
        List<XhsConsumeReportStatisticsRespVo> respVoList = this.buildReturn(xhsConsumeReportList);

        // 分组并聚合
        respVoList = respVoList.stream()
                .collect(Collectors.groupingBy(XhsConsumeReportStatisticsRespVo::getDateStr))
                .values().stream()
                .map(group -> {
                    XhsConsumeReportStatisticsRespVo first = group.get(0);

                    // 累加所有 BigDecimal 字段
                    BigDecimal fee = sumBigDecimal(group, XhsConsumeReportStatisticsRespVo::getFee);

                    XhsConsumeReportStatisticsRespVo vo = BeanUtil.copyProperties(first, XhsConsumeReportStatisticsRespVo.class);
                    vo.setFee(fee);
                    return vo;
                }).sorted((o1, o2) -> {
                    try {
                        //日期倒序
                        return sdf.parse(o2.getDateStr()).compareTo(sdf.parse(o1.getDateStr()));
                    } catch (ParseException e) {
                        throw new RuntimeException("日期格式错误", e);
                    }
                })
                .collect(Collectors.toList());


        Page<XhsConsumeReportStatisticsRespVo> retPage = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        retPage.setTotal(dateStrs.size());
        retPage.setRecords(respVoList);
        return retPage;
    }

    @Override
    public XhsConsumeReportStatisticsRespVo amountStatistics(XhsConsumeReportReqVo reqVo) {
        //获取可见的广告账户id列表
        List<String> querySubAdvertiserIds = this.queryVisibleAdvertiserIds(reqVo);

        if (CollectionUtil.isEmpty(querySubAdvertiserIds)) {
            XhsConsumeReportStatisticsRespVo respVo = new XhsConsumeReportStatisticsRespVo();
            respVo.setFee(BigDecimal.ZERO);
            return respVo;
        }

        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDate(), reqVo.getEndDate());

        reqVo.setSubAdvertiserIds(querySubAdvertiserIds);
        List<XhsConsumeReport> xhsConsumeReportList = baseMapper.amountStatistics(tableNames, reqVo);
        XhsConsumeReport xhsConsumeReport = xhsConsumeReportList.stream()
                .filter(report -> report != null)
                .collect(Collectors.reducing(
                        new XhsConsumeReport(), // identity
                        (report1, report2) -> {
                            XhsConsumeReport aggregated = new XhsConsumeReport();
                            // 累加 fee
                            aggregated.setFee(
                                    addBigDecimal(report1.getFee(), report2.getFee())
                            );
                            return aggregated;
                        }
                ));

        return BeanUtil.copyProperties(xhsConsumeReport, XhsConsumeReportStatisticsRespVo.class);
    }

    /**
     * 辅助方法：安全地相加两个 BigDecimal
     *
     * @param a
     * @param b
     * @return
     */
    public BigDecimal addBigDecimal(BigDecimal a, BigDecimal b) {
        return (a == null ? BigDecimal.ZERO : a).add(b == null ? BigDecimal.ZERO : b);
    }

    /**
     * 工具方法：对分组中的 BigDecimal 字段求和
     *
     * @param group
     * @param getter
     * @return
     */
    private static BigDecimal sumBigDecimal(List<XhsConsumeReportStatisticsRespVo> group, Function<XhsConsumeReportStatisticsRespVo, BigDecimal> getter) {
        return group.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取可见的广告账户id列表
     *
     * @return
     */
    public List<String> queryVisibleAdvertiserIds(XhsConsumeReportReqVo reqVo) {
        this.verificationParam(reqVo);

        List<String> retIds = null;

        //根据客户商务和负责人查询时的前置筛选
        if (!queryBefore(reqVo)) {
            return Collections.EMPTY_LIST;
        }
        //需要查的数据库
        List<String> tableNames = this.getTableNames(reqVo.getStartDate(), reqVo.getEndDate());

        //查询广告账户id
        List<String> querySubAdvertiserIds = baseMapper.querySubAdvertiserIds(tableNames, reqVo);
        //广告账户id去重，就是筛选条件具体查询出的广告账户
        querySubAdvertiserIds = querySubAdvertiserIds.stream().distinct().sorted().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(querySubAdvertiserIds)) {
            return Collections.EMPTY_LIST;
        }

        //查询当前用户权限能看到的广告id，取交集，达到数据权限目的
        List<String> subAdvertiserIdList = xhsAdvertiserAcctInfoMapper.querySubAdvertiserIds();
        retIds = querySubAdvertiserIds.stream().filter(subAdvertiserIdList::contains).collect(Collectors.toList());

        //对于系统不存在的广告账户，都能查到
        //先获取系统所有广告账户
        List<String> allAdvertiserId = xhsAdvertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>()
                .select(XhsAdvertiserAcctInfo::getSubAdvertiserId)).stream().map(XhsAdvertiserAcctInfo::getSubAdvertiserId).distinct().collect(Collectors.toList());
        //消耗报表查得到，而系统不存在的广告账户
        querySubAdvertiserIds.removeAll(allAdvertiserId);
        if (CollectionUtil.isNotEmpty(querySubAdvertiserIds)) {
            retIds.addAll(querySubAdvertiserIds);
            retIds = retIds.stream().distinct().collect(Collectors.toList());
        }
        return retIds;
    }

    /**
     * 根据日期范围，获取要查询的表名
     *
     * @param startDay
     * @param endDay
     * @return
     */
    public List<String> getTableNames(String startDay, String endDay) {
        return this.getMonthList(startDay, endDay).stream().map(x -> "`" + TABLE_NAME + "_" + x + "`").collect(Collectors.toList());
    }

    /**
     * 校验入参
     *
     * @param reqVo
     */
    public void verificationParam(XhsConsumeReportReqVo reqVo) {
        reqVo.setStartDate(StringUtils.isNotBlank(reqVo.getStartDate()) ? reqVo.getStartDate() : null);
        reqVo.setEndDate(StringUtils.isNotBlank(reqVo.getEndDate()) ? reqVo.getEndDate() : null);
        reqVo.setCustId(StringUtils.isNotBlank(reqVo.getCustId()) ? reqVo.getCustId() : null);
        reqVo.setOpenSubject(StringUtils.isNotBlank(reqVo.getOpenSubject()) ? reqVo.getOpenSubject() : null);
        reqVo.setSubAdvertiserId(StringUtils.isNotBlank(reqVo.getSubAdvertiserId()) ? reqVo.getSubAdvertiserId() : null);
        reqVo.setBusinessId(StringUtils.isNotBlank(reqVo.getBusinessId()) ? reqVo.getBusinessId() : null);
    }

    /**
     * 前置查询（根据筛选条件里的客户商务，查询客户id，然后反查广告账户表和钱包表，获取客户对应广告账户id）
     *
     * @param reqVo
     * @return false:条件筛选客户为空，则查询为空，返回空分页。 true：查询正常，继续往下执行
     */
    public boolean queryBefore(XhsConsumeReportReqVo reqVo) {
        if (StringUtils.isAllBlank(reqVo.getCustId(), reqVo.getBusinessId(), reqVo.getMediumId(),reqVo.getCustTypeCode()) && reqVo.getOperationType()==null) {
            return true;
        }
        List<String> custIds = new ArrayList<>();
        if (!StringUtils.isAllBlank(reqVo.getCustId(), reqVo.getBusinessId(), reqVo.getMediumId(),reqVo.getCustTypeCode())){
             custIds = customerInfoMapper.selectList(new LambdaQueryWrapper<CustomerInfo>()
                            .eq(StringUtils.isNotBlank(reqVo.getBusinessId()), CustomerInfo::getBusinessId, reqVo.getBusinessId())
                            .eq(StringUtils.isNotBlank(reqVo.getCustId()), CustomerInfo::getId, reqVo.getCustId())
                            .eq(StringUtils.isNotBlank(reqVo.getMediumId()), CustomerInfo::getMediumId, reqVo.getMediumId())
                            .eq(StringUtils.isNotBlank(reqVo.getCustTypeCode()), CustomerInfo::getCustTypeCode, reqVo.getCustTypeCode())
                    )
                    .stream().map(CustomerInfo::getId).distinct().collect(Collectors.toList());
        }
        if (CollectionUtil.isEmpty(custIds) && reqVo.getOperationType()==null) {
            return false;
        }
        LambdaQueryWrapper<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfoLambdaQueryWrapper = new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().select(XhsAdvertiserAcctInfo::getSubAdvertiserId).eq(XhsAdvertiserAcctInfo::getDeleted,1);
        if (CollectionUtil.isNotEmpty(custIds)){
            xhsAdvertiserAcctInfoLambdaQueryWrapper.in(XhsAdvertiserAcctInfo::getCustId, custIds);
        }
        if (reqVo.getOperationType()!=null){
            xhsAdvertiserAcctInfoLambdaQueryWrapper.eq(XhsAdvertiserAcctInfo::getOperationType, reqVo.getOperationType());
        }
        //广告账户表查询客户对应的广告账户列表
        List<String> subAdvertiserId = xhsAdvertiserAcctInfoMapper.selectList(xhsAdvertiserAcctInfoLambdaQueryWrapper).stream().map(XhsAdvertiserAcctInfo::getSubAdvertiserId).distinct().collect(Collectors.toList());

        if (CollectionUtil.isEmpty(subAdvertiserId)) {
            return false;
        }
        subAdvertiserId = subAdvertiserId.stream().filter(x -> x != null).distinct().collect(Collectors.toList());
        reqVo.setSubAdvertiserIds(subAdvertiserId);
        return true;
    }


    /**
     * 前置查询（根据筛选条件里的运营类型，获取对应广告账户id）
     *
     * @param reqVo
     * @return false:条件筛选客户为空，则查询为空，返回空分页。 true：查询正常，继续往下执行
     */
//    public boolean queryBeforeAdv(XhsConsumeReportReqVo reqVo) {
//        if (reqVo.getOperationType() == null) {
//            return true;
//        }
//        //广告账户表查询客户对应的广告账户列表
//        LambdaQueryWrapper<XhsAdvertiserAcctInfo> queryWrapper = new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().select(XhsAdvertiserAcctInfo::getSubAdvertiserId);
//        queryWrapper.eq(XhsAdvertiserAcctInfo::getDeleted, 1).eq(XhsAdvertiserAcctInfo::getOperationType, reqVo.getOperationType());
//        if (reqVo.getSubAdvertiserIds())
//        List<String> subAdvertiserId = xhsAdvertiserAcctInfoMapper.selectList().eq(XhsAdvertiserAcctInfo::getOperationType, reqVo.getOperationType()).eq(XhsAdvertiserAcctInfo::getDeleted, 1)).stream().map(XhsAdvertiserAcctInfo::getSubAdvertiserId).distinct().collect(Collectors.toList());
//
//        if (CollectionUtil.isEmpty(subAdvertiserId)) {
//            return false;
//        }
//        subAdvertiserId = subAdvertiserId.stream().filter(x -> x != null).distinct().collect(Collectors.toList());
//        reqVo.setSubAdvertiserIds(subAdvertiserId);
//        return true;
//    }
    /**
     * 构建返回数据
     *
     * @param xhsConsumeReportList
     * @return
     */
    private List<XhsConsumeReportStatisticsRespVo> buildReturn(List<XhsConsumeReport> xhsConsumeReportList) {
        //消耗记录里的广告账户id
        List<String> subAdvertiserIds = xhsConsumeReportList.stream().map(XhsConsumeReport::getSubAdvertiserId).distinct().collect(Collectors.toList());

        //广告账户表
        List<XhsAdvertiserAcctInfo> xhsAdvertiserAcctInfos = xhsAdvertiserAcctInfoMapper.selectList(new LambdaQueryWrapper<XhsAdvertiserAcctInfo>().in(XhsAdvertiserAcctInfo::getSubAdvertiserId, subAdvertiserIds));
        //广告账户-客户对应关系
        Map<String, String> advertiserCustTotalMap =xhsAdvertiserAcctInfos.stream().collect(Collectors.toMap(XhsAdvertiserAcctInfo::getSubAdvertiserId, XhsAdvertiserAcctInfo::getCustId, (x1, x2) -> x1));
        // 广告账户运营类型
        Map<String, Integer> advertiserOperationTypeMap = xhsAdvertiserAcctInfos.stream()
                .filter(info -> info.getSubAdvertiserId() != null && info.getOperationType() != null)
                .collect(Collectors.toMap(XhsAdvertiserAcctInfo::getSubAdvertiserId, XhsAdvertiserAcctInfo::getOperationType));
        //消耗报表绑定客户id
        for (XhsConsumeReport xhsConsumeReport : xhsConsumeReportList) {
            xhsConsumeReport.setCustId(null);
            if (advertiserCustTotalMap.containsKey(xhsConsumeReport.getSubAdvertiserId())) {
                xhsConsumeReport.setCustId(advertiserCustTotalMap.get(xhsConsumeReport.getSubAdvertiserId()));
            }
        }

        //所属客户信息
        List<String> custIds = xhsConsumeReportList.stream().map(XhsConsumeReport::getCustId).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        List<CustomerInfo> customerInfos = CollectionUtil.isNotEmpty(custIds) ? customerInfoMapper.selectBatchIds(custIds) : Collections.EMPTY_LIST;
        //客户名称
        Map<String, String> custNameMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustName));
        //客户负责人信息
        Map<String, String> custReponseMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getResponsId));
        //客户商务信息
        Map<String, String> custBusinessIdMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, s -> Optional.ofNullable(s.getBusinessId()).orElse("")));
        //客户媒介信息
        Map<String, String> custMediumIdMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, s -> Optional.ofNullable(s.getMediumId()).orElse("")));
        // 客户类型信息
        Map<String, String> custTypeCodeMap = customerInfos.stream().collect(Collectors.toMap(CustomerInfo::getId, CustomerInfo::getCustTypeCode));
        List<String> userIds = customerInfos.stream().flatMap(respVo -> Stream.of(respVo.getResponsId(), respVo.getBusinessId(), respVo.getMediumId())).filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        List<SysUser> userList = CollectionUtil.isNotEmpty(userIds) ? sysUserMapper.selectBatchIds(userIds) : Collections.EMPTY_LIST;
        Map<String, String> userNameMap = userList.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));

        //负责人部门信息
        Map<String, String> userDeptMap = userList.stream().collect(Collectors.toMap(SysUser::getId, s -> Optional.ofNullable(s.getDeptId()).orElse("")));
        List<String> deptIds = userDeptMap.values().stream().filter(x -> StringUtils.isNotBlank(x)).distinct().collect(Collectors.toList());
        Map<String, String> deptNameMap = CollectionUtil.isNotEmpty(deptIds) ? sysDeptMapper.selectBatchIds(deptIds).stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName)) : Collections.EMPTY_MAP;
        // 获取客户类型
        Map<String, String> customerType = sysDictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>().eq(SysDictItem::getDictTypeCode, "CUSTOMER_TYPE").eq(SysDictItem::getDeleted, 1)).stream().collect(Collectors.toMap(SysDictItem::getDictItemValue, SysDictItem::getDictItemName));
        List<XhsConsumeReportStatisticsRespVo> respVoList = BeanUtil.copyToList(xhsConsumeReportList, XhsConsumeReportStatisticsRespVo.class);
        for (XhsConsumeReportStatisticsRespVo statisticsRespVo : respVoList) {
            String custId = statisticsRespVo.getCustId();
            String responsId = custReponseMap.get(custId);
            if (StringUtils.isBlank(custId)) {
                continue;
            }
            statisticsRespVo.setCustName(custNameMap.get(custId));
            statisticsRespVo.setResponsId(responsId);
            statisticsRespVo.setResponsName(userNameMap.get(responsId));
            statisticsRespVo.setResponsDept(deptNameMap.get(userDeptMap.get(responsId)));
            statisticsRespVo.setBusinessName(userNameMap.get(custBusinessIdMap.get(custId)));
            statisticsRespVo.setMediumName(userNameMap.get(custMediumIdMap.get(custId)));
            if (advertiserOperationTypeMap.containsKey(statisticsRespVo.getSubAdvertiserId()) && advertiserOperationTypeMap.get(statisticsRespVo.getSubAdvertiserId())!=null){
                statisticsRespVo.setOperationTypeDesc(XhsOperationTypeEnum.getByCode(advertiserOperationTypeMap.get(statisticsRespVo.getSubAdvertiserId())).getValue());
            }
            if (StringUtils.isNotBlank(custTypeCodeMap.get(custId))){
                statisticsRespVo.setCustTypeName(customerType.get(custTypeCodeMap.get(custId)));
            }
        }
        return respVoList;
    }

    /**
     * 获取月份列表（查询不同数据库）
     *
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


    /**
     * 校验表是否存在，不存在就新建
     *
     * @param tableName
     */
    public void checkTableExists(String tableName) {
        tableName = tableName.replace("`", "");
        // 检查表是否存在
        if (baseMapper.checkTableExists(tableName) == 0) {
            log.info("表不存在，开始创建表：{}", tableName);
            String createTableSql = "CREATE TABLE `" + tableName + "` LIKE `" + TABLE_NAME + "`"; // 基于模板表创建
            baseMapper.createTable(createTableSql);
        }
    }

    @Override
    public List<XhsConsumeReport> getSumFee(List<String> brandUserIds, String startDay, String endDay) {
        //需要查的数据库
        List<String> tableNames = this.getTableNames(startDay, endDay);

        return baseMapper.getSumFee(brandUserIds,tableNames,startDay,endDay);
    }
}

