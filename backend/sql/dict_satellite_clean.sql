-- 清理并重新插入卫星、载荷、级别字典数据
-- 适用于PostgreSQL数据库
-- 注意：此脚本会删除现有的字典数据，请谨慎使用

-- 1. 删除现有的字典数据（如果存在）
DELETE FROM sys_dict_data WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level');
DELETE FROM sys_dict_type WHERE dict_type IN ('dps_satellite', 'dps_payload', 'dps_level');

-- 2. 重置序列（如果需要）
-- 注意：这会将dict_code的序列重置为从1开始，但可能会与其他数据冲突
-- 如果sys_dict_data表中还有其他数据，请不要执行下面的语句
-- SELECT setval('sys_dict_data_dict_code_seq', 1, false);

-- 3. 插入字典类型
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
VALUES 
(11, '卫星类型', 'dps_satellite', '0', 'admin', NOW(), '卫星类型字典'),
(12, '载荷类型', 'dps_payload', '0', 'admin', NOW(), '载荷类型字典'),
(13, '数据级别', 'dps_level', '0', 'admin', NOW(), '数据级别字典');

-- 4. 插入卫星类型字典数据（不指定dict_code，让数据库自动生成）
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
VALUES 
(1, '高分一号', 'GF01', 'dps_satellite', '', 'primary', 'Y', '0', 'admin', NOW(), '高分一号卫星'),
(2, '高分二号', 'GF02', 'dps_satellite', '', 'success', 'N', '0', 'admin', NOW(), '高分二号卫星'),
(3, '高分三号', 'GF03', 'dps_satellite', '', 'info', 'N', '0', 'admin', NOW(), '高分三号卫星'),
(4, '高分四号', 'GF04', 'dps_satellite', '', 'warning', 'N', '0', 'admin', NOW(), '高分四号卫星'),
(5, '资源三号', 'ZY3', 'dps_satellite', '', '', 'N', '0', 'admin', NOW(), '资源三号卫星');

-- 5. 插入载荷类型字典数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
VALUES 
(1, '所有载荷', 'all', 'dps_payload', '', '', 'Y', '0', 'admin', NOW(), '所有载荷类型'),
(2, '全色', 'PAN', 'dps_payload', '', 'primary', 'N', '0', 'admin', NOW(), '全色载荷'),
(3, '多光谱', 'MS', 'dps_payload', '', 'success', 'N', '0', 'admin', NOW(), '多光谱载荷'),
(4, '高光谱', 'HS', 'dps_payload', '', 'info', 'N', '0', 'admin', NOW(), '高光谱载荷'),
(5, '合成孔径雷达', 'SAR', 'dps_payload', '', 'warning', 'N', '0', 'admin', NOW(), '合成孔径雷达载荷');

-- 6. 插入数据级别字典数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
VALUES 
(1, 'L1a', 'L1a', 'dps_level', '', 'primary', 'N', '0', 'admin', NOW(), 'L1a级别数据'),
(2, 'L1b', 'L1b', 'dps_level', '', 'success', 'N', '0', 'admin', NOW(), 'L1b级别数据'),
(3, 'L2a', 'L2a', 'dps_level', '', 'info', 'Y', '0', 'admin', NOW(), 'L2a级别数据（默认）'),
(4, 'L2b', 'L2b', 'dps_level', '', 'warning', 'N', '0', 'admin', NOW(), 'L2b级别数据'),
(5, 'L3', 'L3', 'dps_level', '', '', 'N', '0', 'admin', NOW(), 'L3级别数据'),
(6, 'L4', 'L4', 'dps_level', '', '', 'N', '0', 'admin', NOW(), 'L4级别数据');







