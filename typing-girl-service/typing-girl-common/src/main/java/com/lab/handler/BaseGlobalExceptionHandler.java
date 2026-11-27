package com.lab.handler;

import com.lab.exception.GlobalException;
import com.lab.web.domain.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletResponse;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class BaseGlobalExceptionHandler {
    /** 返回公开业务码，隐藏内部排查信息。 */
    @ExceptionHandler(GlobalException.class)
    public Result<String> handleGlobalException(GlobalException ex, HttpServletResponse response) {
        HttpStatus status = HttpStatus.resolve(ex.getCode());
        response.setStatus(status != null && status.isError() ? status.value() : HttpStatus.BAD_REQUEST.value());
        if (status != null && status.is5xxServerError()) {
            log.error("业务处理失败，错误码 {}", ex.getCode(), ex);
        }
        return new Result<String>().error(ex.getCode(), ex.getMsg());
    }

    /** 保留认证、限流和上下游服务的 HTTP 状态与响应头。 */
    @ExceptionHandler(ResponseStatusException.class)
    public Result<String> handleStatus(ResponseStatusException ex, HttpServletResponse response) {
        ex.getResponseHeaders().forEach((name, values) -> values.forEach(value -> response.addHeader(name, value)));
        if (ex.getStatus().is5xxServerError()) {
            log.error("服务请求失败，状态码 {}", ex.getStatus().value(), ex);
        }
        // 异常原因可能含上游细节，仅向客户端公开标准提示。
        return error(response, ex.getStatus(), ex.getStatus().getReasonPhrase());
    }

    /** 方法不匹配时保留客户端可用的请求方式。 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<String> handleUnsupportedMethod(HttpRequestMethodNotSupportedException ex, HttpServletResponse response) {
        if (ex.getSupportedMethods() != null) {
            response.setHeader(HttpHeaders.ALLOW, String.join(", ", ex.getSupportedMethods()));
        }
        // 保留 HTTP 405 和统一结果体。
        return error(response, HttpStatus.METHOD_NOT_ALLOWED, "请求方式不支持");
    }

    /** 返回字段校验提示，不包含提交的值。 */
    @ExceptionHandler(BindException.class)
    public Result<String> handleValidation(BindException ex, HttpServletResponse response) {
        String message = ex.getBindingResult().getFieldErrors().stream().map(field -> field.getField() + ": " + field.getDefaultMessage()).collect(Collectors.joining("; "));
        // 返回可以定位到字段的错误。
        return error(response, HttpStatus.BAD_REQUEST, message);
    }

    /** 请求体、类型或约束错误统一归为无效参数。 */
    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class, HttpMessageNotReadableException.class, TypeMismatchException.class, ServletRequestBindingException.class, MissingServletRequestPartException.class})
    public Result<String> handleInvalidParameter(HttpServletResponse response) {
        // 隐藏原始参数和反序列化细节。
        return error(response, HttpStatus.BAD_REQUEST, "参数校验失败");
    }

    /** 返回服务器支持的请求媒体类型。 */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public Result<String> handleUnsupportedMedia(HttpMediaTypeNotSupportedException ex, HttpServletResponse response) {
        if (!ex.getSupportedMediaTypes().isEmpty()) {
            response.setHeader(HttpHeaders.ACCEPT, MediaType.toString(ex.getSupportedMediaTypes()));
        }
        // 保留媒体类型错误状态。
        return error(response, HttpStatus.UNSUPPORTED_MEDIA_TYPE, "请求媒体类型不支持");
    }

    /** 客户端要求的响应格式不可用。 */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public Result<String> handleNotAcceptable(HttpServletResponse response) {
        // 返回内容协商状态。
        return error(response, HttpStatus.NOT_ACCEPTABLE, "响应媒体类型不支持");
    }

    /** 未匹配到接口。 */
    @ExceptionHandler(NoHandlerFoundException.class)
    public Result<String> handleNotFound(HttpServletResponse response) {
        // 返回资源不存在的状态。
        return error(response, HttpStatus.NOT_FOUND, "接口不存在");
    }

    /** 异步请求超过服务器等待时限。 */
    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public Result<String> handleTimeout(HttpServletResponse response) {
        // 客户端可稍后重试。
        return error(response, HttpStatus.SERVICE_UNAVAILABLE, "请求超时");
    }

    /** 数据唯一约束冲突。 */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<String> handleDuplicateKey(HttpServletResponse response) {
        // 保留已有记录冲突的含义。
        return error(response, HttpStatus.CONFLICT, "记录已存在");
    }

    /** 服务端转换配置或路径绑定错误优先于父类型的参数错误处理。 */
    @ExceptionHandler({ConversionNotSupportedException.class, MissingPathVariableException.class})
    public Result<String> handleServerBindingError(Exception ex, HttpServletResponse response) {
        // 按内部错误记录并返回 500。
        return handleUnexpected(ex, response);
    }

    /** 未匹配到专用处理器的异常统一记录并返回 500。 */
    @ExceptionHandler(Exception.class)
    public Result<String> handleUnexpected(Exception ex, HttpServletResponse response) {
        log.error("请求处理失败", ex);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new Result<String>().error();
    }

    /** 同步设置 HTTP 状态与 Result 业务码。 */
    private Result<String> error(HttpServletResponse response, HttpStatus status, String message) {
        response.setStatus(status.value());
        return new Result<String>().error(status.value(), message);
    }
}
