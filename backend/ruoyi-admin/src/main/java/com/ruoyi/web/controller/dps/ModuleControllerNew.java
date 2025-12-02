package com.ruoyi.web.controller.dps;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.web.service.dps.ModuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 模块管理控制器（重构版）
 * 职责：接收HTTP请求，调用Service层，返回响应
 * 
 * @author project
 */
@RestController
@Anonymous
@RequestMapping("/modules")
public class ModuleControllerNew extends BaseController {
    
    private static final Logger logger = LoggerFactory.getLogger(ModuleControllerNew.class);

    @Autowired
    private ModuleService moduleService;

    /**
     * 查询模块列表
     */
    @GetMapping("/list")
    public AjaxResult list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            Map<String, Object> result = moduleService.list(name, type, status, page, pageSize);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("查询模块列表失败", e);
            return AjaxResult.error("查询模块列表失败: " + e.getMessage());
        }
    }

    /**
     * 注册新模块
     */
    @PostMapping("/register")
    public AjaxResult register(@RequestBody Map<String, Object> moduleData) {
        try {
            Map<String, Object> result = moduleService.register(moduleData);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("模块注册失败", e);
            return AjaxResult.error("模块注册失败: " + e.getMessage());
        }
    }

    /**
     * 获取模块详情
     */
    @GetMapping("/{moduleId}")
    public AjaxResult getDetail(@PathVariable String moduleId) {
        try {
            Map<String, Object> result = moduleService.getDetail(moduleId);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("获取模块详情失败", e);
            return AjaxResult.error("获取模块详情失败: " + e.getMessage());
        }
    }

    /**
     * 更新模块
     */
    @PutMapping("/{moduleId}")
    public AjaxResult update(@PathVariable String moduleId, @RequestBody Map<String, Object> moduleData) {
        try {
            boolean success = moduleService.update(moduleId, moduleData);
            return success ? AjaxResult.success("更新成功") : AjaxResult.error("模块不存在");
        } catch (Exception e) {
            logger.error("模块更新失败", e);
            return AjaxResult.error("模块更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除模块
     */
    @DeleteMapping("/{moduleId}")
    public AjaxResult delete(@PathVariable String moduleId) {
        try {
            boolean success = moduleService.delete(moduleId);
            return success ? AjaxResult.success("删除成功") : AjaxResult.error("模块不存在");
        } catch (Exception e) {
            logger.error("模块删除失败", e);
            return AjaxResult.error("模块删除失败: " + e.getMessage());
        }
    }

    /**
     * 更新模块状态
     */
    @PostMapping("/status")
    public AjaxResult updateStatus(@RequestBody Map<String, Object> data) {
        try {
            String moduleId = String.valueOf(data.get("moduleId"));
            String status = String.valueOf(data.get("status"));
            boolean success = moduleService.updateStatus(moduleId, status);
            return success ? AjaxResult.success("状态更新成功") : AjaxResult.error("模块不存在");
        } catch (Exception e) {
            logger.error("更新模块状态失败", e);
            return AjaxResult.error("更新模块状态失败: " + e.getMessage());
        }
    }

    /**
     * 测试模块
     */
    @PostMapping("/test")
    public AjaxResult testModule(@RequestBody Map<String, Object> data) {
        try {
            String moduleId = String.valueOf(data.get("moduleId"));
            Map<String, Object> result = moduleService.testModule(moduleId);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("模块测试失败", e);
            return AjaxResult.error("模块测试失败: " + e.getMessage());
        }
    }

    /**
     * 上传JAR文件
     */
    @PostMapping("/upload-jar")
    public AjaxResult uploadJar(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = moduleService.uploadJar(file);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("JAR文件上传失败", e);
            return AjaxResult.error("文件上传失败: " + e.getMessage());
        }
    }
}
