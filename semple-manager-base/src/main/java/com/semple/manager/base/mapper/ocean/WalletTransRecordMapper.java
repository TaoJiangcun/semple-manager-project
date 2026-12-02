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
import com.semple.manager.base.bean.ocean.WalletTransRecord;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.resp.GetRechargeRespVo;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.WalletTransRecordRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.util.Date;
import java.util.List;

/**
 * 钱包转账交易记录表 Mapper 接口
 *
 * @author ZZW
 * @since 2025-03-04
 */
@MapperScan
public interface WalletTransRecordMapper extends BaseMapper<WalletTransRecord> {

    /**
     * 根据钱包id查询充值交易记录
     * @param tranInWalletId
     * @return
     */
    List<GetWalletRechargeRespVo> queryByWalletId(@Param("tranInWalletId") Long tranInWalletId);

	/**
	 * 分页
	 * @param page
	 * @return
	 */
	@DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
    Page<WalletTransRecordRespVo> findPage(Page<WalletTransRecordRespVo> page,
										   @Param("corporateId") Long corporateId,
										   @Param("tranType") Integer tranType,
										   @Param("tranStatus") Integer tranStatus,
										   @Param("tranStartTime") Date tranStartTime,
										   @Param("tranEndTime") Date tranEndTime,
										   @Param("custId") String custId,
										   @Param("acctTypeId") Long acctTypeId,
										   @Param("tranInWalletName") String tranInWalletName,
										   @Param("tranOutWalletName") String tranOutWalletName,
										   @Param("transNo") String transNo,
										   @Param("orderType") Integer orderType,
										   @Param("agents") List<Long> agents);



	List<GetRechargeRespVo> queryRechagreList(@Param("walletId")Long walletId);
	
}
