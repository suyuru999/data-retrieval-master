-- 强制插入字典数据（先删除现有数据再插入）
-- 注意：此脚本会删除现有的字典数据，请谨慎使用

-- 0. 修复序列
DO $$
DECLARE
    max_dict_code BIGINT;
    seq_name TEXT;
BEGIN
    SELECT COALESCE(MAX(dict_code), 0) INTO max_dict_code FROM sys_dict_data;
    SELECT pg_get_serial_sequence('sys_dict_data', 'dict_code') INTO seq_name;
    
    IF seq_name IS NOT NULL THEN
        BEGIN
            PERFORM setval(seq_name, max_dict_code + 1, false);
            RAISE NOTICE '序列已修复：% 重置为 %', seq_name, max_dict_code + 1;
        EXCEPTION WHEN OTHERS THEN
            RAISE NOTICE '警告：无法自动修复序列';
        END;
    END IF;
END $$;

-- 1. 删除现有的字典数据（只删除这三个类型的）
DELETE FROM sys_dict_data WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level');
DELETE FROM sys_dict_type WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level');

-- 2. 插入字典类型
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
VALUES 
(11, '卫星类型', 'dps_satellite', '0', 'admin', NOW(), '卫星类型字典'),
(12, '载荷类型', 'dps_payload', '0', 'admin', NOW(), '载荷类型字典'),
(13, '数据级别', 'dps_level', '0', 'admin', NOW(), '数据级别字典');

-- 3. 插入卫星类型字典数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
VALUES 
(1, '高分一号', 'GF01', 'dps_satellite', '', 'primary', 'Y', '0', 'admin', NOW(), '高分一号卫星'),
(2, '高分二号', 'GF02', 'dps_satellite', '', 'success', 'N', '0', 'admin', NOW(), '高分二号卫星'),
(3, '高分三号', 'GF03', 'dps_satellite', '', 'info', 'N', '0', 'admin', NOW(), '高分三号卫星'),
(4, '高分四号', 'GF04', 'dps_satellite', '', 'warning', 'N', '0', 'admin', NOW(), '高分四号卫星'),
(5, '资源三号', 'ZY3', 'dps_satellite', '', '', 'N', '0', 'admin', NOW(), '资源三号卫星');

-- 4. 插入载荷类型字典数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
VALUES 
(1, '所有载荷', 'all', 'dps_payload', '', '', 'Y', '0', 'admin', NOW(), '所有载荷类型'),
(2, '全色', 'PAN', 'dps_payload', '', 'primary', 'N', '0', 'admin', NOW(), '全色载荷'),
(3, '多光谱', 'MS', 'dps_payload', '', 'success', 'N', '0', 'admin', NOW(), '多光谱载荷'),
(4, '高光谱', 'HS', 'dps_payload', '', 'info', 'N', '0', 'admin', NOW(), '高光谱载荷'),
(5, '合成孔径雷达', 'SAR', 'dps_payload', '', 'warning', 'N', '0', 'admin', NOW(), '合成孔径雷达载荷');

-- 5. 插入数据级别字典数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
VALUES 
(1, 'L1a', 'L1a', 'dps_level', '', 'primary', 'N', '0', 'admin', NOW(), 'L1a级别数据'),
(2, 'L1b', 'L1b', 'dps_level', '', 'success', 'N', '0', 'admin', NOW(), 'L1b级别数据'),
(3, 'L2a', 'L2a', 'dps_level', '', 'info', 'Y', '0', 'admin', NOW(), 'L2a级别数据（默认）'),
(4, 'L2b', 'L2b', 'dps_level', '', 'warning', 'N', '0', 'admin', NOW(), 'L2b级别数据'),
(5, 'L3', 'L3', 'dps_level', '', '', 'N', '0', 'admin', NOW(), 'L3级别数据'),
(6, 'L4', 'L4', 'dps_level', '', '', 'N', '0', 'admin', NOW(), 'L4级别数据');

-- 6. 验证插入结果
SELECT '插入结果验证' as info;
SELECT dict_type, COUNT(*) as count FROM sys_dict_data 
WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level')
GROUP BY dict_type;







