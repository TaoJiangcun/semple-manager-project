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
import com.semple.manager.base.bean.ocean.WalletTransRecordDetail;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.vo.req.WalletTransRecordExportReqVo;
import com.semple.manager.base.vo.resp.WalletTransRecordDetailRespVo;
import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.annotation.MapperScan;

import java.util.List;

/**
 * 钱包转账交易记录表 Mapper 接口
 *
 * @author ZZW
 * @since 2025-03-04
 */
@MapperScan
public interface WalletTransRecordDetailMapper extends BaseMapper<WalletTransRecordDetail> {
	List<WalletTransRecordDetailRespVo> findList(@Param("tranId")String tranId);
	@DataPermission(alias = "t",filed = BaseConstant.DATA_SCOPE_FILED_RESPONS, filter = "cust_id")
	Page<WalletTransRecordDetailRespVo> findPage(Page<?> page, @Param("walletTransRecordExportReqVo") WalletTransRecordExportReqVo walletTransRecordExportReqVo);
}
