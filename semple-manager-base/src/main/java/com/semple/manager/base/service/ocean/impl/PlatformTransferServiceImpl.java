package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.PlatformTransferBean;
import com.semple.manager.base.bean.ocean.Transaction;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.mapper.ocean.PlatformTransferMapper;
import com.semple.manager.base.service.ocean.PlatformTransferService;
import com.semple.manager.base.vo.req.AddPlatformTransferReqVo;
import com.semple.manager.base.vo.req.PlatformTransferVo;
import com.semple.manager.base.vo.req.UpdatePlatformTransferReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QeuryRechargeRecordRespVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


/**
 * @ClassName PlatformTransferServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 15:50
 * @Version 1.0
 */
@Service
public class PlatformTransferServiceImpl extends ServiceImpl<PlatformTransferMapper, PlatformTransferBean> implements PlatformTransferService {


    @Autowired
    private PlatformTransferMapper platformTransferMapper;


    @Autowired
    private BaseConfig baseConfig;

    @Override
    public int add(AddPlatformTransferReqVo reqVo) {
        PlatformTransferBean platformTransferBean = new PlatformTransferBean();
        platformTransferBean.setId(reqVo.getId());
        platformTransferBean.setTranId(reqVo.getTranId());
        platformTransferBean.setAdvertiserId(reqVo.getAdvertiserId());
        platformTransferBean.setAgent(reqVo.getAgent());
        platformTransferBean.setMediumId(reqVo.getMediumId());
        platformTransferBean.setMediumName(reqVo.getMediumName());
        platformTransferBean.setPostReturnAmount(reqVo.getPostReturnAmount());
        platformTransferBean.setPreReturnAmount(reqVo.getPreReturnAmount());
        platformTransferBean.setSystemTag(reqVo.getSystemTag());
        platformTransferBean.setTranVoucher(reqVo.getTranVoucher());
        platformTransferBean.setTranType(reqVo.getTranType());
        platformTransferBean.setTranStatus(reqVo.getTranStatus());
        platformTransferBean.setCustId(reqVo.getCustId());
        platformTransferBean.setReason(reqVo.getReason());
        platformTransferBean.setReserveFund(reqVo.getReserveFund());
        platformTransferBean.setIndustryClass(reqVo.getIndustryClass());
        platformTransferBean.setPhone(reqVo.getPhone());
        platformTransferBean.setStatus("1");
        platformTransferBean.setPlatformId(reqVo.getPlatformId());
        platformTransferBean.setAgentId(reqVo.getAgentId());
        platformTransferBean.setAccountClassId(reqVo.getAccountClassId());
        platformTransferBean.setIndustryClassId(reqVo.getIndustryClassId());
        return platformTransferMapper.add(platformTransferBean);
    }

    @Override
    public void batchInsert(List<AddPlatformTransferReqVo> list) {
        List<PlatformTransferBean> platFormList = new ArrayList<>();
        for (AddPlatformTransferReqVo reqVo : list) {
            PlatformTransferBean platformTransferBean = new PlatformTransferBean();
            platformTransferBean.setId(reqVo.getId());
            platformTransferBean.setTranId(reqVo.getTranId());
            platformTransferBean.setAdvertiserId(reqVo.getAdvertiserId());
            platformTransferBean.setTranStatus(reqVo.getTranStatus());
            platformTransferBean.setPreReturnAmount(reqVo.getPreReturnAmount());
            platformTransferBean.setPostReturnAmount(reqVo.getPostReturnAmount());
            platformTransferBean.setIndustryClass(reqVo.getIndustryClass());
            platformTransferBean.setPlatform(reqVo.getPlatform());
            platformTransferBean.setReserveFund(reqVo.getReserveFund());
            platformTransferBean.setMediumId(reqVo.getMediumId());
            platformTransferBean.setMediumName(reqVo.getMediumName());
            platformTransferBean.setCustId(reqVo.getCustId());
            platformTransferBean.setSystemTag(reqVo.getSystemTag());
            platformTransferBean.setReturnPoint(reqVo.getReturnPoint());
            platformTransferBean.setReason(reqVo.getReason());
            platformTransferBean.setTranTime(reqVo.getTranTime());
            platformTransferBean.setAgent(reqVo.getAgent());
            platformTransferBean.setIndustryClass(reqVo.getIndustryClass());
            platformTransferBean.setPhone(reqVo.getPhone());
            platformTransferBean.setAccountClass(reqVo.getAccountClass());
            platformTransferBean.setReturnPointType(reqVo.getReturnPointType());
            platformTransferBean.setStatus("1");
            platformTransferBean.setTranType(reqVo.getTranType());
            platformTransferBean.setAdvertiserName(reqVo.getAdvertiserName());
            platformTransferBean.setPlatformId(reqVo.getPlatformId());
            platformTransferBean.setAgentId(reqVo.getAgentId());
            platformTransferBean.setAccountClassId(reqVo.getAccountClassId());
            platformTransferBean.setIndustryClass(reqVo.getIndustryClassId());
            platFormList.add(platformTransferBean);
        }
        platformTransferMapper.batchInsert(platFormList);
    }

    @Override
    public void batchUpdate(List<UpdatePlatformTransferReqVo> list) {
        for (UpdatePlatformTransferReqVo reqVo : list) {
            PlatformTransferBean platformTransferBean = new PlatformTransferBean();
            platformTransferBean.setTranStatus(reqVo.getTranStatus());
            platformTransferBean.setTranVoucher(reqVo.getTranVoucher());
            platformTransferBean.setTranId(reqVo.getTranId());
            platformTransferBean.setReason(reqVo.getReason());
            platformTransferBean.setId(reqVo.getId());
            platformTransferBean.setReturnPointType(reqVo.getReturnPointType());
            platformTransferMapper.updatePlatformTransfer(platformTransferBean);
        }
    }

    @Override
    public void platformSendData() {
        try {
            LocalDateTime now = LocalDateTime.now();

            LocalDateTime yesterday = now.minusDays(1);
            DateTimeFormatter startFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd 00:00:00");
            String startDate = yesterday.format(startFormatter);
            String endDate = now.format(startFormatter);
            Integer count = platformTransferMapper.selectCount(startDate, endDate);
            Integer row = 0;
            for (int i = 0; i < count; i += 10) {
                if(i+10 > count) {
                    row = count - i;
                } else {
                    row = 10;
                }
                List<Transaction> transaction = platformTransferMapper.sendData(startDate, endDate, i, row);
                UUID uuid = UUID.randomUUID();
                System.out.println(transaction);
                Map<String, Object> paramJson = new HashMap<String, Object>();
                paramJson.put("Transaction", transaction);
                paramJson.put("UrlId", uuid.toString());
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + "09abfe69552");


                String data = JsonUtils.toJson(paramJson);


                String result = null;
                result = HttpClientUtils.doPost(baseConfig.platformTransfer, data, headers);

                JSONObject jsonObject = new JSONObject(result);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public QeuryRechargeRecordRespVo queryRecharegeRecord(String id) {
        PlatformTransferBean platformTransferBean = platformTransferMapper.queryRecharegeRecord(id);
        if(platformTransferBean!=null){
            QeuryRechargeRecordRespVo respVo = new QeuryRechargeRecordRespVo();
            respVo.setAdvertiserId(platformTransferBean.getAdvertiserId());
            respVo.setAgent(platformTransferBean.getAgent());
            respVo.setCustId(platformTransferBean.getCustId());
            respVo.setIndustryClass(platformTransferBean.getIndustryClass());
            respVo.setMediumId(platformTransferBean.getMediumId());
            respVo.setMediumName(platformTransferBean.getMediumName());
            respVo.setPlatform(platformTransferBean.getPlatform());
            respVo.setPostReturnAmount(platformTransferBean.getPostReturnAmount());
            respVo.setPreReturnAmount(platformTransferBean.getPreReturnAmount());
            respVo.setReserveFund(platformTransferBean.getReserveFund());
            respVo.setTranTime(platformTransferBean.getTranTime());
            respVo.setTranType(platformTransferBean.getTranType());
            respVo.setReturnPoint(platformTransferBean.getReturnPoint());
            respVo.setReturnPointType(platformTransferBean.getReturnPointType());
            respVo.setSystemTag(platformTransferBean.getSystemTag());
            respVo.setTranVoucher(platformTransferBean.getTranVoucher());
            respVo.setTranStatus(platformTransferBean.getTranStatus());
            respVo.setPhone(platformTransferBean.getPhone());
            respVo.setAccountClass(platformTransferBean.getAccountClass());
            respVo.setAdvertiserName(platformTransferBean.getAdvertiserName());
            respVo.setPlatformId(platformTransferBean.getPlatformId());
            respVo.setAccountClassId(platformTransferBean.getAccountClassId());
            respVo.setAgentId(platformTransferBean.getAgentId());
            respVo.setIndustryClassId(platformTransferBean.getIndustryClassId());
            return respVo;
        }
        return null;
    }

    @Override
    public void platformReceiveData(List<PlatformTransferVo> platformTransferVos) {
        platformTransferMapper.insertList(platformTransferVos);
    }

    @Override
    public List<GetAdvRechargeRespVo> queryAdvRechagreList(String advertiserId) {
        return platformTransferMapper.queryByAdvId(advertiserId);
    }

    @Override
    public void updateState(String id,String reason, String tranStatus) {
        PlatformTransferBean platformTransferBean = new PlatformTransferBean();
        platformTransferBean.setTranStatus(tranStatus);
        platformTransferBean.setId(id);
        platformTransferBean.setReason(reason);
        platformTransferMapper.updatePlatformTransfer(platformTransferBean);
    }

    @Override
    public BigDecimal queryRechargeTotalAmount(String reserveFund) {
        return platformTransferMapper.queryRechargeTotalAmount(reserveFund);
    }
}