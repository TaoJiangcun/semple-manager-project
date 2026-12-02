package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.SettleAdvInfo;
import com.semple.manager.base.vo.resp.SettleAdvInfoRespVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface SettleAdvInfoMapper extends BaseMapper<SettleAdvInfo> {


    void batchInsert(List<SettleAdvInfo> list);



    void batchUpdate(List<SettleAdvInfo> list);



    List<SettleAdvInfoRespVo> queryList(String id);



    Integer deleteBySettleId(String settleId);


    Integer deleteById(String id);

}
