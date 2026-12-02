package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsGroupMessage;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.xhs.QueryXhsGroupMessageRespVo;
import org.apache.ibatis.annotations.Param;

/**
 * @ClassName XhsGroupMessageMapper
 * @Author feilong
 * @Date 2026/3/30 16:36
 * @Description
 */
public interface XhsGroupMessageMapper extends BaseMapper<XhsGroupMessage> {


    @DataPermission(filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    Page<QueryXhsGroupMessageRespVo> queryXhsGroupMessagePage(Page<QueryXhsGroupMessageRespVo> page, @Param("corporateId") Long corporateId);

    @DataPermission(filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    QueryXhsGroupMessageRespVo queryXhsGroupMessageById(@Param("corporateId") Long corporateId, @Param("id") Long id);

    QueryXhsGroupMessageRespVo queryXhsGroupMessage(@Param("corporateId") Long corporateId,@Param("groupMessageType") Integer groupMessageType, @Param("passphrase") String passphrase);
}
