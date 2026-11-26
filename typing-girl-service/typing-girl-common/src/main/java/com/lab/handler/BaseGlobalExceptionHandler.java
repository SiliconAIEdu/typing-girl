package com.lab.handler;

import com.lab.web.domain.Result;
import com.lab.exception.GlobalException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import org.springframework.validation.BindException;

import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class BaseGlobalExceptionHandler extends ResponseEntityExceptionHandler {
    /**
     * 统一 MVC 异常响应，保留框架生成的 Allow 等协议头。
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatus status, WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("MVC 请求处理失败", ex);
        }
        String message = status.getReasonPhrase();
        if (ex instanceof BindException validation) {
            message = validation.getBindingResult().getFieldErrors().stream().map(error -> error.getField() + ": " + error.getDefaultMessage()).collect(Collectors.joining("; "));
        }
        return new ResponseEntity<>(new Result<Void>().error(status.value(), message), headers, status);
    }

    /**
     * 公开业务错误码和提示，内部明细与异常原因仅供服务端排查。
     */
    @ExceptionHandler(GlobalException.class)
    public ResponseEntity<Result<Void>> handleGlobalException(GlobalException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getCode());
        if (status == null || !status.isError()) {
            status = HttpStatus.BAD_REQUEST;
        }
        if (status.is5xxServerError()) {
            log.error("业务处理失败，错误码 {}", ex.getCode(), ex);
        }
        return ResponseEntity.status(status).body(new Result<Void>().error(ex.getCode(), ex.getMsg()));
    }

    /**
     * 保留认证和会话逻辑给出的状态码。
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Result<Void>> handleStatus(ResponseStatusException ex) {
        HttpStatus status = ex.getStatus();
        return new ResponseEntity<>(new Result<Void>().error(status.value(), status.getReasonPhrase()), ex.getResponseHeaders(), status);
    }

    /**
     * 请求参数不符合约束。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleInvalidParameter() {
        return ResponseEntity.badRequest().body(new Result<Void>().error(HttpStatus.BAD_REQUEST.value(), "参数校验失败"));
    }

    /**
     * 数据唯一约束冲突。
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<Void>> handleDuplicateKey() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new Result<Void>().error(HttpStatus.CONFLICT.value(), "记录已存在"));
    }

    /**
     * 未预期异常仅在服务端保留堆栈。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleUnexpected(Exception ex) {
        log.error("请求处理失败", ex);
        return ResponseEntity.internalServerError().body(new Result<Void>().error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "服务内部错误"));
    }
}
