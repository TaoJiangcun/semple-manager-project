package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.VideoMaterialAuditFile;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.VideoMaterialAuditRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface VideoMaterialAuditFileMapper extends BaseMapper<VideoMaterialAuditFile> {



    @DataPermission(alias = "f",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<VideoMaterialAuditRespVo> queryMaterialList(Page page,@Param("corporateId") Long corporateId);
}
