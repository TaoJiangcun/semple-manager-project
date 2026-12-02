package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.data.bean.SquidLogUserCount;
import com.semple.manager.data.vo.req.SquidLogReqVo;
import com.semple.manager.data.vo.resp.SquidLogRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SquidLogUserCountMapper extends BaseMapper<SquidLogUserCount> {



    int getCount(@Param("userAccount") String userAccount,@Param("serverIp") String serverIp,@Param("day") String day);



    Page<SquidLogRespVo> getUserAccessLog(Page page,@Param("reqVo") SquidLogReqVo reqVo);




    void upaterUserLogCount(@Param("squidLogUserCount") SquidLogUserCount udateSquidLogUserCount,@Param("day") String day);


    void batchUpdate(@Param("list") List<SquidLogUserCount> list,@Param("day") String day);


    void batchInsert(@Param("list") List<SquidLogUserCount> list);
}
