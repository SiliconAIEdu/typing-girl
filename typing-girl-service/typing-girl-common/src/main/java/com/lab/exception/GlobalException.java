package com.lab.exception;

import com.lab.util.MessageUtils;
import org.springframework.http.HttpStatus;

/**
 * 全局异常
 *
 * @author shaoyingle
 */
public class GlobalException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    /**
     * 错误明细，内部调试错误
     * <p>
     * 和 {@link GlobalException#getDetailMessage()} 一致的设计
     */
    private String detailMessage;
    /**
     * 错误码
     */
    private int code;
    /**
     * 错误提示
     */
    private String msg;

    /**
     * 空构造方法，避免反序列化问题
     */
    public GlobalException() {
    }

    public String getDetailMessage() {
        return detailMessage;
    }

    public GlobalException setDetailMessage(String detailMessage) {
        this.detailMessage = detailMessage;
        return this;
    }

    public GlobalException(int code) {
        this(code, new String[0]);

    }

    public GlobalException(int code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    public GlobalException(int code, String... params) {
        this(code, MessageUtils.getMessage(code, params));
    }

    public GlobalException(int code, Throwable e) {
        this(code, e, new String[0]);
    }

    public GlobalException(int code, Throwable e, String... params) {
        super(MessageUtils.getMessage(code, params), e);
        this.code = code;
        this.msg = super.getMessage();
    }

    public GlobalException(String msg) {
        super(msg);
        this.code = HttpStatus.INTERNAL_SERVER_ERROR.value();
        this.msg = msg;
    }

    public GlobalException(String msg, Throwable e) {
        super(msg, e);
        this.code = HttpStatus.INTERNAL_SERVER_ERROR.value();
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}
