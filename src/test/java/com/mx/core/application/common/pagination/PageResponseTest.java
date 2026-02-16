package com.mx.core.application.common.pagination;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class PageResponseTest {

    @Test
    void shouldCreateEmptyResponse() {
        PageResponse<String> response = PageResponse.empty(0, 20);
        
        assertThat(response.content()).isEmpty();
        assertThat(response.page().number()).isEqualTo(0);
        assertThat(response.page().size()).isEqualTo(20);
        assertThat(response.page().totalElements()).isZero();
        assertThat(response.page().empty()).isTrue();
    }

    @Test
    void shouldCreateFromList() {
        List<String> items = List.of("Item1", "Item2", "Item3");
        
        PageResponse<String> response = PageResponse.of(items, 0, 10, 3);
        
        assertThat(response.content()).hasSize(3);
        assertThat(response.page().totalElements()).isEqualTo(3);
        assertThat(response.page().totalPages()).isEqualTo(1);
    }

    @Test
    void shouldMapContent() {
        List<Integer> numbers = List.of(1, 2, 3);
        PageResponse<Integer> response = PageResponse.of(numbers, 0, 10, 3);
        
        PageResponse<String> mapped = response.map(n -> "Number: " + n);
        
        assertThat(mapped.content()).containsExactly("Number: 1", "Number: 2", "Number: 3");
        assertThat(mapped.page()).isEqualTo(response.page());
    }

    @Test
    void shouldCalculateTotalPages() {
        PageResponse<String> response = PageResponse.of(List.of(), 0, 10, 25);
        
        assertThat(response.page().totalPages()).isEqualTo(3);
    }

    @Test
    void shouldMarkFirstPage() {
        PageResponse<String> response = PageResponse.of(List.of(), 0, 10, 100);
        
        assertThat(response.page().first()).isTrue();
        assertThat(response.page().last()).isFalse();
    }

    @Test
    void shouldMarkLastPage() {
        PageResponse<String> response = PageResponse.of(List.of(), 9, 10, 100);
        
        assertThat(response.page().first()).isFalse();
        assertThat(response.page().last()).isTrue();
    }
}
