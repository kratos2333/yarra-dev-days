package dev.yarradevdays.api;

import org.springframework.http.ProblemDetail;
import org.springframework.web.accept.InvalidApiVersionException;
import org.springframework.web.accept.MissingApiVersionException;
import org.springframework.web.accept.NotAcceptableApiVersionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * A bad API version is rejected before a controller is chosen, so the
 * package-scoped handler never sees it. This advice catches just those errors.
 */
@RestControllerAdvice
class ApiVersionErrors {

	@ExceptionHandler({ InvalidApiVersionException.class, MissingApiVersionException.class,
			NotAcceptableApiVersionException.class })
	ProblemDetail badVersion(ResponseStatusException ex) {
		ProblemDetail problem = ex.getBody();
		problem.setDetail(ex.getReason() + " Supported versions are 1 and 2. See /api/versions.");
		return problem;
	}

}
