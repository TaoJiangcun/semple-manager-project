package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.SquidUserPage;
import com.semple.manager.data.vo.resp.SquidUserPageRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SquidUserPageMapper extends BaseMapper<SquidUserPage> {


    void deleteUserPage(@Param("userAccounts") List<String> userAccounts);




    Page<SquidUserPageRespVo> getUserViewPage(Page page, @Param("startDay") String startDay, @Param("endDay") String endDay, @Param("userAccount") String userAccount,@Param("tableName") String tableName);



    void insertFromSelect(@Param("userAccount") String userAccount,@Param("squidUserPageTableName") String squidUserPageTableName,@Param("squidLogtableName") String squidLogtableName);




    @Select("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = #{tableName}")
    int checkTableExists(@Param("tableName") String tableName);



    /**
     * 建表
     * @param createTableSql
     */
    @Update("${sql}") // 注意这里使用 ${} 直接拼接 SQL
    void createTable(@Param("sql") String createTableSql);


    void batchInsert(@Param("list") List<SquidUserPage> list, @Param("tableName") String tableName);
}
