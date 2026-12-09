package server.monitor.backend.core.handler.exception;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import server.monitor.backend.core.handler.exception.dto.FieldValidationErrorsDto;

@Getter
@AllArgsConstructor
public enum BusinessExceptionReason {
    USER_NOT_FOUND("User not found", HttpStatus.NOT_FOUND, null),
    PURCHASE_NOT_FOUND("Purchase not found", HttpStatus.NOT_FOUND, null),
    ITEM_NOT_FOUND("Item not found", HttpStatus.NOT_FOUND, null),
    PRIVILEGE_NOT_FOUND("Privilege not found", HttpStatus.NOT_FOUND, null),
    PRODUCT_NOT_FOUND("Product not found", HttpStatus.NOT_FOUND, null),
    PLAYER_NOT_LINKED("Player is not linked", HttpStatus.NOT_FOUND, null),
    EMAIL_ALREADY_EXISTS("User with this email already exists", HttpStatus.CONFLICT, null),
    PURCHASE_ALREADY_CLAIMED("Purchase already claimed or delivered", HttpStatus.CONFLICT, null),
    DELIVERY_IN_PROGRESS("Delivery in progress, try again later", HttpStatus.CONFLICT, null),
    VERSION_CONFLICT("Version conflict, please try again", HttpStatus.CONFLICT, null),
    FILE_EMPTY("File is empty", HttpStatus.BAD_REQUEST, null),
    FILE_TOO_LARGE("File is very huge", HttpStatus.CONTENT_TOO_LARGE, null),
    FILE_TYPE_NOT_ALLOWED("Allowed types: PNG, JPEG, PDF", HttpStatus.UNSUPPORTED_MEDIA_TYPE, null),
    FILE_NOT_FOUND("File not found", HttpStatus.NOT_FOUND, null);
    private final String errorCode = name();
    private final String message;
    private final HttpStatus httpStatus;
    private final List<FieldValidationErrorsDto> errors;
}
