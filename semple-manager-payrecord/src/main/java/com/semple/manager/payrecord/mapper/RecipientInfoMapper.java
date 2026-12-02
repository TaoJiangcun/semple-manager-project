package com.semple.manager.payrecord.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.payrecord.bean.RecipientInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface RecipientInfoMapper
 * @date 2024/7/4
 * @description 收款信息mapper
 */
@Mapper
public interface RecipientInfoMapper extends BaseMapper<RecipientInfo> {




    /***
     * 根据收款账户，和收款账号或者后四位查询收款账户
     * @author aofaming
     * @date 2024/9/25 14:59
       * @param receiptName
 * @param bankCardNum
       * @return List<RecipientInfo>
     */
    List<RecipientInfo> getByNameAndNum(@Param("receiptName") String receiptName, @Param("bankCardNum") String bankCardNum);
}
