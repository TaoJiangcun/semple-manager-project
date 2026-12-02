package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.OneStopAuthAcct;
import com.semple.manager.data.vo.resp.OneStopAuthAcctRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface OneStopAuthAcctMapper extends BaseMapper<OneStopAuthAcct> {



    Page<OneStopAuthAcctRespVo> queryList(Page page,@Param("platform") String  platform);


    List<String> queryAll(@Param("platform") String platform);


    int deleteById(Long id);
}
