package br.com.dirceurezende.template.animal.domain;

public class AnimalValidationException extends RuntimeException {

    public AnimalValidationException(String message) {
        super(message);
    }
}
