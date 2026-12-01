package br.com.dirceurezende.template.animal.infrastructure.adapter.in.web;

import br.com.dirceurezende.template.animal.application.port.in.AnimalPage;
import br.com.dirceurezende.template.animal.application.port.in.AnimalView;

import java.util.List;

public record AnimalPageResponse(List<AnimalResponse> items, int page, int size, long total) {

    static AnimalPageResponse from(AnimalPage<AnimalView> result) {
        var mapped = result.map(AnimalResponse::from);
        return new AnimalPageResponse(mapped.items(), mapped.page(), mapped.size(), mapped.total());
    }
}
