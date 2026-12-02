package com.semple.manager.base.export.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.vo.ExportCustomerReserveAcctVo;
import com.semple.manager.base.export.AbstractExtendStrategy;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctMapper;
import com.semple.manager.base.vo.req.ExportReqVO;
import com.semple.manager.base.vo.req.QueryCustomerReserveReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerReserveAcctListRespVo;
import com.semple.manager.utils.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CustomerReserveAcctExportServiceImpl extends AbstractExtendStrategy {



    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;
    @Override
    public <T> Page<T> getExportData(ExportReqVO reqVO) {
        QueryCustomerReserveReqVo param = JSONUtil.toBean(reqVO.getJsonParam(), QueryCustomerReserveReqVo.class);
        param.setPageIndex(reqVO.getPageIndex());
        param.setPageSize(reqVO.getPageSize());
        String endTime  =null;
        if(param.getExportType()==1){
            endTime = DateUtils.dateTimeToStr(new Date(),DateUtils.DATETIME_FORMAT);
        }else{
            endTime = param.getEndTime();
        }
        Page<QueryCustomerReserveAcctListRespVo> listRespVoPage = customerReserveAcctMapper.queryList(new Page<>(reqVO.getPageIndex(), reqVO.getPageSize()), param.getCorporateId(), param.getCustId(), param.getReserveAcctName(), param.getMediumId(),endTime);
        if (CollectionUtil.isNotEmpty(listRespVoPage.getRecords())) {
            CustomerReserveAcct customerReserveAcct = null;
            for (QueryCustomerReserveAcctListRespVo record : listRespVoPage.getRecords()) {
                customerReserveAcct = BeanUtil.copyProperties(record, CustomerReserveAcct.class);
                //备款余额
                record.setReserveAmount(customerReserveAcct.getDetailReserveAmount());
                //垫款余额
                record.setUsedAdvancesAmount(customerReserveAcct.getDetailUsedAdvancesAmount());
                //可用余额 = 总金额
                record.setAvailableAmount(customerReserveAcct.getActualAvailableAmount());
                //总资产 = 备款 - 已垫款
                record.setTotalAmount(customerReserveAcct.getAvailableReserveAmount());
            }
        }
        List<ExportCustomerReserveAcctVo> exportCustomerReserveList = BeanUtil.copyToList(listRespVoPage.getRecords(), ExportCustomerReserveAcctVo.class);
        Page<T> pageVO = new Page<>(listRespVoPage.getCurrent(), listRespVoPage.getSize(), listRespVoPage.getTotal());
        pageVO.setPages(listRespVoPage.getPages());
        pageVO.setRecords(exportCustomerReserveList.stream().map(item -> (T) item).collect(Collectors.toList()));
        return pageVO;
    }
}
