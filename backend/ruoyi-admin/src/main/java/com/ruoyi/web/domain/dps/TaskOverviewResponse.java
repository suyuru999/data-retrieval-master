package com.ruoyi.web.domain.dps;

import java.io.Serializable;

/**
 * 任务统计概览响应对象，仅返回当月的任务汇总信息。
 * 前端可直接将各字段映射到仪表盘对应的数值模块。
 */
public class TaskOverviewResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 月份标签（yyyy-MM），方便前端展示
     */
    private String monthLabel;

    /**
     * 统计范围起始（含）
     */
    private String rangeStart;

    /**
     * 统计范围结束（不含）
     */
    private String rangeEnd;

    /**
     * 当月任务总数
     */
    private int total;

    /**
     * 当月已完成任务数量（status = fi）
     */
    private int finished;

    /**
     * 当月进行中任务数量（status 既不是 fi 也不是 er）
     */
    private int processing;

    /**
     * 当月失败/未完成任务数量（status = er）
     */
    private int failed;

    public String getMonthLabel() {
        return monthLabel;
    }

    public void setMonthLabel(String monthLabel) {
        this.monthLabel = monthLabel;
    }

    public String getRangeStart() {
        return rangeStart;
    }

    public void setRangeStart(String rangeStart) {
        this.rangeStart = rangeStart;
    }

    public String getRangeEnd() {
        return rangeEnd;
    }

    public void setRangeEnd(String rangeEnd) {
        this.rangeEnd = rangeEnd;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getFinished() {
        return finished;
    }

    public void setFinished(int finished) {
        this.finished = finished;
    }

    public int getProcessing() {
        return processing;
    }

    public void setProcessing(int processing) {
        this.processing = processing;
    }

    public int getFailed() {
        return failed;
    }

    public void setFailed(int failed) {
        this.failed = failed;
    }
}

