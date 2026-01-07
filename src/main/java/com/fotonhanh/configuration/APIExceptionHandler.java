package com.fotonhanh.configuration;


import com.fotonhanh.model.common.*;
import com.fotonhanh.model.ResultInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
@ResponseBody
public class APIExceptionHandler {
    Logger logger = LoggerFactory.getLogger(APIExceptionHandler.class);
    @ExceptionHandler(Exception.class)
    @ResponseStatus(value = HttpStatus.OK)
    public ResultInfo<?> handleAllException(Exception ex, WebRequest request) {
        ex.printStackTrace();
        logger.error("Error from :" + request.getContextPath() + " --Content: " + ex.getMessage());
        ResultInfo<?> resultInfo = new ResultInfo<>();
        resultInfo.setMessage(ex.getMessage());
        resultInfo.setStatus(ResultInfo.RESULT_NOK);
        return resultInfo;
    }
    @ExceptionHandler(AuthException.class)
    @ResponseStatus(value = HttpStatus.OK)
    public ResultInfo<?> handleSecurityException(AuthException ex, WebRequest request) {
        logger.error("Error from :" + request.getContextPath() + " --Content: " + ex.getMessage());
        ResultInfo<?> resultInfo = new ResultInfo<>();
        resultInfo.setMessage(ex.getMessage());
        resultInfo.setStatus(ResultInfo.UNAUTHENTICATED);
        return resultInfo;
    }
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(value = HttpStatus.OK)
    public ResultInfo<?> handleBusinessException(BusinessException ex, WebRequest request) {
        logger.error("Error from :" + request.getContextPath() + " --Content: " + ex.getMessage());
        ResultInfo<?> resultInfo = new ResultInfo<>();
        resultInfo.setMessage(ex.getMessage());
        resultInfo.setStatus(ResultInfo.RESULT_NOK);
        return resultInfo;
    }

    @ExceptionHandler(PreconditionFailedException.class)
    @ResponseStatus(value = HttpStatus.OK)
    public ResultInfo<?> handlePreconditionFailedException(PreconditionFailedException ex, WebRequest request) {
        logger.error("Error from :" + request.getContextPath() + " --Content: " + ex.getMessage());
        ResultInfo<?> resultInfo = new ResultInfo<>();
        resultInfo.setMessage(ex.getMessage());
        resultInfo.setStatus(ResultInfo.RESULT_NOK_PRECONDITION_FAILED);
        return resultInfo;
    }

    @ExceptionHandler(PreconditionRequiredException.class)
    @ResponseStatus(value = HttpStatus.OK)
    public ResultInfo<?> handlePreconditionRequiredException(PreconditionRequiredException ex, WebRequest request) {
        logger.error("Error from :" + request.getContextPath() + " --Content: " + ex.getMessage());
        ResultInfo<?> resultInfo = new ResultInfo<>();
        resultInfo.setMessage(ex.getMessage());
        resultInfo.setStatus(ResultInfo.RESULT_NOK_PRECONDITION_REQUIRED);
        return resultInfo;
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(value = HttpStatus.OK)
    public ResultInfo<?> handleConflictException(ConflictException ex, WebRequest request) {
        logger.error("Error from :" + request.getContextPath() + " --Content: " + ex.getMessage());
        ResultInfo<?> resultInfo = new ResultInfo<>();
        resultInfo.setMessage(ex.getMessage());
        resultInfo.setStatus(ResultInfo.RESULT_NOK_CONFLICT);
        return resultInfo;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultInfo<?> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        ex.printStackTrace();
        ResultInfo<?> resultInfo = new ResultInfo<>();
        resultInfo.setStatus(ResultInfo.RESULT_NOK);
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            resultInfo.setMessage(errorMessage);
        });
        return resultInfo;
    }
}