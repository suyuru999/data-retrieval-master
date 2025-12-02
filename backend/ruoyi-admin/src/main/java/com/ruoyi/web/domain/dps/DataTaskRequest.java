package com.ruoyi.web.domain.dps;

/**
 * 任务查询请求参数
 */
public class DataTaskRequest {
    private String jobId;
    private String status;
    private String processType;
    private String startDate;
    private String endDate;
    private String jobIdStart;
    private String jobIdEnd;
    private String taskId;
    private Integer pageNum;
    private Integer pageSize;

    public DataTaskRequest() {
    }

    // Getters and Setters
    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProcessType() {
        return processType;
    }

    public void setProcessType(String processType) {
        this.processType = processType;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getJobIdStart() {
        return jobIdStart;
    }

    public void setJobIdStart(String jobIdStart) {
        this.jobIdStart = jobIdStart;
    }

    public String getJobIdEnd() {
        return jobIdEnd;
    }

    public void setJobIdEnd(String jobIdEnd) {
        this.jobIdEnd = jobIdEnd;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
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
