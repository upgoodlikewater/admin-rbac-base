package com.example.admin.common;

import lombok.Data;

/**
 * 统一响应结构。
 *
 * <p>约定：{@code code = 0} 表示成功；其余为错误码（400 参数错误、401 未登录、403 无权限、500 服务端异常）。</p>
 */
@Data
public class R<T> {

    private int code;
    private String msg;
    private T data;

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = 0;
        r.msg = "ok";
        r.data = data;
        return r;
    }

    public static <T> R<T> fail(int code, String msg) {
        R<T> r = new R<>();
        r.code = code;
        r.msg = msg;
        return r;
    }
}
