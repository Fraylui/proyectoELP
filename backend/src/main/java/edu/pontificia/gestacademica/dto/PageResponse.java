package edu.pontificia.gestacademica.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;
    private int currentPage;
    private int pageSize;
    private long totalItems;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    
    public static <T> PageResponse<T> of(List<T> content, int currentPage, int pageSize, long totalItems) {
        PageResponse<T> response = new PageResponse<>();
        response.setContent(content);
        response.setCurrentPage(currentPage);
        response.setPageSize(pageSize);
        response.setTotalItems(totalItems);
        response.setTotalPages((int) Math.ceil((double) totalItems / pageSize));
        response.setHasNext(currentPage < response.getTotalPages());
        response.setHasPrevious(currentPage > 1);
        return response;
    }
}





