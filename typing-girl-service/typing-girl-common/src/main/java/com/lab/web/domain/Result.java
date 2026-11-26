package com.lab.web.domain;

import com.lab.util.MessageUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

import static com.lab.constant.TraceConstants.TRACE_ID;

/**
 * 业务接口统一响应。
 */
@Getter
@Setter
@Schema(description = "响应")
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int SUCCESS_CODE = 0;
    private static final String SUCCESS_MESSAGE = "success";

    /**
     * 业务结果码。
     */
    @Schema(description = "0 表示成功，其他值表示失败")
    private int code = SUCCESS_CODE;
    /**
     * 可展示给调用方的提示。
     */
    @Schema(description = "结果提示")
    private String msg = SUCCESS_MESSAGE;
    /**
     * 业务数据或空值。
     */
    @Schema(description = "业务数据")
    private T data;
    /**
     * 请求日志上下文中的流水号。
     */
    @Schema(description = "请求流水号")
    private String traceId = MDC.get(TRACE_ID);

    /**
     * 将当前响应设为成功并写入数据。
     */
    public Result<T> ok(T value) {
        code = SUCCESS_CODE;
        msg = SUCCESS_MESSAGE;
        data = value;
        return this;
    }

    /**
     * 创建空数据成功响应。
     */
    public static <T> Result<T> successful() {
        return new Result<>();
    }

    /**
     * 创建携带数据的成功响应。
     */
    public static <T> Result<T> successful(T value) {
        return new Result<T>().ok(value);
    }

    /**
     * 判断业务是否成功。
     */
    public boolean success() {
        return code == SUCCESS_CODE;
    }

    /**
     * 创建默认服务错误。
     */
    public Result<T> error() {
        return error(HttpStatus.INTERNAL_SERVER_ERROR.value());
    }

    /**
     * 按错误码读取本地化提示。
     */
    public Result<T> error(int errorCode) {
        return error(errorCode, MessageUtils.getMessage(errorCode));
    }

    /**
     * 设置公开错误提示并清空业务数据。
     */
    public Result<T> error(int errorCode, String message) {
        code = errorCode;
        msg = message;
        data = null;
        return this;
    }

    /**
     * 设置服务错误提示。
     */
    public Result<T> error(String message) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR.value(), message);
    }
}
