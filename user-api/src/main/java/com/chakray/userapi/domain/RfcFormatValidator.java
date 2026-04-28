package com.chakray.userapi.domain;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validador para la estructura del RFC mexicano.
 */
public class RfcFormatValidator implements ConstraintValidator<RfcFormat, String> {

    // regex DEL RFC
    // ^[A-Z&Ñ]{3,4}\d{6}[A-Z0-9]{3}$
    private static final Pattern PATTERN = Pattern.compile("^[A-Z&Ñ]{3,4}\\d{6}[A-Z0-9]{3}$", Pattern.CASE_INSENSITIVE);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        return PATTERN.matcher(value).matches();
    }
}
