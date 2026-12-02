package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.TransferTransaService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName TransferTransaServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 17:36
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class TransferTransaServiceTest {


    @Autowired
    private TransferTransaService transferTransaService;


    @Test
    public void add(){
//        AddTransferTransaReqVo addTransferTransaReqVo = new AddTransferTransaReqVo();
//        addTransferTransaReqVo.setAmount(new BigDecimal(32));
//        addTransferTransaReqVo.setTranInAccountId(2323L);
//        addTransferTransaReqVo.setTranOutAccountId(43434L);
//        addTransferTransaReqVo.setTransferStatus("wewerwew");
//        addTransferTransaReqVo.setTransTotalId(2323L);
//        transferTransaService.add(addTransferTransaReqVo);
    }

}
