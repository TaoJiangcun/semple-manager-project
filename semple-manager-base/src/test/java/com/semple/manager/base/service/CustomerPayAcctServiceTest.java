package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.CustomerPayAcctService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName CustomerPayAcctServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/29 17:04
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class CustomerPayAcctServiceTest {


    @Autowired
    private CustomerPayAcctService customerPayAcctService;


    @Test
    public void add(){

    }
}
