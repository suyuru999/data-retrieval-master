package com.ruoyi.web.domain.dps;

import java.util.List;
import java.util.Map;

/**
 * 任务查询响应结果
 */
public class DataTaskResponse {
    private List<Map<String, Object>> data;
    private Integer total;
    private Integer pageNum;
    private Integer pageSize;

    public DataTaskResponse() {
    }

    public DataTaskResponse(List<Map<String, Object>> data, Integer total, Integer pageNum, Integer pageSize) {
        this.data = data;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    // Getters and Setters
    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
