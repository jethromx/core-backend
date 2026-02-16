package com.mx.core.application.common.filter;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class FilterRequestTest {

    @Test
    void shouldCreateEmptyFilter() {
        FilterRequest filter = FilterRequest.empty();
        
        assertThat(filter.isEmpty()).isTrue();
        assertThat(filter.criteria()).isEmpty();
    }

    @Test
    void shouldCreateSingleCriteriaFilter() {
        FilterRequest filter = FilterRequest.of("status", FilterOperator.EQUALS, "ACTIVE");
        
        assertThat(filter.isEmpty()).isFalse();
        assertThat(filter.criteria()).hasSize(1);
        assertThat(filter.criteria().get(0).field()).isEqualTo("status");
        assertThat(filter.criteria().get(0).operator()).isEqualTo(FilterOperator.EQUALS);
        assertThat(filter.criteria().get(0).value()).isEqualTo("ACTIVE");
    }

    @Test
    void shouldAddCriteria() {
        FilterRequest filter = FilterRequest.empty()
            .and("status", FilterOperator.EQUALS, "ACTIVE")
            .and("name", FilterOperator.CONTAINS, "John");
        
        assertThat(filter.criteria()).hasSize(2);
        assertThat(filter.criteria().get(0).field()).isEqualTo("status");
        assertThat(filter.criteria().get(1).field()).isEqualTo("name");
    }
}
