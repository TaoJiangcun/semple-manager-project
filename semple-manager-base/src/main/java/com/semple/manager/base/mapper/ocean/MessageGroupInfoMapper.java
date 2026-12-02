package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.MessageGroupInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryMessageGroupInfoRespVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface MessageGroupInfoMapper
 * @date 2024/8/26
 * @description 消息群信息
 */
public interface MessageGroupInfoMapper extends BaseMapper<MessageGroupInfo> {

    @Select("select * from message_group_info where id = #{id} and deleted=1")
    MessageGroupInfo selectById(@Param("id") Long id);

    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_CREATEBY)
    List<QueryMessageGroupInfoRespVo> findAll(@Param("corporateId") Long corporateId, @Param("id") Long id, @Param("messageTypeId") Long messageTypeId);

    List<MessageGroupInfoRespVo> getByMsgType(@Param("corporateId") Long corporateId, @Param("messageTypeName") String messageTypeName);
}
