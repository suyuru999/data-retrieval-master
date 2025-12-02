-- DPS字典独立表创建脚本
-- 为四种字典类型创建独立的数据表，用于更好的数据管理和扩展

-- ============================================
-- 1. 卫星字典表 (dps_satellite)
-- ============================================
CREATE TABLE IF NOT EXISTS dps_satellite (
    id SERIAL PRIMARY KEY,
    dict_code BIGINT NOT NULL,  -- 关联sys_dict_data的dict_code
    dict_sort INTEGER DEFAULT 0,
    dict_label VARCHAR(100) NOT NULL DEFAULT '',
    dict_value VARCHAR(100) NOT NULL DEFAULT '',
    status CHAR(1) DEFAULT '0',  -- 0正常 1停用
    is_default CHAR(1) DEFAULT 'N',  -- Y是 N否
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL,
    CONSTRAINT uk_satellite_dict_code UNIQUE (dict_code),
    CONSTRAINT uk_satellite_dict_value UNIQUE (dict_value)
);

COMMENT ON TABLE dps_satellite IS '卫星字典表';
COMMENT ON COLUMN dps_satellite.id IS '主键ID';
COMMENT ON COLUMN dps_satellite.dict_code IS '关联sys_dict_data的dict_code';
COMMENT ON COLUMN dps_satellite.dict_sort IS '字典排序';
COMMENT ON COLUMN dps_satellite.dict_label IS '卫星名称';
COMMENT ON COLUMN dps_satellite.dict_value IS '卫星代码（唯一）';
COMMENT ON COLUMN dps_satellite.status IS '状态（0正常 1停用）';
COMMENT ON COLUMN dps_satellite.is_default IS '是否默认（Y是 N否）';
COMMENT ON COLUMN dps_satellite.create_by IS '创建者';
COMMENT ON COLUMN dps_satellite.create_time IS '创建时间';
COMMENT ON COLUMN dps_satellite.update_by IS '更新者';
COMMENT ON COLUMN dps_satellite.update_time IS '更新时间';
COMMENT ON COLUMN dps_satellite.remark IS '备注';

-- 创建索引
CREATE INDEX idx_satellite_dict_code ON dps_satellite(dict_code);
CREATE INDEX idx_satellite_dict_value ON dps_satellite(dict_value);
CREATE INDEX idx_satellite_status ON dps_satellite(status);

-- ============================================
-- 2. 载荷字典表 (dps_payload)
-- ============================================
CREATE TABLE IF NOT EXISTS dps_payload (
    id SERIAL PRIMARY KEY,
    dict_code BIGINT NOT NULL,  -- 关联sys_dict_data的dict_code
    dict_sort INTEGER DEFAULT 0,
    dict_label VARCHAR(100) NOT NULL DEFAULT '',
    dict_value VARCHAR(100) NOT NULL DEFAULT '',
    status CHAR(1) DEFAULT '0',  -- 0正常 1停用
    is_default CHAR(1) DEFAULT 'N',  -- Y是 N否
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL,
    CONSTRAINT uk_payload_dict_code UNIQUE (dict_code),
    CONSTRAINT uk_payload_dict_value UNIQUE (dict_value)
);

COMMENT ON TABLE dps_payload IS '载荷字典表';
COMMENT ON COLUMN dps_payload.id IS '主键ID';
COMMENT ON COLUMN dps_payload.dict_code IS '关联sys_dict_data的dict_code';
COMMENT ON COLUMN dps_payload.dict_sort IS '字典排序';
COMMENT ON COLUMN dps_payload.dict_label IS '载荷名称';
COMMENT ON COLUMN dps_payload.dict_value IS '载荷代码（唯一）';
COMMENT ON COLUMN dps_payload.status IS '状态（0正常 1停用）';
COMMENT ON COLUMN dps_payload.is_default IS '是否默认（Y是 N否）';
COMMENT ON COLUMN dps_payload.create_by IS '创建者';
COMMENT ON COLUMN dps_payload.create_time IS '创建时间';
COMMENT ON COLUMN dps_payload.update_by IS '更新者';
COMMENT ON COLUMN dps_payload.update_time IS '更新时间';
COMMENT ON COLUMN dps_payload.remark IS '备注';

-- 创建索引
CREATE INDEX idx_payload_dict_code ON dps_payload(dict_code);
CREATE INDEX idx_payload_dict_value ON dps_payload(dict_value);
CREATE INDEX idx_payload_status ON dps_payload(status);

-- ============================================
-- 3. 数据级别字典表 (dps_level)
-- ============================================
CREATE TABLE IF NOT EXISTS dps_level (
    id SERIAL PRIMARY KEY,
    dict_code BIGINT NOT NULL,  -- 关联sys_dict_data的dict_code
    dict_sort INTEGER DEFAULT 0,
    dict_label VARCHAR(100) NOT NULL DEFAULT '',
    dict_value VARCHAR(100) NOT NULL DEFAULT '',
    status CHAR(1) DEFAULT '0',  -- 0正常 1停用
    is_default CHAR(1) DEFAULT 'N',  -- Y是 N否
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL,
    CONSTRAINT uk_level_dict_code UNIQUE (dict_code),
    CONSTRAINT uk_level_dict_value UNIQUE (dict_value)
);

COMMENT ON TABLE dps_level IS '数据级别字典表';
COMMENT ON COLUMN dps_level.id IS '主键ID';
COMMENT ON COLUMN dps_level.dict_code IS '关联sys_dict_data的dict_code';
COMMENT ON COLUMN dps_level.dict_sort IS '字典排序';
COMMENT ON COLUMN dps_level.dict_label IS '级别名称';
COMMENT ON COLUMN dps_level.dict_value IS '级别代码（唯一）';
COMMENT ON COLUMN dps_level.status IS '状态（0正常 1停用）';
COMMENT ON COLUMN dps_level.is_default IS '是否默认（Y是 N否）';
COMMENT ON COLUMN dps_level.create_by IS '创建者';
COMMENT ON COLUMN dps_level.create_time IS '创建时间';
COMMENT ON COLUMN dps_level.update_by IS '更新者';
COMMENT ON COLUMN dps_level.update_time IS '更新时间';
COMMENT ON COLUMN dps_level.remark IS '备注';

-- 创建索引
CREATE INDEX idx_level_dict_code ON dps_level(dict_code);
CREATE INDEX idx_level_dict_value ON dps_level(dict_value);
CREATE INDEX idx_level_status ON dps_level(status);

-- ============================================
-- 4. 接收站字典表 (dps_station)
-- ============================================
CREATE TABLE IF NOT EXISTS dps_station (
    id SERIAL PRIMARY KEY,
    dict_code BIGINT NOT NULL,  -- 关联sys_dict_data的dict_code
    dict_sort INTEGER DEFAULT 0,
    dict_label VARCHAR(100) NOT NULL DEFAULT '',
    dict_value VARCHAR(100) NOT NULL DEFAULT '',
    status CHAR(1) DEFAULT '0',  -- 0正常 1停用
    is_default CHAR(1) DEFAULT 'N',  -- Y是 N否
    create_by VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL,
    CONSTRAINT uk_station_dict_code UNIQUE (dict_code),
    CONSTRAINT uk_station_dict_value UNIQUE (dict_value)
);

COMMENT ON TABLE dps_station IS '接收站字典表';
COMMENT ON COLUMN dps_station.id IS '主键ID';
COMMENT ON COLUMN dps_station.dict_code IS '关联sys_dict_data的dict_code';
COMMENT ON COLUMN dps_station.dict_sort IS '字典排序';
COMMENT ON COLUMN dps_station.dict_label IS '接收站名称';
COMMENT ON COLUMN dps_station.dict_value IS '接收站代码（唯一）';
COMMENT ON COLUMN dps_station.status IS '状态（0正常 1停用）';
COMMENT ON COLUMN dps_station.is_default IS '是否默认（Y是 N否）';
COMMENT ON COLUMN dps_station.create_by IS '创建者';
COMMENT ON COLUMN dps_station.create_time IS '创建时间';
COMMENT ON COLUMN dps_station.update_by IS '更新者';
COMMENT ON COLUMN dps_station.update_time IS '更新时间';
COMMENT ON COLUMN dps_station.remark IS '备注';

-- 创建索引
CREATE INDEX idx_station_dict_code ON dps_station(dict_code);
CREATE INDEX idx_station_dict_value ON dps_station(dict_value);
CREATE INDEX idx_station_status ON dps_station(status);

-- ============================================
-- 数据迁移：将现有sys_dict_data中的数据迁移到独立表
-- ============================================
-- 迁移卫星字典数据
INSERT INTO dps_satellite (dict_code, dict_sort, dict_label, dict_value, status, is_default, create_by, create_time, update_by, update_time, remark)
SELECT dict_code, dict_sort, dict_label, dict_value, status, COALESCE(is_default, 'N'), create_by, create_time, update_by, update_time, remark
FROM sys_dict_data
WHERE dict_type = 'dps_satellite'
ON CONFLICT (dict_code) DO NOTHING;

-- 迁移载荷字典数据
INSERT INTO dps_payload (dict_code, dict_sort, dict_label, dict_value, status, is_default, create_by, create_time, update_by, update_time, remark)
SELECT dict_code, dict_sort, dict_label, dict_value, status, COALESCE(is_default, 'N'), create_by, create_time, update_by, update_time, remark
FROM sys_dict_data
WHERE dict_type = 'dps_payload'
ON CONFLICT (dict_code) DO NOTHING;

-- 迁移级别字典数据
INSERT INTO dps_level (dict_code, dict_sort, dict_label, dict_value, status, is_default, create_by, create_time, update_by, update_time, remark)
SELECT dict_code, dict_sort, dict_label, dict_value, status, COALESCE(is_default, 'N'), create_by, create_time, update_by, update_time, remark
FROM sys_dict_data
WHERE dict_type = 'dps_level'
ON CONFLICT (dict_code) DO NOTHING;

-- 迁移接收站字典数据
INSERT INTO dps_station (dict_code, dict_sort, dict_label, dict_value, status, is_default, create_by, create_time, update_by, update_time, remark)
SELECT dict_code, dict_sort, dict_label, dict_value, status, COALESCE(is_default, 'N'), create_by, create_time, update_by, update_time, remark
FROM sys_dict_data
WHERE dict_type = 'dps_station'
ON CONFLICT (dict_code) DO NOTHING;



