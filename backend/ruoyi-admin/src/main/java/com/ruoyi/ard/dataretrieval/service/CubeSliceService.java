package com.ruoyi.ard.dataretrieval.service;

import com.ruoyi.ard.dataretrieval.domain.vo.CubeSliceResponse;

import java.util.List;

/**
 * 数据切片数据服务接口
 * 
 * @author project
 */
public interface CubeSliceService {
    
    /**
     * 根据数据集ID查询相关的切片数据
     * 
     * @param cubeId 数据集ID
     * @return 切片数据列表
     */
    List<CubeSliceResponse> getSlicesByCubeId(String cubeId);
    
    /**
     * 根据切片ID查询切片详情
     * 
     * @param sliceId 切片ID
     * @return 切片详情
     */
    CubeSliceResponse getSliceById(Integer sliceId);
}
