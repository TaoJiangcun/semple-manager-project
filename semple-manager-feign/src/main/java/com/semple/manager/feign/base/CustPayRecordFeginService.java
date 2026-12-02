package com.semple.manager.feign.base;


import com.semple.manager.base.vo.resp.SubjectInvoiceAmountRespVo;
import com.semple.manager.feign.base.hystrix.CustPayRecordHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "semple-manager-gateway", contextId = "custPayRecordFeginService", fallback = CustPayRecordHystrix.class,path = "/api")
public interface CustPayRecordFeginService {



    @GetMapping("/base/customer/payRecord/getSubjectInvoiceAmount")
    Result<List<SubjectInvoiceAmountRespVo>> getSubjectInvoiceAmount(@RequestParam("corporateId") Long corporateId,
                                                                            @RequestParam("companyNames") List<String> companyNames,
                                                                            @RequestParam("custId")String custId,
                                                                            @RequestParam("startDate") String startDate,
                                                                            @RequestParam("endDate") String endDate
                                                                            );


    @GetMapping("/base/customer/payRecord/getCustSubjectPayAmount")
    Result<List<SubjectInvoiceAmountRespVo>> getCustSubjectPayAmount(@RequestParam("corporateId") Long corporateId,
                                                                     @RequestParam("custId") String custId,
                                                                     @RequestParam("startDate") String startDate,
                                                                     @RequestParam("endDate") String endDate);
}
