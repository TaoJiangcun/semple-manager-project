package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.AdvertiserAcctTransferRecord;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AdvertiserAcctTransferRecordMapper extends BaseMapper<AdvertiserAcctTransferRecord> {


    void batchInsert(List<AdvertiserAcctTransferRecord> list);
}
