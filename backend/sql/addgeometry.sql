-- 修正后的批量处理函数（兼容 PostgreSQL 9.2 的字段添加逻辑）
CREATE OR REPLACE FUNCTION batch_update_boundary()
RETURNS void AS $$
DECLARE
    tbl_name text;  -- 表名变量（避免冲突）
    has_columns boolean;  -- 是否包含所有坐标字段
    boundary_exists boolean;  -- boundary字段是否已存在
BEGIN
    -- 遍历public模式下的所有用户表
    FOR tbl_name IN 
        SELECT table_name 
        FROM information_schema.tables 
        WHERE table_schema = 'public'
          AND table_type = 'BASE TABLE'
    LOOP
        -- 检查当前表是否包含所有8个坐标字段
        SELECT COUNT(*) = 8 INTO has_columns
        FROM information_schema.columns 
        WHERE table_schema = 'public'
          AND table_name = tbl_name
          AND column_name IN (
              'upperleftlong', 'upperleftlat',
              'upperrightlong', 'upperrightlat',
              'lowerrightlong', 'lowerrightlat',
              'lowerleftlong', 'lowerleftlat'
          );

        -- 若包含坐标字段，则处理
        IF has_columns THEN
            RAISE NOTICE '开始处理表：%', tbl_name;

            -- 1. 检查 boundary 字段是否已存在（兼容 9.2）
            SELECT EXISTS (
                SELECT 1 FROM information_schema.columns 
                WHERE table_schema = 'public'
                  AND table_name = tbl_name
                  AND column_name = 'boundary'
            ) INTO boundary_exists;

            -- 2. 若字段不存在，则添加（不使用 IF NOT EXISTS）
            IF NOT boundary_exists THEN
                EXECUTE format('
                    ALTER TABLE public.%I 
                    ADD COLUMN boundary geometry(Polygon, 4326);',  -- 移除 IF NOT EXISTS
                    tbl_name
                );
                RAISE NOTICE '表 % 已添加 boundary 字段', tbl_name;
            END IF;

            -- 3. 更新 boundary 字段（逻辑不变）
            EXECUTE format('
                UPDATE public.%I
                SET boundary = ST_SetSRID(
                  ST_MakePolygon(
                    ST_MakeLine(ARRAY[
                      ST_MakePoint(upperleftlong, upperleftlat),
                      ST_MakePoint(upperrightlong, upperrightlat),
                      ST_MakePoint(lowerrightlong, lowerrightlat),
                      ST_MakePoint(lowerleftlong, lowerleftlat),
                      ST_MakePoint(upperleftlong, upperleftlat)
                    ])
                  ), 
                  4326
                )
                WHERE (
                    boundary IS NULL 
                    OR (
                      (upperleftlong, upperleftlat, upperrightlong, upperrightlat, lowerrightlong, lowerrightlat, lowerleftlong, lowerleftlat) 
                      IS DISTINCT FROM 
                      (ST_X(ST_PointN(ST_ExteriorRing(boundary), 1)), 
                       ST_Y(ST_PointN(ST_ExteriorRing(boundary), 1)),
                       ST_X(ST_PointN(ST_ExteriorRing(boundary), 2)),
                       ST_Y(ST_PointN(ST_ExteriorRing(boundary), 2)),
                       ST_X(ST_PointN(ST_ExteriorRing(boundary), 3)),
                       ST_Y(ST_PointN(ST_ExteriorRing(boundary), 3)),
                       ST_X(ST_PointN(ST_ExteriorRing(boundary), 4)),
                       ST_Y(ST_PointN(ST_ExteriorRing(boundary), 4))
                      )
                    )
                  )
                  AND upperleftlong IS NOT NULL 
                  AND upperleftlat IS NOT NULL
                  AND upperrightlong IS NOT NULL
                  AND upperrightlat IS NOT NULL
                  AND lowerrightlong IS NOT NULL
                  AND lowerrightlat IS NOT NULL
                  AND lowerleftlong IS NOT NULL
                  AND lowerleftlat IS NOT NULL;',
                tbl_name
            );

            RAISE NOTICE '表 % 处理完成', tbl_name;
        END IF;
    END LOOP;
END;
$$ LANGUAGE plpgsql;



-- 上面的内容是创建添加控件字段的函数，复制上面的sql为当前数据库保存一个函数，执行一次后函数保存，不用再执行
-- 其功能是新增一个边界字段，根据四个角点的坐标转换成geometry类型，便于空间分析


-- 下面的这一行Sql是执行上面的函数,
-- 两行代码不要有一起执行
SELECT batch_update_boundary()