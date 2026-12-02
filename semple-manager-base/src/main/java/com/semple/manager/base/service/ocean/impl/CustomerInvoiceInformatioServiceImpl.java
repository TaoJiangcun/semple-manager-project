package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.CustomerInvoiceInformatio;
import com.semple.manager.base.bean.ocean.CustomerPayAcct;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.CustomerInvoiceInformatioMapper;
import com.semple.manager.base.mapper.ocean.CustomerPayAcctMapper;
import com.semple.manager.base.service.ocean.CustomerInvoiceInformatioService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddCustomerInvoiceInformatioReqVo;
import com.semple.manager.base.vo.req.ocean.InvoiceInformatioPageReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerInvoiceInformatioRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author longfei
 * @classname CustomerInvoiceInformatioServiceImpl
 * @date 2024-11-14 10:37
 * @description 开票信息
 */
@Service
public class CustomerInvoiceInformatioServiceImpl extends ServiceImpl<CustomerInvoiceInformatioMapper, CustomerInvoiceInformatio> implements CustomerInvoiceInformatioService {

    @Autowired
    private CustomerInvoiceInformatioMapper customerInvoiceInformatioMapper;

    @Autowired
    private CustomerPayAcctMapper customerPayAcctMapper;

    @Override
    public Boolean addCustomerInvoiceInformatio(AddCustomerInvoiceInformatioReqVo addCustomerInvoiceInformatioReqVo, String createBy) {
        addCustomerInvoiceInformatioReqVo.setTin(addCustomerInvoiceInformatioReqVo.getTin().trim());
        addCustomerInvoiceInformatioReqVo.setBankNum(addCustomerInvoiceInformatioReqVo.getBankNum().trim());
        addCustomerInvoiceInformatioReqVo.setOpeningBank(addCustomerInvoiceInformatioReqVo.getOpeningBank().trim());
        // 判断开票信息是否存
        LambdaQueryWrapper<CustomerInvoiceInformatio> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CustomerInvoiceInformatio::getTin, addCustomerInvoiceInformatioReqVo.getTin())
                .eq(CustomerInvoiceInformatio::getCustId, addCustomerInvoiceInformatioReqVo.getCustId())
                .eq(CustomerInvoiceInformatio::getDeleted, 1);
        CustomerInvoiceInformatio customerInvoiceInformatio = this.getOne(queryWrapper);
        if (customerInvoiceInformatio != null){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"纳税人识别号不可重复");
        }
        if (StringUtils.isEmpty(addCustomerInvoiceInformatioReqVo.getInvoiceTitle()) && StringUtils.isEmpty(addCustomerInvoiceInformatioReqVo.getInvoiceTitleId())){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"开票抬头不可为空");
        }
        // 判断同一客户下开票抬头不能重复
        LambdaQueryWrapper<CustomerInvoiceInformatio> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(CustomerInvoiceInformatio::getInvoiceTitle, addCustomerInvoiceInformatioReqVo.getInvoiceTitle())
                .eq(CustomerInvoiceInformatio::getCustId, addCustomerInvoiceInformatioReqVo.getCustId()).eq(CustomerInvoiceInformatio::getDeleted, 1);
        customerInvoiceInformatio = this.getOne(queryWrapper1);
        if (customerInvoiceInformatio != null){
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"该客户已存在相同的开票抬头");
        }

        customerInvoiceInformatio = new CustomerInvoiceInformatio();
        customerInvoiceInformatio.setInvoiceTitle(addCustomerInvoiceInformatioReqVo.getInvoiceTitle());
        //查询客户打款账户名称
        if(StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getInvoiceTitleId())){
            CustomerPayAcct customerPayAcct = customerPayAcctMapper.selectById(addCustomerInvoiceInformatioReqVo.getInvoiceTitleId());
            if (customerPayAcct == null){
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"未找到对应的打款账户");
            }
            customerInvoiceInformatio.setInvoiceTitle(customerPayAcct.getName());
            customerInvoiceInformatio.setInvoiceTitleId(String.valueOf(customerPayAcct.getId()));
        }
        customerInvoiceInformatio.setCustId(addCustomerInvoiceInformatioReqVo.getCustId());
        customerInvoiceInformatio.setInvoiceTitleType(addCustomerInvoiceInformatioReqVo.getInvoiceTitleType());
        customerInvoiceInformatio.setTin(addCustomerInvoiceInformatioReqVo.getTin());
        customerInvoiceInformatio.setBankNum(addCustomerInvoiceInformatioReqVo.getBankNum());
        customerInvoiceInformatio.setOpeningBank(addCustomerInvoiceInformatioReqVo.getOpeningBank());
        customerInvoiceInformatio.setEmail(addCustomerInvoiceInformatioReqVo.getEmail());
        customerInvoiceInformatio.setMobile(addCustomerInvoiceInformatioReqVo.getMobile());
        customerInvoiceInformatio.setAddress(addCustomerInvoiceInformatioReqVo.getAddress());
        customerInvoiceInformatio.setCreateBy(createBy);
        customerInvoiceInformatio.setUpdateBy(createBy);
        return this.save(customerInvoiceInformatio);
    }

    @Override
    public Boolean updateCustomerInvoiceInformatio(Long id, AddCustomerInvoiceInformatioReqVo addCustomerInvoiceInformatioReqVo, String updateBy) {
        CustomerInvoiceInformatio customerInvoiceInformatio = this.getById(id);
        if (customerInvoiceInformatio == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"开票信息不存在");
        }
        if(StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getCustId())){
            customerInvoiceInformatio.setCustId(addCustomerInvoiceInformatioReqVo.getCustId());
        }
        if (addCustomerInvoiceInformatioReqVo.getInvoiceTitleType() != null) {
            customerInvoiceInformatio.setInvoiceTitleType(addCustomerInvoiceInformatioReqVo.getInvoiceTitleType());
        }
        if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getInvoiceTitleId()) || StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getInvoiceTitle())) {
            //查询客户打款账户名称
            if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getInvoiceTitleId())){
                CustomerPayAcct customerPayAcct = customerPayAcctMapper.selectById(addCustomerInvoiceInformatioReqVo.getInvoiceTitleId());
                if (customerPayAcct == null){
                    throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"未找到对应的打款账户");
                }
                customerInvoiceInformatio.setInvoiceTitleId(String.valueOf(customerPayAcct.getId()));
                customerInvoiceInformatio.setInvoiceTitle(customerPayAcct.getName());
            } else {
                customerInvoiceInformatio.setInvoiceTitle(addCustomerInvoiceInformatioReqVo.getInvoiceTitle());
                customerInvoiceInformatio.setInvoiceTitleId(null);
            }
            LambdaQueryWrapper<CustomerInvoiceInformatio> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(CustomerInvoiceInformatio::getInvoiceTitle, customerInvoiceInformatio.getInvoiceTitle())
                    .eq(CustomerInvoiceInformatio::getCustId, addCustomerInvoiceInformatioReqVo.getCustId())
                    .ne(CustomerInvoiceInformatio::getId, id)
                    .eq(CustomerInvoiceInformatio::getDeleted, 1);
            if (this.count(queryWrapper1)>0){
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"该客户已存在相同的开票抬头");
            }
        }
        if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getTin())) {
            customerInvoiceInformatio.setTin(addCustomerInvoiceInformatioReqVo.getTin().trim());
            LambdaQueryWrapper<CustomerInvoiceInformatio> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CustomerInvoiceInformatio::getTin, addCustomerInvoiceInformatioReqVo.getTin())
                    .eq(CustomerInvoiceInformatio::getCustId, addCustomerInvoiceInformatioReqVo.getCustId())
                    .ne(CustomerInvoiceInformatio::getId, id)
                    .eq(CustomerInvoiceInformatio::getDeleted, 1);
            if (this.count(queryWrapper)>0){
                throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(),"纳税人识别号不可重复");
            }
        }
        if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getBankNum())) {
            customerInvoiceInformatio.setBankNum(addCustomerInvoiceInformatioReqVo.getBankNum().trim());
        }
        if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getOpeningBank())) {
            customerInvoiceInformatio.setOpeningBank(addCustomerInvoiceInformatioReqVo.getOpeningBank().trim());
        }
        if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getEmail())) {
            customerInvoiceInformatio.setEmail(addCustomerInvoiceInformatioReqVo.getEmail());
        }
        if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getMobile())) {
            customerInvoiceInformatio.setMobile(addCustomerInvoiceInformatioReqVo.getMobile());
        }
        if (StringUtils.hasLength(addCustomerInvoiceInformatioReqVo.getAddress())) {
            customerInvoiceInformatio.setAddress(addCustomerInvoiceInformatioReqVo.getAddress());
        }
        customerInvoiceInformatio.setUpdateBy(updateBy);
        return this.updateById(customerInvoiceInformatio);
    }

    @Override
    public Boolean deleteCustomerInvoiceInformatio(Long id, String updateBy) {
        CustomerInvoiceInformatio customerInvoiceInformatio = this.getById(id);
        if (customerInvoiceInformatio == null){
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(),"开票信息不存在");
        }
        return this.removeById(id);
    }

    @Override
    public QueryCustomerInvoiceInformatioRespVo findDetail(Long id) {
        return customerInvoiceInformatioMapper.findDetail(id);
    }

    @Override
    public Page<QueryCustomerInvoiceInformatioRespVo> findPage(InvoiceInformatioPageReqVo param) {
        PageRequest pageRequest = PageUtil.buildPageRequest(param.getPageIndex(), param.getPageSize());
        QueryWrapper<CustomerInvoiceInformatio> queryWrapper = new QueryWrapper();
        queryWrapper.eq("t.deleted", 1).eq("cust.corporate_id", param.getCorporateId()).orderByDesc("t.create_time");
        if (StringUtils.hasLength(param.getCustId())) {
            queryWrapper.eq("t.cust_id", param.getCustId());
        }
        return customerInvoiceInformatioMapper.findPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queryWrapper);
    }

    @Override
    public List<QueryCustomerInvoiceInformatioRespVo> findSelect(String custId, String invoiceTitle) {
        QueryWrapper<CustomerInvoiceInformatio> queryWrapper = new QueryWrapper();
        queryWrapper.eq("t.deleted", 1).orderByDesc("t.create_time");
        if (StringUtils.hasLength(custId)) {
            queryWrapper.eq("t.cust_id", custId);
        }
        if (StringUtils.hasLength(invoiceTitle)) {
            if (invoiceTitle.indexOf("(") != -1 || invoiceTitle.indexOf("（") != -1) {
                //有括号的情况
                String hracket = null;
                if (invoiceTitle.indexOf("(") != -1) {
                    hracket = invoiceTitle.replace("(", "（").replace(")", "）");
                } else {
                    hracket = invoiceTitle.replace("（", "(").replace("）", ")");
                }

                String finalHracket = hracket;
                queryWrapper.and(wrapper -> wrapper
                        .like("t.invoice_title", invoiceTitle)
                        .or()
                        .like("t.invoice_title", finalHracket));
            } else {
                queryWrapper.like("t.invoice_title", invoiceTitle);
            }
        }
        return customerInvoiceInformatioMapper.findSelect(queryWrapper);
    }

    @Override
    public List<CustomerInvoiceInformatio> findByCustIdAndInvoiceTitle(String custId, String invoiceTitle) {
        return customerInvoiceInformatioMapper.findByCustIdAndInvoiceTitle(custId, invoiceTitle);
    }

}
