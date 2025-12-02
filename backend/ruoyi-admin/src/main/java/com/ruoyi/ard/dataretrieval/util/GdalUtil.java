package com.ruoyi.ard.dataretrieval.util;

import org.gdal.gdal.gdal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * GDAL工具类
 * 统一管理GDAL的初始化
 */
public class GdalUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(GdalUtil.class);
    private static volatile boolean gdalInitialized = false;
    private static final Object gdalInitLock = new Object();
    
    /**
     * 确保GDAL已初始化
     * 如果GDAL本地库未安装，会抛出异常
     * 
     * @throws RuntimeException 如果GDAL本地库未安装或未正确配置
     */
    public static void ensureInitialized() {
        if (!gdalInitialized) {
            synchronized (gdalInitLock) {
                if (!gdalInitialized) {
                    try {
                        gdal.AllRegister();
                        gdalInitialized = true;
                        logger.info("GDAL初始化成功");
                    } catch (UnsatisfiedLinkError e) {
                        String errorMessage = 
                            "GDAL本地库未安装或未正确配置。请安装GDAL并将bin目录添加到系统PATH环境变量中。\n" +
                            "Windows: 从 https://www.gisinternals.com/sdk.php 下载安装\n" +
                            "错误详情: " + e.getMessage();
                        logger.error(errorMessage);
                        throw new RuntimeException(errorMessage, e);
                    }
                }
            }
        }
    }
    
    /**
     * 检查GDAL是否已初始化
     * 
     * @return true如果已初始化，false否则
     */
    public static boolean isInitialized() {
        return gdalInitialized;
    }
}



