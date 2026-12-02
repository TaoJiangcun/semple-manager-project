package com.semple.manager.base.service;

import com.semple.manager.base.SempleManagerBaseApplication;
import com.semple.manager.base.service.ocean.SysMenuService;
import com.semple.manager.base.vo.resp.GetMenuTreeRespVo;
import com.semple.manager.utils.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName SysMenuServiceTest
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/30 17:13
 * @Version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = SempleManagerBaseApplication.class)
@Slf4j
public class SysMenuServiceTest {


    @Autowired
    private SysMenuService sysMenuService;

    @Test
    public void getMenuTrees(){
        List<GetMenuTreeRespVo> list = sysMenuService.getMenuTrees();
        List<Long> idList = new ArrayList<>();
        addList(list,idList);
        System.out.println("idList:"+ JsonUtils.toJson(idList));
    }


    public void addList(List<GetMenuTreeRespVo> list,List<Long> idList){
        if(!CollectionUtils.isEmpty(list)) {
            for (GetMenuTreeRespVo vo : list) {
                idList.add(vo.getMenuId());
                addList(vo.getChildren(),idList);
            }
        }
    }
}
