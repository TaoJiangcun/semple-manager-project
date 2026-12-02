package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.ApplyAdvertiser;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName ApplyAdvertiserMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/24 15:06
 * @Version 1.0
 */
@Repository
public interface ApplyAdvertiserMapper extends BaseMapper<ApplyAdvertiser> {


    /***
     * 批量插入开户申请广告账户关联表
     * @author aofaming
     * @date 2024/8/24 15:48
       * @param list 
       
     */
    void batchInsert(List<ApplyAdvertiser> list);
}
