package com.balkensharing.renewalschedulerv3.common.annotation;

import com.balkensharing.renewalschedulerv3.common.integration.integrationevent.EIntegrationEventType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface IntegrationEventHandler {
    EIntegrationEventType[] value();
}
