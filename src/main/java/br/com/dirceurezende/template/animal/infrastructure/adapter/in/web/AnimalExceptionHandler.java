package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.domain.AnimalStorageException;
import br.com.dirceurezende.template.animal.domain.AnimalValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {AnimalController.class, AdminAnimalController.class})
class AnimalExceptionHandler {

    @ExceptionHandler(AnimalValidationException.class)
    ProblemDetail handleValidation(AnimalValidationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(AnimalStorageException.class)
    ProblemDetail handleStorage(AnimalStorageException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, ex.getMessage());
    }
}
