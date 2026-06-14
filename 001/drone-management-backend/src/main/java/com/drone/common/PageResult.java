package com.drone.common;

import java.util.List;

/**
 * 分页结果封装类
 * 用于封装分页查询的结果，包含数据列表和分页信息
 * @param <T> 数据类型（泛型）
 */
public class PageResult<T> {
    /** 当前页数据列表 */
    private List<T> list;
    /** 当前页码（从1开始） */
    private int pageNum;
    /** 每页条数 */
    private int pageSize;
    /** 总记录数 */
    private long total;
    /** 总页数 */
    private int pages;

    /** 无参构造函数 */
    public PageResult() {}

    /**
     * 带参构造函数
     * @param list 当前页数据列表
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     * @param total 总记录数
     * @param pages 总页数
     */
    public PageResult(List<T> list, int pageNum, int pageSize, long total, int pages) {
        this.list = list;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.pages = pages;
    }

    // ==================== Getters and Setters ====================
    public List<T> getList() { return list; }
    public void setList(List<T> list) { this.list = list; }
    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getPages() { return pages; }
    public void setPages(int pages) { this.pages = pages; }
}