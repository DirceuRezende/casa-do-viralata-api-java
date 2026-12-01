package br.com.dirceurezende.template.animal.domain;

public class AnimalStorageException extends RuntimeException {

    public AnimalStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public AnimalStorageException(String message) {
        super(message);
    }
}
