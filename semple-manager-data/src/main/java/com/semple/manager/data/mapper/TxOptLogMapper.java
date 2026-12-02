package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.data.bean.TxOptLog;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @ClassName PlanOptLogMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/12/4 17:06
 * @Version 1.0
 */
@Repository
public interface TxOptLogMapper extends BaseMapper<TxOptLog> {


    /***
     * 批量添加操作日志记录
     * @author aofaming
     * @date 2024/12/4 17:13
       * @param list

     */
    void batchInsert(List<TxOptLog> list);



    void batchDelete(List<String> advIds);



    @MapKey("advId")
    List<Map<String, Object>>  getCompanyCount(@Param("accounts") List<String> accounts,@Param("countType") String countType);



    @MapKey("advId")
    List<Map<String, Object>>  getCustCount(@Param("accounts") List<String> accounts,@Param("countType") String countType);


    @MapKey("advId")
    List<Map<String, Object>>  getApiCount(@Param("countType") String countType);
}
