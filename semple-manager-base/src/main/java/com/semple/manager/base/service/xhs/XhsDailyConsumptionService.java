package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsDailyConsumption;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionRespVo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public interface XhsDailyConsumptionService extends IService<XhsDailyConsumption> {
     /**
       * @author feilong
       * @date 2025/9/11 9:43
      * @param startDate 开始时间
      * @param endDate 结束时间
      * @param timeType 时间类型 1.天 2.周 3.单月 4.双月 5.自定义
      * @return null
       * @description
       */
    List<XhsDailyConsumptionRespVo> getXhsDailyConsumptionList(Long corporateId,Date startDate, Date endDate, Integer timeType);

    Page<XhsDailyConsumptionRespVo> getXhsDailyConsumptionListPage(Long corporateId, Date startDate, Date endDate, Integer timeType, Integer pageIndex, Integer pageSize);

    BigDecimal getXhsDailyConsumptionSumFee(Long corporateId,Date startDate, Date endDate, Integer timeType);
}
