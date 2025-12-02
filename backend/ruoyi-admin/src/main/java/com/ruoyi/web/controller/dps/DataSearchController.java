package com.ruoyi.web.controller.dps;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.web.domain.dps.DataSearchRequest;
import com.ruoyi.web.service.dps.DataSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 卫星数据检索接口（重构版，逻辑下沉至 service / mapper）。
 */
@RestController
@Anonymous
@RequestMapping("/data")
public class DataSearchController extends BaseController {

    @Autowired
    private DataSearchService dataSearchService;

    /**
     * 按条件检索卫星数据。
     */
    @PostMapping("search")
    public AjaxResult search(@RequestBody Map<String, Object> searchParams) {
        DataSearchRequest request = new DataSearchRequest(searchParams);
        return AjaxResult.success(dataSearchService.search(request));
    }
    /**
     * 保存检索日志。
     */
    @PostMapping("/save-log")
    public AjaxResult saveLog(@RequestBody Map<String, Object> logData) {
        dataSearchService.saveLog(logData);
        return AjaxResult.success("日志已保存");
    }

    /**
     * 数据库归档表信息。
     */
    @GetMapping("/database/info")
    public AjaxResult getDatabaseInfo() {
        return AjaxResult.success(dataSearchService.getDatabaseInfo());
    }

    /**
     * 数据详情。
     */
    @GetMapping("/detail/{jobId}")
    public AjaxResult getDetail(@PathVariable String jobId) {
        Map<String, Object> detail = dataSearchService.getDetail(jobId);
        if (detail.isEmpty()) {
            return AjaxResult.error("未找到指定数据");
        }
        return AjaxResult.success(detail);
    }

}
