package com.ruoyi.web.domain.dps;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务变化趋势响应对象。
 */
public class TaskTrendResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 统计年份
     */
    private int year;

    /**
     * 全年任务总数
     */
    private int total;

    /**
     * 1~12 月的任务统计点
     */
    private List<TaskTrendPoint> points = new ArrayList<>();

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<TaskTrendPoint> getPoints() {
        return points;
    }

    public void setPoints(List<TaskTrendPoint> points) {
        this.points = points;
    }
}


