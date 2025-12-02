package com.ruoyi.framework.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;

/**
 * 国际化配置
 * 
 * @author ruoyi
 */
@Configuration
public class MessageConfig
{
    @Bean
    public MessageSource messageSource()
    {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        // 设置资源文件路径
        messageSource.setBasename("i18n/messages");
        // 设置编码
        messageSource.setDefaultEncoding("UTF-8");
        // 如果找不到消息，返回消息代码本身而不是抛出异常
        messageSource.setUseCodeAsDefaultMessage(true);
        // 缓存时间（秒），-1 表示永久缓存
        messageSource.setCacheSeconds(-1);
        return messageSource;
    }
}

