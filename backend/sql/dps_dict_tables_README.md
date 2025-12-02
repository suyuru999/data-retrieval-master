# DPS字典独立表使用说明

## 概述

为了实现字典数据在多个模块中的同步，我们为四种字典类型创建了独立的数据库表：
- `dps_satellite` - 卫星字典表
- `dps_payload` - 载荷字典表
- `dps_level` - 数据级别字典表
- `dps_station` - 接收站字典表

## 功能特性

1. **数据同步**：当用户在卫星管理界面添加、编辑或删除字典时，数据会自动同步到：
   - 系统字典表（`sys_dict_data`）- 用于系统字典功能
   - 独立字典表（`dps_satellite`/`dps_payload`/`dps_level`/`dps_station`）- 用于数据检索功能

2. **数据一致性**：通过事务管理确保两个表的数据保持一致

3. **向后兼容**：数据检索功能仍然从 `sys_dict_data` 表获取数据，确保现有功能正常工作

## 安装步骤

### 1. 执行SQL脚本

在PostgreSQL数据库中执行以下SQL脚本创建表结构：

```sql
-- 连接到ruoyi数据库
\c ruoyi

-- 执行建表脚本
\i backend/sql/dps_dict_tables.sql
```

或者直接在数据库客户端中执行 `backend/sql/dps_dict_tables.sql` 文件的内容。

### 2. 数据迁移

SQL脚本会自动将现有的 `sys_dict_data` 表中的字典数据迁移到独立表中。如果表中已有数据，脚本会使用 `ON CONFLICT DO NOTHING` 避免重复插入。

### 3. 验证安装

执行以下SQL验证表是否创建成功：

```sql
-- 检查表是否存在
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_name IN ('dps_satellite', 'dps_payload', 'dps_level', 'dps_station');

-- 检查数据是否迁移成功
SELECT 
    'dps_satellite' as table_name, COUNT(*) as count FROM dps_satellite
UNION ALL
SELECT 'dps_payload', COUNT(*) FROM dps_payload
UNION ALL
SELECT 'dps_level', COUNT(*) FROM dps_level
UNION ALL
SELECT 'dps_station', COUNT(*) FROM dps_station;
```

## 使用说明

### 添加字典

在卫星管理界面添加字典时：
1. 数据会自动保存到 `sys_dict_data` 表
2. 数据会自动同步到对应的独立表（如 `dps_satellite`）
3. 数据检索功能立即可以使用新添加的字典数据

### 编辑字典

编辑字典时，两个表的数据会同步更新。

### 删除字典

删除字典时，两个表的数据会同步删除。

## 表结构说明

每个独立表包含以下字段：
- `id` - 主键ID（自增）
- `dict_code` - 关联 `sys_dict_data` 表的 `dict_code`（唯一）
- `dict_sort` - 字典排序
- `dict_label` - 字典标签（名称）
- `dict_value` - 字典键值（唯一）
- `status` - 状态（0正常 1停用）
- `is_default` - 是否默认（Y是 N否）
- `create_by` - 创建者
- `create_time` - 创建时间
- `update_by` - 更新者
- `update_time` - 更新时间
- `remark` - 备注

## 注意事项

1. **不要直接操作独立表**：建议通过卫星管理界面或系统字典接口来操作字典数据，以确保数据同步。

2. **事务处理**：如果同步到独立表失败，系统会记录错误日志，但不会影响主表的保存操作。这确保了系统的稳定性。

3. **数据一致性**：如果发现两个表的数据不一致，可以重新执行数据迁移脚本，或者手动同步数据。

## 故障排除

### 问题：同步失败

如果发现字典数据没有同步到独立表：

1. 检查日志：查看后端日志中是否有同步相关的错误信息
2. 手动同步：可以执行以下SQL手动同步数据

```sql
-- 手动同步卫星字典数据
INSERT INTO dps_satellite (dict_code, dict_sort, dict_label, dict_value, status, is_default, create_by, create_time, update_by, update_time, remark)
SELECT dict_code, dict_sort, dict_label, dict_value, status, COALESCE(is_default, 'N'), create_by, create_time, update_by, update_time, remark
FROM sys_dict_data
WHERE dict_type = 'dps_satellite'
ON CONFLICT (dict_code) DO UPDATE SET
    dict_sort = EXCLUDED.dict_sort,
    dict_label = EXCLUDED.dict_label,
    dict_value = EXCLUDED.dict_value,
    status = EXCLUDED.status,
    is_default = EXCLUDED.is_default,
    update_by = EXCLUDED.update_by,
    update_time = EXCLUDED.update_time,
    remark = EXCLUDED.remark;
```

类似地，可以为其他字典类型执行同步操作。

## 技术支持

如有问题，请查看：
- 后端日志：`backend/ruoyi-admin/logs/`
- 数据库日志
- 系统字典管理界面



