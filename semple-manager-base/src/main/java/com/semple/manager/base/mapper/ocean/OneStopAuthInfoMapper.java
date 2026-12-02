package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.OneStopAuthInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface OneStopAuthInfo
 * @date 2024/7/29
 * @description 一站式授权信息
 */
public interface OneStopAuthInfoMapper extends BaseMapper<OneStopAuthInfo> {
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<OneStopAuthInfoRespVo> findPage(Page<OneStopAuthInfoRespVo> page, @Param(Constants.WRAPPER) Wrapper<OneStopAuthInfo> wrapper);

    List<OneStopAuthInfoRespVo> findList(@Param(Constants.WRAPPER) Wrapper<OneStopAuthInfo> wrapper);
}
