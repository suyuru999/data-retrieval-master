package com.ruoyi.web.service.dps;

import com.ruoyi.web.domain.dps.DataTaskRequest;
import com.ruoyi.web.domain.dps.DataTaskResponse;

import java.util.Map;

/**
 * 任务管理服务接口
 * 提供传统任务视图、分级任务视图、任务日志等功能
 */
public interface DataTaskService {

    /**
     * 查询传统任务列表（分页）
     * @param request 查询请求参数
     * @return 任务列表和分页信息
     */
    DataTaskResponse traditional(DataTaskRequest request);

    /**
     * 查询分级任务列表（按taskId分组，分页）
     * @param request 查询请求参数
     * @return 分级任务列表和分页信息
     */
    DataTaskResponse hierarchical(DataTaskRequest request);

    /**
     * 查询分级任务的处理类别列表（按processType分组，支持筛选条件）
     * @param taskId 任务ID
     * @param processType 处理级别筛选（可选）
     * @param status 状态筛选（可选）
     * @return 处理类别列表及统计信息
     */
    Map<String, Object> hierarchicalProcesses(String taskId, String processType, String status);

    /**
     * 查询指定任务和处理类别的工作流列表（支持筛选条件）
     * @param taskId 任务ID
     * @param processType 处理类型
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param status 状态筛选（可选）
     * @return 工作流列表和分页信息
     */
    Map<String, Object> hierarchicalProcessWorkflows(String taskId, String processType, int pageNum, int pageSize, String status);

    /**
     * 查询任务日志
     * @param jobId 任务ID
     * @return 任务日志内容
     */
    String taskLog(String jobId);

    /**
     * 清除所有缓存（processType和module映射）
     */
    void clearCache();
}
