package com.hutu.client.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

/**
 * AI响应时间切面
 */
@Aspect
@Component
@Slf4j
public class AiRespTimeAspect {


    /**
     * 第一个*表示返回类型，*表示所有包，..*表示包下(子包)的所有类，*表示所有方法 （..)表示所有参数
     */
    @Around("execution(* com.hutu.client.service.impl..*.*(..))")
    public Object recordAiRespTime(ProceedingJoinPoint joinPoint) throws Throwable {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Object proceed = joinPoint.proceed();
        stopWatch.stop();
        log.info("AI响应时间：{}ms", stopWatch.getTotalTimeMillis());
        return proceed;
    }

}
