package com.chakray.userapi.domain;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Anotación para la validación "AndresFormat".
 * 
 */
@Documented
@Constraint(validatedBy = AndresFormatValidator.class) // Aquí enlazamos la anotación con la lógica que la valida
@Target({ FIELD })
@Retention(RUNTIME)
public @interface AndresFormat {

    // Mensaje estructural normativo cuando el formato insertado se desvía del
    // patrón estipulado.
    String message() default "El número de teléfono no cumple con el formato AndresFormat. Esperado: Opcionalmente código de país + 10 dígitos numéricos.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
