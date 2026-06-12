package smartlib.generics;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class PaginatedResult<T> {

    private final List<T> content;
    private final int pageNumber;
    private final int pageSize;
    private final long totalElements;
    private final int totalPages;

    public PaginatedResult(List<T> content, int pageNumber, int pageSize, long totalElements) {
        this.content = Collections.unmodifiableList(Objects.requireNonNull(content));
        this.pageNumber = Math.max(0, pageNumber);
        this.pageSize = Math.max(1, pageSize);
        this.totalElements = Math.max(0, totalElements);
        this.totalPages = this.pageSize > 0 ? (int) Math.ceil((double) totalElements / this.pageSize) : 0;
    }
    public List<T> getContent() {
        return content;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getNumberOfElements() {
        return content.size();
    }

    public boolean isFirst() {
        return pageNumber == 0;
    }

    public boolean isLast() {
        return pageNumber >= totalPages - 1 || totalPages == 0;
    }

    public boolean hasPrevious() {
        return !isFirst();
    }

    public boolean hasNext() {
        return !isLast();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaginatedResult<?> that = (PaginatedResult<?>) o;
        return pageNumber == that.pageNumber &&
                pageSize == that.pageSize &&
                totalElements == that.totalElements &&
                totalPages == that.totalPages &&
                content.equals(that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, pageNumber, pageSize, totalElements, totalPages);
    }

    @Override
    public String toString() {
        return "PaginatedResult{" +
                "content=" + content +
                ", pageNumber=" + pageNumber +
                ", pageSize=" + pageSize +
                ", totalElements=" + totalElements +
                ", totalPages=" + totalPages +
                '}';
    }
}
