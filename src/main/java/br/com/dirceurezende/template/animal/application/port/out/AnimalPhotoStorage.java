package br.com.dirceurezende.template.animal.application.port.out;

import br.com.dirceurezende.template.animal.application.port.in.PresignedPhotoUpload;

import java.util.Collection;

public interface AnimalPhotoStorage {

    PresignedPhotoUpload createPresignedUpload(String contentType, long contentLength);

    String resolvePublicUrl(String objectKey);

    void validateObjectKey(String objectKey);

    void deleteObjects(Collection<String> objectKeys);
}
