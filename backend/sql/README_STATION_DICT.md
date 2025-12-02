# 接收站字典数据提取和使用说明

## 问题描述

用户反馈："还是接收站问题，ruoyi后端应该有各种接收站类型，你要帮我显示出来并且能够用"

## 解决方案

### 1. 从数据库提取真实的接收站数据

RuoYi后端数据库中的接收站数据可能存储在不同的表中：
- `jobinfo` 表的 `station` 字段
- `dps_dataset` 表的 `receive_station` 字段
- 各个归档表（如 `gf01_archive_r0`, `gf02_archive_r0` 等）的 `station` 字段

### 2. 执行SQL脚本提取接收站

执行 `backend/sql/update_station_dict_from_db.sql` 脚本，该脚本会：

1. **修复序列**：确保 `sys_dict_data_dict_code_seq` 序列值正确
2. **创建接收站字典类型**：如果 `dps_station` 字典类型不存在，则创建
3. **从数据库提取接收站**：
   - 从 `jobinfo` 表提取（如果存在）
   - 从 `dps_dataset` 表提取（如果存在）
   - 从各个归档表（`gf01_archive_r0`, `gf02_archive_r0`, `gf03_archive_r0`, `gf04_archive_r0`, `gf05_archive_r0`, `gf06_archive_r0`, `gf07_archive_r0`, `zy3b_archive_r0`）提取（如果存在）
4. **更新字典数据**：将提取到的唯一接收站值插入到 `sys_dict_data` 表中，字典类型为 `dps_station`

### 3. 前端显示和使用

前端已经配置好从 `/api/satellite/dict/all` 接口获取接收站字典数据，并在以下界面显示：

- **数据检索界面** (`DataSearch.vue`)：接收站筛选区域
- **卫星管理界面** (`SatelliteManagement.vue`)：接收站类型管理标签页

### 4. 执行步骤

1. **连接到PostgreSQL数据库**（数据库名：ruoyi，密码：123456）

2. **执行提取脚本**：
   ```sql
   \i backend/sql/update_station_dict_from_db.sql
   ```
   或者在pgAdmin中打开并执行该脚本

3. **验证结果**：
   ```sql
   SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, status
   FROM sys_dict_data 
   WHERE dict_type = 'dps_station'
   ORDER BY dict_sort, dict_value;
   ```

4. **刷新前端页面**：前端会自动从后端获取最新的接收站字典数据

### 5. 后端API接口

接收站字典数据通过以下接口提供：

- `GET /api/satellite/dict/station` - 获取接收站字典
- `GET /api/satellite/dict/all` - 获取所有字典（包括接收站）

### 6. 注意事项

- 脚本会自动检查表是否存在，如果表不存在会跳过，不会报错
- 如果某个接收站值已经存在于字典中，不会重复插入
- 接收站值会按数据量（出现次数）降序排列，然后按字母顺序排序
- 所有接收站都会被设置为启用状态（`status = '0'`）

### 7. 如果执行后前端仍然没有显示接收站

1. **检查后端日志**：查看是否有错误信息
2. **检查数据库**：确认 `sys_dict_data` 表中是否有 `dps_station` 类型的记录
3. **检查前端控制台**：查看浏览器控制台是否有API请求错误
4. **重启后端服务**：确保后端使用了最新的代码

