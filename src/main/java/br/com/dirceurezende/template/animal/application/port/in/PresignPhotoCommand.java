package br.com.dirceurezende.template.animal.application.port.in;

public record PresignPhotoCommand(String contentType, long contentLength) {
}
