package com.semple.manager.payrecord.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.payrecord.bean.xhs.XhsCustomerInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/3/12 17:42
 * @description: 客户信息mapper
 */
@Mapper
public interface XhsCustomerInfoMapper extends BaseMapper<XhsCustomerInfo> {

    /**
     * 根据收款账户，收款账号，代理商 查询客户
     * @param paramMap
     * @return
     */
    List<XhsCustomerInfo> queryCust(Map<String, Object> paramMap);
}
