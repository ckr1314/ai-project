package com.note.common;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class R {
    private Integer code;
    private String message;
    private Object data;

    private R() {}

    public static R ok() {
        R r = new R();
        r.code = 200;
        r.message = "success";
        return r;
    }

    public static R ok(Object data) {
        R r = ok();
        r.data = data;
        return r;
    }

    public static R ok(String message, Object data) {
        R r = ok(data);
        r.message = message;
        return r;
    }

    public static R error(String message) {
        R r = new R();
        r.code = 500;
        r.message = message;
        return r;
    }

    public static R error(Integer code, String message) {
        R r = new R();
        r.code = code;
        r.message = message;
        return r;
    }

    public R put(String key, Object value) {
        if (this.data == null || !(this.data instanceof Map)) {
            Map<String, Object> map = new HashMap<>();
            if (this.data != null) {
                map.put("value", this.data);
            }
            this.data = map;
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) this.data;
        map.put(key, value);
        return this;
    }
}
