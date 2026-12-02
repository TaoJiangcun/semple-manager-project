package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportCustomerRefundCashRecordVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerRefundCashApprovalService;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryCustomerRefundCashReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/2/7 11:37
 * @description: 退款记录导出实现类
 */
@Service
public class CustomerRefundCashApprovalExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerRefundCashApprovalService customerRefundCashApprovalService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryCustomerRefundCashReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryCustomerRefundCashReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryCustomerRefundCashRespVo> page = customerRefundCashApprovalService.queryPage(param);

        List<ExportCustomerRefundCashRecordVo> customerRefundCashRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportCustomerRefundCashRecordVo.class);

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(customerRefundCashRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}
