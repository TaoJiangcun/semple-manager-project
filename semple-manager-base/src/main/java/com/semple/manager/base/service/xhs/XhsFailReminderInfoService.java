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
package com.semple.manager.base.service.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.bean.xhs.XhsFailReminderInfo;
import com.semple.manager.base.vo.req.PageReqVo;
import com.semple.manager.base.vo.req.xhs.XhsFailReminderInfoDetailPageReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoDetailPageRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsFailReminderInfoPageRespVo;

import java.util.List;

/**
 *  服务类
 *  小红书不达标提醒
 * @author zengzhewen
 * @since 2026-03-23
 */
public interface XhsFailReminderInfoService extends IService<XhsFailReminderInfo> {

    /**
     * 提交
     * @param param
     * @return
     */
    Boolean submit(XhsFailReminderInfo param);

    /**
     * 分页
     * @param reqVo
     * @return
     */
    Page<XhsFailReminderInfoPageRespVo> page(PageReqVo reqVo, Long corporateId);

    /**
     * 删除
     * @param id
     * @return
     */
    Boolean remove(Long id);

    /**
     * 明细
     * @param reqVo
     * @return
     */
    Page<XhsFailReminderInfoDetailPageRespVo> detailPage(XhsFailReminderInfoDetailPageReqVo reqVo);

    /**
     * 明细时间下拉框
     * @param id
     * @return
     */
    List<String> detailTimeSelect(Long id);

}
