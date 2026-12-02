package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.payrecord.bean.MessageGroupInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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
@Mapper
public interface MessageGroupInfoMapper extends BaseMapper<MessageGroupInfo> {


    List<MessageGroupInfoRespVo> getByMsgType(@Param("corporateId") Long corporateId, @Param("messageTypeName") String messageTypeName);
}
