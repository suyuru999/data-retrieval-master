package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.entity.SysDictData;

/**
 * DPS字典服务接口
 * 用于同步字典数据到独立表
 * 
 * @author ruoyi
 */
public interface IDpsDictService
{
    /**
     * 同步字典数据到独立表（新增）
     * 
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int syncDictDataToTable(SysDictData dictData);

    /**
     * 同步字典数据到独立表（更新）
     * 
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int syncDictDataUpdate(SysDictData dictData);

    /**
     * 从独立表删除字典数据
     * 
     * @param dictCode 字典编码
     * @param dictType 字典类型
     * @return 结果
     */
    public int syncDictDataDelete(Long dictCode, String dictType);
}



