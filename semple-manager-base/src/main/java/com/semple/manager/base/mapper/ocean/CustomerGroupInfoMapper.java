package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.bean.ocean.CustomerGroupInfo;
import com.semple.manager.base.vo.resp.CustomerGroupInfoRespVo;
import com.semple.manager.base.vo.resp.GetBindGroupsRespVo;
import com.semple.manager.base.vo.resp.GetCustGroupInfoRespVo;
import com.semple.manager.base.vo.resp.QueryXbotInfoRespVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * packageName com.semple.manager.base.mapper
 *
 * @author feilong
 * @version JDK 8
 * @interface CustomerGroupInfoMapper
 * @date 2024/6/28
 * @description 客户群列表
 */
public interface CustomerGroupInfoMapper extends BaseMapper<CustomerGroupInfo> {

    IPage<CustomerGroupInfoRespVo> findPage(Page<CustomerGroupInfoRespVo> page, @Param(Constants.WRAPPER) Wrapper<CustomerGroupInfo> wrapper);



   void deleteByCustIdAndGroupId(@Param("custId") String custId,@Param("groupId") String groupId);



    QueryXbotInfoRespVo queryXbotInfo(Long id);



    List<GetCustGroupInfoRespVo> getCustGroupInfo(@Param("custId") String custId, @Param("messagePlatformCode") String messagePlatformCode);


   List<String> findByWechatUserId(String wechatUserId);




    Page<GetBindGroupsRespVo> queryCustGroupByWechatUserId(Page page,@Param("wechatUserId") String wechatUserId);


   void batchUpdate(@Param("list") List<String> list,@Param("wechatUserId") String wechatUserId);
}
