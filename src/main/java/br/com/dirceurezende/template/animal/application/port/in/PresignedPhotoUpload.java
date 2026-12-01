package br.com.dirceurezende.template.animal.application.port.in;

public record PresignedPhotoUpload(String uploadUrl, String objectKey, String publicUrl, long expiresInSeconds) {
}
