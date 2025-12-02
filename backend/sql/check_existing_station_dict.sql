-- 检查数据库中是否已有接收站相关的字典类型和数据

-- 1. 查看所有字典类型，查找接收站相关的
SELECT '所有字典类型（包含接收站相关）' as check_type;
SELECT dict_id, dict_name, dict_type, status 
FROM sys_dict_type 
WHERE dict_type LIKE '%station%' 
   OR dict_type LIKE '%接收%'
   OR dict_name LIKE '%接收%'
   OR dict_name LIKE '%站%'
ORDER BY dict_type;

-- 2. 查看所有字典数据，查找接收站相关的
SELECT '接收站相关字典数据' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status 
FROM sys_dict_data 
WHERE dict_type LIKE '%station%' 
   OR dict_type LIKE '%接收%'
   OR dict_label LIKE '%接收%'
   OR dict_label LIKE '%站%'
ORDER BY dict_type, dict_sort;

-- 3. 查看所有字典类型（全部）
SELECT '所有字典类型' as check_type;
SELECT dict_id, dict_name, dict_type, status 
FROM sys_dict_type 
ORDER BY dict_id;







