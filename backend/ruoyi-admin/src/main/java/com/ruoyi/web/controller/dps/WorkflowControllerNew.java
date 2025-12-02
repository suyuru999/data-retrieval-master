package com.ruoyi.web.controller.dps;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.web.service.dps.WorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 工作流管理控制器（重构版）
 * 职责：接收HTTP请求，调用Service层，返回响应
 * 
 * @author project
 */
@RestController
@Anonymous
@RequestMapping("/workflows")
public class WorkflowControllerNew extends BaseController {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkflowControllerNew.class);

    @Autowired
    private WorkflowService workflowService;

    /**
     * 查询工作流列表
     */
    @GetMapping("/list")
    public AjaxResult list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            Map<String, Object> result = workflowService.list(name, type, status, page, pageSize);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("查询工作流列表失败", e);
            return AjaxResult.error("查询工作流列表失败: " + e.getMessage());
        }
    }

    /**
     * 注册新工作流
     */
    @PostMapping("/register")
    public AjaxResult register(@RequestBody Map<String, Object> workflowData) {
        try {
            Map<String, Object> result = workflowService.register(workflowData);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("工作流注册失败", e);
            return AjaxResult.error("工作流注册失败: " + e.getMessage());
        }
    }

    /**
     * 获取工作流详情
     */
    @GetMapping("/{processtype}")
    public AjaxResult getDetail(@PathVariable String processtype) {
        try {
            Map<String, Object> result = workflowService.getDetail(processtype);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("获取工作流详情失败", e);
            return AjaxResult.error("获取工作流详情失败: " + e.getMessage());
        }
    }

    /**
     * 更新工作流
     */
    @PutMapping("/{processtype}")
    public AjaxResult update(@PathVariable String processtype, @RequestBody Map<String, Object> workflowData) {
        try {
            boolean success = workflowService.update(processtype, workflowData);
            return success ? AjaxResult.success("更新成功") : AjaxResult.error("工作流不存在");
        } catch (Exception e) {
            logger.error("工作流更新失败", e);
            return AjaxResult.error("工作流更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除工作流
     */
    @DeleteMapping("/{processtype}")
    public AjaxResult delete(@PathVariable String processtype) {
        try {
            boolean success = workflowService.delete(processtype);
            return success ? AjaxResult.success("删除成功") : AjaxResult.error("工作流不存在");
        } catch (Exception e) {
            logger.error("工作流删除失败", e);
            return AjaxResult.error("工作流删除失败: " + e.getMessage());
        }
    }

    /**
     * 更新工作流状态
     */
    @PostMapping("/status")
    public AjaxResult updateStatus(@RequestBody Map<String, Object> data) {
        try {
            String processtype = String.valueOf(data.get("processtype"));
            String status = String.valueOf(data.get("status"));
            boolean success = workflowService.updateStatus(processtype, status);
            return success ? AjaxResult.success("状态更新成功") : AjaxResult.error("工作流不存在");
        } catch (Exception e) {
            logger.error("更新工作流状态失败", e);
            return AjaxResult.error("更新工作流状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取可用模块列表（用于配置工作流）
     */
    @GetMapping("/available-modules")
    public AjaxResult getAvailableModules() {
        try {
            Map<String, Object> result = workflowService.getAvailableModules();
            return AjaxResult.success(result.get("modules"));
        } catch (Exception e) {
            logger.error("获取可用模块列表失败", e);
            return AjaxResult.error("获取可用模块列表失败: " + e.getMessage());
        }
    }

    /**
     * 执行工作流
     */
    @PostMapping("/execute")
    public AjaxResult execute(@RequestBody Map<String, Object> executeData) {
        try {
            Map<String, Object> result = workflowService.execute(executeData);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("执行工作流失败", e);
            return AjaxResult.error("执行工作流失败: " + e.getMessage());
        }
    }

    /**
     * 验证工作流配置
     */
    @PostMapping("/validate")
    public AjaxResult validate(@RequestBody Map<String, Object> workflowData) {
        try {
            Map<String, Object> result = workflowService.validate(workflowData);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("验证工作流失败", e);
            return AjaxResult.error("验证工作流失败: " + e.getMessage());
        }
    }
}
