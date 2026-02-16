package com.mx.core.application.common.pagination;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

class PageRequestTest {

    @Test
    void shouldUseDefaultValues() {
        PageRequest request = new PageRequest(null, null);
        
        assertThat(request.page()).isEqualTo(PageRequest.DEFAULT_PAGE);
        assertThat(request.size()).isEqualTo(PageRequest.DEFAULT_SIZE);
    }

    @Test
    void shouldLimitMaxSize() {
        PageRequest request = new PageRequest(0, 500);
        
        assertThat(request.size()).isEqualTo(PageRequest.MAX_SIZE);
    }

    @Test
    void shouldConvertToPageable() {
        PageRequest request = new PageRequest(2, 10);
        
        var pageable = request.toPageable();
        
        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(10);
    }

    @Test
    void shouldConvertToPageableWithSort() {
        PageRequest pageRequest = new PageRequest(1, 15);
        SortRequest sortRequest = SortRequest.of("name", Sort.Direction.DESC);
        
        var pageable = pageRequest.toPageable(sortRequest);
        
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(15);
        assertThat(pageable.getSort().isSorted()).isTrue();
    }
}
