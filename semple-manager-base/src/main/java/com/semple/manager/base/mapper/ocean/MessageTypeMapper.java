package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.MessageType;
import com.semple.manager.base.vo.resp.QueryMessageTypeRespVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface MessageTypeMapper
 * @date 2024/8/26
 * @description 消息类型
 */
public interface MessageTypeMapper extends BaseMapper<MessageType> {
    @Select("select * from message_type where id = #{id} and deleted=1")
    MessageType selectById(@Param("id")Long id);

    @Select("select * from message_type where message_type_name = #{messageTypeName} and deleted=1")
    List<MessageType> selectByMessageTypeName(@Param("messageTypeName") String messageTypeName);


    @Select("select * from message_type where deleted=1")
    List<QueryMessageTypeRespVo> list();
}
