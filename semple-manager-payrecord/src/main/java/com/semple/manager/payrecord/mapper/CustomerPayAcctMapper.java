package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.payrecord.bean.CustomerPayAcct;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName CustomerPayAcct
 * @Description 客户打款账户mapper
 * @Author aofaming
 * @Date 2024/7/26 11:45
 * @Version 1.0
 */
@Repository
public interface CustomerPayAcctMapper extends BaseMapper<CustomerPayAcct> {



   List<CustomerPayAcct> getByNameAndNum(@Param("payAccountName") String payAccountName,@Param("payAccount") String payAccount);
}
