package com.example.blog.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PageQueryTest {

    @Test
    void defaultPageQueryUsesFirstPageAndDefaultPageSize() {
        PageQuery pageQuery = new PageQuery();

        assertThat(pageQuery.getPageNum()).isEqualTo(1);
        assertThat(pageQuery.getPageSize()).isEqualTo(10);
        assertThat(pageQuery.getOffset()).isZero();
    }

    @Test
    void offsetIsCalculatedFromPageNumAndPageSize() {
        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(3);
        pageQuery.setPageSize(20);

        assertThat(pageQuery.getOffset()).isEqualTo(40);
    }
}
