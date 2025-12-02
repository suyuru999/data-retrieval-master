package com.ruoyi.web.mapper.dps;

import com.ruoyi.ard.dataretrieval.mapper.marker.VsDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 任务管理数据访问层
 * 使用VsDataSourceMapper指定使用vrsdb数据源（ruoyi数据库）
 */
@Mapper
public interface DataTaskMapper extends VsDataSourceMapper {

    /**
     * 查询传统任务列表（分页）
     */
    List<Map<String, Object>> selectTraditionalTasks(
            @Param("jobId") String jobId,
            @Param("status") String status,
            @Param("processType") String processType,
            @Param("jobIdStart") String jobIdStart,
            @Param("jobIdEnd") String jobIdEnd,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    /**
     * 统计传统任务总数（支持筛选条件）
     */
    Integer countTraditionalTasks(
            @Param("jobId") String jobId,
            @Param("status") String status,
            @Param("processType") String processType,
            @Param("jobIdStart") String jobIdStart,
            @Param("jobIdEnd") String jobIdEnd
    );

    /**
     * 查询分级任务列表（分页，使用DISTINCT ON）
     */
    List<Map<String, Object>> selectHierarchicalTasks(
            @Param("taskId") String taskId,
            @Param("processType") String processType,
            @Param("status") String status,
            @Param("jobIdStart") String jobIdStart,
            @Param("jobIdEnd") String jobIdEnd,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    /**
     * 统计分级任务总数（DISTINCT taskId）
     */
    Integer countDistinctTasks(
            @Param("taskId") String taskId,
            @Param("processType") String processType,
            @Param("status") String status,
            @Param("jobIdStart") String jobIdStart,
            @Param("jobIdEnd") String jobIdEnd
    );

    /**
     * 根据taskId查询所有工作流（支持筛选条件）
     */
    List<Map<String, Object>> selectWorkflowsByTaskId(
            @Param("taskId") String taskId,
            @Param("processType") String processType,
            @Param("status") String status
    );

    /**
     * 根据taskId和processType查询工作流（分页）
     */
    List<Map<String, Object>> selectWorkflowsByTaskIdAndProcessType(
            @Param("taskId") String taskId,
            @Param("processType") String processType,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    /**
     * 统计指定taskId和processType的工作流数量
     */
    Integer countWorkflowsByTaskIdAndProcessType(
            @Param("taskId") String taskId,
            @Param("processType") String processType
    );

    /**
     * 根据taskId和processType查询工作流（分页，支持筛选条件）
     */
    List<Map<String, Object>> selectWorkflowsByTaskIdAndProcessTypeWithFilter(
            @Param("taskId") String taskId,
            @Param("processType") String processType,
            @Param("status") String status,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    /**
     * 统计指定taskId和processType的工作流数量（支持筛选条件）
     */
    Integer countWorkflowsByTaskIdAndProcessTypeWithFilter(
            @Param("taskId") String taskId,
            @Param("processType") String processType,
            @Param("status") String status
    );

    /**
     * 查询任务基本信息（日志用）
     */
    Map<String, Object> selectTaskLogInfo(@Param("jobId") String jobId);

    /**
     * 查询processType名称映射
     */
    List<Map<String, Object>> selectProcessTypeNameMap();

    /**
     * 查询module名称映射
     */
    List<Map<String, Object>> selectModuleNameMap();

    /**
     * 根据processType查询sequences
     */
    String selectSequencesByProcessType(@Param("processType") String processType);

}
