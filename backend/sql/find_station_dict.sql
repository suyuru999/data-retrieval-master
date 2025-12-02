-- 查找数据库中已有的接收站相关字典类型
-- 执行此脚本查看所有可能的接收站字典

-- 1. 查找所有字典类型（包含接收站相关的关键词）
SELECT '所有字典类型（包含接收站相关）' as check_type;
SELECT dict_id, dict_name, dict_type, status, remark 
FROM sys_dict_type 
WHERE dict_type LIKE '%station%' 
   OR dict_type LIKE '%接收%'
   OR dict_name LIKE '%接收%'
   OR dict_name LIKE '%站%'
   OR remark LIKE '%接收%'
ORDER BY dict_id;

-- 2. 查找所有字典类型（全部）
SELECT '所有字典类型（全部）' as check_type;
SELECT dict_id, dict_name, dict_type, status 
FROM sys_dict_type 
ORDER BY dict_id;

-- 3. 查找所有字典数据（包含接收站相关的）
SELECT '接收站相关字典数据' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status 
FROM sys_dict_data 
WHERE dict_type LIKE '%station%' 
   OR dict_type LIKE '%接收%'
   OR dict_label LIKE '%接收%'
   OR dict_label LIKE '%站%'
ORDER BY dict_type, dict_sort;

-- 4. 查看jobinfo表中是否有接收站字段
SELECT 'jobinfo表结构（查找接收站字段）' as check_type;
SELECT column_name, data_type 
FROM information_schema.columns 
WHERE table_name = 'jobinfo' 
  AND (column_name LIKE '%station%' OR column_name LIKE '%接收%' OR column_name LIKE '%站%')
ORDER BY column_name;

-- 5. 查看jobinfo表中receive_station字段的示例数据（如果存在）
SELECT 'jobinfo表中接收站数据示例' as check_type;
SELECT DISTINCT receive_station, COUNT(*) as count
FROM jobinfo 
WHERE receive_station IS NOT NULL AND receive_station != ''
GROUP BY receive_station
ORDER BY count DESC
LIMIT 20;







