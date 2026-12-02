package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.RebateInfoService;
import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName RebateInfoServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/3 11:08
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class RebateInfoServiceTest {


    @Autowired
    private RebateInfoService rebateInfoService;

    @Test
    public void queryRebateInfo(){
        QueryRebateInfoReqVo queryRebateInfoReqVo = new QueryRebateInfoReqVo();
        queryRebateInfoReqVo.setCustId("1827235424877133826");
        queryRebateInfoReqVo.setAgentId(6L);
        queryRebateInfoReqVo.setAcctTypeId(34L);
        queryRebateInfoReqVo.setSystemTagId(3L);
        queryRebateInfoReqVo.setFirstIndustryId(76L);
        queryRebateInfoReqVo.setSecondIndustryId(243L);

//        GetRebateInfoRespVo respVO =rebateInfoService.queryRebateInfo(queryRebateInfoReqVo);
//
//        System.out.println("result ="+ JsonUtils.toJson(respVO));
    }
}
