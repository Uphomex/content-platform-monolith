package com.bigtech.contentplatform.common;

import java.util.List;

public class PageResponse<T> {
    private List<T> items;
    private long total;
    private int page;
    private int size;
    private boolean hasMore;
    private String nextCursor;

    public PageResponse() {
    }

    public PageResponse(List<T> items, long total, int page, int size, boolean hasMore, String nextCursor) {
        this.items = items;
        this.total = total;
        this.page = page;
        this.size = size;
        this.hasMore = hasMore;
        this.nextCursor = nextCursor;
    }

    public static <T> PageResponse<T> of(List<T> items, long total, int page, int size) {
        boolean hasMore = (long) (page + 1) * size < total;
        return new PageResponse<T>(items, total, page, size, hasMore, null);
    }

    public static <T> PageResponse<T> cursor(List<T> items, int size, boolean hasMore, String nextCursor) {
        return new PageResponse<T>(items, -1, 0, size, hasMore, nextCursor);
    }

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }

    public String getNextCursor() {
        return nextCursor;
    }

    public void setNextCursor(String nextCursor) {
        this.nextCursor = nextCursor;
    }
}

