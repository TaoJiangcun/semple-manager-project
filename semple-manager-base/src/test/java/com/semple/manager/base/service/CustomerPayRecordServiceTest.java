package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.CustomerPayRecordService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName CustomerPayRecordServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/2 19:01
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class CustomerPayRecordServiceTest {


    @Autowired
    private CustomerPayRecordService customerPayRecordService;

    @Test
    public void queryList(){
//        QueryCustPayRecordListReqVo reqVo = new QueryCustPayRecordListReqVo();
//        reqVo.setPageIndex(1);
//        reqVo.setPageSize(5);
//        reqVo.setApprovalStatus("3");
//        Page<QueryCustPayRecordListRespVo> resultList= customerPayRecordService.queryList(reqVo);

//        System.out.println(JsonUtils.toJson(resultList));
    }
}
