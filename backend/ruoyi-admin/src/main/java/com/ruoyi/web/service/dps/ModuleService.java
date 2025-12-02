package com.ruoyi.web.service.dps;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 模块管理服务接口
 * 提供模块注册、查询、更新、删除等功能
 * 
 * @author project
 */
public interface ModuleService {

    /**
     * 查询模块列表（支持分页和筛选）
     * 
     * @param name 模块名称（模糊搜索）
     * @param type 模块类型
     * @param status 状态
     * @param page 页码
     * @param pageSize 每页大小
     * @return 模块列表和分页信息
     */
    Map<String, Object> list(String name, String type, String status, Integer page, Integer pageSize);

    /**
     * 注册新模块
     * 
     * @param moduleData 模块数据
     * @return 注册结果（包含moduleId、registerDate等）
     */
    Map<String, Object> register(Map<String, Object> moduleData);

    /**
     * 获取模块详情
     * 
     * @param moduleId 模块ID
     * @return 模块详细信息
     */
    Map<String, Object> getDetail(String moduleId);

    /**
     * 更新模块信息
     * 
     * @param moduleId 模块ID
     * @param moduleData 模块数据
     * @return 是否更新成功
     */
    boolean update(String moduleId, Map<String, Object> moduleData);

    /**
     * 删除模块
     * 
     * @param moduleId 模块ID
     * @return 是否删除成功
     */
    boolean delete(String moduleId);

    /**
     * 更新模块状态
     * 
     * @param moduleId 模块ID
     * @param status 新状态
     * @return 是否更新成功
     */
    boolean updateStatus(String moduleId, String status);

    /**
     * 测试模块
     * 
     * @param moduleId 模块ID
     * @return 测试结果
     */
    Map<String, Object> testModule(String moduleId);

    /**
     * 上传JAR文件
     * 
     * @param file JAR文件
     * @return 文件路径信息
     */
    Map<String, Object> uploadJar(MultipartFile file);
}
