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
import com.semple.manager.base.bean.ocean.TransRecordSecondary;
import com.semple.manager.base.vo.req.TransRecordSecondaryPageReqVo;
import com.semple.manager.base.vo.req.TransRecordSecondaryReqVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryByKwaiRespVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryByOceanRespVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryByTencentRespVo;
import com.semple.manager.base.vo.resp.ImportTransRecordSecondaryCommonRespVo;
import com.semple.manager.base.vo.resp.TransRecordSecondaryPageRespVo;

import java.util.List;

/**
 * 二代交易记录 服务类
 *
 * @author zengzhewen
 * @since 2025-07-18
 */
public interface TransRecordSecondaryService extends IService<TransRecordSecondary> {

    /**
     * 录入二代订单
     * @param param
     * @return
     */
    boolean saveRecord(TransRecordSecondaryReqVo param);

    /**
     * 分页
     * @param param
     * @return
     */
    Page<TransRecordSecondaryPageRespVo> pageList(TransRecordSecondaryPageReqVo param);

    /**
     * 实际保存入库
     * @param param
     * @return
     */
    boolean executeSaveRecord(TransRecordSecondaryReqVo param);

    /**
     * 导入客户信息
     * @param userId
     * @param corporateId
     * @param fileName
     */
    void importExcel(String userId, Long corporateId, String fileName, String platformId);


    void doImportOceanExcel(List<ImportTransRecordSecondaryByOceanRespVo> importList, String userId, Long corporateId, String fileName, String platformId);
    void doImportKwaiExcel(List<ImportTransRecordSecondaryByKwaiRespVo> importList, String userId, Long corporateId, String fileName, String platformId);

    void doImportTencentExcel(List<ImportTransRecordSecondaryByTencentRespVo> importList, String userId, Long corporateId, String fileName, String platformId);
    void doImportCommonExcel(List<ImportTransRecordSecondaryCommonRespVo> importList,String userId, Long corporateId, String fileName, String platformId);

    /**
     * 删除补录订单
     * @param id
     * @return
     */
    Boolean removeSupplementOrder(Long id, String platformId);

    /**
     * 删除交易记录和详情
     * @param id
     * @return
     */
    Boolean deleteByRecordId(Long id);

}
