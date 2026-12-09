package server.monitor.backend.core.handler.exception;

import jakarta.annotation.Nonnull;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import server.monitor.backend.core.handler.exception.dto.ErrorResponseDto;
import server.monitor.backend.core.handler.exception.dto.FieldValidationErrorsDto;

import java.util.List;

@RestControllerAdvice
public class GlobalApiExtensionHandler {

    private static ResponseEntity<ErrorResponseDto> handleStandardException(
            @Nonnull Exception exception, @Nonnull ErrorCode errorCode) {
        final ErrorResponseDto errorResponseDto = ErrorResponseBuilder.build(errorCode);
        return ResponseEntity.status(errorCode.getHttpStatus()).body(errorResponseDto);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponseDto> handleBusinessException(BusinessException exception) {
        final ErrorResponseDto errorResponseDto =
                ErrorResponseBuilder.build(
                        exception.getErrorCode(), exception.getMessage(), exception.getErrors());
        return ResponseEntity.status(exception.getHttpStatus()).body(errorResponseDto);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodArgumentNotValid(
            @Nonnull final MethodArgumentNotValidException exception) {
        final ErrorCode errorCode = ErrorCode.BAD_REQUEST;
        final List<FieldValidationErrorsDto> invalidParameters =
                exception.getBindingResult().getFieldErrors().stream()
                        .map(
                                fieldError ->
                                        FieldValidationErrorsDto.builder()
                                                .errorCode(errorCode)
                                                .field(fieldError.getField())
                                                .message(fieldError.getDefaultMessage())
                                                .build())
                        .toList();

        final ErrorResponseDto errorResponseDto =
                ErrorResponseBuilder.build(errorCode, invalidParameters);
        return ResponseEntity.status(errorCode.getHttpStatus()).body(errorResponseDto);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(NoResourceFoundException exception) {
        final ErrorCode errorCode = ErrorCode.NOT_FOUND;
        return handleStandardException(exception, errorCode);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleUnknownPath(NoHandlerFoundException exception) {
        final ErrorCode errorCode = ErrorCode.NOT_FOUND;
        return handleStandardException(exception, errorCode);
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponseDto> handleMissingParam(MissingServletRequestParameterException e) {
        return handleStandardException(e, ErrorCode.MISSING_REQUEST_PARAMETER);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)   // зламаний JSON
    public ResponseEntity<ErrorResponseDto> handleUnreadable(HttpMessageNotReadableException e) {
        return handleStandardException(e, ErrorCode.BAD_REQUEST);
    }

    @ExceptionHandler(value = {Exception.class})
    public ResponseEntity<ErrorResponseDto> handleUncaughtException(
            final Exception exception, final ServletWebRequest request) {
        final ErrorResponseDto errorResponseDto =
                ErrorResponseBuilder.build(
                        Exception.class.getSimpleName(),
                        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseDto);
    }
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Version conflict, please try again");
        pd.setTitle("VERSION_CONFLICT");
        return pd;
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleMaxUpload(MaxUploadSizeExceededException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONTENT_TOO_LARGE, "File is very huge");
        pd.setTitle("FILE_TOO_LARGE");
        return pd;
    }
}
