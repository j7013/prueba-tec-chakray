package com.chakray.userapi.domain;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validador para el formato de teléfono "AndresFormat", el nombre asi viene en
 * el doc de la prueba.
 * Valida que el número tenga 10 dígitos y opcionalmente un código de país.
 */
public class AndresFormatValidator implements ConstraintValidator<AndresFormat, String> {

    // REGEX DEL TELEFONO (AndresFormat segun el archivo de la prueba tecnica)
    // Patron: ^(\+\d{1,3}\s?)?\d{10}$
    private static final Pattern PATTERN = Pattern.compile("^(\\+\\d{1,3}\\s?)?\\d{10}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        return PATTERN.matcher(value).matches();
    }
}
