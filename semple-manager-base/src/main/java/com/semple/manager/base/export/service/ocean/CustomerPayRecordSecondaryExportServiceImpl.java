package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportCustomerPayRecordSecondaryVo;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerPayRecordSecondaryService;
import com.semple.manager.base.vo.req.CustomerPayRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.resp.CustomerPayRecordSecondaryRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @since 2025/7/24 17:31
 * @description: 二代对公打款导出实现类
 */
@Service
public class CustomerPayRecordSecondaryExportServiceImpl extends AbstractExtendStrategy {

    @Autowired
    private CustomerPayRecordSecondaryService customerPayRecordSecondaryService;

    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        CustomerPayRecordSecondaryPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), CustomerPayRecordSecondaryPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<CustomerPayRecordSecondaryRespVo> page = customerPayRecordSecondaryService.pageList(param);

        List<ExportCustomerPayRecordSecondaryVo> custPayRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportCustomerPayRecordSecondaryVo.class);
        custPayRecordVoList.forEach(x -> {
            x.setApprovalStatusCode(ApprovalStatusEnum.getByCode(x.getApprovalStatusCode()).getValue());
            x.setPayAttributeStr(x.getPayAttribute() == 1 ? "客户打款" : "代理商打款");
            x.setPayAmountStr(x.getPayAmount().toPlainString());
            x.setReceivedTimeStr(DateUtil.formatDateTime(x.getReceivedTime()));
            x.setCreateTimeStr(DateUtil.formatDateTime(x.getCreateTime()));
        });

        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(custPayRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}
