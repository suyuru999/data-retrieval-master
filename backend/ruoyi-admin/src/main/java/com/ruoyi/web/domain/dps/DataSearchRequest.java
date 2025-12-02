package com.ruoyi.web.domain.dps;

import java.util.Map;

/**
 * 数据检索请求参数封装。
 * 兼容原先 Map 结构，便于在 service 内部复用老逻辑。
 */
public class DataSearchRequest {
    private Map<String, Object> rawParams;

    public DataSearchRequest() {
    }

    public DataSearchRequest(Map<String, Object> rawParams) {
        this.rawParams = rawParams;
    }

    public Map<String, Object> getRawParams() {
        return rawParams;
    }

    public void setRawParams(Map<String, Object> rawParams) {
        this.rawParams = rawParams;
    }
}
