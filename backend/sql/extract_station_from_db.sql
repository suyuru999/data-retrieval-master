-- 从数据库中提取实际的接收站数据
-- 这个脚本会查找所有可能的接收站值，用于创建接收站字典

-- 1. 从jobinfo表中提取接收站（如果表存在且有station字段）
SELECT '从jobinfo表提取接收站' as source;
SELECT DISTINCT station as station_value, COUNT(*) as count
FROM jobinfo 
WHERE station IS NOT NULL AND station != '' AND station != 'NULL'
GROUP BY station
ORDER BY count DESC;

-- 2. 从归档表（r0表）中提取接收站
SELECT '从归档表提取接收站（GF01）' as source;
SELECT DISTINCT station as station_value, COUNT(*) as count
FROM gf01_archive_r0 
WHERE station IS NOT NULL AND station != '' AND station != 'NULL'
GROUP BY station
ORDER BY count DESC
LIMIT 20;

-- 3. 从dps_dataset表中提取接收站
SELECT '从dps_dataset表提取接收站' as source;
SELECT DISTINCT receive_station as station_value, COUNT(*) as count
FROM dps_dataset 
WHERE receive_station IS NOT NULL AND receive_station != '' AND receive_station != 'NULL'
GROUP BY receive_station
ORDER BY count DESC
LIMIT 20;

-- 4. 合并所有可能的接收站值（去重）
SELECT '所有唯一的接收站值' as source;
SELECT DISTINCT station_value 
FROM (
    SELECT DISTINCT station as station_value FROM jobinfo WHERE station IS NOT NULL AND station != '' AND station != 'NULL'
    UNION
    SELECT DISTINCT station as station_value FROM gf01_archive_r0 WHERE station IS NOT NULL AND station != '' AND station != 'NULL'
    UNION
    SELECT DISTINCT station as station_value FROM gf02_archive_r0 WHERE station IS NOT NULL AND station != '' AND station != 'NULL'
    UNION
    SELECT DISTINCT station as station_value FROM gf03_archive_r0 WHERE station IS NOT NULL AND station != '' AND station != 'NULL'
    UNION
    SELECT DISTINCT station as station_value FROM gf04_archive_r0 WHERE station IS NOT NULL AND station != '' AND station != 'NULL'
    UNION
    SELECT DISTINCT receive_station as station_value FROM dps_dataset WHERE receive_station IS NOT NULL AND receive_station != '' AND receive_station != 'NULL'
) all_stations
ORDER BY station_value;







