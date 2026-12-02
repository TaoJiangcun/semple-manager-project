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
import com.semple.manager.base.bean.ocean.WalletSecondAcctInfo;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.ocean.WalletSecondAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.ocean.WalletSecondAcctInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 巨量二代钱包 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Mapper
public interface WalletSecondAcctInfoMapper extends BaseMapper<WalletSecondAcctInfo> {

    /**
     * 分页
     * @param page
     * @param param
     * @return
     */
    @DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<WalletSecondAcctInfoRespVo> queryPage(Page<?> page,@Param("param") WalletSecondAcctInfoPageReqVo param);

    /**
     * 客户钱包下拉框
     * @param custId
     * @param agentId
     * @return
     */
    List<QueryTxWalletInfoRespVo> findListByCustId(@Param("custId") String custId, @Param("agentId") Long agentId);

	
}
