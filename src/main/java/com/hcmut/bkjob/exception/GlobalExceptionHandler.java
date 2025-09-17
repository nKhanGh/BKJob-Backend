//package com.hcmut.bkjob.exception;
//
//import com.hcmut.bkjob.dto.ApiResponse;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//    @ExceptionHandler(value = AppException.class)
//    public ResponseEntity<ApiResponse<Void>> handleException(AppException e) {
//        ErrorCode errorCode = e.getErrorCode();
//
//        return ResponseEntity.status(errorCode.getStatusCode()).body(
//                ApiResponse.<Void>builder()
//                        .code(errorCode.getCode())
//                        .message(errorCode.getMessage())
//                        .build()
//        );
//    }
//}
