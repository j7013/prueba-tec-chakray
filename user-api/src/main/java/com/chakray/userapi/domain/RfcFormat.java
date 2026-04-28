package com.chakray.userapi.domain;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Anotación para la validación de RFC Mexicano.
 * 
 * [Explicación Pedagógica]
 * Al igual que con AndresFormat, esta etiqueta permitirá validar automáticamente 
 * un atributo (el tax_id del User) al momento de recibir el Request. 
 * Hacer estas validaciones aquí, en lugar del Servicio de negocio, sigue el principio 
 * de "Fail Fast" (Fallar Rápido). Si el dato viene estructuralmente mal, es mejor 
 * rechazarlo en la puerta antes de malgastar recursos (como procesadores o memoria)
 * comprobando reglas de negocio o consultando la "BD" (memoria en este caso).
 *
 * [ESTÁNDAR JSR 380 - EXTENSIÓN PERSONALIZADA DE BEAN VALIDATION]
 * Al igual que el requerimiento celular, esta directiva estructural permite la validación automática 
 * del atributo `tax_id` a la llegada de la carga transaccional.
 * La validación a este nivel arquitectónico (Capa de Modelo) consolida el patrón 'Fail Fast' 
 * (Fallo Temprano). Ante un defecto formativo intrínseco, la operación se declinará sin invadir 
 * subsistemas secundarios (evitando degradaciones operativas de memoria y ciclos de procesador).
 */
@Documented
@Constraint(validatedBy = RfcFormatValidator.class)
@Target({ FIELD })
@Retention(RUNTIME)
public @interface RfcFormat {
    String message() default "Formato RFC (tax_id) inválido.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
