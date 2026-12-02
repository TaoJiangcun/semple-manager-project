package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerPayRecordService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryPaymentInvoiceStatsReqVo;
import com.semple.manager.base.vo.resp.ExportCustPaymentInvoiceStatsDetailRespVo;
import com.semple.manager.base.vo.resp.ExportCustPaymentInvoiceStatsRespVo;
import com.semple.manager.base.vo.resp.QueryCustPaymentInvoiceStatsDetailRespVo;
import com.semple.manager.base.vo.resp.QueryCustPaymentInvoiceStatsRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2026年03月05日 15:58
 * @description
 */
@Service
public class CustPaymentInvoiceStatsDetailExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private CustomerPayRecordService customerPayRecordService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryPaymentInvoiceStatsReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryPaymentInvoiceStatsReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryCustPaymentInvoiceStatsDetailRespVo> queryCustPaymentInvoiceStatsDetailRespVoPage = customerPayRecordService.queryPaymentInvoiceStatsDetail(param);
        List<ExportCustPaymentInvoiceStatsDetailRespVo> customerRefundCashRecordVoList = BeanUtil.copyToList(queryCustPaymentInvoiceStatsDetailRespVoPage.getRecords(), ExportCustPaymentInvoiceStatsDetailRespVo.class);
        Page<T> pageVO = buildPageVO(queryCustPaymentInvoiceStatsDetailRespVoPage);
        pageVO.setRecords(customerRefundCashRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}
