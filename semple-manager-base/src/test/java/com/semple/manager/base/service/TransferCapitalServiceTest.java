package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.TransferCapitalService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName TransferCapitalServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 12:53
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class TransferCapitalServiceTest {


    @Autowired
    private TransferCapitalService transferCapitalService;


    @Test
    public void addTransferCapital(){

//        AddTransferCapitalReqVo addTransferCapitalReqVo = new AddTransferCapitalReqVo();
//
//        addTransferCapitalReqVo.setAmount(new BigDecimal(300));
//        addTransferCapitalReqVo.setCapitalType("wewe");
//        addTransferCapitalReqVo.setFailReason("sdsd");
//        addTransferCapitalReqVo.setTransId(1L);
//        transferCapitalService.addTransferCapital(addTransferCapitalReqVo);
    }
}
