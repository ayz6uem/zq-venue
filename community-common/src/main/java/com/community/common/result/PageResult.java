package com.community.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {

    private List<T> records;
    private Long total;
    private Long size;
    private Long current;
    private Long pages;

    public static <T> PageResult<T> of(List<T> records, Long total, Long size, Long current) {
        Long pages = (total + size - 1) / size;
        return new PageResult<>(records, total, size, current, pages);
    }

    public static <T> PageResult<T> empty(Long size, Long current) {
        return new PageResult<>(List.of(), 0L, size, current, 0L);
    }
}
