package com.example.blog.common.result;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class PageResultTest {

    @Test
    void ofCalculatesPageMetadata() {
        PageResult<String> pageResult = PageResult.of(List.of("a", "b"), 21, 2, 10);

        assertThat(pageResult.getRecords()).containsExactly("a", "b");
        assertThat(pageResult.getTotal()).isEqualTo(21);
        assertThat(pageResult.getPageNum()).isEqualTo(2);
        assertThat(pageResult.getPageSize()).isEqualTo(10);
        assertThat(pageResult.getPages()).isEqualTo(3);
        assertThat(pageResult.isHasPrevious()).isTrue();
        assertThat(pageResult.isHasNext()).isTrue();
    }

    @Test
    void emptyCreatesEmptyFirstPage() {
        PageResult<String> pageResult = PageResult.empty(10);

        assertThat(pageResult.getRecords()).isEmpty();
        assertThat(pageResult.getTotal()).isZero();
        assertThat(pageResult.getPageNum()).isEqualTo(1);
        assertThat(pageResult.getPageSize()).isEqualTo(10);
        assertThat(pageResult.getPages()).isZero();
        assertThat(pageResult.isHasPrevious()).isFalse();
        assertThat(pageResult.isHasNext()).isFalse();
    }
}
