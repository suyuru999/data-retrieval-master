-- 修复sys_dict_data表的序列，确保序列值大于当前最大dict_code
-- 执行此脚本可以解决主键冲突问题

-- 获取当前序列的最大值
SELECT setval('sys_dict_data_dict_code_seq', 
    (SELECT COALESCE(MAX(dict_code), 0) + 1 FROM sys_dict_data), 
    false);

-- 验证序列当前值
SELECT currval('sys_dict_data_dict_code_seq') as current_sequence_value,
       (SELECT MAX(dict_code) FROM sys_dict_data) as max_dict_code;







