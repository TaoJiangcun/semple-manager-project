package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.WechatXbot;
import com.semple.manager.base.vo.resp.QueryWechatXbotRespVo;
import com.semple.manager.base.vo.resp.WechatXbotRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.util.List;

@MapperScan
public interface WechatXbotMapper extends BaseMapper<WechatXbot> {



    Page<QueryWechatXbotRespVo> queryList(Page page,@Param("corporateId") Long corporateId);




    QueryWechatXbotRespVo getWechatXbotConfig(@Param("ip") String ip,@Param("wechatUserId") String wechatUserId,@Param("clientId") Integer clientId);




    QueryWechatXbotRespVo queryById(Long id);



    List<WechatXbotRespVo> queryAll();
}
