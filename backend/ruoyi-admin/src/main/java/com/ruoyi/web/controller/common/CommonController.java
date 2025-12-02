package com.ruoyi.web.controller.common;

import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.framework.config.ServerConfig;
import com.ruoyi.ard.dataretrieval.config.UserDataConfig;
import com.ruoyi.ard.dataretrieval.config.VizConfig;
import com.ruoyi.common.annotation.Anonymous;
import java.io.File;

/**
 * 通用请求处理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/common")
public class CommonController
{
    private static final Logger log = LoggerFactory.getLogger(CommonController.class);

    @Autowired
    private ServerConfig serverConfig;
    
    @Autowired(required = false)
    private UserDataConfig userDataConfig;
    
    @Autowired(required = false)
    private VizConfig vizConfig;

    private static final String FILE_DELIMETER = ",";

    /**
     * 通用下载请求
     * 
     * @param fileName 文件名称
     * @param delete 是否删除
     */
    @GetMapping("/download")
    public void fileDownload(String fileName, Boolean delete, HttpServletResponse response, HttpServletRequest request)
    {
        try
        {
            if (!FileUtils.checkAllowDownload(fileName))
            {
                throw new Exception(StringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
            }
            String realFileName = System.currentTimeMillis() + fileName.substring(fileName.indexOf("_") + 1);
            String filePath = RuoYiConfig.getDownloadPath() + fileName;

            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, realFileName);
            FileUtils.writeBytes(filePath, response.getOutputStream());
            if (delete)
            {
                FileUtils.deleteFile(filePath);
            }
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }

    /**
     * 通用上传请求（单个）
     */
    @PostMapping("/upload")
    public AjaxResult uploadFile(MultipartFile file) throws Exception
    {
        try
        {
            // 上传文件路径
            String filePath = RuoYiConfig.getUploadPath();
            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(filePath, file);
            String url = serverConfig.getUrl() + fileName;
            AjaxResult ajax = AjaxResult.success();
            ajax.put("url", url);
            ajax.put("fileName", fileName);
            ajax.put("newFileName", FileUtils.getName(fileName));
            ajax.put("originalFilename", file.getOriginalFilename());
            return ajax;
        }
        catch (Exception e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 通用上传请求（多个）
     */
    @PostMapping("/uploads")
    public AjaxResult uploadFiles(List<MultipartFile> files) throws Exception
    {
        try
        {
            // 上传文件路径
            String filePath = RuoYiConfig.getUploadPath();
            List<String> urls = new ArrayList<String>();
            List<String> fileNames = new ArrayList<String>();
            List<String> newFileNames = new ArrayList<String>();
            List<String> originalFilenames = new ArrayList<String>();
            for (MultipartFile file : files)
            {
                // 上传并返回新文件名称
                String fileName = FileUploadUtils.upload(filePath, file);
                String url = serverConfig.getUrl() + fileName;
                urls.add(url);
                fileNames.add(fileName);
                newFileNames.add(FileUtils.getName(fileName));
                originalFilenames.add(file.getOriginalFilename());
            }
            AjaxResult ajax = AjaxResult.success();
            ajax.put("urls", StringUtils.join(urls, FILE_DELIMETER));
            ajax.put("fileNames", StringUtils.join(fileNames, FILE_DELIMETER));
            ajax.put("newFileNames", StringUtils.join(newFileNames, FILE_DELIMETER));
            ajax.put("originalFilenames", StringUtils.join(originalFilenames, FILE_DELIMETER));
            return ajax;
        }
        catch (Exception e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 本地资源通用下载/预览
     * 支持图片预览（inline模式）和文件下载（attachment模式）
     */
    @Anonymous
    @GetMapping("/download/resource")
    public void resourceDownload(String resource, HttpServletRequest request, HttpServletResponse response)
            throws Exception
    {
        try
        {
            if (!FileUtils.checkAllowDownload(resource))
            {
                throw new Exception(StringUtils.format("资源文件({})非法，不允许下载。 ", resource));
            }
            
            // 检查是否为图片文件（用于预览）
            boolean isImage = resource != null && (
                resource.toLowerCase().endsWith(".jpg") ||
                resource.toLowerCase().endsWith(".jpeg") ||
                resource.toLowerCase().endsWith(".png") ||
                resource.toLowerCase().endsWith(".gif") ||
                resource.toLowerCase().endsWith(".bmp") ||
                resource.toLowerCase().endsWith(".webp")
            );
            
            // 根据路径特征判断从哪个根目录读取文件
            String downloadPath;
            if (resource == null || resource.isEmpty()) {
                throw new Exception("资源路径不能为空");
            }
            
            // 1. 绝对路径（如 D:/... 或 D:\...），直接使用
            if (resource.matches("^[A-Za-z]:[\\\\/].*")) {
                downloadPath = resource.replace('\\', '/');
            }
            // 2. 原始切片预览图路径（格式：/GRID_CUBE_xxx/文件名.jpg），从预览图根目录读取
            else if (vizConfig != null && resource.matches("^/GRID_CUBE_[^/]+/.*\\.(jpg|jpeg|png|JPG|JPEG|PNG)$")) {
                String vizRootPath = vizConfig.getRootPath();
                String resourcePath = resource.startsWith("/") ? resource.substring(1) : resource;
                downloadPath = vizRootPath.replace('\\', '/') + "/" + resourcePath;
                log.debug("原始切片预览图路径 - 预览图根目录: {}, 资源路径: {}, 完整路径: {}", 
                        vizRootPath, resourcePath, downloadPath);
            }
            // 3. 用户数据路径（包含 /default_user 或用户目录模式），从用户数据根目录读取
            else if (userDataConfig != null && (resource.contains("ARD_CUB_GRIDT0_USR") || resource.startsWith("/default_user") 
                    || resource.matches("/[^/]+/ARD_CUB_GRIDT0_[^/]+_(RAW|VIZ)/.*"))) {
                String userDataRootPath = userDataConfig.getDataRootPath();
                String resourcePath = resource.startsWith("/") ? resource.substring(1) : resource;
                downloadPath = userDataRootPath.replace('\\', '/') + "/" + resourcePath;
                log.debug("用户数据路径 - 用户数据根目录: {}, 资源路径: {}, 完整路径: {}", 
                        userDataRootPath, resourcePath, downloadPath);
            }
            // 4. 其他情况，使用默认的 profile 路径
            else {
                String localPath = RuoYiConfig.getProfile();
                downloadPath = localPath + FileUtils.stripPrefix(resource);
            }
            
            // 检查文件是否存在
            File file = new File(downloadPath);
            if (!file.exists()) {
                throw new Exception(StringUtils.format("资源文件不存在: {}", downloadPath));
            }
            
            // 根据文件类型设置响应头
            if (isImage) {
                // 图片文件：使用 inline 模式（在浏览器中预览）
                String contentType = getContentType(resource);
                response.setContentType(contentType);
                response.setHeader("Content-Disposition", "inline; filename=\"" + file.getName() + "\"");
            } else {
                // 非图片文件：使用 attachment 模式（下载）
                String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
                FileUtils.setAttachmentResponseHeader(response, downloadName);
            }
            
            FileUtils.writeBytes(downloadPath, response.getOutputStream());
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
            throw e;
        }
    }
    
    /**
     * 图片/资源预览（始终 inline），自动内容类型，支持用户数据目录及绝对路径
     * 用法：/common/view/resource?resource=/default_user/ARD_CUB_GRIDT0_default_user_VIZ/{cubeId}/xxx.jpg
     */
    @Anonymous
    @GetMapping("/view/resource")
    public void viewResource(String resource, HttpServletResponse response) {
        try {
            if (!FileUtils.checkAllowDownload(resource)) {
                throw new Exception(StringUtils.format("资源文件({})非法，不允许预览。 ", resource));
            }

            // 解析物理路径：根据路径特征判断从哪个根目录读取
            String downloadPath;
            if (resource == null || resource.isEmpty()) {
                throw new Exception("资源路径不能为空");
            }
            
            // 1. 绝对路径（如 D:/... 或 D:\...），直接使用
            if (resource.matches("^[A-Za-z]:[\\\\/].*")) {
                downloadPath = resource.replace('\\', '/');
            }
            // 2. 原始切片预览图路径（格式：/GRID_CUBE_xxx/文件名.jpg），从预览图根目录读取
            else if (vizConfig != null && resource.matches("^/GRID_CUBE_[^/]+/.*\\.(jpg|jpeg|png|JPG|JPEG|PNG)$")) {
                String vizRootPath = vizConfig.getRootPath();
                String resourcePath = resource.startsWith("/") ? resource.substring(1) : resource;
                downloadPath = vizRootPath.replace('\\', '/') + "/" + resourcePath;
                log.debug("原始切片预览图路径 - 预览图根目录: {}, 资源路径: {}, 完整路径: {}", 
                        vizRootPath, resourcePath, downloadPath);
            }
            // 3. 用户数据路径（包含 /default_user 或用户目录模式），从用户数据根目录读取
            else if (userDataConfig != null && (resource.contains("ARD_CUB_GRIDT0_USR") || resource.startsWith("/default_user") 
                    || resource.matches("/[^/]+/ARD_CUB_GRIDT0_[^/]+_(RAW|VIZ)/.*"))) {
                String userDataRootPath = userDataConfig.getDataRootPath();
                String resourcePath = resource.startsWith("/") ? resource.substring(1) : resource;
                downloadPath = userDataRootPath.replace('\\', '/') + "/" + resourcePath;
                log.debug("用户数据路径 - 用户数据根目录: {}, 资源路径: {}, 完整路径: {}", 
                        userDataRootPath, resourcePath, downloadPath);
            }
            // 4. 其他情况，使用默认的 profile 路径
            else {
                String localPath = RuoYiConfig.getProfile();
                downloadPath = localPath + FileUtils.stripPrefix(resource);
                log.debug("默认路径 - profile: {}, 资源路径: {}, 完整路径: {}", 
                        localPath, resource, downloadPath);
            }

            // 物理文件检查
            File file = new File(downloadPath);
            if (!file.exists() || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                log.warn("资源不存在: {}", downloadPath);
                return;
            }

            // 猜测内容类型
            String contentType = getContentType(resource);
            if (contentType.equals(MediaType.APPLICATION_OCTET_STREAM_VALUE)) {
                // 如果无法从扩展名判断，尝试使用Java的文件类型检测
                try {
                    java.nio.file.Path path = java.nio.file.Paths.get(downloadPath);
                    String detectedType = java.nio.file.Files.probeContentType(path);
                    if (detectedType != null && !detectedType.isEmpty()) {
                        contentType = detectedType;
                    }
                } catch (Exception ignore) { }
            }

            // 设置CORS与inline预览
            response.setHeader("Access-Control-Allow-Origin", "*");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Allow-Methods", "GET,OPTIONS");
            response.setContentType(contentType);
            String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
            response.setHeader("Content-Disposition", "inline; filename=\"" + downloadName + "\"");
            response.setHeader("Cache-Control", "public, max-age=604800");
            try {
                response.setHeader("Content-Length", String.valueOf(file.length()));
            } catch (Exception ignore) { }

            // 输出内容
            FileUtils.writeBytes(downloadPath, response.getOutputStream());
        } catch (Exception e) {
            log.error("预览资源失败", e);
        }
    }
    
    /**
     * 根据文件扩展名获取Content-Type
     */
    private String getContentType(String fileName) {
        if (fileName == null) {
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerName.endsWith(".png")) {
            return "image/png";
        } else if (lowerName.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerName.endsWith(".bmp")) {
            return "image/bmp";
        } else if (lowerName.endsWith(".webp")) {
            return "image/webp";
        }
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}
