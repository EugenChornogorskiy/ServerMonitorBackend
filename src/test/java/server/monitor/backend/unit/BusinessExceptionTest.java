package server.monitor.backend.unit;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import server.monitor.backend.core.handler.exception.BusinessException;
import server.monitor.backend.core.handler.exception.BusinessExceptionReason;
import server.monitor.backend.core.handler.exception.ErrorCode;
import server.monitor.backend.core.handler.exception.dto.FieldValidationErrorsDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BusinessExceptionTest {
    @Test
    void createBusinessExceptionHttpOverwrite() {
        BusinessException ex = new BusinessException(BusinessExceptionReason.DELIVERY_IN_PROGRESS, HttpStatus.NOT_FOUND);;
        assertEquals(BusinessExceptionReason.DELIVERY_IN_PROGRESS.getErrorCode(), ex.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, ex.getHttpStatus());
    }
    @Test
    void createBusinessExceptionParameters() {
        BusinessException ex = new BusinessException(BusinessExceptionReason.DELIVERY_IN_PROGRESS, 42L);;
        assertEquals(String.format(BusinessExceptionReason.DELIVERY_IN_PROGRESS.getMessage(), 42L), ex.getMessage());
    }
    @Test
    void createBusinessExceptionFieldError() {
        BusinessException ex = new BusinessException(BusinessExceptionReason.DELIVERY_IN_PROGRESS, List.of(new FieldValidationErrorsDto(ErrorCode.BAD_REQUEST,"args","BAD_REQUEST")));;
        assertEquals(1, ex.getErrors().size());
        assertEquals(ErrorCode.BAD_REQUEST, ex.getErrors().getFirst().getErrorCode());
        assertEquals("args", ex.getErrors().getFirst().getField());
        assertEquals("BAD_REQUEST", ex.getErrors().getFirst().getMessage());
    }
}
