package com.ruoyi.common.config;

import javax.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 读取项目相关配置
 * 
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "ruoyi")
public class RuoYiConfig
{
    /** 项目名称 */
    private String name;

    /** 版本 */
    private String version;

    /** 版权年份 */
    private String copyrightYear;

    /** 上传路径 */
    private static String profile;

    /** 获取地址开关 */
    private static boolean addressEnabled;

    /** 验证码配置 */
    private Captcha captcha = new Captcha();

    /** 验证码类型 */
    private static String captchaType;

    /** 验证码配置内部类 */
    public static class Captcha {
        private boolean enabled = true;
        private String type = "char";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }

    public Captcha getCaptcha() {
        return captcha;
    }

    public void setCaptcha(Captcha captcha) {
        this.captcha = captcha;
        // 同步到静态变量
        if (captcha != null && captcha.getType() != null) {
            RuoYiConfig.captchaType = captcha.getType();
        }
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getVersion()
    {
        return version;
    }

    public void setVersion(String version)
    {
        this.version = version;
    }

    public String getCopyrightYear()
    {
        return copyrightYear;
    }

    public void setCopyrightYear(String copyrightYear)
    {
        this.copyrightYear = copyrightYear;
    }

    public static String getProfile()
    {
        return profile;
    }

    public void setProfile(String profile)
    {
        RuoYiConfig.profile = profile;
    }

    public static boolean isAddressEnabled()
    {
        return addressEnabled;
    }

    public void setAddressEnabled(boolean addressEnabled)
    {
        RuoYiConfig.addressEnabled = addressEnabled;
    }

    public static String getCaptchaType() {
        // 优先从静态变量读取（向后兼容）
        if (captchaType != null && !captchaType.isEmpty()) {
            return captchaType;
        }
        // 如果没有配置，默认返回 "char"
        return "char";
    }

    public void setCaptchaType(String captchaType) {
        RuoYiConfig.captchaType = captchaType;
    }

    /**
     * 初始化方法，在Bean创建后执行
     * 从 captcha.type 同步到静态变量 captchaType
     */
    @PostConstruct
    public void init() {
        // 从嵌套配置读取验证码类型
        if (captcha != null && captcha.getType() != null && !captcha.getType().isEmpty()) {
            RuoYiConfig.captchaType = captcha.getType();
            System.out.println("验证码类型已从配置加载: " + captchaType);
        } else if (captchaType == null || captchaType.isEmpty()) {
            // 如果没有配置，设置默认值
            RuoYiConfig.captchaType = "char";
            System.out.println("验证码类型使用默认值: char");
        }
    }

    /**
     * 获取导入上传路径
     */
    public static String getImportPath()
    {
        return getProfile() + "/import";
    }

    /**
     * 获取头像上传路径
     */
    public static String getAvatarPath()
    {
        return getProfile() + "/avatar";
    }

    /**
     * 获取下载路径
     */
    public static String getDownloadPath()
    {
        return getProfile() + "/download/";
    }

    /**
     * 获取上传路径
     */
    public static String getUploadPath()
    {
        return getProfile() + "/upload";
    }
}
