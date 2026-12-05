package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 公共字段自动填充切面
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {

    /**
     * 切入点：拦截 mapper 包下所有标注了 @AutoFill 的方法
     */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointcut() {
    }

    /**
     * 前置通知，在 mapper 方法执行前为实体填充公共字段
     *
     * @param joinPoint 连接点
     */
    @Before("autoFillPointcut()")
    public void autoFill(JoinPoint joinPoint) {
        log.info("开始进行公共字段自动填充...");

        // 1、获取方法上的操作类型
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        if (autoFill == null) {
            return;
        }
        OperationType operationType = autoFill.value();

        // 2、获取方法参数中的实体对象（约定第一个参数为实体）
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0 || args[0] == null) {
            return;
        }
        Object entity = args[0];

        // 3、准备填充的数据
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        // 4、根据操作类型反射赋值
        if (operationType == OperationType.INSERT) {
            invokeSetter(entity, AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class, now);
            invokeSetter(entity, AutoFillConstant.SET_CREATE_USER, Long.class, currentId);
            invokeSetter(entity, AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class, now);
            invokeSetter(entity, AutoFillConstant.SET_UPDATE_USER, Long.class, currentId);
        } else if (operationType == OperationType.UPDATE) {
            invokeSetter(entity, AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class, now);
            invokeSetter(entity, AutoFillConstant.SET_UPDATE_USER, Long.class, currentId);
        }
    }

    /**
     * 反射调用实体的 setter 方法
     *
     * @param entity     实体对象
     * @param methodName setter 方法名
     * @param paramType  参数类型
     * @param value      参数值
     */
    private void invokeSetter(Object entity, String methodName, Class<?> paramType, Object value) {
        try {
            Method method = entity.getClass().getDeclaredMethod(methodName, paramType);
            method.invoke(entity, value);
        } catch (NoSuchMethodException e) {
            log.warn("实体 {} 不存在方法 {}({})，跳过该字段填充",
                    entity.getClass().getSimpleName(), methodName, paramType.getSimpleName());
        } catch (Exception e) {
            throw new RuntimeException("公共字段自动填充失败：" + methodName, e);
        }
    }
}
