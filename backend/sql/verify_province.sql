-- 验证province表数据
SELECT COUNT(*) as total FROM province;

SELECT "regionId", "regionName", "parentRegionId" 
FROM province 
ORDER BY "regionId" 
LIMIT 10;



