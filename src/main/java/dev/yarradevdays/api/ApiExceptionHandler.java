package dev.yarradevdays.api;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * JSON API errors come back as RFC 9457 problem details.
 * Scoped to this package so HTML pages still render the error template
 * instead of {@code application/problem+json}.
 */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
class ApiExceptionHandler extends ResponseEntityExceptionHandler {
}
