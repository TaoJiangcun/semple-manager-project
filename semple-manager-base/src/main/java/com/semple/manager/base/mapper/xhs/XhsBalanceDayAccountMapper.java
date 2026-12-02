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
package com.semple.manager.base.mapper.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.bean.xhs.XhsBalanceDayAccount;
import com.semple.manager.base.vo.req.xhs.XhsBalanceDayAccountReqVo;
import com.semple.manager.base.vo.resp.xhs.XhsBalanceDayAccountRespVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 小红书账户日结余 Mapper 接口
 *
 * @author zengzhewen
 * @since 2026-01-04
 */
@Mapper
public interface XhsBalanceDayAccountMapper {

	/**
	 * 判断表是否存在
	 * @param tableName
	 * @return
	 */
	@Select("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = #{tableName}")
	int checkTableExists(@Param("tableName") String tableName);

	/**
	 * 建表
	 * @param createTableSql
	 */
	@Update("${sql}") // 注意这里使用 ${} 直接拼接 SQL
	void createTable(@Param("sql") String createTableSql);

	/**
	 * 删除指定日期数据
	 * @param tableName
	 * @param dayStr
	 */
	@Delete("delete from ${tableName} where date_str = #{dateStr}")
	void removeByDay(@Param("tableName") String tableName,@Param("dateStr") String dayStr);

	/**
	 * 批量插入
	 * @param list
	 * @param tableName
	 */
	void batchInsert(@Param("list") List<XhsBalanceDayAccount> list, @Param("tableName") String tableName);

	/**
	 * 分页
	 * @param page
	 * @param tableNames
	 * @param param
	 * @return
	 */
	@DataPermission
	Page<XhsBalanceDayAccountRespVo> pageList(Page<?> page, @Param("tableNames") List<String> tableNames, @Param("param") XhsBalanceDayAccountReqVo param);
}
