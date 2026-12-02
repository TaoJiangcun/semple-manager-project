package com.semple.manager.report.interceptor;

import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import com.semple.common.core.constants.BaseConstant;
import com.semple.manager.report.annotation.DataPermission;
import com.semple.manager.report.aop.AuthorizeAspect;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.Parenthesis;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * @ClassName DataPermissionHandler
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/19 11:06
 * @Version 1.0
 */
@Slf4j
@Component
public class DataPermissionHandlerImpl implements DataPermissionHandler {




    /***
     * 获取数据权限 SQL 片段表达式
     * @author aofaming
     * @date 2024/7/19 11:55
     * @param where   待执行 SQL Where 条件表达式
     * @param mappedStatementId           根据该参数可以判断具体执行方法
     * @return Expression
     */
    @SneakyThrows(Exception.class)
    @Override
    public Expression getSqlSegment(Expression where, String mappedStatementId) {
        Map<String, Object> menuMap = AuthorizeAspect.DATA_AUTH_THREAD_LOCAL.get();
        if (menuMap == null || menuMap.isEmpty()) {
            return where;
        }
        Boolean isAdmin = (Boolean) menuMap.get("isAdmin");
        StringBuilder sqlString = new StringBuilder();
        if (!isAdmin) {
            String userId = String.valueOf(menuMap.get("useId"));
            String deptId = String.valueOf(menuMap.get("deptId"));
            DataPermission dataPermission = findAnnotation(mappedStatementId);
            String alias = dataPermission.alias();
            String field = dataPermission.filed();
            String filter = dataPermission.filter();
            Integer dataScope =  (Integer) menuMap.get("dataScope");
            if (dataScope == BaseConstant.DATASCOPE_OWN) {
                if(!StringUtils.isEmpty(alias)&& !StringUtils.isEmpty(field)) {
                    if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS)){
                        sqlString.append("(select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(alias).append(".")
                                .append(filter).append(")").append(" = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_CREATEBY)){
                        sqlString.append(alias).append(".").append("create_by = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_HEAD)){
                        sqlString.append(alias).append(".")
                                .append(filter).append(" = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)){
                        sqlString.append("((select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(alias).append(".")
                                .append(filter).append(")").append(" = ").append("\'").append(userId).append("\'")
                                .append(" or (select k.business_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(alias).append(".")
                                .append(filter).append(")").append(" = ").append("\'").append(userId).append("\'").append(")");
                    }
                }else if(StringUtils.isEmpty(alias)&& !StringUtils.isEmpty(field)){
                    if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS)){
                        sqlString.append("(select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(filter).append(")").append(" = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_CREATEBY)){
                        sqlString.append(alias).append(".").append("create_by = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_HEAD)){
                        sqlString.append(filter).append(" = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)){
                        sqlString.append("((select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(filter).append(")").append(" = ").append("\'").append(userId).append("\'")
                                .append(" or (select k.business_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(filter).append(")").append(" = ").append("\'").append(userId).append("\'").append(")");
                    }
                }else{
                    sqlString.append("create_by = ").append("\'").append(userId).append("\'");
                }
            } else if (dataScope == BaseConstant.DATASCOPE_OWN_AND_SUBORDINATE) {
                List<String> userIdList = (List<String>)menuMap.get("userIdList");
                if(!StringUtils.isEmpty(alias)&& !StringUtils.isEmpty(field)) {
                    if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS)){
                        sqlString.append("(select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(alias).append(".")
                                .append(filter).append(")").append(" in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_CREATEBY)){
                        sqlString.append(alias).append(".").append("create_by in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_HEAD)){
                        sqlString.append(alias).append(".")
                                .append(filter).append(" in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)){
                        sqlString.append("((select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(alias).append(".")
                                .append(filter).append(")").append(" in ").append("(");

                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")");

                        sqlString.append(" or (select k.business_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(alias).append(".")
                                .append(filter).append(")").append(" in ").append("(");

                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")").append(")");

                    }
                }else if(StringUtils.isEmpty(alias)&& !StringUtils.isEmpty(field)){
                    if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS)){
                        sqlString.append("(select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(filter).append(")").append(" in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_CREATEBY)){
                        sqlString.append(alias).append(".").append("create_by in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_HEAD)){
                        sqlString.append(filter).append(" in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)){
                        sqlString.append("((select k.respons_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(filter).append(")").append(" in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")");

                        sqlString.append("or (select k.business_id from ").append(dataPermission.tableName()).append(" as k where k.id = ").append(filter).append(")").append(" in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")").append(")");
                    }

                }else{
                    sqlString.append("create_by in ").append("(");
                    for (int i = 0; i < userIdList.size(); i++) {
                        sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                    }
                    String sql = sqlString.toString();
                    sqlString.deleteCharAt(sql.lastIndexOf(","));
                    sqlString.append(")");
                }

            } else if (dataScope  == BaseConstant.DATASCOPE_ALL) {


            } else if(dataScope == BaseConstant.DATASCOPE_NO_AUTH){
                sqlString.append(" 1 != 1");
            }

            if (!StringUtils.isEmpty(sqlString.toString())) {
                Expression expression = CCJSqlParserUtil.parseExpression(sqlString.toString());
                // 数据权限使用单独的括号 防止与其他条件冲突
                if (null != where) {
                    return new AndExpression(where, expression);
                } else {
                    return expression;
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }


    public DataPermission findAnnotation(String id) {
        try {
            String classPath = id.substring(0, id.lastIndexOf("."));
            Class<?> aClass = Class.forName(classPath);
            // 判断该方法上是否存在DataScopeIgnore注解
            String methodName = id.substring(id.lastIndexOf(".") + 1);
            if (methodName.contains("-")&&methodName.contains("_")) {
                methodName = methodName.split("-")[0];
            }else if(methodName.contains("_")){
                methodName = methodName.split("_")[0];
            }
            for (Method method : aClass.getDeclaredMethods()) {
                // 判断方法上是否带有自定义@DataPermission
                if (methodName.equals(method.getName())) {
                    DataPermission dataPermission = method.getAnnotation(DataPermission.class);
                    if (dataPermission != null) {
                        return dataPermission;
                    } else {
                        return null;
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            // 解析DataScopeIgnore出现异常,默认当作需要做数据权限控制
            log.error("未找到类");
        }
        return null;
    }





}
