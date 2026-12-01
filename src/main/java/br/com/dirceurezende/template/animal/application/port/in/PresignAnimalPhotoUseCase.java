package br.com.dirceurezende.template.animal.application.port.in;

@FunctionalInterface
public interface PresignAnimalPhotoUseCase {

    PresignedPhotoUpload presign(PresignPhotoCommand command);
}
