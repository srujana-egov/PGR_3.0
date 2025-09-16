package org.egov.pgr.util;

import org.egov.pgr.web.models.RequestInfo;
import org.egov.pgr.web.models.ResponseInfo;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ResponseInfoFactory {

    public ResponseInfo createResponseInfoFromRequestInfo(RequestInfo requestInfo, boolean success) {
        return ResponseInfo.builder()
                .apiId(requestInfo.getApiId())
                .ver(requestInfo.getVer())
                .ts(System.currentTimeMillis())
                .resMsgId(UUID.randomUUID().toString())
                .msgId(requestInfo.getMsgId())
                .status(success ? "successful" : "failed")
                .build();
    }
}
