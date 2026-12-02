package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.CustFollowUpRecordCirculation;
import com.semple.manager.base.bean.ocean.SysDictItem;
import com.semple.manager.base.bean.vo.ExportCustFollowUpRecordVo;
import com.semple.manager.base.enums.CustfollowStatusEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.ocean.CustFollowUpRecordCirculationMapper;
import com.semple.manager.base.mapper.ocean.SysDictItemMapper;
import com.semple.manager.base.service.ocean.CustFollowUpRecordService;
import com.semple.manager.base.vo.req.CustFollowUpRecordPageReqVo;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.resp.CustFollowUpRecordRespVo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/6 18:16
 * @description: 对公打款导出实现类
 */
@Service
public class CustFollowUpRecordExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustFollowUpRecordService custFollowUpRecordService;


    @Resource
    private CustFollowUpRecordCirculationMapper custFollowUpRecordCirculationMapper;

    @Resource
    private SysDictItemMapper sysDictItemMapper;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        CustFollowUpRecordPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), CustFollowUpRecordPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<CustFollowUpRecordRespVo> page = custFollowUpRecordService.pageList(param);

        List<Long> ids = page.getRecords().stream().map(CustFollowUpRecordRespVo::getId).collect(Collectors.toList());
        Map<Long, List<CustFollowUpRecordCirculation>> circulationMap = CollectionUtil.isNotEmpty(ids) ? custFollowUpRecordCirculationMapper.selectList(new LambdaQueryWrapper<CustFollowUpRecordCirculation>().in(CustFollowUpRecordCirculation::getFollowUpId, ids)).stream()
                .collect(Collectors.groupingBy(
                        CustFollowUpRecordCirculation::getFollowUpId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream().sorted(java.util.Comparator.comparing(CustFollowUpRecordCirculation::getCreateTime)).collect(Collectors.toList())
                        )
                )) : Collections.EMPTY_MAP;

        Map<String, Map<String, String>> itemMap = sysDictItemMapper.selectList(new LambdaQueryWrapper<SysDictItem>()
                .in(SysDictItem::getDictTypeCode, Arrays.asList("CUST_FOLLOW_UP_ATTRIBUTE,CUST_INDUSTRY,CUST_FOLLOW_UP_STATUS".split(",")))).stream().collect(Collectors.groupingBy(SysDictItem::getDictTypeCode, Collectors.toMap(SysDictItem::getDictItemValue, SysDictItem::getDictItemName)));

        List<ExportCustFollowUpRecordVo> followUpRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportCustFollowUpRecordVo.class);
        followUpRecordVoList.forEach(x -> {
            x.setAttributeStr(itemMap.get("CUST_FOLLOW_UP_ATTRIBUTE").get(String.valueOf(x.getAttribute())));
            x.setIndustryStr(itemMap.get("CUST_INDUSTRY").get(String.valueOf(x.getIndustry())));
            x.setFollowStatusStr(itemMap.get("CUST_FOLLOW_UP_STATUS").get(String.valueOf(x.getFollowStatus())));
//            x.setLostTypeStr(itemMap.get("CUST_FOLLOW_UP_LOST").get(String.valueOf(x.getLostType())));
            x.setBudgetStr(x.getBudget().toPlainString());
            x.setCreateTimeStr(DateUtil.format(x.getCreateTime(), "yyyy-MM-dd HH:mm"));
            x.setPlatformNameStr(x.getPlatformNames().stream().collect(Collectors.joining(",")));
            if (circulationMap.containsKey(x.getId())) {
                String circulationStr = circulationMap.get(x.getId()).stream().map(circulation -> DateUtil.format(circulation.getCreateTime(), "yyyy-MM-dd HH:mm") + "，" + circulation.getRemark()).collect(Collectors.joining(";"));
                x.setCirculation(circulationStr);
            }
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(followUpRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}
