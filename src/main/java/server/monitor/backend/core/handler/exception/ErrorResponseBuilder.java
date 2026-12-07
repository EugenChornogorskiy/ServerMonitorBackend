package server.monitor.backend.core.handler.exception;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.util.CollectionUtils;
import server.monitor.backend.core.handler.exception.dto.ErrorResponseDto;
import server.monitor.backend.core.handler.exception.dto.FieldValidationErrorsDto;

public final class ErrorResponseBuilder {
    private ErrorResponseBuilder() {}

    public static ErrorResponseDto build(final String errorCode, final String message) {
        return buildDetails(errorCode, message);
    }

    public static ErrorResponseDto build(final ErrorCode errorCode) {
        return buildDetails(errorCode.getName(), errorCode.getMessage());
    }

    public static ErrorResponseDto build(
            final ErrorCode errorCode, final List<FieldValidationErrorsDto> errors) {
        return buildDetails(errorCode.getName(), errorCode.getMessage(), errors);
    }

    public static ErrorResponseDto build(
            final String errorCode,
            final String message,
            final List<FieldValidationErrorsDto> errors) {
        return buildDetails(errorCode, message, errors);
    }

    private static ErrorResponseDto buildDetails(final String errorCode, final String message) {
        return buildDetails(errorCode, message, null);
    }

    private static ErrorResponseDto buildDetails(
            final String errorCode,
            final String message,
            final List<FieldValidationErrorsDto> errors) {
        final ErrorResponseDto errorResponseDetails = new ErrorResponseDto();
        errorResponseDetails.setErrorCode(errorCode);
        errorResponseDetails.setMessage(message);
        errorResponseDetails.setTimestamp(LocalDateTime.now());
        if (!CollectionUtils.isEmpty(errors)) {
            errorResponseDetails.setErrors(errors);
        }
        return errorResponseDetails;
    }
}
