package com.semple.manager.base.aop;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.semple.manager.base.annotation.LogExecution;
import com.semple.manager.base.bean.vo.ColumnInfoVo;
import com.semple.manager.base.enums.ModifyTypeEnum;
import com.semple.manager.base.service.ocean.SysModifyLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zengzhewen
 * @date 2025/5/27 14:10
 * @description: 日志切面
 */
@Aspect
@Component
@Slf4j
public class AnnotatedMethodLoggerAspect {

    private static final ThreadLocal<Object> map = new ThreadLocal<>();

    @Autowired
    private SysModifyLogService sysModifyLogService;


    /**
     * 切点：匹配带有 @LogExecution 注解的方法
     */
    @Pointcut(value = "@annotation(com.semple.manager.base.annotation.LogExecution)")
    public void pointCut() {
    }

    /**
     * 方法执行前
     * @param joinPoint
     * @param logExecution
     */
    @Before("pointCut()&&@annotation(logExecution)")
    public void beforeMethod(JoinPoint joinPoint, LogExecution logExecution) {
        Object target = joinPoint.getTarget(); // 获取目标对象（Service 实例）
        log.info("前置通知 - 当前方法所属的 Service 实例: " + target.getClass().getSimpleName());
        try {

            Map<String, Object> params = buildParam(joinPoint);
            String id = String.valueOf(params.get(logExecution.idField()));

            Object before = queryData(joinPoint, id);
            map.set(before);

        } catch (Exception e) {
            log.error("调用 baseMapper.selectById 失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 方法执行后
     * @param joinPoint
     * @param logExecution
     */
    @AfterReturning("pointCut()&&@annotation(logExecution)")
    public void afterMethod(JoinPoint joinPoint, LogExecution logExecution) {
        Object target = joinPoint.getTarget(); // 获取目标对象（Service 实例）
        log.info("后置通知 - 当前方法所属的 Service 实例: " + target.getClass().getSimpleName());
        try {

            Map<String, Object> params = buildParam(joinPoint);
            String id = String.valueOf(params.get(logExecution.idField()));

            Object after = queryData(joinPoint, id);

            //发生了实际数据修改，才记录
            if (this.isModify(logExecution.typeEnum(), map.get(), after)) {
                sysModifyLogService.saveLog(logExecution.typeEnum(), Long.valueOf(id), logExecution.platformId(), map.get(), after);
            }

        } catch (Exception e) {
            log.error("调用 baseMapper.selectById 失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            map.remove();
        }
    }

    /**
     * 拦截异常操作
     *
     * @param joinPoint 切点
     * @param e 异常
     */
    @AfterThrowing(value = "pointCut()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Exception e) {
        map.remove();
    }

    /**
     * 构建请求参数
     * @param joinPoint
     * @return
     */
    public Map<String, Object> buildParam(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        Map<String, Object> paramMap = new HashMap<>();

        for (int i = 0; i < parameterNames.length; i++) {
            String paramName = parameterNames[i];
            Object paramValue = args[i];

            // 忽略 HttpServletRequest / HttpServletResponse
            if (paramValue instanceof HttpServletRequest ||
                    paramValue instanceof HttpServletResponse) {
                continue;
            }

            paramMap.put(paramName, paramValue);
        }

        Object firstValue = paramMap.values().iterator().next();
        return JSONUtil.toBean(JSONUtil.toJsonStr(firstValue), Map.class);
    }

    /**
     * 查询数据
     * @param joinPoint
     * @param id
     * @return
     */
    public Object queryData(JoinPoint joinPoint, String id) {
        // 获取 baseMapper
        BaseMapper<?> baseMapper = ((IService<?>) joinPoint.getTarget()).getBaseMapper();

        if (StringUtils.isBlank(id)) {
            return null;
        }
        return baseMapper.selectById(id);
    }

    /**
     * 是否发生实际修改
     * @param typeEnum
     * @param beforeData
     * @param afterData
     * @return
     */
    public boolean isModify(ModifyTypeEnum typeEnum, Object beforeData, Object afterData) {
        List<ColumnInfoVo> columnInfoVoList = typeEnum.getColumnInfoVoList();

        Map<String, ColumnInfoVo> columnMap = columnInfoVoList.stream().collect(Collectors.toMap(ColumnInfoVo::getColumnName, Function.identity()));

        Map<String, Object> before = JSONUtil.toBean(JSONUtil.toJsonStr(beforeData), Map.class);
        Map<String, Object> after = JSONUtil.toBean(JSONUtil.toJsonStr(afterData), Map.class);

        for (Map.Entry<String, Object> entry : before.entrySet()) {
            if (!columnMap.containsKey(entry.getKey())) {
                continue;
            }
            Object beforeValue = entry.getValue();
            Object afterValue = after.get(entry.getKey());
            if (!ObjectUtil.equal(beforeValue, afterValue)) {
                return true;
            }
        }
        return false;
    }

}
