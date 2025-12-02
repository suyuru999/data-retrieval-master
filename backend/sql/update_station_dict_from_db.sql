-- 从数据库实际数据中提取接收站并更新字典
-- 这个脚本会：
-- 1. 从各个表中提取所有唯一的接收站值
-- 2. 更新或插入到sys_dict_data表中

-- 0. 修复序列（确保序列值大于当前最大dict_code，避免主键冲突）
DO $$
DECLARE
    max_dict_code BIGINT;
    seq_name TEXT;
BEGIN
    -- 获取当前最大dict_code
    SELECT COALESCE(MAX(dict_code), 0) INTO max_dict_code FROM sys_dict_data;
    
    -- 查找dict_code列对应的序列名称
    SELECT pg_get_serial_sequence('sys_dict_data', 'dict_code') INTO seq_name;
    
    -- 如果找到了序列，直接修复它（setval会自动处理schema）
    IF seq_name IS NOT NULL THEN
        BEGIN
            PERFORM setval(seq_name, max_dict_code + 1, false);
            RAISE NOTICE '序列已修复：% 重置为 %', seq_name, max_dict_code + 1;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE '警告：无法自动修复序列，请手动执行: SELECT setval(''%'', %, false);', seq_name, max_dict_code + 1;
        END;
    ELSE
        RAISE NOTICE '警告：无法找到序列，脚本将继续执行，如果遇到主键冲突请手动修复序列';
    END IF;
END $$;

-- 1. 确保接收站字典类型存在
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'dps_station') THEN
        INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
        VALUES (14, '接收站类型', 'dps_station', '0', 'admin', NOW(), '接收站类型字典');
        RAISE NOTICE '已创建接收站字典类型';
    ELSE
        RAISE NOTICE '接收站字典类型已存在';
    END IF;
END $$;

-- 2. 从数据库中提取所有唯一的接收站值并插入到字典中
DO $$
DECLARE
    station_value TEXT;
    station_label TEXT;
    sort_order INTEGER := 1;
    station_rec RECORD;
BEGIN
    -- 创建临时表存储所有接收站值
    CREATE TEMP TABLE IF NOT EXISTS temp_stations (
        station_value TEXT,
        station_count BIGINT
    ) ON COMMIT DROP;
    
    -- 清空临时表
    TRUNCATE TABLE temp_stations;
    
    -- 从jobinfo表提取（如果表存在且有station字段）
    IF to_regclass('public.jobinfo') IS NOT NULL THEN
        BEGIN
            INSERT INTO temp_stations (station_value, station_count)
            SELECT DISTINCT station, COUNT(*) as station_count
            FROM jobinfo 
            WHERE station IS NOT NULL AND station != '' AND station != 'NULL' AND TRIM(station) != ''
            GROUP BY station;
            RAISE NOTICE '从jobinfo表提取了接收站数据';
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE '从jobinfo表提取接收站失败: %', SQLERRM;
        END;
    END IF;
    
    -- 从dps_dataset表提取（如果表存在）
    IF to_regclass('public.dps_dataset') IS NOT NULL THEN
        BEGIN
            INSERT INTO temp_stations (station_value, station_count)
            SELECT DISTINCT receive_station, COUNT(*) as station_count
            FROM dps_dataset 
            WHERE receive_station IS NOT NULL AND receive_station != '' AND receive_station != 'NULL' AND TRIM(receive_station) != ''
            GROUP BY receive_station;
            RAISE NOTICE '从dps_dataset表提取了接收站数据';
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE '从dps_dataset表提取接收站失败: %', SQLERRM;
        END;
    END IF;
    
    -- 从各个归档表提取（如果表存在）
    FOR station_rec IN 
        SELECT unnest(ARRAY['gf01_archive_r0', 'gf02_archive_r0', 'gf03_archive_r0', 'gf04_archive_r0', 
                           'gf05_archive_r0', 'gf06_archive_r0', 'gf07_archive_r0', 'zy3b_archive_r0']) AS table_name
    LOOP
        IF to_regclass('public.' || station_rec.table_name) IS NOT NULL THEN
            BEGIN
                EXECUTE format('
                    INSERT INTO temp_stations (station_value, station_count)
                    SELECT DISTINCT station, COUNT(*) as station_count
                    FROM %I 
                    WHERE station IS NOT NULL AND station != '''' AND station != ''NULL'' AND TRIM(station) != ''''
                    GROUP BY station', station_rec.table_name);
                RAISE NOTICE '从%表提取了接收站数据', station_rec.table_name;
            EXCEPTION WHEN OTHERS THEN
                RAISE NOTICE '从%表提取接收站失败: %', station_rec.table_name, SQLERRM;
            END;
        END IF;
    END LOOP;
    
    -- 合并相同接收站值的计数（删除旧表后重新创建）
    DROP TABLE IF EXISTS temp_stations_merged;
    CREATE TEMP TABLE temp_stations_merged AS
    SELECT station_value, SUM(station_count) as total_count
    FROM temp_stations
    GROUP BY station_value
    ORDER BY total_count DESC, station_value ASC;
    
    -- 遍历所有接收站值并插入到字典中
    FOR station_rec IN 
        SELECT station_value, total_count FROM temp_stations_merged
    LOOP
        station_value := TRIM(station_rec.station_value);
        station_label := station_value; -- 使用原始值作为标签
        
        -- 如果该接收站值尚未在字典中，则插入
        IF NOT EXISTS (
            SELECT 1 FROM sys_dict_data 
            WHERE dict_type = 'dps_station' AND dict_value = station_value
        ) THEN
            BEGIN
                INSERT INTO sys_dict_data (
                    dict_sort, dict_label, dict_value, dict_type, 
                    css_class, list_class, is_default, status, 
                    create_by, create_time, remark
                ) VALUES (
                    sort_order, station_label, station_value, 'dps_station',
                    '', 'primary', 'N', '0',
                    'admin', NOW(), '从数据库自动提取的接收站'
                );
                RAISE NOTICE '已插入接收站: % (排序: %, 数据量: %)', station_label, sort_order, station_rec.total_count;
                sort_order := sort_order + 1;
            EXCEPTION WHEN OTHERS THEN
                RAISE NOTICE '插入接收站失败: %, 错误: %', station_label, SQLERRM;
            END;
        ELSE
            RAISE NOTICE '接收站已存在，跳过: %', station_label;
        END IF;
    END LOOP;
    
    RAISE NOTICE '接收站字典更新完成，共处理 % 个接收站', sort_order - 1;
    
    -- 清理临时表
    DROP TABLE IF EXISTS temp_stations;
    DROP TABLE IF EXISTS temp_stations_merged;
END $$;

-- 3. 显示更新后的接收站字典数据
SELECT '更新后的接收站字典数据' as check_type;
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status, is_default
FROM sys_dict_data 
WHERE dict_type = 'dps_station'
ORDER BY dict_sort, dict_value;

