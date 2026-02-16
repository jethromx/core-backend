package com.mx.core.application.common.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;

class FilterCriteriaTest {

    @Test
    void shouldCreateEqualsCriteria() {
        FilterCriteria criteria = FilterCriteria.equals("status", "ACTIVE");
        
        assertThat(criteria.field()).isEqualTo("status");
        assertThat(criteria.operator()).isEqualTo(FilterOperator.EQUALS);
        assertThat(criteria.value()).isEqualTo("ACTIVE");
    }

    @Test
    void shouldCreateContainsCriteria() {
        FilterCriteria criteria = FilterCriteria.contains("name", "John");
        
        assertThat(criteria.field()).isEqualTo("name");
        assertThat(criteria.operator()).isEqualTo(FilterOperator.CONTAINS);
        assertThat(criteria.value()).isEqualTo("John");
    }

    @Test
    void shouldCreateGreaterThanCriteria() {
        FilterCriteria criteria = FilterCriteria.greaterThan("age", 18);
        
        assertThat(criteria.operator()).isEqualTo(FilterOperator.GREATER_THAN);
        assertThat(criteria.value()).isEqualTo(18);
    }

    @Test
    void shouldCreateLessThanCriteria() {
        FilterCriteria criteria = FilterCriteria.lessThan("price", 100.0);
        
        assertThat(criteria.operator()).isEqualTo(FilterOperator.LESS_THAN);
        assertThat(criteria.value()).isEqualTo(100.0);
    }

    @Test
    void shouldCreateInCriteria() {
        FilterCriteria criteria = FilterCriteria.in("status", "ACTIVE", "PENDING");
        
        assertThat(criteria.operator()).isEqualTo(FilterOperator.IN);
        assertThat(criteria.value()).isInstanceOf(Object[].class);
    }

    @Test
    void shouldThrowExceptionForNullField() {
        assertThatThrownBy(() -> new FilterCriteria(null, FilterOperator.EQUALS, "value"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("cannot be null");
    }

    @Test
    void shouldThrowExceptionForNullOperator() {
        assertThatThrownBy(() -> new FilterCriteria("field", null, "value"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("operator cannot be null");
    }
}
