package com.mx.core.application.common.pagination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

class SortFieldTest {

    @Test
    void shouldCreateAscendingField() {
        SortField field = SortField.asc("name");
        
        assertThat(field.field()).isEqualTo("name");
        assertThat(field.direction()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void shouldCreateDescendingField() {
        SortField field = SortField.desc("createdAt");
        
        assertThat(field.field()).isEqualTo("createdAt");
        assertThat(field.direction()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void shouldParseFieldWithDirection() {
        SortField field = SortField.parse("email,desc");
        
        assertThat(field.field()).isEqualTo("email");
        assertThat(field.direction()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void shouldParseFieldWithoutDirection() {
        SortField field = SortField.parse("status");
        
        assertThat(field.field()).isEqualTo("status");
        assertThat(field.direction()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void shouldThrowExceptionForNullField() {
        assertThatThrownBy(() -> new SortField(null, Sort.Direction.ASC))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("cannot be null");
    }

    @Test
    void shouldThrowExceptionForEmptyField() {
        assertThatThrownBy(() -> new SortField("", Sort.Direction.ASC))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("cannot be null or empty");
    }
}
