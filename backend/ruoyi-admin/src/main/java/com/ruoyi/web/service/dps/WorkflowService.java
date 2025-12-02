package com.ruoyi.web.service.dps;

import java.util.Map;

/**
 * 工作流管理服务接口
 * 提供工作流注册、查询、更新、删除、执行等功能
 * 
 * @author project
 */
public interface WorkflowService {

    /**
     * 查询工作流列表（支持分页和筛选）
     * 
     * @param name 工作流名称（模糊搜索）
     * @param type 工作流类型
     * @param status 状态
     * @param page 页码
     * @param pageSize 每页大小
     * @return 工作流列表和分页信息
     */
    Map<String, Object> list(String name, String type, String status, Integer page, Integer pageSize);

    /**
     * 注册新工作流
     * 
     * @param workflowData 工作流数据
     * @return 注册结果（包含processtype、registerDate等）
     */
    Map<String, Object> register(Map<String, Object> workflowData);

    /**
     * 获取工作流详情
     * 
     * @param processtype 工作流ID
     * @return 工作流详细信息
     */
    Map<String, Object> getDetail(String processtype);

    /**
     * 更新工作流信息
     * 
     * @param processtype 工作流ID
     * @param workflowData 工作流数据
     * @return 是否更新成功
     */
    boolean update(String processtype, Map<String, Object> workflowData);

    /**
     * 删除工作流
     * 
     * @param processtype 工作流ID
     * @return 是否删除成功
     */
    boolean delete(String processtype);

    /**
     * 更新工作流状态
     * 
     * @param processtype 工作流ID
     * @param status 新状态
     * @return 是否更新成功
     */
    boolean updateStatus(String processtype, String status);

    /**
     * 获取可用模块列表（用于工作流配置）
     * 
     * @return 模块列表
     */
    Map<String, Object> getAvailableModules();

    /**
     * 执行工作流
     * 
     * @param executeData 执行参数
     * @return 执行结果
     */
    Map<String, Object> execute(Map<String, Object> executeData);

    /**
     * 验证工作流配置
     * 
     * @param workflowData 工作流数据
     * @return 验证结果
     */
    Map<String, Object> validate(Map<String, Object> workflowData);
}
