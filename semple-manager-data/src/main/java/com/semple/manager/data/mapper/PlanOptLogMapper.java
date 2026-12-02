package com.semple.manager.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.data.bean.PlanOptLog;
import com.semple.manager.data.entity.AdvAccountCountBean;
import com.semple.manager.data.entity.ErrorIpCountBean;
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
public interface PlanOptLogMapper extends BaseMapper<PlanOptLog> {


    /***
     * 批量添加操作日志记录
     * @author aofaming
     * @date 2024/12/4 17:13
       * @param list

     */
    void batchInsert(List<PlanOptLog> list);



    void batchDelete(List<String> advIds);



    @MapKey("advId")
    List<Map<String, Object>> getYesterSysIpCount(@Param("advIds") List<Long> advIds,@Param("ips") List<String> ips,@Param("agentType") String agentType,@Param("platform") String platform);



    @MapKey("advId")
    List<Map<String, Object>> getYesterdayCustIpCount(@Param("advIds") List<Long> advIds,@Param("ips") List<String> ips,@Param("agentType") String agentType,@Param("platform") String platform);



    @MapKey("advId")
    List<Map<String, Object>> getMonthSysIpCount(@Param("advIds") List<Long> advIds,@Param("ips") List<String> ips,@Param("agentType") String agentType,@Param("platform") String platform);



    @MapKey("advId")
    List<Map<String, Object>> getMonthCustIpCount(@Param("advIds") List<Long> advIds,@Param("ips") List<String> ips,@Param("agentType") String agentType,@Param("platform") String platform);




    List<ErrorIpCountBean> getYesterdayErrorIpAndCount(@Param("advIds") List<Long> advIds, @Param("ips") List<String> ips, @Param("agentType") String agentType,@Param("platform") String platform);

    @MapKey("advId")
    List<Map<String, Object>> getYesterdayOurCompanyCount(@Param("advIds") List<Long> advIds,@Param("operaters") List<String> operaters,@Param("platform") String platform);



    @MapKey("advId")
    List<Map<String, Object>> getYesterdayNotOurCompanyCount(@Param("advIds") List<Long> advIds,@Param("operaters") List<String> operaters,@Param("platform") String platform);



    @MapKey("advId")
    List<Map<String, Object>> getMonthOurCompanyCount(@Param("advIds") List<Long> advIds,@Param("operaters") List<String> operaters,@Param("platform") String platform);


    @MapKey("advId")
    List<Map<String, Object>> getMonthNotOurCompanyCount(@Param("advIds") List<Long> advIds,@Param("operaters") List<String> operaters,@Param("platform") String platform);



    List<AdvAccountCountBean> getAccountCount(@Param("advIds") List<Long> advIds);
}
