package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.SystemTagInfo;
import com.semple.manager.base.vo.resp.QuerySystemTagRespVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @ClassName SystemTagInfoMapper
 * @Description 系统标签信息Mapper
 * @Author aofaming
 * @Date 2024/7/8 17:56
 * @Version 1.0
 */
@Repository
public interface SystemTagInfoMapper extends BaseMapper<SystemTagInfo> {

    IPage<QuerySystemTagRespVo> findPage(Page<QuerySystemTagRespVo> page, @Param(Constants.WRAPPER)Wrapper<SystemTagInfo> wrapper);

    List<QuerySystemTagRespVo> findList(@Param(Constants.WRAPPER) Wrapper<SystemTagInfo> wrapper);
}
