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
    DELIVERY_IN_PROGRESS("Delivery in progress, try again later", HttpStatus.CONFLICT, null);
    private final String errorCode = name();
    private final String message;
    private final HttpStatus httpStatus;
    private final List<FieldValidationErrorsDto> errors;
}
