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
import com.semple.manager.base.bean.ocean.WalletSecondTransRecord;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.ocean.WalletSecondTransRecordPageReqVo;
import com.semple.manager.base.vo.req.tx.TxWalletSupplementOceanPageReqVo;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 巨量二代钱包转账交易记录表 Mapper 接口
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
@Mapper
public interface WalletSecondTransRecordMapper extends BaseMapper<WalletSecondTransRecord> {

    /**
     * 根据广告账户id查询充值交易记录
     * 查询所有未退订单第1条的资金账户的交易记录（之前是查询所有订单第1条的资金账户的交易记录）
     * @param tranInWalletId
     * @return
     */
    List<GetWalletRechargeRespVo> queryByWalletId(@Param("tranInWalletId") Long tranInWalletId);


    /**
     * 订单补录分页
     * @param param
     * @return
     */
    @DataPermission(alias = "t", filed = BaseConstant.DATA_SCOPE_FILED_RESPONS)
    Page<EnterXhsOrderTransferRecordRespVo> supplementPage(Page<?> page, @Param("param") WalletSecondTransRecordPageReqVo param);


}
