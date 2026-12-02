package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.WechatXbotChangeSuccessRecord;
import com.semple.manager.base.vo.resp.XbotChangeSuccessRecordRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.util.List;

@MapperScan
public interface WechatXbotChangeSuccessRecordMapper extends BaseMapper<WechatXbotChangeSuccessRecord> {



    Page<XbotChangeSuccessRecordRespVo>  queryList(Page page, @Param("recordId") Long recordId);




    void batchInsert(@Param("list") List<WechatXbotChangeSuccessRecord> list);

}
