package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.TransferCapitalBean;
import com.semple.manager.base.bean.ocean.TransferTotalBean;
import com.semple.manager.base.bean.ocean.TransferTransaBean;
import com.semple.manager.base.mapper.ocean.TransferCapitalMapper;
import com.semple.manager.base.mapper.ocean.TransferTotalMapper;
import com.semple.manager.base.mapper.ocean.TransferTransaMapper;
import com.semple.manager.base.service.ocean.TransferTotalService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.GetTransferCapitalRespVo;
import com.semple.manager.base.vo.resp.GetTransferTotalRespVo;
import com.semple.manager.base.vo.resp.GetTransferTransaRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName TransferTotalServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 15:49
 * @Version 1.0
 */
@Service
public class TransferTotalServiceImpl extends ServiceImpl<TransferTotalMapper, TransferTotalBean> implements TransferTotalService {


    @Autowired
    private TransferTotalMapper transferTotalMapper;

    @Autowired
    private TransferTransaMapper transferTransaMapper;

    @Autowired
    private TransferCapitalMapper transferCapitalMapper;


    @Override
    public int add(AddTransferTotalReqVo reqVo) {
        TransferTotalBean  bean = new TransferTotalBean();
        bean.setAgentId(reqVo.getAgentId());
        bean.setAmount(reqVo.getAmount());
        bean.setBizRequestNo(reqVo.getBizRequestNo());
        bean.setTransferSerial(reqVo.getTransferSerial());
        bean.setStatus("1");
        bean.setUserId(reqVo.getUserId());
        bean.setAgent(reqVo.getAgent());
        bean.setAccountType(reqVo.getAccountType());
        transferTotalMapper.addTransferTotal(bean);
        List<AddTransferTransaReqVo> transferTransaVoList  = reqVo.getCapitalList();
        for(AddTransferTransaReqVo  addTransferTransaReqVo:transferTransaVoList){
            TransferTransaBean transferTransaBean = new TransferTransaBean();
            transferTransaBean.setTranOutAccountId(addTransferTransaReqVo.getTranOutAccountId());
            transferTransaBean.setTranInAccountId(addTransferTransaReqVo.getTranInAccountId());
            transferTransaBean.setStatus("1");
            transferTransaBean.setAmount(addTransferTransaReqVo.getAmount());
            transferTransaBean.setTransTotalId(bean.getId());
            transferTransaMapper.addTransferTransa(transferTransaBean);
            if(addTransferTransaReqVo.getCreditGeneral()!=null){
                TransferCapitalBean  transferCapitalBean = new TransferCapitalBean();
                transferCapitalBean.setCapitalType("CREDIT_GENERAL");
                transferCapitalBean.setAmount(addTransferTransaReqVo.getCreditGeneral());
                transferCapitalBean.setStatus("1");
                transferCapitalBean.setTransId(transferTransaBean.getId());
                transferCapitalMapper.addTransferCapital(transferCapitalBean);
            }
            if(addTransferTransaReqVo.getPrepayGeneral()!=null){
                TransferCapitalBean  transferCapitalBean = new TransferCapitalBean();
                transferCapitalBean.setCapitalType("PREPAY_GENERAL");
                transferCapitalBean.setAmount(addTransferTransaReqVo.getPrepayGeneral());
                transferCapitalBean.setStatus("1");
                transferCapitalBean.setTransId(transferTransaBean.getId());
                transferCapitalMapper.addTransferCapital(transferCapitalBean);
            }
        }
        return 0;
    }

    @Override
    public int updateTransferStatus(UpdateTransferTotalStatusReqVo reqVo) {
        TransferTotalBean  bean = new TransferTotalBean();
        bean.setTransferSerial(reqVo.getTransferSerial());
        bean.setTransferStatus(reqVo.getTransferStatus());
        bean.setTransferCreateDatetime(reqVo.getTransferCreateDatetime());
        bean.setTransferFinishTime(reqVo.getTransferFinishTime());
        transferTotalMapper.updateByTransferSerial(bean);
        List<UpdateTransferTransaStatusReqVo> transaStatusList = reqVo.getUpdateTransaStatusList();
        for(UpdateTransferTransaStatusReqVo  transaStatusReqVo : transaStatusList){
            TransferTransaBean transferTransaBean = new TransferTransaBean();
            transferTransaBean.setTransferStatus(transaStatusReqVo.getTransferStatus());
            transferTransaBean.setTranInAccountId(transaStatusReqVo.getTranInAccountId());
            transferTransaBean.setTranOutAccountId(transaStatusReqVo.getTranOutAccountId());
            transferTransaBean.setTransTotalId(transaStatusReqVo.getTransTotalId());
            transferTransaMapper.updateByTransTotalId(transferTransaBean);
            List<UpdateTransferCapitaStatusReqVo> capitaStatusReqVoList = transaStatusReqVo.getUpdateCapitalStatusList();
            for(UpdateTransferCapitaStatusReqVo capitaStatus: capitaStatusReqVoList){
                TransferCapitalBean  capitalBean = new TransferCapitalBean();
                capitalBean.setTransferStatus(capitaStatus.getTransferStatus());
                capitalBean.setFailReason(capitaStatus.getFailReason());
                capitalBean.setTransId(capitaStatus.getTransId());
                capitalBean.setCapitalType(capitaStatus.getCapitalType());
                transferCapitalMapper.updateTransferCapitalStatus(capitalBean);
            }
        }
        return 1;
    }

    @Override
    public List<GetTransferTotalRespVo> getNoTransferOrTransferIng(String agent,String accountType) {
        Map<String,String> paramMap = new HashMap<>();
        paramMap.put("agent",agent);
        paramMap.put("accountType",accountType);
        List<TransferTotalBean>  totalList=  transferTotalMapper.getNoTransferOrTransferIng(paramMap);
        List<GetTransferTotalRespVo>  totalRespVoList = new ArrayList<>();
        for(TransferTotalBean totalBean : totalList){
            GetTransferTotalRespVo  getTransferTotalRespVo = new GetTransferTotalRespVo();
            getTransferTotalRespVo.setAgentId(totalBean.getAgentId());
            getTransferTotalRespVo.setAmount(totalBean.getAmount());
            getTransferTotalRespVo.setBizRequestNo(totalBean.getBizRequestNo());
            getTransferTotalRespVo.setTransferSerial(totalBean.getTransferSerial());
            getTransferTotalRespVo.setId(totalBean.getId());
            getTransferTotalRespVo.setTransferStatus(totalBean.getTransferStatus());
            getTransferTotalRespVo.setUserId(totalBean.getUserId());
            getTransferTotalRespVo.setAgent(totalBean.getAgent());
            getTransferTotalRespVo.setAccountType(totalBean.getAccountType());
            getTransferTotalRespVo.setTransferRedisKey(totalBean.getTransferRedisKey());
            List<TransferTransaBean> transaList  = transferTransaMapper.getTransferTransa(totalBean.getId());
            List<GetTransferTransaRespVo> transaRespList = new ArrayList<>();
            for(TransferTransaBean transaBean : transaList){
                GetTransferTransaRespVo getTransferTransaRespVo= new GetTransferTransaRespVo();
                getTransferTransaRespVo.setAmount(transaBean.getAmount());
                getTransferTransaRespVo.setTranInAccountId(transaBean.getTranInAccountId());
                getTransferTransaRespVo.setTranOutAccountId(transaBean.getTranOutAccountId());
                getTransferTransaRespVo.setId(transaBean.getId());
                getTransferTransaRespVo.setTransferStatus(transaBean.getTransferStatus());
                transaRespList.add(getTransferTransaRespVo);
                List<TransferCapitalBean>  capitalList = transferCapitalMapper.getTransferCapital(transaBean.getId());
                List<GetTransferCapitalRespVo>  capitalRespVoList = new ArrayList<>();
                for(TransferCapitalBean capitalBean: capitalList){
                    GetTransferCapitalRespVo capitalRespVo = new GetTransferCapitalRespVo();
                    capitalRespVo.setAmount(capitalBean.getAmount());
                    capitalRespVo.setCapitalType(capitalBean.getCapitalType());
                    capitalRespVo.setId(capitalBean.getId());
                    capitalRespVo.setTransferStatus(capitalBean.getTransferStatus());
                    capitalRespVoList.add(capitalRespVo);
                }
                getTransferTransaRespVo.setCapitalList(capitalRespVoList);
            }
            getTransferTotalRespVo.setTransaList(transaRespList);
            totalRespVoList.add(getTransferTotalRespVo);
        }
        return totalRespVoList;
    }
}
