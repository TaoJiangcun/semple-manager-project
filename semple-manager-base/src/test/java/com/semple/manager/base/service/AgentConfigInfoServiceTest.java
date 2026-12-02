package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.AgentConfigInfoService;
import com.semple.manager.base.vo.resp.AgentConfigInfoRespVo;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

/**
 * @ClassName AgentConfigInfoServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/3 10:15
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class AgentConfigInfoServiceTest {


    @Autowired
    private AgentConfigInfoService agentConfigInfoService;


    @Test
    public void getWechatRobotConfigInfo(){
        List<AgentConfigInfoRespVo>  result = agentConfigInfoService.getWechatRobotConfigInfo("172.31.34.2",1);
        System.out.println("result = "+ JsonUtils.toJson(result));
    }
}
