package com.competition.common.result;

import com.competition.common.enums.ResultCode;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应包装类
 */
@Data
public class R<T> implements Serializable {

    private Integer code;
    private String message;
    private T data;

    public static <T> R<T> ok() {
        return restResult(null, ResultCode.SUCCESS);
    }

    public static <T> R<T> ok(T data) {
        return restResult(data, ResultCode.SUCCESS);
    }

    public static <T> R<T> fail(String message) {
        return restResult(null, ResultCode.FAIL.getCode(), message);
    }

    public static <T> R<T> fail(ResultCode resultCode) {
        return restResult(null, resultCode);
    }

    public static <T> R<T> fail(Integer code, String message) {
        return restResult(null, code, message);
    }

    private static <T> R<T> restResult(T data, ResultCode resultCode) {
        return restResult(data, resultCode.getCode(), resultCode.getMessage());
    }

    private static <T> R<T> restResult(T data, Integer code, String message) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMessage(message);
        r.setData(data);
        return r;
    }
}
