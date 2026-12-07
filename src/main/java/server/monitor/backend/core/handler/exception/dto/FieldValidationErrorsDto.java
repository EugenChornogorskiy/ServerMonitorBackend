package server.monitor.backend.core.handler.exception.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import server.monitor.backend.core.handler.exception.ErrorCode;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldValidationErrorsDto {
    private ErrorCode errorCode;
    private String field;
    private String message;
}
