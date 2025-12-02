package com.ruoyi.web.domain.dps;

import java.io.Serializable;

/**
 * 单个月份的任务统计点。
 */
public class TaskTrendPoint implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 月份，1-12
     */
    private int month;

    /**
     * 当月任务总数
     */
    private int total;

    public TaskTrendPoint() {
    }

    public TaskTrendPoint(int month, int total) {
        this.month = month;
        this.total = total;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}


