package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.bean.ocean.RecipientAgent;
import com.semple.manager.base.vo.resp.QueryAgentInfoShortRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RecipientAgentMapper
 * @date 2024/8/13
 * @description 收款账户关联代理商mapper
 */
public interface RecipientAgentMapper extends BaseMapper<RecipientAgent> {
    List<QueryAgentInfoShortRespVo> findList(@Param(Constants.WRAPPER) Wrapper<RecipientAgent> wrapper);
}
