package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.SettleFile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SettleFileMapper extends BaseMapper<SettleFile> {


    void batchInsert(java.util.List<SettleFile> list);


    Integer deleteBySettleId(String settleId);
}
