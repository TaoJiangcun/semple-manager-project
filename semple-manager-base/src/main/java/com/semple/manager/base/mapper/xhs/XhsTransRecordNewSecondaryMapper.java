/**
 * Copyright (c) 2018-2028, Chill Zhuang 庄骞 (smallchill@163.com).
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsTransRecordNewSecondary;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.GetAdvRechargeRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 小红书二代交易记录表（新） Mapper 接口
 *
 * @author zengzhewen
 * @since 2026-04-08
 */
@Mapper
public interface XhsTransRecordNewSecondaryMapper extends BaseMapper<XhsTransRecordNewSecondary> {

    @Select("SELECT * FROM xhs_trans_record_new_secondary WHERE id = #{id} AND deleted = 1 FOR UPDATE")
    XhsTransRecordNewSecondary selectForUpdate(@Param("id") Long id);

    /**
     * 根据广告账户id查询充值交易记录
     * 查询所有未退订单第1条的资金账户的交易记录（之前是查询所有订单第1条的资金账户的交易记录）
     * @param tranInAdvId
     * @return
     */
    List<GetAdvRechargeRespVo> queryByAdvId(@Param("tranInAdvId") String tranInAdvId, @Param("agentId") Long agentId);


    /**
     * 订单补录分页
     * @param param
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(Page<?> page, @Param("param") SupplementOceanPageReqVo param);


    /**
     * 交易明细分页
     * @param page
     * @param queryTransRecordListReqVo
     * @return
     */
    @DataPermission(alias = "d",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<QueryTransDetailRespVo> detailPage(Page<?> page, @Param("param") SupplementOceanPageReqVo queryTransRecordListReqVo);




    @MapKey("advertiserId")
    List<Map<String,Long>> getTranStatusCount(@Param("advertiserIds") List<String> advertiserIds);



    void batchUpdate(@Param("list") List<XhsTransRecordNewSecondary> list);
}
