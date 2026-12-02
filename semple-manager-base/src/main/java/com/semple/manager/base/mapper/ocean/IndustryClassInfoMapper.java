package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.IndustryClassInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryIndustryClassRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName IndustryClassInfoMapper
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/8 17:57
 * @Version 1.0
 */
@Repository
public interface IndustryClassInfoMapper extends BaseMapper<IndustryClassInfo> {

    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    IPage<QueryIndustryClassRespVo> findPage(IPage<QueryIndustryClassRespVo> page, @Param("ew") Wrapper<IndustryClassInfo> wrapper);
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryIndustryClassRespVo> findList(@Param("ew") Wrapper<IndustryClassInfo> wrapper);

    QueryIndustryClassRespVo findById(@Param("id")Long id);

    int batchInsert(@Param("list")List<IndustryClassInfo> list);
}

