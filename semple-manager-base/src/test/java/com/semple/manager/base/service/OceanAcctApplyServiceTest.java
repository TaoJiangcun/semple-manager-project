package com.semple.manager.base.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.bean.ocean.OceanAcctApply;
import com.semple.manager.base.service.ocean.OceanAcctApplyService;
import com.semple.manager.base.vo.req.AddOceanAcctApplyReqVo;
import com.semple.manager.base.vo.req.QueryOceanAcctApplyReqVo;
import com.semple.manager.base.vo.resp.QueryOceanAcctApplyRespVo;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @ClassName OceanAcctApplyServiceTest
 * @Description 巨量开户申请service 测试类
 * @Author aofaming
 * @Date 2024/6/28 15:50
 * @Version 1.0
 */


@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class OceanAcctApplyServiceTest {


    @Autowired
    private OceanAcctApplyService oceanAcctApplyService;


    @Test
    public void add(){
        AddOceanAcctApplyReqVo addOceanAcctApplyReqVo = new AddOceanAcctApplyReqVo();
//        addOceanAcctApplyReqVo.setAcctTypeCode("003");
//        addOceanAcctApplyReqVo.setAgentCode("32323");
        addOceanAcctApplyReqVo.setMediumId("sserew");
        addOceanAcctApplyReqVo.setRemark("sdsdf");
//        addOceanAcctApplyReqVo.setSystemTagCode("sdewwr");
        addOceanAcctApplyReqVo.setCustId("serw3w");
        oceanAcctApplyService.add(addOceanAcctApplyReqVo);
    }

    @Test
    public void updateOceanAcctApply(){

        OceanAcctApply oceanAcctApply=new OceanAcctApply();

        oceanAcctApply.setId(1L);

        oceanAcctApply.setCustId("yyyyyyyyy");

        oceanAcctApplyService.updateOceanAcctApply(oceanAcctApply);
    }


    @Test
    public void deleteById(){
        oceanAcctApplyService.deleteById(1L);
    }

    @Test
    public void queryList(){
        QueryOceanAcctApplyReqVo  reqVo = new QueryOceanAcctApplyReqVo();
        reqVo.setPageIndex(3);
        reqVo.setPageSize(2);
        Page<QueryOceanAcctApplyRespVo> result = oceanAcctApplyService.queryList(reqVo);
        System.out.println("result = "+ JsonUtils.toJson(result));
    }
}
