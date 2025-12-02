package com.ruoyi.web.controller.common;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.google.code.kaptcha.Producer;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.sign.Base64;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 验证码操作处理
 * 
 * @author ruoyi
 */
@RestController
public class CaptchaController
{
    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    @Autowired
    private RedisCache redisCache;
    
    @Autowired
    private ISysConfigService configService;
    /**
     * 生成验证码
     */
    @GetMapping("/captchaImage")
    public AjaxResult getCode(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        System.out.println("=== 验证码接口被调用 ===");
        System.out.println("请求URI: " + request.getRequestURI());
        System.out.println("请求URL: " + request.getRequestURL());
        System.out.println("请求方法: " + request.getMethod());
        System.out.println("========================");
        
        AjaxResult ajax = AjaxResult.success();
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        ajax.put("captchaEnabled", captchaEnabled);
        if (!captchaEnabled)
        {
            return ajax;
        }

        // 保存验证码信息
        String uuid = IdUtils.simpleUUID();
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + uuid;

        String capStr = null, code = null;
        BufferedImage image = null;

        // 生成验证码
        String captchaType = RuoYiConfig.getCaptchaType();
        System.out.println("验证码类型: " + captchaType);
        System.out.println("captchaProducer Bean: " + (captchaProducer != null ? "已注入" : "未注入"));
        System.out.println("captchaProducerMath Bean: " + (captchaProducerMath != null ? "已注入" : "未注入"));
        
        try {
            if ("math".equals(captchaType))
            {
                if (captchaProducerMath == null) {
                    System.err.println("错误: captchaProducerMath Bean 未注入，使用字符验证码");
                    captchaType = "char";
                } else {
                    String capText = captchaProducerMath.createText();
                    capStr = capText.substring(0, capText.lastIndexOf("@"));
                    code = capText.substring(capText.lastIndexOf("@") + 1);
                    image = captchaProducerMath.createImage(capStr);
                    System.out.println("算术验证码生成成功");
                }
            }
            
            // 如果算术验证码生成失败或使用字符验证码，则使用字符验证码
            if ("char".equals(captchaType) || image == null)
            {
                if (captchaProducer == null) {
                    System.err.println("错误: captchaProducer Bean 未注入");
                    return AjaxResult.error("验证码生成器未配置，请联系管理员");
                }
                capStr = code = captchaProducer.createText();
                image = captchaProducer.createImage(capStr);
                System.out.println("字符验证码生成成功");
            }
        } catch (Exception e) {
            System.err.println("验证码生成异常: " + e.getMessage());
            e.printStackTrace();
            return AjaxResult.error("验证码生成失败: " + e.getMessage());
        }

        // 检查 image 是否为 null
        if (image == null)
        {
            System.err.println("验证码图片生成失败: image == null");
            System.err.println("验证码类型: " + captchaType);
            return AjaxResult.error("验证码生成失败，请检查验证码配置");
        }

        redisCache.setCacheObject(verifyKey, code, Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        // 转换流信息写出
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        try
        {
            ImageIO.write(image, "jpg", os);
        }
        catch (IOException e)
        {
            System.err.println("验证码图片写入失败: " + e.getMessage());
            return AjaxResult.error("验证码生成失败: " + e.getMessage());
        }

        ajax.put("uuid", uuid);
        ajax.put("img", Base64.encode(os.toByteArray()));
        return ajax;
    }
}
