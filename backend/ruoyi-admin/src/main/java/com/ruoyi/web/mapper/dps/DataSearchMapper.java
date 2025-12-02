package com.ruoyi.web.mapper.dps;

import com.ruoyi.ard.dataretrieval.mapper.marker.BizDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface DataSearchMapper extends BizDataSourceMapper {

    List<String> selectArchiveTables(@Param("satellite") String satellite, @Param("level") String level);

    List<String> selectAllArchiveTables();

    Integer existsTable(@Param("tableName") String tableName);

    Integer existsColumn(@Param("tableName") String tableName, @Param("columnName") String columnName);

    Integer countTable(@Param("tableName") String tableName);

    Integer countByFilters(@Param("tableName") String tableName,
                           @Param("jobId") String jobId,
                           @Param("startDate") String startDate,
                           @Param("endDate") String endDate,
                           @Param("geoJsonBoundary") String geoJsonBoundary,
                           @Param("hasBoundaryColumn") boolean hasBoundaryColumn,
                           @Param("isTimestampColumn") boolean isTimestampColumn,
                           @Param("hasCoordinateColumns") boolean hasCoordinateColumns,
                           @Param("minLat") Double minLat,
                           @Param("maxLat") Double maxLat,
                           @Param("minLon") Double minLon,
                           @Param("maxLon") Double maxLon,
                           @Param("useBbox") boolean useBbox);

    List<Map<String, Object>> selectPagedData(@Param("tableName") String tableName,
                                              @Param("jobId") String jobId,
                                              @Param("startDate") String startDate,
                                              @Param("endDate") String endDate,
                                              @Param("geoJsonBoundary") String geoJsonBoundary,
                                              @Param("hasBoundaryColumn") boolean hasBoundaryColumn,
                                              @Param("isTimestampColumn") boolean isTimestampColumn,
                                              @Param("hasCoordinateColumns") boolean hasCoordinateColumns,
                                              @Param("minLat") Double minLat,
                                              @Param("maxLat") Double maxLat,
                                              @Param("minLon") Double minLon,
                                              @Param("maxLon") Double maxLon,
                                              @Param("useBbox") boolean useBbox,
                                              @Param("limit") int limit,
                                              @Param("offset") int offset);

    void insertSearchLog(@Param("searchParams") String searchParamsJson,
                         @Param("resultCount") Integer resultCount,
                         @Param("timestamp") String timestamp);

    List<Map<String, Object>> selectJobInfoDetail(@Param("jobId") String jobId);

    List<Map<String, Object>> queryJobInfoFallback(@Param("jobId") String jobId,
                                                   @Param("startDate") String startDate,
                                                   @Param("endDate") String endDate);
}
