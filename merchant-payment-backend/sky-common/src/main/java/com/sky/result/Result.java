package com.sky.result;

import lombok.Data;

import java.io.Serializable;

/**
 * Standard API response wrapper
 * @param <T>
 */
@Data
public class Result<T> implements Serializable {

    private Integer code; // Code: 1 for success, 0 and other numbers for failure
    private String msg; // Error message
    private T data; // Data

    public static <T> Result<T> success() {
        Result<T> result = new Result<T>();
        result.code = 1;
        return result;
    }

    public static <T> Result<T> success(T object) {
        Result<T> result = new Result<T>();
        result.data = object;
        result.code = 1;
        return result;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<T>();
        result.msg = msg;
        result.code = 0;
        return result;
    }

}
