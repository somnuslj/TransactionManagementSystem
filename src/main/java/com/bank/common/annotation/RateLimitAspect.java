package com.bank.common.annotation;

import com.github.benmanes.caffeine.cache.Cache;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Aspect
@Component
public class RateLimitAspect {

    @Autowired
    private Cache<String, Long> rateLimitCache;

    private final ExpressionParser parser = new SpelExpressionParser();

    @Around("@annotation(com.bank.common.annotation.RateLimit)")
    public Object intercept(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        RateLimit annotation = signature.getMethod().getAnnotation(RateLimit.class);

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getResponse();

        // 解析SpEL表达式生成缓存Key
        String key = generateKey(annotation.key(), joinPoint, request);
        int limit = annotation.limit();
        int windowSeconds = annotation.window();

        // 获取当前时间窗口的计数器
        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - (windowSeconds * 1000L);

        // 使用缓存存储请求时间戳列表（简化版：只存最后一次时间）
        Long lastTime = rateLimitCache.getIfPresent(key);
        long now = System.currentTimeMillis();

        if (lastTime != null && lastTime > windowStart) {
            // 超出频率限制
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8"); // ✅ 设置内容类型和编码
            response.setCharacterEncoding("UTF-8"); // ✅ 额外保险
            response.getWriter().write("{\"接口被限流\": \"" + annotation.message() + "\"}");
            response.getWriter().flush(); // ✅ 立即输出
            return null;
        }

        // 更新缓存：记录本次请求时间
        rateLimitCache.put(key, now);

        // 继续执行方法
        return joinPoint.proceed();
    }

    private String generateKey(String spelExpression, ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        String[] paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
        Object[] args = joinPoint.getArgs();
        for (int i = 0; i < args.length; i++) {
            context.setVariable(paramNames[i], args[i]);
        }

        // 添加内置变量
        context.setVariable("ip", getClientIp(request));
        context.setVariable("request", request);

        return parser.parseExpression(spelExpression).getValue(context, String.class);
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty() && !"unknown".equalsIgnoreCase(xff)) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}