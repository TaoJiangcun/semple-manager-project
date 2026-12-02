package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.PlatformTransferService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName PlatformTransferServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 16:45
 * @Version 1.0
 */

@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class PlatformTransferServiceTest {

    @Autowired
    private PlatformTransferService platformTransferService;


    @Test
    public void add(){
//        AddPlatformTransferReqVo addPlatformTransferReqVo = new AddPlatformTransferReqVo();
//        addPlatformTransferReqVo.setAdvertiserId(232323324L);
//        addPlatformTransferReqVo.setCustId("23");
//        addPlatformTransferReqVo.setPlatform("巨量引擎");
//        addPlatformTransferReqVo.setTranTime("2023-05-11");
//        addPlatformTransferReqVo.setTranType("");
//        addPlatformTransferReqVo.setAgent("武汉星裴");
//        addPlatformTransferReqVo.setSystemTag("xisdsd");
//        addPlatformTransferReqVo.setTranOutId("dw");
//        addPlatformTransferReqVo.setReturnPoint(new BigDecimal(3.2));
//        addPlatformTransferReqVo.setTranStatus("token失效");
//        addPlatformTransferReqVo.setReserveFund("备款1");
//        platformTransferService.add(addPlatformTransferReqVo);
    }

    @Test
    public void batchInsert(){
//        AddPlatformTransferReqVo addPlatformTransferReqVo = new AddPlatformTransferReqVo();
//
//        addPlatformTransferReqVo.setAdvertiserId(232323324L);
//        addPlatformTransferReqVo.setCustId("dsd");
//        addPlatformTransferReqVo.setPlatform("小红书");
//        addPlatformTransferReqVo.setTranTime("2024-08-06");
//        addPlatformTransferReqVo.setTranType("sd");
//        addPlatformTransferReqVo.setAgent("武汉优嘉泽");
//        addPlatformTransferReqVo.setSystemTag("sdsd");
//        addPlatformTransferReqVo.setTranOutId("dw");
//        addPlatformTransferReqVo.setReturnPoint(new BigDecimal( 434.5));
//        addPlatformTransferReqVo.setTranStatus("wewrwe");
//        addPlatformTransferReqVo.setReserveFund("bisese");
//
//
//        AddPlatformTransferReqVo addPlatformReqVo = new AddPlatformTransferReqVo();
//        addPlatformReqVo.setAdvertiserId(232323324L);
//        addPlatformReqVo.setCustId("2323");
//        addPlatformReqVo.setPlatform("小红书");
//        addPlatformReqVo.setTranTime("2024-08-06");
//        addPlatformReqVo.setTranType("sd");
//        addPlatformReqVo.setAgent("武汉优嘉泽");
//        addPlatformReqVo.setSystemTag("sdsd");
//        addPlatformReqVo.setTranOutId("dw");
//        addPlatformReqVo.setReturnPoint(new BigDecimal(434.5));
//        addPlatformReqVo.setTranStatus("wewrwe");
//        addPlatformReqVo.setReserveFund("bisese");
//
//        List<AddPlatformTransferReqVo> list = new ArrayList<>();
//        list.add(addPlatformTransferReqVo);
//
//        list.add(addPlatformReqVo);
//        platformTransferService.batchInsert(list);
    }

}
