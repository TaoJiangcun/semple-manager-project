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
import com.semple.manager.base.bean.xhs.XhsBalanceDayAgent;
import com.semple.manager.base.vo.req.PageReqVo;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayAgentReqVo;

/**
 * 小红书代理商日结余 服务类
 *
 * @author zengzhewen
 * @since 2026-01-04
 */
public interface XhsBalanceDayAgentService extends IService<XhsBalanceDayAgent> {

    /**
     * 分页
     * @param param
     * @return
     */
    Page<XhsBalanceDayAgent> pageList(XhsBalanceDayAgentReqVo param);
}
