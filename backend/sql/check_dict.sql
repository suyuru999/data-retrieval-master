-- 检查字典数据的SQL脚本

-- 1. 检查字典类型是否存在
SELECT '字典类型检查' as check_type;
SELECT dict_id, dict_name, dict_type, status 
FROM sys_dict_type 
WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level');

-- 2. 检查字典数据
SELECT '字典数据检查' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status, is_default
FROM sys_dict_data 
WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level')
ORDER BY dict_type, dict_sort;

-- 3. 统计每个类型的数量
SELECT '统计信息' as check_type;
SELECT dict_type, COUNT(*) as count, 
       SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) as enabled_count,
       SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) as disabled_count
FROM sys_dict_data 
WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level')
GROUP BY dict_type;







