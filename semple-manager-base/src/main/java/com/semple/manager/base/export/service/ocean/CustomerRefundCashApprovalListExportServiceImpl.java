package com.semple.manager.base.export.service.ocean;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.vo.ExportCustomerRefundCashRecordVo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.service.ocean.CustomerRefundCashApprovalService;
import com.semple.manager.base.vo.req.ApprovalPageReqVo;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryCustomerRefundCashReqVo;
import com.semple.manager.base.vo.resp.ExportCustomerRefundCashRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashRespVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author feilong
 * @date 2026年02月03日 11:46
 * @description
 */
@Service
public class CustomerRefundCashApprovalListExportServiceImpl extends AbstractExtendStrategy {
    @Autowired
    private CustomerRefundCashApprovalService customerRefundCashApprovalService;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        ApprovalPageReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), ApprovalPageReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        Page<QueryCustomerRefundCashApprovalRespVo> page = customerRefundCashApprovalService.queryAprovalPage(param);
        List<ExportCustomerRefundCashRespVo> customerRefundCashRecordVoList = BeanUtil.copyToList(page.getRecords(), ExportCustomerRefundCashRespVo.class);
        if (!customerRefundCashRecordVoList.isEmpty()){
            customerRefundCashRecordVoList.forEach(item -> {
                item.setPayBusinessTypeDesc(item.getPayBusinessType().equals(BaseConstant.BUSINESS_TYPE_BUSINESS)?"对公":"对私");
                item.setRecipientBusinessTypeDesc(item.getRecipientBusinessType().equals(BaseConstant.BUSINESS_TYPE_BUSINESS)?"对公":"对私");
                item.setCreateTimeDesc(DateUtils.dateTimeToStr(item.getCreateTime(), DateUtils.DATETIME_FORMAT_NOTSECONDS));
                item.setApprovalStatusDesc(ApprovalStatusEnum.getByCode(item.getApprovalStatusCode()).getValue());
            });
        }
        Page<T> pageVO = buildPageVO(page);
        pageVO.setRecords(customerRefundCashRecordVoList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}
