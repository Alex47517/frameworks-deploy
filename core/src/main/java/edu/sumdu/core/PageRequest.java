package edu.sumdu.core;

import java.util.Set;

public record PageRequest(int page, int size, String sort) {
    public PageRequest {
        if (page < 1 || size < 1 || size > 100)
            throw new IllegalArgumentException("page >= 1, size = 1..100");
        if (!Set.of("title", "author", "id", "-title", "-author", "-id").contains(sort))
            throw new IllegalArgumentException("Invalid sort");
    }

    public long offset() {
        return (page - 1L) * size;
    }
}
