-- 验证字典数据是否已正确插入
-- 执行此脚本检查卫星、载荷、级别字典数据

-- 1. 检查字典类型
SELECT '字典类型检查' as check_type;
SELECT dict_id, dict_name, dict_type, status 
FROM sys_dict_type 
WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level', 'dps_station')
ORDER BY dict_type;

-- 2. 检查字典数据数量
SELECT '字典数据统计' as check_type;
SELECT dict_type, COUNT(*) as count, 
       SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) as enabled_count,
       SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) as disabled_count
FROM sys_dict_data 
WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level', 'dps_station')
GROUP BY dict_type
ORDER BY dict_type;

-- 3. 详细检查卫星类型数据
SELECT '卫星类型数据' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status, is_default
FROM sys_dict_data 
WHERE dict_type = 'dps_satellite'
ORDER BY dict_sort;

-- 4. 详细检查载荷类型数据
SELECT '载荷类型数据' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status, is_default
FROM sys_dict_data 
WHERE dict_type = 'dps_payload'
ORDER BY dict_sort;

-- 5. 详细检查数据级别数据
SELECT '数据级别数据' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status, is_default
FROM sys_dict_data 
WHERE dict_type = 'dps_level'
ORDER BY dict_sort;

-- 6. 详细检查接收站类型数据
SELECT '接收站类型数据' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status, is_default
FROM sys_dict_data 
WHERE dict_type = 'dps_station'
ORDER BY dict_sort;

-- 7. 检查序列当前值
SELECT '序列状态' as check_type;
SELECT 
    pg_get_serial_sequence('sys_dict_data', 'dict_code') as sequence_name,
    (SELECT last_value FROM sys_dict_data_dict_code_seq) as current_sequence_value,
    (SELECT MAX(dict_code) FROM sys_dict_data) as max_dict_code;

