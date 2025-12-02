package com.ruoyi.web.controller.dps;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.web.domain.dps.DataTaskRequest;
import com.ruoyi.web.domain.dps.DataTaskResponse;
import com.ruoyi.web.service.dps.DataTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 任务管理接口：传统视图、分级视图、任务日志
 */
@RestController
@Anonymous
@RequestMapping("/tasks")
public class DataTaskController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(DataTaskController.class);

    @Autowired
    private DataTaskService dataTaskService;

    /**
     * 传统任务列表查询
     */
    @GetMapping("/traditional")
    public AjaxResult traditional(DataTaskRequest request) {
        try {
            DataTaskResponse response = dataTaskService.traditional(request);
            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("查询传统任务失败", e);
            return AjaxResult.error("查询任务失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    /**
     * 分级任务列表查询（使用DISTINCT ON快速查询）
     */
    @GetMapping("/hierarchical")
    public AjaxResult hierarchical(DataTaskRequest request) {
        try {
            DataTaskResponse response = dataTaskService.hierarchical(request);
            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("查询分级任务失败", e);
            return AjaxResult.error("查询任务失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    /**
     * 查询指定taskId的所有处理类别（展开时调用）
     */
    @GetMapping("/hierarchical/{taskId}/processes")
    public AjaxResult hierarchicalProcesses(
            @PathVariable String taskId,
            @RequestParam(required = false) String processType,
            @RequestParam(required = false) String status) {
        try {
            Map<String, Object> result = dataTaskService.hierarchicalProcesses(taskId, processType, status);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("加载任务 {} 的处理类别失败", taskId, e);
            return AjaxResult.error("加载任务处理类别失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    /**
     * 查询指定taskId和processType的工作流列表（分页）
     */
    @GetMapping("/hierarchical/{taskId}/processes/{processType}/workflows")
    public AjaxResult hierarchicalProcessWorkflows(
            @PathVariable String taskId,
            @PathVariable String processType,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {
        try {
            Map<String, Object> result = dataTaskService.hierarchicalProcessWorkflows(taskId, processType, pageNum, pageSize, status);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("加载任务 {} 的处理类别 {} 工作流失败", taskId, processType, e);
            return AjaxResult.error("加载工作流失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    /**
     * 查看任务日志
     */
    @GetMapping("/log/{jobId}")
    public AjaxResult log(@PathVariable String jobId) {
        try {
            String log = dataTaskService.taskLog(jobId);
            return AjaxResult.success(log);
        } catch (Exception e) {
            logger.error("获取任务日志失败", e);
            return AjaxResult.error("获取任务日志失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }
}
