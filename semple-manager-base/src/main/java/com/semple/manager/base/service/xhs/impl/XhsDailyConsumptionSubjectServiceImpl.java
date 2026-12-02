package com.semple.manager.base.service.xhs.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.semple.manager.base.bean.xhs.XhsDailyConsumptionSubject;
import com.semple.manager.base.mapper.xhs.XhsDailyConsumptionSubjectMapper;
import com.semple.manager.base.service.xhs.XhsDailyConsumptionSubjectService;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionSubjectRespVo;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月10日 17:13
 * @description
 */
@Service
public class XhsDailyConsumptionSubjectServiceImpl extends ServiceImpl<XhsDailyConsumptionSubjectMapper, XhsDailyConsumptionSubject>implements XhsDailyConsumptionSubjectService {
    @Override
    public List<XhsDailyConsumptionSubjectRespVo> getXhsDailyConsumptionSubject(Long corporateId,Date startDate, Date endDate, Integer type) {
        if (type == 1){
            return baseMapper.getActiveSubjectNumber(corporateId,startDate, endDate);
        } else if (type == 2){
            return baseMapper.getDailySales3kActiveSubjectNumber(corporateId,startDate, endDate);
        } else {
            return baseMapper.getDailySales1wActiveSubjectNumber(corporateId,startDate, endDate);
        }
    }

    @Override
    public Page<XhsDailyConsumptionSubjectRespVo> getXhsDailyConsumptionSubjectPage(Long corporateId, Date startDate, Date endDate, Integer type, Integer pageIndex, Integer pageSize) {
        if (type == 1){
            return baseMapper.getActiveSubjectNumberPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
        } else if (type == 2) {
            return baseMapper.getDailySales3kActiveSubjectNumberPage(new Page<>(pageIndex, pageSize),corporateId,startDate, endDate);
        } else {
            return baseMapper.getDailySales1wActiveSubjectNumberPage(new Page<>(pageIndex, pageSize), corporateId, startDate, endDate);
        }
    }
}
