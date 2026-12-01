package br.com.dirceurezende.template.animal.application.port.in;

import java.util.List;
import java.util.function.Function;

public record AnimalPage<T>(List<T> items, int page, int size, long total) {

    public <R> AnimalPage<R> map(Function<? super T, ? extends R> mapper) {
        return new AnimalPage<>(items.stream().<R>map(mapper).toList(), page, size, total);
    }
}
