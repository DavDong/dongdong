package com.dd.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 通用分页返回结果
 *
 * @param <T> 数据类型
 */
@Data
@AllArgsConstructor
public class PageResult<T> {
    /** 数据列表 */
    private List<T> list;
    /** 总记录数 */
    private long total;
    /** 当前页码 */
    private int page;
    /** 每页大小 */
    private int size;
}
