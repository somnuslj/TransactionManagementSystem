package com.bank.common.exception;

import com.bank.entity.response.AppResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 敏感信息正则（可扩展）
    private static final Pattern SENSITIVE_PATTERN = Pattern.compile(
            "(\\bat [\\w\\.$_]+)|(\\b[Cc]aused by: [\\w\\.$_]+)|" +
                    "(\\bsql .*?\\]|\\btable [\\w\"]+)|" +
                    "(\\bconstraint \\w+)|" +
                    "(\\bpath [\\w/\\\\.-]+)|" +
                    "(\\bfile [\\w/\\\\.-]+)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<AppResponse> handleBusinessException(BusinessException e) {
        String message = e.getMessage();
        return ResponseEntity.status(HttpStatus.OK)
                .body(AppResponse.failed(e.getErrorCode(), "Business msg: " + message));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<AppResponse> handleRuntimeException(RuntimeException e) {
        log.error(e.getMessage(), e);
        String message = getSafeMessage(e);
        return ResponseEntity.status(HttpStatus.OK)
                .body(AppResponse.failed(ExceptionType.SYSTEM_ERROR.getCode(), "System msg: " + message));
    }

    /**
     * 提取安全的异常消息（去除敏感信息）
     */
    private String getSafeMessage(Throwable ex) {
        // 1. 优先使用自定义业务异常的消息
        if (ex instanceof BusinessException) {
            return ex.getMessage();
        }

        // 2. 针对特定异常类型返回友好提示
        if (ex instanceof NullPointerException) {
            return "数据处理异常，请联系管理员";
        }
        if (ex instanceof IllegalArgumentException) {
            return "参数不合法，请检查输入";
        }
        if (ex.getMessage() != null &&
                (ex.getMessage().contains("constraint") ||
                        ex.getMessage().contains("duplicate"))) {
            return "数据已存在，操作失败";
        }
        if (ex instanceof DataAccessException) {
            return "数据操作异常，请稍后重试";
        }

        // 3. 默认情况：清理异常消息中的敏感信息
        String rawMsg = ex.getMessage();
        if (rawMsg == null || rawMsg.trim().isEmpty()) {
            return "系统繁忙，请稍后重试";
        }

        // 清理敏感信息（包名、SQL、表名等）
        String cleaned = SENSITIVE_PATTERN.matcher(rawMsg).replaceAll("");

        // 去除多余空格和换行
        cleaned = cleaned.trim().replaceAll("\\s+", " ");

        // 如果清理后为空，返回通用提示
        if (cleaned.isEmpty()) {
            return "操作失败，请稍后重试";
        }

        // 只返回消息的最后一句或关键部分（可选）
        String[] sentences = cleaned.split("[。;，!]");
        if (sentences.length > 0) {
            String last = sentences[sentences.length - 1].trim();
            return last.isEmpty() ? "操作失败" : last;
        }

        return cleaned.length() > 100 ? cleaned.substring(0, 100) + "..." : cleaned;
    }
}
