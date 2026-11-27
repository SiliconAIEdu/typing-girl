package com.lab.handler;

import com.lab.web.domain.Result;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;

/**
 * 统一容器错误转发（包括过滤器拒绝和不存在的路径）的响应体。
 */
@RestController
public class ResultErrorController implements ErrorController {
    /**
     * 使用容器提供的状态码，避免泄露内部异常消息。
     */
    @RequestMapping("${server.error.path:${error.path:/error}}")
    public Result<String> error(HttpServletRequest request, HttpServletResponse response) {
        Object value = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        HttpStatus status = value instanceof Integer code ? HttpStatus.resolve(code) : null;
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status.value());
        return new Result<String>().error(status.value(), status.getReasonPhrase());
    }
}
