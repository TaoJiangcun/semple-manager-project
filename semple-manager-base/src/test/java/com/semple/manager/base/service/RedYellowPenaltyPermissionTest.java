package com.semple.manager.base.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.semple.manager.base.aop.AuthorizeAspect;
import com.semple.manager.base.interceptor.DataPermissionHandlerImpl;
import com.semple.manager.base.vo.req.QueryRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.UpdateRedYellowPenaltyApprovalStatusReqVo;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.BoundSql;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.Reader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用真实 Mapper SQL、权限处理器及请求校验器验证红黄扣罚边界。
 *
 * @author  huyao
 * @date    2026/10/27
 */
class RedYellowPenaltyPermissionTest {

    /**
     * 清理当前线程的数据权限上下文，避免影响其他测试。
     */
    @AfterEach
    void clearContext() {
        AuthorizeAspect.DATA_AUTH_THREAD_LOCAL.remove();
    }

    /**
     * 本人及下属范围应引用扣罚表的客户字段，不能引用客户表不存在的 cust_id。
     *
     * @param scope 待验证的数据权限范围
     * @throws Exception SQL 或 Mapper 解析失败时抛出
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void restrictedScopeUsesPenaltyCustomerColumn(int scope) throws Exception {
        Map<String, Object> context = new HashMap<>();
        context.put("isAdmin", false);
        context.put("useId", "user");
        context.put("dataScope", scope);
        context.put("userIdList", List.of("user", "subordinate"));
        AuthorizeAspect.DATA_AUTH_THREAD_LOCAL.set(context);

        MybatisConfiguration configuration = new MybatisConfiguration();
        String resource = "mapper/ocean/RedYellowPenaltyMapper.xml";
        try (Reader reader = Resources.getResourceAsReader(resource)) {
            new XMLMapperBuilder(reader, configuration, resource, configuration.getSqlFragments()).parse();
        }
        String statement = "com.semple.manager.base.mapper.ocean.RedYellowPenaltyMapper.findPage";
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("corporateId", 1L);
        parameters.put("query", new QueryRedYellowPenaltyReqVo());
        String sql = configuration.getMappedStatement(statement).getBoundSql(parameters).getSql();
        PlainSelect select = ((Select) CCJSqlParserUtil.parse(sql)).getPlainSelect();
        Expression filtered = new DataPermissionHandlerImpl().getSqlSegment(select.getWhere(), statement);
        String where = filtered.toString();
        assertTrue(where.contains("ryp.`cust_id`"), where);
        assertFalse(where.contains("ci.`cust_id`"), where);
        assertTrue(where.contains("ci.corporate_id"), where);
        assertTrue(where.contains("k.respons_id"), where);
        // 解析完整语句，确保新增权限表达式仍是合法 SQL。
        select.setWhere(filtered);
        assertNotNull(CCJSqlParserUtil.parse(select.toString()));
    }

    /**
     * HTTP 请求参数校验只允许通过或拒绝，空值及其他整数均应失败。
     */
    @Test
    void approvalRequestAcceptsOnlyRejectedAndApproved() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            for (Integer status : Arrays.asList(null, -1, 0, 1, 2, 3, 4, 99)) {
                UpdateRedYellowPenaltyApprovalStatusReqVo request = new UpdateRedYellowPenaltyApprovalStatusReqVo();
                request.setId(1L);
                request.setApprovalStatus(status);
                boolean valid = factory.getValidator().validate(request).isEmpty();
                assertEquals(Integer.valueOf(2).equals(status) || Integer.valueOf(3).equals(status), valid,
                        "approvalStatus=" + status);
            }
        }
    }

    /**
     * 列表筛选条件均通过绑定参数进入 SQL，不拼接用户输入。
     *
     * @throws Exception Mapper 或 SQL 解析失败时抛出
     */
    @Test
    void listFiltersAreBoundAndCorporateIsMandatory() throws Exception {
        QueryRedYellowPenaltyReqVo query = new QueryRedYellowPenaltyReqVo();
        query.setApprovalStatus(1);
        query.setCardType(3);
        query.setCustId("customer");
        query.setAdvertiserName("name' OR 1=1 --");
        query.setAccountPenaltyId(9007199254740993L);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("corporateId", 1L);
        parameters.put("query", query);
        BoundSql bound = mappedSql("mapper/ocean/RedYellowPenaltyMapper.xml",
                "com.semple.manager.base.mapper.ocean.RedYellowPenaltyMapper.findPage", parameters);
        String sql = bound.getSql();
        assertTrue(sql.contains("ci.corporate_id = ?"));
        assertTrue(sql.contains("ryp.cust_id = ?"));
        assertTrue(sql.contains("CAST(ryp.advertiser_id AS CHAR) = ?"));
        assertTrue(sql.contains("ryp.account_penalty_id = ?"));
        assertFalse(sql.contains(query.getAdvertiserName()));
        assertEquals(7, bound.getParameterMappings().size());
        assertNotNull(CCJSqlParserUtil.parse(sql));
    }

    /**
     * 关联记录查询的空负责人列表必须返回无权限 SQL，不能退化为全部客户。
     *
     * @throws Exception Mapper 解析失败时抛出
     */
    @Test
    void emptyOptionScopeIsDeniedInSql() throws Exception {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("corporateId", 1L);
        parameters.put("responsibleIds", List.of());
        parameters.put("keyword", null);
        String sql = mappedSql("mapper/ocean/AccountPenaltyMapper.xml",
                "com.semple.manager.base.mapper.ocean.AccountPenaltyMapper.findRedYellowOptions", parameters).getSql();
        assertTrue(sql.contains("ci.corporate_id = ?"));
        assertTrue(sql.contains("AND 1 = 0"));
    }

    /**
     * 全部客户选项仍强制隔离企业，受限选项同时限定客户负责人。
     *
     * @throws Exception Mapper 或 SQL 解析失败时抛出
     */
    @Test
    void optionScopeAlwaysKeepsCorporateBoundary() throws Exception {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("corporateId", 1L);
        parameters.put("id", 2L);
        parameters.put("responsibleIds", null);
        String statement = "com.semple.manager.base.mapper.ocean.AccountPenaltyMapper.findRedYellowOption";
        String all = mappedSql("mapper/ocean/AccountPenaltyMapper.xml", statement, parameters).getSql();
        assertTrue(all.contains("ci.corporate_id = ?"));
        assertFalse(all.contains("ci.respons_id IN"));
        parameters.put("responsibleIds", List.of("user", "subordinate"));
        String restricted = mappedSql("mapper/ocean/AccountPenaltyMapper.xml", statement, parameters).getSql();
        assertTrue(restricted.contains("ci.respons_id IN"));
        assertNotNull(CCJSqlParserUtil.parse(restricted));
    }

    /**
     * 从真实 Mapper XML 生成绑定 SQL。
     *
     * @param resource   Mapper XML 资源路径
     * @param statement  查询语句的完整标识
     * @param parameters SQL 绑定参数
     * @return 动态条件处理后的 SQL 与参数映射
     * @throws Exception 资源读取或 Mapper 解析失败时抛出
     */
    private BoundSql mappedSql(String resource, String statement, Map<String, Object> parameters) throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        try (Reader reader = Resources.getResourceAsReader(resource)) {
            new XMLMapperBuilder(reader, configuration, resource, configuration.getSqlFragments()).parse();
        }
        return configuration.getMappedStatement(statement).getBoundSql(parameters);
    }
}
