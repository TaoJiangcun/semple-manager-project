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
package com.semple.manager.base.mapper.ocean;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.ocean.WalletSecondRebateInfo;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.ocean.WalletRebateInfoPageReqVo;
import com.semple.manager.base.vo.req.ocean.WalletUpdateRebateReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 巨量二代钱包返点信息表 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Mapper
public interface WalletSecondRebateInfoMapper extends BaseMapper<WalletSecondRebateInfo> {

    /**
     * 获取生效中的返点信息
     *
     * @param reqVo
     * @return
     */
    List<GetWalletRebateInfoRespVo> queryRebateInfo(QueryWalletRebateInfoReqVo reqVo);

    /**
     * 查询返点列表
     *
     * @param ids
     * @return
     */
    List<TxWalletRebateInfoRespVo> findList(@Param("ids") List<Long> ids);

    /**
     * 获取可更新钱包返点列表
     *
     * @param param
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<TxWalletRebateInfoRespVo> findUpdateRebate(@Param("param") WalletUpdateRebateReqVo param);

    /**
     * 分页
     *
     * @param page
     * @param param
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<TxWalletRebateInfoRespVo> findPage(Page<?> page, @Param("param") WalletRebateInfoPageReqVo param);

    /**
     * 返点状态统计
     *
     * @param param
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(@Param("param") WalletUpdateRebateReqVo param);

    /**
     * 查询返点信息
     *
     * @param walletId
     * @return
     */
    List<TxWalletRebateInfo> findByInEffect(@Param("walletId") Long walletId);

}
