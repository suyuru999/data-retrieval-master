-- 省份区域表
-- 用于存储省份、城市、区县等行政区划信息

-- ----------------------------
-- Table structure for province
-- ----------------------------
DROP TABLE IF EXISTS "public"."province";
CREATE TABLE "public"."province" (
  "regionId" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "parentRegionId" varchar(50) COLLATE "pg_catalog"."default",
  "regionName" varchar(100) COLLATE "pg_catalog"."default",
  "regionEnName" varchar(100) COLLATE "pg_catalog"."default",
  "regionAlias" varchar(100) COLLATE "pg_catalog"."default"
);

-- ----------------------------
-- Primary Key structure for table province
-- ----------------------------
ALTER TABLE "public"."province" ADD CONSTRAINT "province_pkey" PRIMARY KEY ("regionId");

-- ----------------------------
-- Indexes structure for table province
-- ----------------------------
CREATE INDEX "idx_province_parent" ON "public"."province" USING btree ("parentRegionId");
CREATE INDEX "idx_province_name" ON "public"."province" USING btree ("regionName");

-- ----------------------------
-- Comments
-- ----------------------------
COMMENT ON TABLE "public"."province" IS '省份区域表';
COMMENT ON COLUMN "public"."province"."regionId" IS '区域ID（主键）';
COMMENT ON COLUMN "public"."province"."parentRegionId" IS '父级区域ID';
COMMENT ON COLUMN "public"."province"."regionName" IS '区域名称（中文）';
COMMENT ON COLUMN "public"."province"."regionEnName" IS '区域名称（英文）';
COMMENT ON COLUMN "public"."province"."regionAlias" IS '区域别名';

-- ----------------------------
-- 插入中国省份数据
-- ----------------------------
INSERT INTO "public"."province" ("regionId", "parentRegionId", "regionName", "regionEnName", "regionAlias") VALUES 
('CN-110000', 'CN', '北京市', 'Beijing', '北京'),
('CN-120000', 'CN', '天津市', 'Tianjin', '天津'),
('CN-130000', 'CN', '河北省', 'Hebei', '河北'),
('CN-140000', 'CN', '山西省', 'Shanxi', '山西'),
('CN-150000', 'CN', '内蒙古自治区', 'Inner Mongolia', '内蒙古'),
('CN-210000', 'CN', '辽宁省', 'Liaoning', '辽宁'),
('CN-220000', 'CN', '吉林省', 'Jilin', '吉林'),
('CN-230000', 'CN', '黑龙江省', 'Heilongjiang', '黑龙江'),
('CN-310000', 'CN', '上海市', 'Shanghai', '上海'),
('CN-320000', 'CN', '江苏省', 'Jiangsu', '江苏'),
('CN-330000', 'CN', '浙江省', 'Zhejiang', '浙江'),
('CN-340000', 'CN', '安徽省', 'Anhui', '安徽'),
('CN-350000', 'CN', '福建省', 'Fujian', '福建'),
('CN-360000', 'CN', '江西省', 'Jiangxi', '江西'),
('CN-370000', 'CN', '山东省', 'Shandong', '山东'),
('CN-410000', 'CN', '河南省', 'Henan', '河南'),
('CN-420000', 'CN', '湖北省', 'Hubei', '湖北'),
('CN-430000', 'CN', '湖南省', 'Hunan', '湖南'),
('CN-440000', 'CN', '广东省', 'Guangdong', '广东'),
('CN-450000', 'CN', '广西壮族自治区', 'Guangxi', '广西'),
('CN-460000', 'CN', '海南省', 'Hainan', '海南'),
('CN-500000', 'CN', '重庆市', 'Chongqing', '重庆'),
('CN-510000', 'CN', '四川省', 'Sichuan', '四川'),
('CN-520000', 'CN', '贵州省', 'Guizhou', '贵州'),
('CN-530000', 'CN', '云南省', 'Yunnan', '云南'),
('CN-540000', 'CN', '西藏自治区', 'Tibet', '西藏'),
('CN-610000', 'CN', '陕西省', 'Shaanxi', '陕西'),
('CN-620000', 'CN', '甘肃省', 'Gansu', '甘肃'),
('CN-630000', 'CN', '青海省', 'Qinghai', '青海'),
('CN-640000', 'CN', '宁夏回族自治区', 'Ningxia', '宁夏'),
('CN-650000', 'CN', '新疆维吾尔自治区', 'Xinjiang', '新疆'),
('CN-710000', 'CN', '台湾省', 'Taiwan', '台湾'),
('CN-810000', 'CN', '香港特别行政区', 'Hong Kong', '香港'),
('CN-820000', 'CN', '澳门特别行政区', 'Macau', '澳门');

