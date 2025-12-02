package com.ruoyi.web.domain.dps;

import java.util.List;
import java.util.Map;

/**
 * 数据检索统一返回封装。
 */
public class DataSearchResponse {
    /** 与前端兼容的记录列表（records/data 双写） */
    private List<Map<String, Object>> records;
    private List<Map<String, Object>> data;
    private Map<String, Object> statistics;
    private int total;
    private int currentPage;
    private int pageSize;

    public List<Map<String, Object>> getRecords() {
        return records;
    }

    public void setRecords(List<Map<String, Object>> records) {
        this.records = records;
        this.data = records; // 保持 data 与 records 一致，前端无感
    }

    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
        this.records = data; // 保持 records 与 data 一致
    }

    public Map<String, Object> getStatistics() {
        return statistics;
    }

    public void setStatistics(Map<String, Object> statistics) {
        this.statistics = statistics;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
