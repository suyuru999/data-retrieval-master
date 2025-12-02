package com.ruoyi.ard.dataretrieval.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.ard.dataretrieval.domain.Cube;
import com.ruoyi.ard.dataretrieval.domain.vo.CubeRetrievalRequest;
import com.ruoyi.ard.dataretrieval.domain.vo.CubeRetrievalResponse;
import com.ruoyi.ard.dataretrieval.domain.vo.CubeDetailResponse;

import java.util.List;

/**
 * 数据集数据服务接口
 * 
 * @author project
 */
public interface CubeService extends IService<Cube> {
    
    /**
     * 根据条件查询数据集数据
     * 
     * @param request 查询请求参数
     * @return 查询结果
     */
    List<CubeRetrievalResponse> searchCubeData(CubeRetrievalRequest request);
    
    /**
     * 分页查询数据集数据
     * 
     * @param request 查询请求参数
     * @return 分页查询结果
     */
    IPage<CubeRetrievalResponse> searchCubeDataPage(CubeRetrievalRequest request);
    
    /**
     * 根据数据集ID获取数据集详情，包含切片数据
     * 
     * @param cubeId 数据集ID
     * @return 数据集详情
     */
    CubeDetailResponse getCubeDetail(String cubeId);
}