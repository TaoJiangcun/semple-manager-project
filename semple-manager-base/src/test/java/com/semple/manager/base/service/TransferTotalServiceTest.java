package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.TransferTotalService;
import com.semple.manager.base.vo.req.AddTransferTotalReqVo;
import com.semple.manager.base.vo.req.AddTransferTransaReqVo;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName TransferTotalServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 17:16
 * @Version 1.0
 */

@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class TransferTotalServiceTest {

    @Autowired
    private TransferTotalService transferTotalService;


    @Test
    public void add(){

        AddTransferTotalReqVo addTransferTotalReqVo=new AddTransferTotalReqVo();
        addTransferTotalReqVo.setAgentId(221232L);
        addTransferTotalReqVo.setAmount(new BigDecimal(334));
        addTransferTotalReqVo.setBizRequestNo("sdsdfasdfsdf");
        addTransferTotalReqVo.setTransferCreateDatetime("2012-02-02");
        addTransferTotalReqVo.setTransferFinishtime("2012-02-02");
        addTransferTotalReqVo.setTransferSerial("wew4rwewqw");


        List<AddTransferTransaReqVo> capitalList = new ArrayList<>();
        AddTransferTransaReqVo addTransferTransaReqVo = new AddTransferTransaReqVo();

        addTransferTransaReqVo.setTranOutAccountId(123L);
        addTransferTransaReqVo.setTranInAccountId(111L);
        addTransferTransaReqVo.setAmount(new BigDecimal(3343));
        addTransferTransaReqVo.setCreditGeneral(new BigDecimal(123));
        addTransferTransaReqVo.setPrepayGeneral(new BigDecimal(23));


        AddTransferTransaReqVo addTransferTransaReqVo1 = new AddTransferTransaReqVo();

        addTransferTransaReqVo1.setTranOutAccountId(125656L);
        addTransferTransaReqVo1.setTranInAccountId(11677L);
        addTransferTransaReqVo1.setAmount(new BigDecimal(334673));
        addTransferTransaReqVo1.setCreditGeneral(new BigDecimal(7823));
        addTransferTransaReqVo1.setPrepayGeneral(new BigDecimal(2663));
        capitalList.add(addTransferTransaReqVo);
        capitalList.add(addTransferTransaReqVo1);
        addTransferTotalReqVo.setCapitalList(capitalList);
        transferTotalService.add(addTransferTotalReqVo);
    }
}
