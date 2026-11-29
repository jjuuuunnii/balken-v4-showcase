package com.balkensharing.renewalschedulerv3.common.integration.integrationevent;

import com.balkensharing.renewalschedulerv3.common.util.JsonParseUtil;
import lombok.Builder;

@Builder
public record IntegrationEvent<T>(
        EIntegrationEventType eventType,
        T payload
) {
    public static <T> IntegrationEvent<T> of(EIntegrationEventType eventType, T payload) {
        return IntegrationEvent.<T>builder()
                .eventType(eventType)
                .payload(payload)
                .build();
    }

    public <R> R convertPayloadTo(Class<R> clazz) {
        return JsonParseUtil.convertFromObjectToClass(payload, clazz);
    }
}
