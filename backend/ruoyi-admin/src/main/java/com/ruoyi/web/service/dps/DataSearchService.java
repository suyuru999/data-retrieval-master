package com.ruoyi.web.service.dps;

import com.ruoyi.web.domain.dps.DataSearchRequest;
import com.ruoyi.web.domain.dps.DataSearchResponse;
import java.util.Map;

public interface DataSearchService {
    DataSearchResponse search(DataSearchRequest request);

    void saveLog(Map<String, Object> logData);

    Map<String, Object> getDatabaseInfo();

    Map<String, Object> getDetail(String jobId);
}
