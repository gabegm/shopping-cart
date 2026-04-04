package com.shoppingcart.dto.response;

import com.shoppingcart.dto.response.PageResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResponseTest {

    @Test
    void of_firstPage_returnsCorrectSlice() {
        List<Integer> all = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        PageResponse<Integer> page = PageResponse.of(all, 0, 3);

        assertThat(page.items()).containsExactly(1, 2, 3);
        assertThat(page.page()).isEqualTo(0);
        assertThat(page.size()).isEqualTo(3);
        assertThat(page.totalElements()).isEqualTo(10);
        assertThat(page.totalPages()).isEqualTo(4);
    }

    @Test
    void of_lastPage_returnsRemainingItems() {
        List<Integer> all = List.of(1, 2, 3, 4, 5);
        PageResponse<Integer> page = PageResponse.of(all, 1, 3);

        assertThat(page.items()).containsExactly(4, 5);
        assertThat(page.totalPages()).isEqualTo(2);
    }

    @Test
    void of_beyondLastPage_returnsEmptyItems() {
        List<Integer> all = List.of(1, 2, 3);
        PageResponse<Integer> page = PageResponse.of(all, 5, 10);

        assertThat(page.items()).isEmpty();
        assertThat(page.totalElements()).isEqualTo(3);
    }

    @Test
    void of_emptyList_returnsZeroPages() {
        PageResponse<String> page = PageResponse.of(List.of(), 0, 10);

        assertThat(page.items()).isEmpty();
        assertThat(page.totalElements()).isEqualTo(0);
        assertThat(page.totalPages()).isEqualTo(0);
    }

    @Test
    void of_singleItem_singlePage() {
        PageResponse<String> page = PageResponse.of(List.of("only"), 0, 10);

        assertThat(page.items()).containsExactly("only");
        assertThat(page.totalPages()).isEqualTo(1);
    }
}
