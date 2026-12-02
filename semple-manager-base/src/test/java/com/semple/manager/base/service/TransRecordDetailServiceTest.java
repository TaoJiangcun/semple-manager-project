package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.TransRecordDetailService;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

/**
 * @ClassName TransRecordDetailServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/5 12:42
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class TransRecordDetailServiceTest {

    @Autowired
    private TransRecordDetailService transRecordDetailService;


    @Test
    public void getRebate(){


        List<GetTransRecordRebateRespVo> list = transRecordDetailService.getRebate("1831527581872001026");

        System.out.println("result : "+ JsonUtils.toJson(list));
    }
}
