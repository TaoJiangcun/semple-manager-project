package com.semple.manager.base.service.ocean.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.PlatformTransferDetaillBean;
import com.semple.manager.base.bean.ocean.TransactionDetail;
import com.semple.manager.base.config.BaseConfig;
import com.semple.manager.base.mapper.ocean.PlatformTransferDetailMapper;
import com.semple.manager.base.service.ocean.PlatformTransferDetailService;
import com.semple.manager.base.vo.req.AddPlatformTransferDetailReqVo;
import com.semple.manager.base.vo.req.PlatformTransferDetaillVo;
import com.semple.manager.utils.util.HttpClientUtils;
import com.semple.manager.utils.util.JsonUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName PlatformTransferDetailServiceImpl
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/17 17:28
 * @Version 1.0
 */
@Service
public class PlatformTransferDetailServiceImpl extends ServiceImpl<PlatformTransferDetailMapper, PlatformTransferDetaillBean>
implements PlatformTransferDetailService {


    @Autowired
    private PlatformTransferDetailMapper platformTransferDetailMapper;

    @Autowired
    private BaseConfig baseConfig;



    @Override
    public int add(AddPlatformTransferDetailReqVo reqVo) {
        PlatformTransferDetaillBean platformTransferDetaillBean = new PlatformTransferDetaillBean();
        platformTransferDetaillBean.setId(reqVo.getId());
        platformTransferDetaillBean.setPlatformTranId(reqVo.getPlatformTranId());
        platformTransferDetaillBean.setReturnPoint(reqVo.getReturnPoint());
        platformTransferDetaillBean.setReturnPointType(reqVo.getReturnPointType());
        platformTransferDetaillBean.setPostReturnAmount(reqVo.getPostReturnAmount());
        platformTransferDetaillBean.setPreReturnAmount(reqVo.getPreReturnAmount());
        platformTransferDetaillBean.setReserveFundId(reqVo.getReserveFundId());
        platformTransferDetaillBean.setStatus("1");
        return platformTransferDetailMapper.add(platformTransferDetaillBean);
    }

    @Override
    public void batchInsert(List<AddPlatformTransferDetailReqVo> list) {
        List<PlatformTransferDetaillBean> beanList = new ArrayList<>();
        for(AddPlatformTransferDetailReqVo reqVo:list){
            PlatformTransferDetaillBean platformTransferDetaillBean = new PlatformTransferDetaillBean();
            platformTransferDetaillBean.setId(reqVo.getId());
            platformTransferDetaillBean.setPlatformTranId(reqVo.getPlatformTranId());
            platformTransferDetaillBean.setReturnPoint(reqVo.getReturnPoint());
            platformTransferDetaillBean.setReturnPointType(reqVo.getReturnPointType());
            platformTransferDetaillBean.setPostReturnAmount(reqVo.getPostReturnAmount());
            platformTransferDetaillBean.setPreReturnAmount(reqVo.getPreReturnAmount());
            platformTransferDetaillBean.setReserveFundId(reqVo.getReserveFundId());
            platformTransferDetaillBean.setStatus("1");
            platformTransferDetaillBean.setTranOutId(reqVo.getTranOutId());
            beanList.add(platformTransferDetaillBean);
        }
        platformTransferDetailMapper.batchInsert(beanList);
    }

    @Override
    public void platformTransferDetailSendData() {
        try {
            LocalDateTime now = LocalDateTime.now();

            LocalDateTime yesterday = now.minusDays(1);
            DateTimeFormatter startFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd 00:00:00");
            String startDate = yesterday.format(startFormatter);
            String endDate = now.format(startFormatter);
            Integer count = platformTransferDetailMapper.selectCount(startDate, endDate);
            Integer row = 0;
            for (int i = 0; i < count; i += 10) {
                if(i+10 > count) {
                    row = count - i;
                } else {
                    row = 10;
                }
                List<TransactionDetail> transactionDetail = platformTransferDetailMapper.sendData(startDate, endDate, i, row);
                 System.out.println(transactionDetail);
                Map<String, Object> paramJson = new HashMap<String, Object>();
                paramJson.put("TransactionDetail", transactionDetail);
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + "09abfe69552");


                String data = JsonUtils.toJson(paramJson);


                String result = null;
                result = HttpClientUtils.doPost(baseConfig.platformTransferDetailData, data, headers);

                JSONObject jsonObject = new JSONObject(result);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void platformTransferDetailReceive(List<PlatformTransferDetaillVo> platformTransferDetaillVos) {
        platformTransferDetailMapper.insertList(platformTransferDetaillVos);
    }

}
