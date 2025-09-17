package com.hcmut.bkjob.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error!", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_NOT_FOUND(400, "User not found", HttpStatus.BAD_REQUEST),
    PASSWORD_INCORRECT(400, "Password incorrect", HttpStatus.BAD_REQUEST),

    JOB_NOT_FOUND(400, "Job not found", HttpStatus.BAD_REQUEST),
    INDUSTRY_NOT_FOUND(400, "Industry not found", HttpStatus.BAD_REQUEST),
    RECRUITER_NOT_FOUND(400, "Recruiter not found", HttpStatus.BAD_REQUEST),
    ;


    int code;
    String message;
    HttpStatusCode statusCode;
}
