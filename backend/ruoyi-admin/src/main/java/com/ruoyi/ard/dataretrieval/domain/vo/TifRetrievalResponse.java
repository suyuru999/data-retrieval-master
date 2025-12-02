package com.ruoyi.ard.dataretrieval.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * TIF数据检索响应VO
 * 
 * @author project
 */
@Data
public class TifRetrievalResponse {
    
    /**
     * 数据ID
     */
    @JsonProperty("id")
    private Long id;
    
    /**
     * 数据集名称
     */
    @JsonProperty("cubeName")
    private String cubeName;
    
    /**
     * 创建用户
     */
    @JsonProperty("createUser")
    private String createUser;
    
    /**
     * 边界信息 (GeoJSON格式)
     */
    @JsonProperty("boundary")
    private String boundary;
    
    /**
     * 创建时间
     */
    @JsonProperty("createTime")
    private OffsetDateTime createTime;
    
    /**
     * 数据类型
     */
    @JsonProperty("dataType")
    private String dataType;
    
    /**
     * 数据描述
     */
    @JsonProperty("dataDescribe")
    private String dataDescribe;
    
    /**
     * 压缩算法
     */
    @JsonProperty("compressionAlgorithm")
    private String compressionAlgorithm;
    
    /**
     * Path编码
     */
    @JsonProperty("pathCode")
    private String pathCode;
    
    /**
     * Row编码
     */
    @JsonProperty("rowCode")
    private String rowCode;
    
    /**
     * 边界信息内部类 (用于前端显示)
     */
    @Data
    public static class BoundaryInfo {
        
        /**
         * 几何类型
         */
        @JsonProperty("type")
        private String type;
        
        /**
         * 坐标数组
         */
        @JsonProperty("coordinates")
        private List<List<List<Double>>> coordinates;
    }
}