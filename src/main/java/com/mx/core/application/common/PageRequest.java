package com.mx.core.application.common;

public record PageRequest(int page, int size) {

    public PageRequest {
        if (page < 0) throw new IllegalArgumentException("page must be >= 0");
        if (size <= 0 || size > 200) throw new IllegalArgumentException("size must be 1..200");
    }

    public int offset() {
        return page * size;
    }
}
