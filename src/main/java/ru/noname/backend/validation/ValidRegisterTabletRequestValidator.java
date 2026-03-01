package ru.noname.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.noname.backend.dto.RegisterTabletRequest;

public class ValidRegisterTabletRequestValidator implements ConstraintValidator<ValidRegisterTabletRequest, RegisterTabletRequest> {

    private static final int MIN_LENGTH = 9;
    private static final int MIN_USERNAME_SUBSTRING_LENGTH = 3;

    @Override
    public boolean isValid(RegisterTabletRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        String name = request.name();
        String password = request.password();
        if (name == null || password == null) {
            return true;
        }

        context.disableDefaultConstraintViolation();

        if (password.length() < MIN_LENGTH) {
            context.buildConstraintViolationWithTemplate("Password must be longer than 8 characters")
                    .addConstraintViolation();
            return false;
        }
        if (!password.matches(".*[A-Z].*")) {
            context.buildConstraintViolationWithTemplate("Password must contain at least one uppercase letter")
                    .addConstraintViolation();
            return false;
        }
        if (!password.matches(".*[a-z].*")) {
            context.buildConstraintViolationWithTemplate("Password must contain at least one lowercase letter")
                    .addConstraintViolation();
            return false;
        }
        if (!password.matches(".*[^a-zA-Z0-9].*")) {
            context.buildConstraintViolationWithTemplate("Password must contain at least one special character")
                    .addConstraintViolation();
            return false;
        }

        String nameLower = name.toLowerCase();
        String passwordLower = password.toLowerCase();
        for (int len = MIN_USERNAME_SUBSTRING_LENGTH; len <= nameLower.length(); len++) {
            for (int i = 0; i <= nameLower.length() - len; i++) {
                String substring = nameLower.substring(i, i + len);
                if (passwordLower.contains(substring)) {
                    context.buildConstraintViolationWithTemplate(
                                    "Password must not contain 3 or more consecutive characters from the username")
                            .addConstraintViolation();
                    return false;
                }
            }
        }

        return true;
    }
}
