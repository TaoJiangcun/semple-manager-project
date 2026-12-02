package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsDailyConsumptionSubject;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionSubjectRespVo;

import java.util.Date;
import java.util.List;

public interface XhsDailyConsumptionSubjectService extends IService<XhsDailyConsumptionSubject> {
     /**
      * @author feilong
      * @date 2025/9/12 10:24
      * @param startDate
      * @param endDate
      * @param type 1.在投主体，2.日消耗3k以上主体
      * @return XhsDailyConsumptionSubjectRespVo
      * @description
      */
     List<XhsDailyConsumptionSubjectRespVo> getXhsDailyConsumptionSubject(Long corporateId,Date startDate, Date endDate, Integer type);

     Page<XhsDailyConsumptionSubjectRespVo> getXhsDailyConsumptionSubjectPage(Long corporateId, Date startDate, Date endDate, Integer type, Integer pageIndex, Integer pageSize);
}
