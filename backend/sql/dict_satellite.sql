-- 卫星、载荷、级别字典数据初始化脚本
-- 适用于PostgreSQL数据库
-- 注意：dict_code是SERIAL类型（自增），不能手动指定值
-- 此脚本使用 DO 语句块来安全地插入或更新数据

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

-- 1. 插入字典类型（如果不存在则插入）
DO $$
BEGIN
    -- 插入卫星类型字典类型
    IF NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'dps_satellite') THEN
        INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
        VALUES (11, '卫星类型', 'dps_satellite', '0', 'admin', NOW(), '卫星类型字典');
    END IF;
    
    -- 插入载荷类型字典类型
    IF NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'dps_payload') THEN
        INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
        VALUES (12, '载荷类型', 'dps_payload', '0', 'admin', NOW(), '载荷类型字典');
    END IF;
    
    -- 插入数据级别字典类型
    IF NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'dps_level') THEN
        INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
        VALUES (13, '数据级别', 'dps_level', '0', 'admin', NOW(), '数据级别字典');
    END IF;
END $$;

-- 2. 插入卫星类型字典数据（使用 DO 语句块避免主键冲突）
DO $$
BEGIN
    -- 高分一号
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_satellite' AND dict_value = 'GF01') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (1, '高分一号', 'GF01', 'dps_satellite', '', 'primary', 'Y', '0', 'admin', NOW(), '高分一号卫星');
    END IF;
    
    -- 高分二号
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_satellite' AND dict_value = 'GF02') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (2, '高分二号', 'GF02', 'dps_satellite', '', 'success', 'N', '0', 'admin', NOW(), '高分二号卫星');
    END IF;
    
    -- 高分三号
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_satellite' AND dict_value = 'GF03') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (3, '高分三号', 'GF03', 'dps_satellite', '', 'info', 'N', '0', 'admin', NOW(), '高分三号卫星');
    END IF;
    
    -- 高分四号
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_satellite' AND dict_value = 'GF04') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (4, '高分四号', 'GF04', 'dps_satellite', '', 'warning', 'N', '0', 'admin', NOW(), '高分四号卫星');
    END IF;
    
    -- 资源三号
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_satellite' AND dict_value = 'ZY3') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (5, '资源三号', 'ZY3', 'dps_satellite', '', '', 'N', '0', 'admin', NOW(), '资源三号卫星');
    END IF;
END $$;

-- 3. 插入载荷类型字典数据
DO $$
BEGIN
    -- 所有载荷
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_payload' AND dict_value = 'all') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (1, '所有载荷', 'all', 'dps_payload', '', '', 'Y', '0', 'admin', NOW(), '所有载荷类型');
    END IF;
    
    -- 全色
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_payload' AND dict_value = 'PAN') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (2, '全色', 'PAN', 'dps_payload', '', 'primary', 'N', '0', 'admin', NOW(), '全色载荷');
    END IF;
    
    -- 多光谱
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_payload' AND dict_value = 'MS') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (3, '多光谱', 'MS', 'dps_payload', '', 'success', 'N', '0', 'admin', NOW(), '多光谱载荷');
    END IF;
    
    -- 高光谱
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_payload' AND dict_value = 'HS') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (4, '高光谱', 'HS', 'dps_payload', '', 'info', 'N', '0', 'admin', NOW(), '高光谱载荷');
    END IF;
    
    -- 合成孔径雷达
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_payload' AND dict_value = 'SAR') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (5, '合成孔径雷达', 'SAR', 'dps_payload', '', 'warning', 'N', '0', 'admin', NOW(), '合成孔径雷达载荷');
    END IF;
END $$;

-- 4. 插入数据级别字典数据
DO $$
BEGIN
    -- L1a
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_level' AND dict_value = 'L1a') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (1, 'L1a', 'L1a', 'dps_level', '', 'primary', 'N', '0', 'admin', NOW(), 'L1a级别数据');
    END IF;
    
    -- L1b
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_level' AND dict_value = 'L1b') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (2, 'L1b', 'L1b', 'dps_level', '', 'success', 'N', '0', 'admin', NOW(), 'L1b级别数据');
    END IF;
    
    -- L2a
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_level' AND dict_value = 'L2a') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (3, 'L2a', 'L2a', 'dps_level', '', 'info', 'Y', '0', 'admin', NOW(), 'L2a级别数据（默认）');
    END IF;
    
    -- L2b
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_level' AND dict_value = 'L2b') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (4, 'L2b', 'L2b', 'dps_level', '', 'warning', 'N', '0', 'admin', NOW(), 'L2b级别数据');
    END IF;
    
    -- L3
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_level' AND dict_value = 'L3') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (5, 'L3', 'L3', 'dps_level', '', '', 'N', '0', 'admin', NOW(), 'L3级别数据');
    END IF;
    
    -- L4
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_level' AND dict_value = 'L4') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (6, 'L4', 'L4', 'dps_level', '', '', 'N', '0', 'admin', NOW(), 'L4级别数据');
    END IF;
END $$;

-- 5. 插入接收站类型字典类型
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'dps_station') THEN
        INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
        VALUES (14, '接收站类型', 'dps_station', '0', 'admin', NOW(), '接收站类型字典');
    END IF;
END $$;

-- 6. 插入接收站类型字典数据
DO $$
BEGIN
    -- 接收站1
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_station' AND dict_value = 'station1') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (1, '接收站1', 'station1', 'dps_station', '', 'primary', 'N', '0', 'admin', NOW(), '接收站1');
    END IF;
    
    -- 接收站2
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_station' AND dict_value = 'station2') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (2, '接收站2', 'station2', 'dps_station', '', 'success', 'N', '0', 'admin', NOW(), '接收站2');
    END IF;
    
    -- 接收站3
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_station' AND dict_value = 'station3') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (3, '接收站3', 'station3', 'dps_station', '', 'info', 'N', '0', 'admin', NOW(), '接收站3');
    END IF;
    
    -- 接收站4
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_station' AND dict_value = 'station4') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (4, '接收站4', 'station4', 'dps_station', '', 'warning', 'N', '0', 'admin', NOW(), '接收站4');
    END IF;
    
    -- 接收站5
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'dps_station' AND dict_value = 'station5') THEN
        INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
        VALUES (5, '接收站5', 'station5', 'dps_station', '', '', 'N', '0', 'admin', NOW(), '接收站5');
    END IF;
END $$;

