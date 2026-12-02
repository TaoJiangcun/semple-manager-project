package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.SubjectInvoiceAmountRespVo;
import com.semple.manager.feign.base.CustPayRecordFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@Component
public class CustPayRecordHystrix implements CustPayRecordFeginService {
    @Override
    public Result<List<SubjectInvoiceAmountRespVo>> getSubjectInvoiceAmount(Long corporateId, List<String> companyNames, String startDate, String endDate,String custId) {
        return Result.error();
    }

    @Override
    public Result<List<SubjectInvoiceAmountRespVo>> getCustSubjectPayAmount(Long corporateId, String custId, String startDate, String endDate) {
        return Result.error();
    }
}
