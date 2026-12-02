package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.semple.manager.base.bean.ocean.AcctTypeClassInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface AcctTypeClassInfoMapper
 * @date 2024/8/12
 * @description 账户分类mapper
 */
public interface AcctTypeClassInfoMapper extends BaseMapper<AcctTypeClassInfo> {

    /***
     * 更正账户分类id 查询账户分类类型实体
     * @author aofaming
     * @date 2024/8/16 11:49
       * @param acctTypeId
       * @return AcctTypeClassInfo
     */
    AcctTypeClassInfo  queryByAcctTypeId(Long acctTypeId);


   List<AcctTypeClassInfo> queryIdByPlatformId(@Param("platformId") String platformId);


}
