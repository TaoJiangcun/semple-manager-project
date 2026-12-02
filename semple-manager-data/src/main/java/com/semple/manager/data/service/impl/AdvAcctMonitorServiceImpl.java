package com.semple.manager.data.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.Constants.DataConstants;
import com.semple.manager.data.bean.AdvAcct;
import com.semple.manager.data.bean.AdvAcctMonitor;
import com.semple.manager.data.exception.DataServiceException;
import com.semple.manager.data.mapper.AdvAcctMonitorMapper;
import com.semple.manager.data.service.AdvAcctMonitorService;
import com.semple.manager.data.vo.req.AddAdvAcctReqVo;
import com.semple.manager.data.vo.req.AddXhsAcctsReqVo;
import com.semple.manager.data.vo.req.QueryMonitorAcctListReqVo;
import com.semple.manager.utils.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.xml.crypto.Data;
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
public class AdvAcctMonitorServiceImpl implements AdvAcctMonitorService {


    @Autowired
    private AdvAcctMonitorMapper advAcctMonitorMapper;


    @Override
    public Page<AdvAcctMonitor> queryList(QueryMonitorAcctListReqVo reqVo) {
        List<String> acctList =null;
        if(!StringUtils.isEmpty(reqVo.getAccts())){
            String accts = reqVo.getAccts().trim().replaceAll("\n",",");
            acctList = new ArrayList<>(Arrays.asList(accts.split(",")));
            reqVo.setAcctList(acctList);
        }
        Page<QueryMonitorAcctListReqVo> page= new Page<>(reqVo.getPageIndex(),reqVo.getPageSize());
        return advAcctMonitorMapper.queryList(page,reqVo);
    }


    @Override
    public void batchDelete(String[] ids) {
        if(ids==null || ids.length==0){
            throw new DataServiceException(com.semple.manager.base.vo.enums.ExceptionEnum.PARAM_ERROR.getCode(),"广告账户为空");
        }
        advAcctMonitorMapper.deleteByIds(ids);
    }


    @Override
    public int add(AddAdvAcctReqVo reqVo) {
        if(StringUtils.isEmpty(reqVo.getAccts())) {
            if (StringUtils.isEmpty(reqVo.getAdvId())) {
                throw new DataServiceException(com.semple.manager.base.vo.enums.ExceptionEnum.PARAM_ERROR.getCode(), "广告账户ID为空");
            }
            if (advAcctMonitorMapper.selectList(new LambdaQueryWrapper<AdvAcctMonitor>().eq(AdvAcctMonitor::getAdvId, reqVo.getAdvId())).size() > 0) {
                throw new DataServiceException(com.semple.manager.base.vo.enums.ExceptionEnum.PARAM_ERROR.getCode(), "广告账户已存在");
            }
            AdvAcctMonitor advAcctMonitor = new AdvAcctMonitor();
            advAcctMonitor.setAdvertiserSubject(reqVo.getAdvertiserSubject());
            String advId = reqVo.getAdvId().replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
            advAcctMonitor.setAdvId(advId);
            advAcctMonitor.setAcctType(reqVo.getAcctType());
            advAcctMonitor.setPlatform(reqVo.getPlatform());
            advAcctMonitor.setAddTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT));
            advAcctMonitor.setAdvChannel(reqVo.getAdvChannel());
            advAcctMonitor.setAdvBusiness(reqVo.getAdvBusiness());
            advAcctMonitor.setAdvMedium(reqVo.getAdvMedium());
            advAcctMonitor.setAdvSupport(reqVo.getAdvSupport());
            advAcctMonitor.setAddType("1");
            advAcctMonitor.setAgentType(reqVo.getAgentType());
            return advAcctMonitorMapper.insert(advAcctMonitor);
        }else{
            List<AdvAcctMonitor> batchInserList = new ArrayList<>();
            List<String> acctList =  Arrays.asList(reqVo.getAccts().trim().split("\n"));
            for(String adv:acctList){
                adv = adv.replaceAll("\\s|\\r|\\n|\\t|\u00A0", "");
                AdvAcctMonitor advAcctMonitor = new AdvAcctMonitor();
                advAcctMonitor.setAdvId(adv);
                advAcctMonitor.setAddTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT));
                advAcctMonitor.setAcctType(DataConstants.ACCT_TYPE_JG);
                advAcctMonitor.setAgentType(DataConstants.AGENT_TYPE_SEMPLE);
                advAcctMonitor.setPlatform(DataConstants.PLATFORM_TYPE_XHS);
                advAcctMonitor.setAddType("1");
                batchInserList.add(advAcctMonitor);
            }
            advAcctMonitorMapper.insert(batchInserList);
            return 1;
        }
    }


    @Override
    public int addXhs(AddXhsAcctsReqVo reqVo) {
        List<AdvAcctMonitor> batchInserList = new ArrayList<>();
        List<String> acctList =  Arrays.asList(reqVo.getAccts().trim().split("\n"));
        for(String adv:acctList){
            AdvAcctMonitor advAcctMonitor = new AdvAcctMonitor();
            advAcctMonitor.setAdvId(adv);
            advAcctMonitor.setAddTime(DateUtils.dateTimeToStr(new Date(), DateUtils.DATETIME_FORMAT));
            if(reqVo.getPlatform().equals(DataConstants.PLATFORM_TYPE_TX)){
                advAcctMonitor.setAcctType(DataConstants.ACCT_TYPE_JG);
            }
            advAcctMonitor.setAgentType(reqVo.getAgentType());
            advAcctMonitor.setPlatform(reqVo.getPlatform());
            advAcctMonitor.setAddType("1");
            batchInserList.add(advAcctMonitor);
        }
        advAcctMonitorMapper.insert(batchInserList);
        return 1;
    }
}
