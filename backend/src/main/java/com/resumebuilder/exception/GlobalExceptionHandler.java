package com.resumebuilder.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 全局异常处理器。
 * 统一捕获并格式化所有未处理的异常，返回标准化错误响应。
 *
 * @author Lion
 * @since V2.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务逻辑异常（RuntimeException）。
     * 对应用户输入错误、资源不存在、无权限等业务错误。
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * 参数校验异常（MethodArgumentNotValidException）。
     * 对应 @Valid 注解校验失败的情况。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());

        // 提取第一个校验错误消息
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("参数校验失败");

        body.put("error", message);
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * 请求体解析异常（HttpMessageNotReadableException）。
     * 对应 JSON 格式错误、空请求体等情况。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleMessageNotReadable(
            HttpMessageNotReadableException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "请求体格式错误或为空");
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * 通用异常兜底。
     * 对应未预期的服务器错误，返回 500 而不泄露内部信息。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", "服务器内部错误");
        return ResponseEntity.internalServerError().body(body);
    }
}
