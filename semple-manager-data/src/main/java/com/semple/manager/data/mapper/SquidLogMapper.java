package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.data.bean.SquidLog;
import com.semple.manager.data.entity.UserLogCountBean;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SquidLogMapper extends BaseMapper<SquidLog> {



    List<UserLogCountBean> getUserCount(@Param("tableNames") List<String> tableNames);




    void  batchInsert(@Param("list") List<SquidLog> list,@Param("tableName") String tableName);
    void  insert(@Param("squidLog") SquidLog squidLog,@Param("tableName") String tableName);


    @Select("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = #{tableName}")
    int checkTableExists(@Param("tableName") String tableName);



    /**
     * 建表
     * @param createTableSql
     */
    @Update("${sql}") // 注意这里使用 ${} 直接拼接 SQL
    void createTable(@Param("sql") String createTableSql);
}
