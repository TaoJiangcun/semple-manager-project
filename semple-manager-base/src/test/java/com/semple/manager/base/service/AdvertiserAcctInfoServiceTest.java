package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.AdvertiserAcctInfoService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName AdvertiserAcctInfoServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/28 17:04
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class AdvertiserAcctInfoServiceTest {


    @Autowired
    private AdvertiserAcctInfoService advertiserAcctInfoService;


    @Test
    public void addAdvAcct(){
//        AdvertiserAcctInfo advertiserAcctInfo = new AdvertiserAcctInfo();
////        advertiserAcctInfo.setAcctTypeCode("sdewe");
////        advertiserAcctInfo.setAdvertiserName("优嘉泽");
////        advertiserAcctInfo.setAgentCode("sdsdf");
////        advertiserAcctInfo.setPrimaryClassCode("sdsds");
////        advertiserAcctInfoService.addAdvAcct(advertiserAcctInfo);
    }

    @Test
    public void queryAllAdv(){
//        List<QueryAllAdvAcctReqVo> list = advertiserAcctInfoService.queryAllAdv();
//        System.out.println(JsonUtils.toJson(list));
    }


}
