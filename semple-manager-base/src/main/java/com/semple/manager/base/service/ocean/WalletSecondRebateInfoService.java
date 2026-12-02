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
import com.semple.manager.base.bean.ocean.WalletSecondRebateInfo;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.ocean.WalletRebateInfoPageReqVo;
import com.semple.manager.base.vo.req.ocean.WalletUpdateRebateReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;

import java.util.List;

/**
 * 巨量二代钱包返点信息表 服务类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
public interface WalletSecondRebateInfoService extends IService<WalletSecondRebateInfo> {

    /**
     * 更新返点审批状态
     * @param id
     * @return
     */
    Boolean updateEffectiveStatusById(Long id);

    /**
     * 分页
     * @param param
     * @return
     */
    Page<TxWalletRebateInfoRespVo> findPage(WalletRebateInfoPageReqVo param);

    /**
     * 新增返点
     * @param addWalletRebateInfoReqVo
     * @return
     */
    WalletSecondRebateInfo insert(AddWalletRebateInfoReqVo addWalletRebateInfoReqVo);

    /**
     * 编辑返点
     * @param updateWalletRebateInfoReqVo
     * @return
     */
    Long update(UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo);

    /**
     * 删除
     * @param id
     * @param userId
     * @return
     */
    Boolean delete(Long id, String userId);

    /**
     * 获取可更新钱包返点列表
     * @param param
     * @return
     */
    List<TxWalletRebateInfoRespVo> findUpdateRebate(WalletUpdateRebateReqVo param);

    /**
     * 返点状态统计
     * @param corporateId
     * @param custId
     * @param id
     * @return
     */
    List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId, String custId, Long id);

}
