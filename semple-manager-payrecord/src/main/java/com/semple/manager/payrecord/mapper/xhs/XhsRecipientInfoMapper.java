package com.semple.manager.payrecord.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.payrecord.bean.xhs.XhsRecipientInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/18 11:18
 * @description: 小红书收款信息mapper
 */
@Mapper
public interface XhsRecipientInfoMapper extends BaseMapper<XhsRecipientInfo> {



    /**
     * 根据收款账户，和收款账号或者后四位查询收款账户
     * @param receiptName
     * @param bankCardNum
     * @return
     */
    List<XhsRecipientInfo> getByNameAndNum(@Param("receiptName") String receiptName, @Param("bankCardNum") String bankCardNum);
}
