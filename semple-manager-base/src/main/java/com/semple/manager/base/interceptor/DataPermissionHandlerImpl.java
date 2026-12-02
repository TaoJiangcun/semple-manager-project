package com.semple.manager.base.interceptor;

import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import com.semple.manager.base.annotation.DataPermission;
import com.semple.manager.base.aop.AuthorizeAspect;
import com.semple.manager.base.aop.SelectionScopeAspect;
import com.semple.manager.base.constants.BaseConstant;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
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
        if(CollectionUtils.isEmpty(menuMap)){
            menuMap = SelectionScopeAspect.DATA_AUTH_THREAD_LOCAL.get();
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
                        sqlString.append(" exists ").append("(select 1 from ").append(dataPermission.tableName()).append(" as k where FIND_IN_SET(k.id,").append(alias).append(".")
                                .append(filter).append(")").append("and k.respons_id = ").append("\'").append(userId).append("\'").append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_CREATEBY)){
                        sqlString.append(alias).append(".").append("create_by = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_HEAD)){
                        sqlString.append(alias).append(".")
                                .append(filter).append(" = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)){
                        sqlString.append("EXISTS (").append("select 1 from ").append(dataPermission.tableName()).append(" as k where k.id  =").append(alias).append(".")
                                .append(filter).append(" and (k.respons_id = ").append("\'").append(userId).append("\'")
                                .append(" or k.business_id = ").append("\'").append(userId).append("\'").append(")").append(")");
                    }
                }else if(StringUtils.isEmpty(alias)&& !StringUtils.isEmpty(field)){
                    if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS)){
                        sqlString.append("\'").append(userId).append("\'").append(" in ").append("(select k.respons_id from ").append(dataPermission.tableName()).append(" as k where FIND_IN_SET(k.id,").append(filter).append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_CREATEBY)){
                        sqlString.append("create_by = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_HEAD)){
                        sqlString.append(filter).append(" = ").append("\'").append(userId).append("\'");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS_BUSINESS)){
                        sqlString.append("EXISTS (").append("select 1 from ").append(dataPermission.tableName()).append(" as k where k.id  =")
                                .append(filter).append(" and (k.respons_id = ").append("\'").append(userId).append("\'")
                                .append(" or k.business_id = ").append("\'").append(userId).append("\'").append(")").append(")");
                    }
                }else{
                    sqlString.append("create_by = ").append("\'").append(userId).append("\'");
                }
            } else if (dataScope == BaseConstant.DATASCOPE_OWN_AND_SUBORDINATE) {
                List<String> userIdList = (List<String>)menuMap.get("userIdList");
                if (BaseConstant.DATA_SCOPE_FILED_HEAD.equals(field)) {
                    // 下属列表可能为空或未包含本人，直接负责人权限需始终包含当前用户。
                    userIdList = userIdList == null ? new ArrayList<>() : new ArrayList<>(userIdList);
                    if (!userIdList.contains(userId)) {
                        userIdList.add(userId);
                    }
                }
                if(!StringUtils.isEmpty(alias)&& !StringUtils.isEmpty(field)) {
                    if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS)){
                        sqlString.append("(").append(" exists ").append("(select 1 from ").append(dataPermission.tableName()).append(" as k where FIND_IN_SET(k.id,").append(alias).append(".")
                                .append(filter).append(")").append("and k.respons_id in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append( ",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")").append(")").append(")");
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
                        sqlString.append("EXISTS (").append("select 1 from ").append(dataPermission.tableName()).append(" as k where k.id  =").append(alias).append(".")
                                .append(filter).append(" and (k.respons_id in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")").append(" or k.business_id in ").append("(");

                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")").append(")").append(")");
                    }
                }else if(StringUtils.isEmpty(alias)&& !StringUtils.isEmpty(field)){
                    if(field.equals(BaseConstant.DATA_SCOPE_FILED_RESPONS)){
                        sqlString.append("(").append(" exists ").append("(select 1 from ").append(dataPermission.tableName()).append(" as k where FIND_IN_SET(k.id,")
                                .append(filter).append(")").append(" and k.respons_id in ").append("(");
                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        String sql = sqlString.toString();
                        sqlString.deleteCharAt(sql.lastIndexOf(","));
                        sqlString.append(")").append(")").append(")");
                    }else if(field.equals(BaseConstant.DATA_SCOPE_FILED_CREATEBY)){
                        sqlString.append("create_by in ").append("(");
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
                        sqlString.append("EXISTS (").append("select 1 from ").append(dataPermission.tableName()).append(" as k where k.id  =")
                                .append(filter).append(" and (k.respons_id in ").append("(");

                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")").append(" or k.business_id in ").append("(");

                        for (int i = 0; i < userIdList.size(); i++) {
                            sqlString.append("\'").append(userIdList.get(i)).append("\'").append(",");
                        }
                        sqlString.deleteCharAt(sqlString.toString().lastIndexOf(","));
                        sqlString.append(")").append(")").append(")");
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
