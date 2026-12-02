package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.FeishuMessageCardInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.QueryFeiShuMessageCardInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface FeiShuMessageCardInfoMapper
 * @date 2024/9/18
 * @description 飞书消息卡片信息mapper
 */
public interface FeiShuMessageCardInfoMapper extends BaseMapper<FeishuMessageCardInfo> {

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryFeiShuMessageCardInfoRespVo> findList(@Param(Constants.WRAPPER)Wrapper<FeishuMessageCardInfo> wrapper);


    QueryFeiShuMessageCardInfoRespVo findInternalOne(@Param(Constants.WRAPPER)Wrapper<FeishuMessageCardInfo> wrapper);

}
