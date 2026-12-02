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
import com.semple.manager.base.bean.ocean.WalletSecondAcctInfo;
import com.semple.manager.base.vo.req.ocean.WalletSecondAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.ocean.ImportWalletSecondAcctInfoRespVo;
import com.semple.manager.base.vo.resp.ocean.WalletSecondAcctInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;

import java.util.List;

/**
 * 巨量二代钱包 服务类
 *
 * @author zengzhewen
 * @since 2025-12-01
 */
public interface WalletSecondAcctInfoService extends IService<WalletSecondAcctInfo> {

    /**
     * 新增巨量二代钱包信息
     * @param param
     * @return
     */
    boolean saveWallet(WalletSecondAcctInfo param);

    /**
     * 删除巨量二代钱包
     * @param id
     * @return
     */
    Boolean removeWallet(Long id);

    /**
     * 分页
     * @param param
     * @return
     */
    Page<WalletSecondAcctInfoRespVo> pageList(WalletSecondAcctInfoPageReqVo param);

    /**
     * 导入巨量二代钱包信息
     * @param userId
     * @param corporateId
     * @param fileName
     */
    void importExcel(String userId, Long corporateId, String fileName);

    /**
     * 实际导入
     * @param importList
     * @param userId
     * @param corporateId
     * @param fileName
     */
    void doImportExcel(List<ImportWalletSecondAcctInfoRespVo> importList, String userId, Long corporateId, String fileName);

    /**
     * 客户钱包下拉框
     * @param custId
     * @param agentId
     * @return
     */
    List<QueryTxWalletInfoRespVo> findListByCustId(String custId, Long agentId);


}
