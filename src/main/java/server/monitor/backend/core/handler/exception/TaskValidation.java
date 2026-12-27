package server.monitor.backend.core.handler.exception;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import server.monitor.backend.controllers.TaskController;
import server.monitor.backend.models.Task;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TaskValidation.Validator.class)
public @interface TaskValidation {
    String message() default "GIVE task type should contain itemName and itemAmount in arguments";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<TaskValidation, TaskController.TaskReceived> {

        @Override
        public boolean isValid(TaskController.TaskReceived taskReceived, ConstraintValidatorContext context) {
            Map<String,String> arguments = taskReceived.arguments();
            if (taskReceived.type() != Task.Type.GIVE && taskReceived.type() != Task.Type.BAN) {
                return true;
            }
            if (taskReceived.type() == Task.Type.GIVE){
                if (arguments == null || !arguments.containsKey("itemName") || !arguments.containsKey("itemAmount")) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                            .addPropertyNode("arguments")
                            .addConstraintViolation();
                    return false;
                }
            }
            if (taskReceived.type() == Task.Type.BAN){
                if (arguments == null || !arguments.containsKey("banReason") || !arguments.containsKey("banDuration")) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                            .addPropertyNode("arguments")
                            .addConstraintViolation();
                    return false;
                }
            }
            return true;
        }
    }
}