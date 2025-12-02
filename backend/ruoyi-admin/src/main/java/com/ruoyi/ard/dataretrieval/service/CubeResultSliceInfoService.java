package com.ruoyi.ard.dataretrieval.service;

import com.ruoyi.ard.dataretrieval.domain.CubeResultSliceInfo;

/**
 * 数据预处理结果切片信息服务接口
 * 
 * @author project
 */
public interface CubeResultSliceInfoService {
    
    /**
     * 保存结果切片信息
     * 
     * @param resultSliceInfo 结果切片信息
     * @return 保存结果
     */
    boolean saveResultSliceInfo(CubeResultSliceInfo resultSliceInfo);
    
    /**
     * 根据数据集ID查询结果切片信息
     * 
     * @param cubeId 数据集ID
     * @return 结果切片信息列表
     */
    java.util.List<CubeResultSliceInfo> getResultSliceInfoByCubeId(String cubeId);
    
    /**
     * 根据分析类型查询结果切片信息
     * 
     * @param analysisType 分析类型
     * @return 结果切片信息列表
     */
    java.util.List<CubeResultSliceInfo> getResultSliceInfoByAnalysisType(String analysisType);
    
    /**
     * 根据任务ID查询结果切片信息
     * 
     * @param taskId 任务ID
     * @return 结果切片信息列表
     */
    java.util.List<CubeResultSliceInfo> getResultSliceInfoByTaskId(String taskId);
    
    /**
     * 根据用户ID和数据集ID查询结果切片信息
     * 
     * @param userId 用户ID
     * @param cubeId 数据集ID
     * @return 结果切片信息列表
     */
    java.util.List<CubeResultSliceInfo> getResultSliceInfoByUserIdAndCubeId(Long userId, String cubeId);
}
