package com.jinkang.blogservice.handler;

import com.jinkang.blogservice.exception.FileUploadException;
import com.jinkang.blogservice.util.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FileUploadException.class)
    public JsonResult<Object> handleFileUploadException(FileUploadException e) {
        log.error("文件上传失败: {}", e.getMessage());
        return JsonResult.error(e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public JsonResult<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        log.error("文件大小超出限制: {}", e.getMessage());
        return JsonResult.error("文件大小超出限制，请上传小于10MB的文件");
    }

    @ExceptionHandler(Exception.class)
    public JsonResult<Object> handleException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);
        return JsonResult.error("系统异常，请稍后重试");
    }
}
