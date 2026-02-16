package com.mx.core.application.common.pagination;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

class SortRequestTest {

    @Test
    void shouldCreateEmptySort() {
        SortRequest sort = SortRequest.empty();
        
        assertThat(sort.isEmpty()).isTrue();
        assertThat(sort.toSort().isUnsorted()).isTrue();
    }

    @Test
    void shouldCreateSingleFieldSort() {
        SortRequest sort = SortRequest.of("name", Sort.Direction.ASC);
        
        assertThat(sort.isEmpty()).isFalse();
        assertThat(sort.fields()).hasSize(1);
        assertThat(sort.fields().get(0).field()).isEqualTo("name");
        assertThat(sort.fields().get(0).direction()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void shouldParseStringParams() {
        List<String> params = List.of("name,asc", "createdAt,desc");
        
        SortRequest sort = SortRequest.parse(params);
        
        assertThat(sort.fields()).hasSize(2);
        assertThat(sort.fields().get(0).field()).isEqualTo("name");
        assertThat(sort.fields().get(0).direction()).isEqualTo(Sort.Direction.ASC);
        assertThat(sort.fields().get(1).field()).isEqualTo("createdAt");
        assertThat(sort.fields().get(1).direction()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void shouldConvertToSpringSort() {
        SortRequest sort = SortRequest.of(List.of(
            SortField.asc("name"),
            SortField.desc("id")
        ));
        
        Sort springSort = sort.toSort();
        
        assertThat(springSort.isSorted()).isTrue();
        assertThat(springSort.getOrderFor("name")).isNotNull();
        assertThat(springSort.getOrderFor("name").getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(springSort.getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.DESC);
    }
}
