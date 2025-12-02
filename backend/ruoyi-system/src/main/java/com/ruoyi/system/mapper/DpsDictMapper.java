package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.DpsSatellite;
import com.ruoyi.system.domain.DpsPayload;
import com.ruoyi.system.domain.DpsLevel;
import com.ruoyi.system.domain.DpsStation;

/**
 * DPS字典表 数据层
 * 统一管理四种字典类型：卫星、载荷、级别、接收站
 * 
 * @author ruoyi
 */
public interface DpsDictMapper
{
    // ==================== 卫星字典 ====================
    
    /**
     * 查询卫星字典列表
     * 
     * @param satellite 卫星字典信息
     * @return 卫星字典集合
     */
    public List<DpsSatellite> selectSatelliteList(DpsSatellite satellite);

    /**
     * 根据dictCode查询卫星字典
     * 
     * @param dictCode 字典编码
     * @return 卫星字典信息
     */
    public DpsSatellite selectSatelliteByDictCode(Long dictCode);

    /**
     * 新增卫星字典
     * 
     * @param satellite 卫星字典信息
     * @return 结果
     */
    public int insertSatellite(DpsSatellite satellite);

    /**
     * 修改卫星字典
     * 
     * @param satellite 卫星字典信息
     * @return 结果
     */
    public int updateSatellite(DpsSatellite satellite);

    /**
     * 根据dictCode删除卫星字典
     * 
     * @param dictCode 字典编码
     * @return 结果
     */
    public int deleteSatelliteByDictCode(Long dictCode);

    // ==================== 载荷字典 ====================
    
    /**
     * 查询载荷字典列表
     * 
     * @param payload 载荷字典信息
     * @return 载荷字典集合
     */
    public List<DpsPayload> selectPayloadList(DpsPayload payload);

    /**
     * 根据dictCode查询载荷字典
     * 
     * @param dictCode 字典编码
     * @return 载荷字典信息
     */
    public DpsPayload selectPayloadByDictCode(Long dictCode);

    /**
     * 新增载荷字典
     * 
     * @param payload 载荷字典信息
     * @return 结果
     */
    public int insertPayload(DpsPayload payload);

    /**
     * 修改载荷字典
     * 
     * @param payload 载荷字典信息
     * @return 结果
     */
    public int updatePayload(DpsPayload payload);

    /**
     * 根据dictCode删除载荷字典
     * 
     * @param dictCode 字典编码
     * @return 结果
     */
    public int deletePayloadByDictCode(Long dictCode);

    // ==================== 级别字典 ====================
    
    /**
     * 查询级别字典列表
     * 
     * @param level 级别字典信息
     * @return 级别字典集合
     */
    public List<DpsLevel> selectLevelList(DpsLevel level);

    /**
     * 根据dictCode查询级别字典
     * 
     * @param dictCode 字典编码
     * @return 级别字典信息
     */
    public DpsLevel selectLevelByDictCode(Long dictCode);

    /**
     * 新增级别字典
     * 
     * @param level 级别字典信息
     * @return 结果
     */
    public int insertLevel(DpsLevel level);

    /**
     * 修改级别字典
     * 
     * @param level 级别字典信息
     * @return 结果
     */
    public int updateLevel(DpsLevel level);

    /**
     * 根据dictCode删除级别字典
     * 
     * @param dictCode 字典编码
     * @return 结果
     */
    public int deleteLevelByDictCode(Long dictCode);

    // ==================== 接收站字典 ====================
    
    /**
     * 查询接收站字典列表
     * 
     * @param station 接收站字典信息
     * @return 接收站字典集合
     */
    public List<DpsStation> selectStationList(DpsStation station);

    /**
     * 根据dictCode查询接收站字典
     * 
     * @param dictCode 字典编码
     * @return 接收站字典信息
     */
    public DpsStation selectStationByDictCode(Long dictCode);

    /**
     * 新增接收站字典
     * 
     * @param station 接收站字典信息
     * @return 结果
     */
    public int insertStation(DpsStation station);

    /**
     * 修改接收站字典
     * 
     * @param station 接收站字典信息
     * @return 结果
     */
    public int updateStation(DpsStation station);

    /**
     * 根据dictCode删除接收站字典
     * 
     * @param dictCode 字典编码
     * @return 结果
     */
    public int deleteStationByDictCode(Long dictCode);
}

