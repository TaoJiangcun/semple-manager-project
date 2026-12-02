package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.payrecord.bean.CustomerPayRecord;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @ClassName CustomerPayRecordMapper
 * @Description 客户打款记录mapper
 * @Author aofaming
 * @Date 2024/8/2 15:56
 * @Version 1.0
 */
@Repository
public interface CustomerPayRecordMapper extends BaseMapper<CustomerPayRecord> {

    /***
     * 查询打款记录
     * @author aofaming
     * @date 2024/8/6 10:28
       * @param paramMap
       * @return CustomerPayRecord
     */
    List<CustomerPayRecord> queryPayRecord(Map<String,Object> paramMap);
}
