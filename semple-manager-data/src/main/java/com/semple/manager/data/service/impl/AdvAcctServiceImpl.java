package com.semple.manager.data.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.data.bean.AdvAcct;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdvAcctMapper;
import com.semple.manager.data.service.AdvAcctService;
import com.semple.manager.data.vo.req.AdvAcctListReqVo;
import com.semple.manager.data.vo.req.BatchInserReqVo;
import com.semple.manager.data.vo.req.QueryAcctListReqVo;
import com.semple.manager.utils.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @ClassName AdvAcctServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/5 10:39
 * @Version 1.0
 */
@Service
public class AdvAcctServiceImpl implements AdvAcctService {


    @Autowired
    private AdvAcctMapper  advAcctMapper;

    @Override
    public int insertAdvAcct(AdvAcct advAcct) {
        return advAcctMapper.insert(advAcct);
    }

    @Override
    public void batchInsert(BatchInserReqVo reqVo) {
        if(StringUtils.isEmpty(reqVo.getAccts())){
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"广告账户为空");
        }
        List<AdvAcct> batchInserList = new ArrayList<>();
        List<String> acctList =  Arrays.asList(reqVo.getAccts().trim().split("\n"));
        for(String adv:acctList){
            adv = adv.replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
            AdvAcct advAcct = new AdvAcct();
            advAcct.setAdvId(adv);
            advAcct.setAddTime(DateUtils.dateTimeToStr(new Date(),DateUtils.DATETIME_SHORT_FORMAT));
            advAcct.setAcctType(reqVo.getAcctType());
            advAcct.setAgentType(reqVo.getAgentType());
            batchInserList.add(advAcct);
        }
        advAcctMapper.batchInsert(batchInserList);
    }

    @Override
    public Page<AdvAcct> queryList(QueryAcctListReqVo reqVo) {
        Page<QueryAcctListReqVo> page= new Page<>(reqVo.getPageIndex(),reqVo.getPageSize());
        return advAcctMapper.queryList(page,reqVo);
    }

    @Override
    public List<String> queryAll(String acctType, String agentType) {
        return advAcctMapper.queryAll(acctType,agentType);
    }

    @Override
    public int delete(Long id) {
        advAcctMapper.deleteById(id);
        return 1;
    }

    @Override
    public void batchDelete(Long[] ids) {
        if(ids==null || ids.length==0){
            throw new DataServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"广告账户为空");
        }
        advAcctMapper.deleteByIds(ids);
    }
}
