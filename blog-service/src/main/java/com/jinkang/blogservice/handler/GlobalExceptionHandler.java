package com.jinkang.blogservice.handler;

import com.jinkang.blogservice.exception.FileUploadException;
import com.jinkang.blogservice.util.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.stream.Collectors;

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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public JsonResult<Object> handleValidationException(MethodArgumentNotValidException e) {
        String errors = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数校验失败: {}", errors);
        return JsonResult.error("参数校验失败: " + errors);
    }

    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e, HttpServletRequest request, HttpServletResponse response) {
        log.error("系统异常: {}", e.getMessage(), e);

        // 检查是否是 SSE 请求
        String acceptHeader = request.getHeader("Accept");
        if (acceptHeader != null && acceptHeader.contains(MediaType.TEXT_EVENT_STREAM_VALUE)) {
            // SSE 请求，直接写入SSE格式的错误消息到响应
            try {
                response.setContentType("text/event-stream;charset=UTF-8");
                response.getWriter().write("data: {\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}\n\n");
                response.getWriter().flush();
            } catch (IOException ioException) {
                log.error("写入SSE错误响应失败", ioException);
            }
            return null;
        }

        return JsonResult.error("系统异常，请稍后重试");
    }
}
