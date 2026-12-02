package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.CustomerInvoiceInformatio;
import com.semple.manager.base.bean.ocean.CustomerPayAcct;
import com.semple.manager.base.bean.ocean.CustomerPayAcctHistoryRecord;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.vo.GetInvoiceAmountVo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerPayAcctHistoryRecordMapper;
import com.semple.manager.base.mapper.ocean.CustomerPayAcctMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctMapper;
import com.semple.manager.base.service.ocean.CustomerInvoiceInformatioService;
import com.semple.manager.base.service.ocean.CustomerPayAcctService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddCustomerInvoiceInformatioReqVo;
import com.semple.manager.base.vo.req.AddCustomerPayAcctReqVo;
import com.semple.manager.base.vo.req.QueryBySubjectNamesReqVo;
import com.semple.manager.base.vo.req.QueryCustomerPayAcctListReqVo;
import com.semple.manager.base.vo.req.UpdateCustomerPayAcctReqVo;
import com.semple.manager.base.vo.resp.GetPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryAllPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryCustPayAcctListRespVo;
import com.semple.manager.base.vo.resp.QueryPayAcctRespVo;
import jakarta.servlet.http.HttpServletRequest;
import com.semple.manager.base.vo.resp.SubjectInvoiceAmountRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @ClassName CustomerPayAcctServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/26 11:56
 * @Version 1.0
 */
@Service
public class CustomerPayAcctServiceImpl implements CustomerPayAcctService {


    @Autowired
    private CustomerPayAcctMapper customerPayAcctMapper;

    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;

    @Autowired
    private CustomerInvoiceInformatioService customerInvoiceInformatioService;

    @Autowired
    private CustomerPayAcctHistoryRecordMapper customerPayAcctHistoryRecordMapper;

    @Autowired(required = false)
    private HttpServletRequest request;

    @Override
    public int add(AddCustomerPayAcctReqVo reqVo) {
        CustomerPayAcct customerPayAcct = new CustomerPayAcct();
        customerPayAcct.setCustId(reqVo.getCustId());
        customerPayAcct.setReserveFundId(reqVo.getReserveFundId());
        String bankNo = null;
        if (!StringUtils.isEmpty(reqVo.getBankNo())) {
            bankNo = reqVo.getBankNo().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
        }
        int count = customerPayAcctMapper.queryCount(reqVo.getCustId(), reqVo.getBankNo());
        if (count > 0) {
            throw new BaseServiceException(ExceptionEnum.BANK_NO_EXIST);
        }
        customerPayAcct.setBankNo(bankNo);
        customerPayAcct.setBusinessType(reqVo.getBussinessType());
        customerPayAcct.setBankCode(reqVo.getBankCode());
        customerPayAcct.setBankName(reqVo.getBankName());
        String name = reqVo.getName().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "").replaceAll("\\（", "\\(").replaceAll("\\）", "\\)");
        customerPayAcct.setName(name);
        customerPayAcct.setBusinessType(reqVo.getBussinessType());
        customerPayAcct.setCreateBy(request.getHeader("userId"));
        return customerPayAcctMapper.insert(customerPayAcct);
    }

    @Transactional
    @Override
    public int update(Long id, UpdateCustomerPayAcctReqVo reqVo) {
        CustomerPayAcct hisCustomerPayAcct = customerPayAcctMapper.selectById(id);
        if (hisCustomerPayAcct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "打款账户不存在");
        }
        CustomerPayAcct customerPayAcct = new CustomerPayAcct();
        customerPayAcct.setId(id);
        customerPayAcct.setBankName(reqVo.getBankName());
        String bankNo = null;
        if (!StringUtils.isEmpty(reqVo.getBankNo())) {
            bankNo = reqVo.getBankNo().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
        }
        if (!StringUtils.isEmpty(reqVo.getName())) {
            customerPayAcct.setName(reqVo.getName().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "").replaceAll("\\（", "\\(").replaceAll("\\）", "\\)"));
        }
        customerPayAcct.setBankNo(bankNo);
        customerPayAcct.setBankCode(reqVo.getBankCode());
        customerPayAcct.setUpdateBy(request.getHeader("userId"));
        customerPayAcctMapper.updateById(customerPayAcct);
        if (!StringUtils.isEmpty(reqVo.getName()) && !hisCustomerPayAcct.getName().equals(customerPayAcct.getName())) {
            // 判断银行卡名称与原名称是否相同，不相同，则修改开票信息抬头
            List<CustomerInvoiceInformatio> byCustIdAndInvoiceTitle = customerInvoiceInformatioService.findByCustIdAndInvoiceTitle(hisCustomerPayAcct.getCustId(), hisCustomerPayAcct.getName());
            if (!CollectionUtils.isEmpty(byCustIdAndInvoiceTitle)) {
                for (CustomerInvoiceInformatio customerInvoiceInformatio : byCustIdAndInvoiceTitle) {
                    AddCustomerInvoiceInformatioReqVo addCustomerInvoiceInformatioReqVo = new AddCustomerInvoiceInformatioReqVo();
                    addCustomerInvoiceInformatioReqVo.setInvoiceTitle(customerPayAcct.getName());
                    addCustomerInvoiceInformatioReqVo.setInvoiceTitleType(customerInvoiceInformatio.getInvoiceTitleType());
                    addCustomerInvoiceInformatioReqVo.setInvoiceTitleId(customerInvoiceInformatio.getInvoiceTitleId());
                    addCustomerInvoiceInformatioReqVo.setTin(customerInvoiceInformatio.getTin());
                    addCustomerInvoiceInformatioReqVo.setBankNum(customerInvoiceInformatio.getBankNum());
                    addCustomerInvoiceInformatioReqVo.setOpeningBank(customerInvoiceInformatio.getOpeningBank());
                    addCustomerInvoiceInformatioReqVo.setEmail(customerInvoiceInformatio.getEmail());
                    addCustomerInvoiceInformatioReqVo.setMobile(customerInvoiceInformatio.getMobile());
                    addCustomerInvoiceInformatioReqVo.setAddress(customerInvoiceInformatio.getAddress());
                    addCustomerInvoiceInformatioReqVo.setCustId(customerInvoiceInformatio.getCustId());
                    customerInvoiceInformatioService.updateCustomerInvoiceInformatio(customerInvoiceInformatio.getId(), addCustomerInvoiceInformatioReqVo, request.getHeader("userId"));
                }
            }
            // 保存历史打款账户名称
            CustomerPayAcctHistoryRecord customerPayAcctHistoryRecord = new CustomerPayAcctHistoryRecord();
            customerPayAcctHistoryRecord.setCustomerPayAcctId(id);
            customerPayAcctHistoryRecord.setHistoryBankName(hisCustomerPayAcct.getName());
            customerPayAcctHistoryRecord.setCreateBy(request.getHeader("userId"));
            customerPayAcctHistoryRecord.setUpdateBy(request.getHeader("userId"));
            customerPayAcctHistoryRecordMapper.insert(customerPayAcctHistoryRecord);

        }
        return 1;
    }

    @Override
    public int delete(Long id) {
        CustomerPayAcct customerPayAcct = new CustomerPayAcct();
        customerPayAcct.setId(id);
        return customerPayAcctMapper.deleteById(customerPayAcct);
    }

    @Override
    public List<QueryAllPayAcctRespVo> queryAll(String custId, String businessType) {
        QueryWrapper<CustomerReserveAcct> queryCustomerReserveWrapper = new QueryWrapper<>();
        queryCustomerReserveWrapper.eq("deleted", 1);
        queryCustomerReserveWrapper.eq("cust_id", custId);
        if (!StringUtils.isEmpty(businessType)) {
            queryCustomerReserveWrapper.eq("business_type", businessType);
        }
        List<CustomerReserveAcct>  customerReserveAcctList = customerReserveAcctMapper.selectList(queryCustomerReserveWrapper);
        Map<String, CustomerReserveAcct> customerReserveAcctMap;
        if (!CollectionUtils.isEmpty(customerReserveAcctList)){
            customerReserveAcctMap = customerReserveAcctList.stream().collect(Collectors.toMap(CustomerReserveAcct::getBusinessType, item -> item));
        } else {
            customerReserveAcctMap = new HashMap<>();
        }
        List<QueryAllPayAcctRespVo> queryAllPayAcctRespVos = customerPayAcctMapper.queryAll(custId, businessType, Long.valueOf(request.getHeader("corporateId")));
        if (!CollectionUtils.isEmpty(queryAllPayAcctRespVos)) {
            queryAllPayAcctRespVos.stream().forEach(item -> {
                if (!CollectionUtils.isEmpty(customerReserveAcctMap)&& customerReserveAcctMap.containsKey(item.getBusinessType())){
                    item.setReserveName(customerReserveAcctMap.get(item.getBusinessType()).getName());
                }
            });
        }
        return queryAllPayAcctRespVos;
    }

    @Override
    public List<QueryPayAcctRespVo> queryPayAcct(String custId, String businessType) {
        return customerPayAcctMapper.queryPayAcct(custId, businessType, Long.valueOf(request.getHeader("corporateId")));
    }

    @Override
    public List<QueryAllPayAcctRespVo> queryBusinss(String custId, String businessType) {
        if (!StringUtils.isEmpty(custId)) {
            custId = custId.replaceAll("\\s|\\r|\\n", "");
        }
        return customerPayAcctMapper.queryAll(custId, businessType, Long.valueOf(request.getHeader("corporateId")));
    }

    @Override
    public Page<QueryCustPayAcctListRespVo> queryList(QueryCustomerPayAcctListReqVo reqVo) {
        if (!StringUtils.isEmpty(reqVo.getBankName())) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(reqVo.getBankName().trim());
            if (matcher.matches()) {
                reqVo.setBankNo(reqVo.getBankName());
                reqVo.setName(null);
            } else {
                reqVo.setName(reqVo.getBankName());
                reqVo.setBankNo(null);
            }
        }
        reqVo.setCorporateId(Long.valueOf(request.getHeader("corporateId")));
        Page<QueryCustomerPayAcctListReqVo> page = new Page<>(reqVo.getPageIndex(), reqVo.getPageSize());
        return customerPayAcctMapper.queryList(page, reqVo);
    }

    @Override
    public CustomerPayAcct queryById(Long id) {
        CustomerPayAcct customerPayAcct = new CustomerPayAcct();
        customerPayAcct.setId(id);
        return customerPayAcctMapper.queryCustPayAcct(customerPayAcct);
    }


    @Override
    public Map<String,GetPayAcctRespVo> queryBySubjectNames(QueryBySubjectNamesReqVo reqVo) {
        List<GetPayAcctRespVo> getPayAcctRespVos = customerPayAcctMapper.queryBySubjectNames(reqVo.getList(), reqVo.getCustId());
        if (!CollectionUtils.isEmpty(getPayAcctRespVos)) {
            return getPayAcctRespVos.stream().collect(Collectors.toMap(
                    GetPayAcctRespVo::getName,
                    item -> item,
                    (existing, replacement) -> existing
            ));
        }else {
            return new HashMap<>();
        }
    }


}
