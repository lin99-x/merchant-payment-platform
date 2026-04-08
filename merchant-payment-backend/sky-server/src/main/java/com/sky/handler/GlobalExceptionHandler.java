package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;

import org.postgresql.util.PSQLException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for handling exceptions thrown by controllers and returning standardized error responses
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Catch and handle exceptions
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("Exception occurred: {}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * Handle SQL exceptions
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(PSQLException ex) {
        String message = ex.getMessage();
        log.info("PSQLException: {}", message);
        if (message.contains("duplicate key")) {
            String msg = "Duplicate entry";
            return Result.error(msg);
        } else {
            return Result.error(MessageConstant.UNKNOWN_ERROR);
        }
    }

}
