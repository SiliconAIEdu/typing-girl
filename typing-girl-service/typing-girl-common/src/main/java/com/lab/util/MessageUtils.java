package com.lab.util;

import org.springframework.context.i18n.LocaleContextHolder;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public final class MessageUtils {
    private MessageUtils() {
    }

    /**
     * 依据当前请求语言解析业务错误码及其占位参数。
     */
    public static String getMessage(int code, String... params) {
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.messages", LocaleContextHolder.getLocale());
        String key = String.valueOf(code);
        return new MessageFormat(bundle.getString(key), LocaleContextHolder.getLocale()).format(params);
    }

}
