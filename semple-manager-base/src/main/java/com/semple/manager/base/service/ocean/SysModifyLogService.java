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
import com.semple.manager.base.bean.ocean.SysModifyLog;
import com.semple.manager.base.enums.ModifyTypeEnum;
import com.semple.manager.base.vo.req.SysModifyLogReqVo;
import com.semple.manager.base.vo.resp.SysModifyLogRespVo;

/**
 * 编辑日志 服务类
 *
 * @author zzw
 * @since 2025-05-27
 */
public interface SysModifyLogService extends IService<SysModifyLog> {


    /**
     * 保存修改日志
     * @param typeEnum
     * @param relationId 操作数据id
     * @param platformId 平台id
     * @param before 操作前数据
     * @param after 操作后数据
     * @return
     */
    boolean saveLog(ModifyTypeEnum typeEnum, Long relationId, String platformId, Object before, Object after);

    /**
     * 分页
     * @return
     */
    Page<SysModifyLogRespVo> pageList(SysModifyLogReqVo sysModifyLogReqVo);

}
