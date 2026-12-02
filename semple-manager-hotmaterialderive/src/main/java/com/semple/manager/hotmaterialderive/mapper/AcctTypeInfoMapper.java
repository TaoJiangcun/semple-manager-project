package com.semple.manager.hotmaterialderive.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.resp.AcctTypeInfoRespVo;
import com.semple.manager.hotmaterialderive.bean.AcctTypeInfo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName AcctTypeInfoMapper
 * @Description 账户分类mapper
 * @Author aofaming
 * @Date 2024/7/8 17:58
 * @Version 1.0
 */
@Repository
public interface AcctTypeInfoMapper extends BaseMapper<AcctTypeInfo> {



    /***
     * 通过id查询账户分类
     * @param ids
     * @return
     */
    AcctTypeInfoRespVo queryByIds(Long ids);



    Long getAcctTypeId(@Param("agentId") Long agentId,@Param("acctTypeName") String acctTypeName);
}
