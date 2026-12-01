package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.PresignedPhotoUpload;

public record PresignPhotoResponse(String uploadUrl, String objectKey, String publicUrl, long expiresInSeconds) {

    static PresignPhotoResponse from(PresignedPhotoUpload result) {
        return new PresignPhotoResponse(
                result.uploadUrl(), result.objectKey(), result.publicUrl(), result.expiresInSeconds());
    }
}
