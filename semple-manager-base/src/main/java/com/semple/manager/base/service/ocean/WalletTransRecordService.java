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
package com.semple.manager.base.service.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.ocean.WalletTransRecord;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.GetWalletRechargeRespVo;
import com.semple.manager.base.vo.resp.UpdateTransSuccessRespVo;
import com.semple.manager.base.vo.resp.WalletTransRecordRespVo;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 钱包转账交易记录表 服务类
 *
 * @author ZZW
 * @since 2025-03-04
 */
public interface  WalletTransRecordService extends IService<WalletTransRecord> {


    /***
     * 批量添加转账交易记录
     * @param reqVo
     */
    void batchAdd(List<AddWalletTransRecordReqVo> reqVo);


    /***
     * 更新转账交易记录为失败状态
     * @param reqVo
     */
    void updateFailStatus(UpdateWalletTransRecordFailStatusReqVo reqVo);


    /***
     * 更新转账交易记录状态
     * @param reqVo
     */
    int updateStatus(String[] ids,int tranStatus,String reason);

    Page<WalletTransRecordRespVo> findPage(
            Long corporateId, Integer pageIndex, Integer pageSize,
            Integer tranType,Integer tranStatus, Date tranStartTime,
            Date tranEndTime, String custId, Long acctTypeId, String tranInWalletName,
            String tranOutWalletName,String transNo,Integer orderType);

    Page<WalletTransRecordRespVo> exportList(WalletTransRecordExportReqVo reqVo);




    UpdateTransSuccessRespVo updateSuccessStatus(UpdateWalletTransStatusReqVo reqVo);




    Map<String,List<GetWalletRechargeRespVo>> queryRechagreList(List<Long>  walletIds);

}
