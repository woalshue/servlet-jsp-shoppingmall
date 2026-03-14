package com.nhnacademy.shoppingmall.common.page;

import lombok.Getter;

import java.util.List;

@Getter
public class Page<T> {

    private final List<T> content;

    private final long totalCount;

    private final int currentPage;

    private final int pageSize;

    public Page(List<T> content, long totalCount, int currentPage, int pageSize) {
        this.content = content;
        this.totalCount = totalCount;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
    }

    public int getPageTotal() {
        return (int) Math.ceil((double) totalCount / pageSize);
    }
}