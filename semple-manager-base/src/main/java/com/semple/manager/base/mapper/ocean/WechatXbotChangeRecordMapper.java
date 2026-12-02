package com.semple.manager.base.mapper.ocean;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.WechatXbotChangeRecord;
import com.semple.manager.base.vo.resp.XbotChangeRecordRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

@MapperScan
public interface WechatXbotChangeRecordMapper extends BaseMapper<WechatXbotChangeRecord> {



    Page<XbotChangeRecordRespVo> queryList(Page page,@Param("xbotId") Long xbotId);



    WechatXbotChangeRecord queryLatestRecord(@Param("xbotId") Long xbotId);

}
