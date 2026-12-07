package com.example.demo.Annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.example.demo.Validator.SchemaMapValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SchemaMapValidator.class)
@Documented
public @interface ValidSchemaMap {
    String message() default "Invalid schema";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
